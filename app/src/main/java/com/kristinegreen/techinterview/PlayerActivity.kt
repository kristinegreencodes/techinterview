package com.kristinegreen.techinterview

import android.Manifest
import android.app.PendingIntent
import android.app.PictureInPictureParams
import android.app.RemoteAction
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.graphics.drawable.Icon
import android.os.Build
import android.os.Bundle
import android.util.Rational
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.Lifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.PlayerConstants
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.YouTubePlayer
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.listeners.AbstractYouTubePlayerListener
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.views.YouTubePlayerView

class PlayerActivity : AppCompatActivity() {
    private lateinit var prefs: Prefs
    private lateinit var adapter: RowAdapter
    private lateinit var playerView: YouTubePlayerView
    private var player: YouTubePlayer? = null
    private lateinit var video: Video
    private var duration = 0f
    private var lastSaved = 0f
    private var failed = false
    private var playing = false
    private var inPip = false
    private val handler = android.os.Handler(android.os.Looper.getMainLooper())
    private var sleepAt = 0L
    private val sleepRun = Runnable { player?.pause(); sleepAt = 0L; if (!inPip) render()
        Toast.makeText(this, "Sleep timer: paused", Toast.LENGTH_SHORT).show() }

    /** Listen mode = playing through the Interview Tips playlist. */
    private val listMode get() = PlaybackBus.playlist != null
    private var leave: String
        get() = if (listMode) prefs.listenLeave else prefs.leaveMode
        set(v) { if (listMode) prefs.listenLeave = v else prefs.leaveMode = v }

    private val askNotif = registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    private val pipSupported: Boolean
        get() = Build.VERSION.SDK_INT >= 26 &&
            packageManager.hasSystemFeature(PackageManager.FEATURE_PICTURE_IN_PICTURE)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_player)
        Repo.load(this)
        prefs = Prefs(this)
        video = Repo.video(intent.getStringExtra("id")!!)!!
        prefs.addHistory(video.id)
        PlaybackBus.playlist = intent.getStringArrayListExtra("playlist")
        PlaybackBus.playlistName = intent.getStringExtra("playlist_name") ?: "Interview Tips"

        findViewById<ImageButton>(R.id.back).setOnClickListener { finish() }
        setBarTitle()

        adapter = RowAdapter(this, prefs)
        adapter.onVideo = { v -> switchTo(v) }
        findViewById<RecyclerView>(R.id.list).apply {
            layoutManager = LinearLayoutManager(this@PlayerActivity)
            adapter = this@PlayerActivity.adapter
        }

        playerView = findViewById(R.id.player)
        // Keep playing when the app is in the background or the screen is off.
        playerView.enableBackgroundPlayback(true)
        lifecycle.addObserver(playerView)
        playerView.addYouTubePlayerListener(object : AbstractYouTubePlayerListener() {
            override fun onReady(youTubePlayer: YouTubePlayer) {
                player = youTubePlayer
                PlaybackBus.player = youTubePlayer
                youTubePlayer.loadVideo(video.id, resumeAt(video))
            }
            override fun onVideoDuration(youTubePlayer: YouTubePlayer, duration: Float) {
                this@PlayerActivity.duration = duration
            }
            override fun onCurrentSecond(youTubePlayer: YouTubePlayer, second: Float) {
                if (kotlin.math.abs(second - lastSaved) > 5) {
                    lastSaved = second; prefs.setPosition(video.id, second)
                }
                if (duration > 0 && second / duration > 0.9f && !prefs.isWatched(video.id)) {
                    prefs.setWatched(video.id); if (!inPip) render()
                }
            }
            override fun onStateChange(youTubePlayer: YouTubePlayer, state: PlayerConstants.PlayerState) {
                when (state) {
                    PlayerConstants.PlayerState.PLAYING -> setPlaying(true)
                    PlayerConstants.PlayerState.PAUSED -> setPlaying(false)
                    PlayerConstants.PlayerState.ENDED -> {
                        setPlaying(false)
                        prefs.setWatched(video.id); prefs.setPosition(video.id, 0f)
                        val next = nextVideos().firstOrNull()
                        if ((listMode || prefs.autoplayNext) && next != null) switchTo(next) else if (!inPip) render()
                    }
                    else -> {}
                }
            }
            override fun onError(youTubePlayer: YouTubePlayer, error: PlayerConstants.PlayerError) {
                failed = true; setPlaying(false); if (!inPip) render()
                if (listMode) {
                    // Keep the playlist going in the background: skip videos that can't play in-app.
                    val skipped = video.id
                    handler.postDelayed({ if (video.id == skipped) playNext() }, 1500)
                } else Toast.makeText(this@PlayerActivity,
                    "This video can't play inside the app. Tap “Open in YouTube”.", Toast.LENGTH_LONG).show()
            }
        })

        // Notification Stop button: pause and close the player.
        PlaybackBus.onStop = { runOnUiThread { playing = false; finish() } }
        PlaybackBus.onNext = { runOnUiThread { playNext() } }
        PlaybackBus.onPrev = { runOnUiThread { playPrev() } }

        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            askNotif.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
        render()
        applyLayout()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        val id = intent.getStringExtra("id") ?: return
        if (!intent.getBooleanExtra("from_notif", false)) {
            // A new choice from inside the app: listen mode only if it came with a playlist.
            PlaybackBus.playlist = intent.getStringArrayListExtra("playlist")
            PlaybackBus.playlistName = intent.getStringExtra("playlist_name") ?: "Interview Tips"
            setBarTitle()
        }
        if (id != video.id) Repo.video(id)?.let { switchTo(it) } else render()
    }

    private fun setPlaying(p: Boolean) {
        playing = p
        PlaybackBus.playing = p
        PlaybackBus.videoId = video.id
        PlaybackBus.title = video.title
        PlaybackService.update(this)
        updatePipParams()
    }

    private fun resumeAt(v: Video): Float {
        val p = prefs.position(v.id)
        return if (v.duration > 0 && p > v.duration - 30) 0f else p
    }

    private fun setBarTitle() {
        findViewById<TextView>(R.id.bar_title).text =
            if (listMode) "🎧 ${PlaybackBus.playlistName}" else Repo.course(video.courseId).name
    }

    private fun playNext() { nextVideos().firstOrNull()?.let { switchTo(it) } }
    private fun playPrev() {
        val list = PlaybackBus.playlist ?: return
        val i = list.indexOf(video.id)
        if (i > 0) Repo.video(list[i - 1])?.let { switchTo(it) } else player?.seekTo(0f)
    }

    private fun nextVideos(): List<Video> {
        PlaybackBus.playlist?.let { list ->
            val i = list.indexOf(video.id)
            return list.drop(i + 1).mapNotNull { Repo.video(it) }
        }
        val c = Repo.course(video.courseId)
        val topic = c.topics.firstOrNull { it.name == video.topic }
        val inTopic = topic?.videos ?: emptyList()
        val idx = inTopic.indexOfFirst { it.id == video.id }
        val after = if (idx >= 0) inTopic.drop(idx + 1) else inTopic
        return after + c.videos.filter { it.topic != video.topic && it.id != video.id && it !in after }
    }

    private fun switchTo(v: Video) {
        if (lastSaved > 0) prefs.setPosition(video.id, lastSaved)
        video = v; failed = false; duration = 0f; lastSaved = 0f
        prefs.addHistory(v.id)
        PlaybackBus.videoId = v.id; PlaybackBus.title = v.title
        setBarTitle()
        player?.loadVideo(v.id, resumeAt(v))
        if (!inPip) {
            render()
            findViewById<RecyclerView>(R.id.list).scrollToPosition(0)
        }
    }

    private fun render() {
        val v = video
        val c = Repo.course(v.courseId)
        val rows = mutableListOf<Row>()
        rows += Row.Header(v.title)
        rows += Row.Note(listOf(v.channel, fmtViews(v.views), fmtDuration(v.duration), "Topic: ${v.topic}")
            .filter { it.isNotBlank() }.joinToString(" · "))
        if (failed) rows += Row.Note(if (listMode) "⚠ This video can't play inside the app — skipping to the next one…"
            else "⚠ The owner of this video doesn't allow it to play inside other apps. Open it in YouTube instead.")
        PlaybackBus.playlist?.let { list ->
            rows += Row.Note("🎧 Listen mode · video ${list.indexOf(v.id) + 1} of ${list.size}. Keeps playing with the screen off — use the notification to pause or skip.")
            rows += Row.Button("⏮ Previous") { playPrev() }
            rows += Row.Button("⏭ Next video") { playNext() }
        }
        val left = if (sleepAt > 0) ((sleepAt - System.currentTimeMillis()) / 60000 + 1) else 0
        rows += Row.Button(if (sleepAt > 0) "😴 Sleep timer: pauses in ~$left min (tap to change)" else "😴 Sleep timer: off") { cycleSleep() }
        if (pipSupported) rows += Row.Button("⧉ Pop out (floating mini-player)") { enterPip() }
        rows += Row.Button(
            if (leave == "pip") "When I leave the app: floating mini-player (tap to switch to audio only)"
            else "When I leave the app: keep playing audio only (tap to switch to mini-player)"
        ) {
            leave = if (leave == "pip") "audio" else "pip"
            updatePipParams(); render()
        }
        if (!listMode) rows += Row.Button(if (prefs.autoplayNext) "Autoplay next video: ON" else "Autoplay next video: OFF") {
            prefs.autoplayNext = !prefs.autoplayNext; render()
        }
        rows += Row.Button("Open in YouTube (full screen)") { openUrl(this, "https://www.youtube.com/watch?v=${v.id}") }
        rows += Row.Button(if (prefs.isWatched(v.id)) "✔ Watched (tap to undo)" else "Mark as watched") {
            prefs.toggleWatched(v.id); render()
        }
        rows += Row.Button(if (prefs.isSaved(v.id)) "★ Saved (tap to remove)" else "Save for later") {
            prefs.toggleSaved(v.id); render()
        }
        rows += Row.Header("MY NOTES")
        rows += Row.Notes(v.id)
        val next = nextVideos()
        if (next.isNotEmpty()) {
            rows += Row.Header(if (listMode) "UP NEXT IN ${PlaybackBus.playlistName.uppercase()}" else "UP NEXT IN ${c.name.uppercase()}")
            next.take(25).forEach { rows += Row.VideoRow(it) }
        }
        adapter.rows = rows
    }

    private fun cycleSleep() {
        val options = listOf(0, 15, 30, 60, 90)
        val cur = if (sleepAt == 0L) 0 else options.drop(1).minByOrNull {
            kotlin.math.abs(it * 60000L - (sleepAt - System.currentTimeMillis())) } ?: 0
        val next = options[(options.indexOf(cur) + 1) % options.size]
        handler.removeCallbacks(sleepRun)
        if (next == 0) sleepAt = 0L else {
            sleepAt = System.currentTimeMillis() + next * 60000L
            handler.postDelayed(sleepRun, next * 60000L)
        }
        render()
    }

    // ---------- Picture-in-picture (floating mini-player) ----------
    private fun pipParams(): PictureInPictureParams? {
        if (Build.VERSION.SDK_INT < 26) return null
        val toggle = PendingIntent.getService(this, 2,
            Intent(this, PlaybackService::class.java).setAction(PlaybackService.ACTION_TOGGLE),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val action = RemoteAction(
            Icon.createWithResource(this, if (playing) R.drawable.ic_pause else R.drawable.ic_play),
            if (playing) "Pause" else "Play", if (playing) "Pause" else "Play", toggle)
        val b = PictureInPictureParams.Builder()
            .setAspectRatio(Rational(16, 9))
            .setActions(listOf(action))
        if (Build.VERSION.SDK_INT >= 31) {
            b.setAutoEnterEnabled(playing && leave == "pip")
            b.setSeamlessResizeEnabled(true)
        }
        return b.build()
    }

    private fun updatePipParams() {
        if (!pipSupported) return
        try { pipParams()?.let { setPictureInPictureParams(it) } } catch (_: Exception) {}
    }

    private fun enterPip() {
        if (!pipSupported) return
        try { pipParams()?.let { enterPictureInPictureMode(it) } } catch (_: Exception) {
            Toast.makeText(this, "Turn on picture-in-picture for HireReady in Android settings.", Toast.LENGTH_LONG).show()
        }
    }

    override fun onUserLeaveHint() {
        super.onUserLeaveHint()
        // Android 12+ enters the mini-player automatically (setAutoEnterEnabled).
        if (Build.VERSION.SDK_INT < 31 && playing && leave == "pip") enterPip()
    }

    override fun onPictureInPictureModeChanged(isInPictureInPictureMode: Boolean, newConfig: Configuration) {
        super.onPictureInPictureModeChanged(isInPictureInPictureMode, newConfig)
        inPip = isInPictureInPictureMode
        if (!isInPictureInPictureMode && !lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) {
            // The mini-player was swiped away / closed: stop playback.
            player?.pause(); playing = false; finish(); return
        }
        applyLayout()
        if (!inPip) render()
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        applyLayout()
    }

    private fun applyLayout() {
        val land = resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
        val full = land || inPip
        findViewById<View>(R.id.topbar).visibility = if (full) View.GONE else View.VISIBLE
        findViewById<View>(R.id.list).visibility = if (full) View.GONE else View.VISIBLE
        playerView.layoutParams = (playerView.layoutParams as LinearLayout.LayoutParams).apply {
            height = if (full) ViewGroup.LayoutParams.MATCH_PARENT else ViewGroup.LayoutParams.WRAP_CONTENT
        }
        val ctl = WindowCompat.getInsetsController(window, window.decorView)
        if (land && !inPip) {
            ctl.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            ctl.hide(WindowInsetsCompat.Type.systemBars())
        } else ctl.show(WindowInsetsCompat.Type.systemBars())
    }

    override fun onPause() {
        super.onPause()
        if (lastSaved > 0) prefs.setPosition(video.id, lastSaved)
    }

    override fun onDestroy() {
        if (lastSaved > 0) prefs.setPosition(video.id, lastSaved)
        handler.removeCallbacksAndMessages(null)
        if (isFinishing) {
            PlaybackBus.player = null; PlaybackBus.playing = false; PlaybackBus.onStop = null
            PlaybackBus.onNext = null; PlaybackBus.onPrev = null; PlaybackBus.playlist = null
            PlaybackService.stop(this)
        }
        super.onDestroy()
    }
}

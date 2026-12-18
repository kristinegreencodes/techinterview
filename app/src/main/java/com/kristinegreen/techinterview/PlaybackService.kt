package com.kristinegreen.techinterview

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.net.wifi.WifiManager
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.YouTubePlayer

/** Shared state between the player screen and the background service. */
object PlaybackBus {
    var player: YouTubePlayer? = null
    var playing = false
    var videoId: String? = null
    var title: String = ""
    var onStop: (() -> Unit)? = null
    var onNext: (() -> Unit)? = null
    var onPrev: (() -> Unit)? = null
    /** Video ids of the Interview Tips playlist when listen mode is on, else null. */
    var playlist: List<String>? = null
    var playlistName: String = ""
}

/**
 * Keeps HireReady alive while a video plays and you use other apps or turn the
 * screen off, and shows a notification with Play/Pause and Stop.
 */
class PlaybackService : Service() {
    private var wake: PowerManager.WakeLock? = null
    private var wifi: WifiManager.WifiLock? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        instance = this
        val nm = getSystemService(NotificationManager::class.java)
        if (Build.VERSION.SDK_INT >= 26 && nm.getNotificationChannel(CHANNEL) == null) {
            nm.createNotificationChannel(NotificationChannel(CHANNEL, "Video playback", NotificationManager.IMPORTANCE_LOW).apply {
                description = "Shows the video that's playing in HireReady"
                setShowBadge(false)
            })
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_TOGGLE -> {
                val p = PlaybackBus.player
                if (PlaybackBus.playing) p?.pause() else p?.play()
            }
            ACTION_NEXT -> PlaybackBus.onNext?.invoke()
            ACTION_PREV -> PlaybackBus.onPrev?.invoke()
            ACTION_STOP -> {
                PlaybackBus.player?.pause()
                PlaybackBus.onStop?.invoke()
                stopEverything(); return START_NOT_STICKY
            }
        }
        val type = if (Build.VERSION.SDK_INT >= 29) ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK else 0
        try {
            ServiceCompat.startForeground(this, NOTIF_ID, buildNotification(), type)
        } catch (e: Exception) {
            stopSelf(); return START_NOT_STICKY
        }
        updateLocks()
        return START_NOT_STICKY
    }

    @Suppress("DEPRECATION")
    private fun updateLocks() {
        if (PlaybackBus.playing) {
            if (wake == null) wake = (getSystemService(Context.POWER_SERVICE) as PowerManager)
                .newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "HireReady:playback").apply { setReferenceCounted(false) }
            if (wifi == null) {
                wifi = (applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager)
                    .createWifiLock(WifiManager.WIFI_MODE_FULL_HIGH_PERF, "HireReady:wifi").apply { setReferenceCounted(false) }
            }
            wake?.acquire(4 * 60 * 60 * 1000L)
            wifi?.acquire()
        } else {
            if (wake?.isHeld == true) wake?.release()
            if (wifi?.isHeld == true) wifi?.release()
        }
    }

    private fun buildNotification(): Notification {
        val open = PendingIntent.getActivity(this, 1,
            Intent(this, PlayerActivity::class.java)
                .putExtra("id", PlaybackBus.videoId)
                .putExtra("from_notif", true)
                .addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT or Intent.FLAG_ACTIVITY_SINGLE_TOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val toggle = PendingIntent.getService(this, 2, Intent(this, PlaybackService::class.java).setAction(ACTION_TOGGLE),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val stop = PendingIntent.getService(this, 3, Intent(this, PlaybackService::class.java).setAction(ACTION_STOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val list = PlaybackBus.playlist
        val b = NotificationCompat.Builder(this, CHANNEL)
            .setSmallIcon(R.drawable.ic_notif)
            .setContentTitle(PlaybackBus.title.ifBlank { "HireReady" })
            .setContentText(
                (if (list != null) "🎧 ${PlaybackBus.playlistName} · " else "") +
                    (if (PlaybackBus.playing) "Playing · keeps going while you use other apps" else "Paused"))
            .setContentIntent(open)
            .setOngoing(PlaybackBus.playing)
            .setOnlyAlertOnce(true)
            .setSilent(true)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setCategory(NotificationCompat.CATEGORY_TRANSPORT)
        if (list != null) {
            val prev = PendingIntent.getService(this, 4, Intent(this, PlaybackService::class.java).setAction(ACTION_PREV),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
            val next = PendingIntent.getService(this, 5, Intent(this, PlaybackService::class.java).setAction(ACTION_NEXT),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
            b.addAction(R.drawable.ic_prev, "Previous", prev)
                .addAction(if (PlaybackBus.playing) R.drawable.ic_pause else R.drawable.ic_play,
                    if (PlaybackBus.playing) "Pause" else "Play", toggle)
                .addAction(R.drawable.ic_next, "Next", next)
                .addAction(R.drawable.ic_close, "Stop", stop)
                .setStyle(androidx.media.app.NotificationCompat.MediaStyle().setShowActionsInCompactView(0, 1, 2))
        } else {
            b.addAction(if (PlaybackBus.playing) R.drawable.ic_pause else R.drawable.ic_play,
                if (PlaybackBus.playing) "Pause" else "Play", toggle)
                .addAction(R.drawable.ic_close, "Stop", stop)
                .setStyle(androidx.media.app.NotificationCompat.MediaStyle().setShowActionsInCompactView(0, 1))
        }
        return b.build()
    }

    private fun stopEverything() {
        PlaybackBus.playing = false
        updateLocks()
        ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    /** Refresh the notification and locks without restarting the service. */
    fun refresh() {
        try {
            getSystemService(NotificationManager::class.java).notify(NOTIF_ID, buildNotification())
        } catch (_: Exception) {}
        updateLocks()
    }

    override fun onDestroy() {
        instance = null
        if (wake?.isHeld == true) wake?.release()
        if (wifi?.isHeld == true) wifi?.release()
        super.onDestroy()
    }

    companion object {
        const val CHANNEL = "playback"
        const val NOTIF_ID = 42
        const val ACTION_TOGGLE = "com.kristinegreen.techinterview.TOGGLE"
        const val ACTION_STOP = "com.kristinegreen.techinterview.STOP"
        const val ACTION_NEXT = "com.kristinegreen.techinterview.NEXT"
        const val ACTION_PREV = "com.kristinegreen.techinterview.PREV"

        /** Start or refresh the notification (call while the app is on screen or already running in the foreground). */
        @Volatile var instance: PlaybackService? = null

        fun update(ctx: Context) {
            instance?.let { it.refresh(); return }
            if (!PlaybackBus.playing) return
            try { ContextCompat.startForegroundService(ctx, Intent(ctx, PlaybackService::class.java)) } catch (_: Exception) {}
        }
        fun stop(ctx: Context) {
            ctx.stopService(Intent(ctx, PlaybackService::class.java))
        }
    }
}

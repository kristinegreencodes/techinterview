package com.kristinegreen.techinterview

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.ImageButton
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

/**
 * "Interview Tips" listen mode: every video about passing help desk and tech interviews,
 * played one after another like a podcast — keeps going with the screen off.
 */
class ListenActivity : AppCompatActivity() {
    private lateinit var prefs: Prefs
    private lateinit var adapter: RowAdapter
    private var group: String? = null   // null = all tips

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_course)
        Repo.load(this)
        prefs = Prefs(this)
        findViewById<TextView>(R.id.bar_title).text = "🎧 Interview Tips"
        findViewById<ImageButton>(R.id.back).setOnClickListener { finish() }
        adapter = RowAdapter(this, prefs)
        // Tapping a video starts the playlist from that video.
        adapter.onVideo = { v -> start(this, current(), v.id, name()) }
        findViewById<RecyclerView>(R.id.list).apply {
            layoutManager = LinearLayoutManager(this@ListenActivity)
            adapter = this@ListenActivity.adapter
        }
    }

    override fun onResume() { super.onResume(); render() }

    private fun current() = Tips.videos(group)
    private fun name() = group ?: "Interview Tips"

    private fun render() {
        val vids = current()
        val all = Tips.videos()
        val unwatched = vids.filter { !prefs.isWatched(it.id) }
        val rows = mutableListOf<Row>()
        val mins = vids.sumOf { it.duration } / 60
        rows += Row.Stats("${all.size} interview tip videos",
            "${all.count { prefs.isWatched(it.id) }} watched · about ${mins / 60} h ${mins % 60} min in this list",
            if (all.isEmpty()) 0 else all.count { prefs.isWatched(it.id) } * 100 / all.size)
        if (vids.isEmpty()) {
            rows += Row.Note("The video list is still loading — update the app after the next build.")
            adapter.rows = rows; return
        }
        rows += Row.Note("Plays like a podcast: one video after another, even with the screen off or while you use other apps. Pause, skip or stop from the notification.")
        rows += Row.Action("▶", "Play all", "${vids.size} videos in order · ${name()}") {
            start(this, vids, vids.first().id, name())
        }
        rows += Row.Action("🔀", "Shuffle play", "Random order — great for daily listening") {
            val s = vids.shuffled(); start(this, s, s.first().id, name())
        }
        if (unwatched.isNotEmpty() && unwatched.size < vids.size) {
            rows += Row.Action("🆕", "Play only unwatched", "${unwatched.size} videos you haven't finished yet") {
                start(this, unwatched, unwatched.first().id, name())
            }
        }
        rows += Row.Header("PICK A TOPIC")
        rows += Row.Button((if (group == null) "● " else "") + "All interview tips (${all.size})") { group = null; render() }
        Tips.groups.forEach { (g, _) ->
            val n = Tips.videos(g).size
            if (n > 0) rows += Row.Button((if (group == g) "● " else "") + "$g ($n)") { group = g; render() }
        }
        rows += Row.Header("${name().uppercase()} — TAP ANY VIDEO TO START FROM IT")
        vids.forEach { rows += Row.VideoRow(it, showCourse = true) }
        adapter.rows = rows
    }

    companion object {
        fun start(ctx: Context, list: List<Video>, firstId: String, name: String) {
            ctx.startActivity(Intent(ctx, PlayerActivity::class.java)
                .putExtra("id", firstId)
                .putStringArrayListExtra("playlist", ArrayList(list.map { it.id }))
                .putExtra("playlist_name", name)
                .addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT))
        }
    }
}

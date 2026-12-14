package com.kristinegreen.techinterview

import android.os.Bundle
import android.widget.ImageButton
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class CourseActivity : AppCompatActivity() {
    private lateinit var prefs: Prefs
    private lateinit var adapter: RowAdapter
    private lateinit var course: Course

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_course)
        Repo.load(this)
        prefs = Prefs(this)
        course = Repo.course(intent.getStringExtra("id")!!)
        findViewById<TextView>(R.id.bar_title).text = course.name
        findViewById<ImageButton>(R.id.back).setOnClickListener { finish() }
        adapter = RowAdapter(this, prefs)
        findViewById<RecyclerView>(R.id.list).apply {
            layoutManager = LinearLayoutManager(this@CourseActivity)
            adapter = this@CourseActivity.adapter
        }
    }

    override fun onResume() { super.onResume(); render() }

    private fun render() {
        val c = course
        val rows = mutableListOf<Row>()
        val total = c.videos.size
        val watched = prefs.watchedCount(c)
        rows += Row.Stats(c.name,
            (if (c.cert.isNotBlank()) "🎯 ${c.cert}\n" else "") +
                "$watched / $total videos watched · ${fmtHours(c.videos.sumOf { it.duration.toLong() })} of lessons",
            if (total == 0) 0 else watched * 100 / total)
        rows += Row.Note(c.description)
        rows += Row.Button(if (prefs.isDone(c.id)) "✔ Track finished (tap to undo)" else "Mark this track as finished") {
            prefs.toggleDone(c.id); render()
        }
        c.videos.firstOrNull { !prefs.isWatched(it.id) }?.let { next ->
            rows += Row.Button("▶ Play next unwatched video") { openPlayer(this, next.id) }
        }
        for (t in c.topics) {
            rows += Row.Header("${t.name.uppercase()}")
            if (t.videos.isEmpty()) rows += Row.Note("No saved videos yet for this topic — use the button below.")
            t.videos.forEach { rows += Row.VideoRow(it) }
            rows += Row.Button("More “${t.name}” videos on YouTube") { openUrl(this, youtubeSearchUrl(t.query)) }
        }
        adapter.rows = rows
    }
}

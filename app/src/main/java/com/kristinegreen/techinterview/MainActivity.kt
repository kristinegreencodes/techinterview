package com.kristinegreen.techinterview

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.EditText
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity() {
    private lateinit var prefs: Prefs
    private lateinit var progress: Progress
    private lateinit var adapter: RowAdapter
    private lateinit var search: EditText
    private lateinit var list: RecyclerView
    private var tab = R.id.nav_practice
    private var answersCat = ""   // "" = all

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        Repo.load(this)
        Practice.load(this)
        prefs = Prefs(this)
        progress = Progress(this)
        adapter = RowAdapter(this, prefs)
        list = findViewById(R.id.list)
        list.layoutManager = LinearLayoutManager(this)
        list.adapter = adapter
        search = findViewById(R.id.search)
        search.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
            override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
            override fun afterTextChanged(s: Editable?) = render()
        })
        val nav = findViewById<BottomNavigationView>(R.id.nav)
        tab = savedInstanceState?.getInt("tab") ?: R.id.nav_practice
        nav.selectedItemId = tab
        nav.setOnItemSelectedListener {
            tab = it.itemId; search.setText(""); render(); list.scrollToPosition(0); true
        }
    }

    override fun onSaveInstanceState(outState: Bundle) { super.onSaveInstanceState(outState); outState.putInt("tab", tab) }
    override fun onResume() { super.onResume(); render() }

    private fun render() {
        val q = search.text.toString().trim()
        adapter.rows = if (q.isNotEmpty()) searchRows(q) else when (tab) {
            R.id.nav_courses -> videoRows()
            R.id.nav_answers -> answerRows()
            R.id.nav_saved -> savedRows()
            R.id.nav_links -> Resources.rows()
            else -> practiceRows()
        }
    }

    // ------------------------------------------------------------ Practice (Mimo-style path)

    private fun practiceRows(): List<Row> {
        val rows = mutableListOf<Row>()
        val total = Practice.allLessons.size
        val done = progress.lessonsDone
        val fire = if (progress.practicedToday) "🔥" else "🕯️"
        rows += Row.Stats("$fire ${progress.streak}-day streak  ·  ⚡ ${progress.xp} XP",
            "$done / $total lessons done · ${progress.practicedCount} interview questions practiced" +
                if (!progress.practicedToday) "\nDo one lesson today to keep your streak!" else "",
            if (total == 0) 0 else done * 100 / total)
        Practice.nextLesson(progress)?.let { next ->
            rows += Row.Action("▶", if (done == 0) "Start learning" else "Continue: ${next.title}",
                Practice.unitOf(next).title) {
                startActivity(Intent(this, LessonActivity::class.java).putExtra("id", next.id))
            }
        }
        rows += Row.Action("🎤", "Mock interview", "Timed practice — the interviewer reads questions aloud") {
            startActivity(Intent(this, MockActivity::class.java))
        }
        rows += Row.Action("🎧", "Listen to interview tips", "Play all tip videos in the background, like a podcast") {
            startActivity(Intent(this, ListenActivity::class.java))
        }
        Practice.units.forEach { u ->
            rows += Row.UnitRow(u)
            u.lessons.forEachIndexed { i, l -> rows += Row.LessonRow(l, i) }
        }
        rows += Row.Header("🔊 READ ALOUD")
        rows += Row.Button(if (progress.autoRead) "🔊 Read lessons & answers aloud automatically: ON" else "🔇 Read aloud automatically: OFF") {
            progress.autoRead = !progress.autoRead; render()
        }
        val speeds = listOf(0.8f to "Slow", 1.0f to "Normal", 1.2f to "Fast", 1.4f to "Faster")
        val cur = speeds.indexOfFirst { kotlin.math.abs(it.first - progress.speechRate) < 0.05f }.coerceAtLeast(0)
        rows += Row.Button("Voice speed: ${speeds[cur].second} (tap to change)") {
            progress.speechRate = speeds[(cur + 1) % speeds.size].first; render()
        }
        rows += Row.Note("Every lesson: learn → quiz → explanation. Missed questions come back at the end of the lesson so you master them.")
        return rows
    }

    // ------------------------------------------------------------ Answer bank

    private fun answerRows(): List<Row> {
        val rows = mutableListOf<Row>()
        rows += Row.Action("🎤", "Start a mock interview", "Answer out loud with a timer, then check yourself") {
            startActivity(Intent(this, MockActivity::class.java))
        }
        rows += Row.Note("Tap a question to see why they ask it, how to answer, and an example. Write your own version — it's saved on your phone.")
        val cats = listOf("") + Practice.qCats
        cats.forEach { c ->
            val label = if (c.isEmpty()) "All questions" else c
            val count = Practice.questions.count { c.isEmpty() || it.cat == c }
            rows += Row.Button((if (c == answersCat) "● " else "") + "$label ($count)") { answersCat = c; render() }
        }
        val shown = Practice.questions.filter { answersCat.isEmpty() || it.cat == answersCat }
        var lastCat = ""
        shown.forEach {
            if (it.cat != lastCat) { rows += Row.Header(it.cat.uppercase()); lastCat = it.cat }
            rows += Row.QuestionRow(it)
        }
        return rows
    }

    // ------------------------------------------------------------ Videos

    private fun videoRows(): List<Row> {
        val rows = mutableListOf<Row>()
        val tracks = Repo.courses
        val done = tracks.count { prefs.isDone(it.id) }
        rows += Row.Stats(
            "${Repo.totalVideos} interview videos",
            "${prefs.watchedTotal()} watched · $done / ${tracks.size} tracks finished",
            if (tracks.isEmpty()) 0 else done * 100 / tracks.size
        )
        rows += Row.Action("🎧", "Interview Tips — listen mode", "${Tips.videos().size} help desk & tech interview tip videos · plays in the background") {
            startActivity(Intent(this, ListenActivity::class.java))
        }
        if (tracks.isEmpty()) {
            rows += Row.Note("The video list is still being built. Update the app after the next GitHub build, or use the YouTube buttons in Resources.")
        }
        prefs.history().firstNotNullOfOrNull { Repo.video(it) }?.let {
            rows += Row.Header("▶ PICK UP WHERE YOU LEFT OFF")
            rows += Row.VideoRow(it, showCourse = true)
        }
        for (cat in Repo.categories) {
            val cs = tracks.filter { it.category == cat }
            if (cs.isEmpty()) continue
            rows += Row.Header(cat.uppercase())
            cs.forEach { rows += Row.CourseRow(it) }
        }
        if (Repo.generated.isNotBlank()) rows += Row.Note("Video list updated ${Repo.generated}. It refreshes automatically every month.")
        return rows
    }

    private fun savedRows(): List<Row> {
        val rows = mutableListOf<Row>()
        val saved = prefs.saved().mapNotNull { Repo.video(it) }
        rows += Row.Header("SAVED VIDEOS (${saved.size})")
        if (saved.isEmpty()) rows += Row.Note("Tap the bookmark on any video to save it here for later.")
        saved.forEach { rows += Row.VideoRow(it, showCourse = true) }
        val mine = Practice.questions.filter { progress.written("q_${it.id}").isNotBlank() }
        if (mine.isNotEmpty()) {
            rows += Row.Header("MY WRITTEN ANSWERS (${mine.size})")
            mine.forEach { rows += Row.QuestionRow(it) }
        }
        val hist = prefs.history().mapNotNull { Repo.video(it) }.take(15)
        if (hist.isNotEmpty()) {
            rows += Row.Header("CONTINUE WATCHING")
            hist.forEach { rows += Row.VideoRow(it, showCourse = true) }
        }
        return rows
    }

    private fun searchRows(q: String): List<Row> {
        val rows = mutableListOf<Row>()
        val qs = Practice.searchQuestions(q)
        if (qs.isNotEmpty()) { rows += Row.Header("INTERVIEW QUESTIONS (${qs.size})"); qs.forEach { rows += Row.QuestionRow(it) } }
        val ls = Practice.allLessons.filter { it.title.contains(q, true) || Practice.unitOf(it).title.contains(q, true) }
        if (ls.isNotEmpty()) { rows += Row.Header("LESSONS"); ls.forEach { rows += Row.LessonRow(it, 0) } }
        val cs = Repo.searchCourses(q)
        if (cs.isNotEmpty()) { rows += Row.Header("VIDEO TRACKS"); cs.forEach { rows += Row.CourseRow(it) } }
        val vs = Repo.search(q)
        rows += Row.Header("VIDEOS (${vs.size})")
        vs.forEach { rows += Row.VideoRow(it, showCourse = true) }
        rows += Row.Button("Search YouTube for “$q”") { openUrl(this, youtubeSearchUrl(q)) }
        return rows
    }
}

package com.kristinegreen.techinterview

import android.content.res.ColorStateList
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.widget.CheckBox
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.checkbox.MaterialCheckBox
import com.google.android.material.materialswitch.MaterialSwitch

/** Timed mock interview: the "interviewer" reads a question, you answer out loud, then self-check. */
class MockActivity : AppCompatActivity() {
    private lateinit var progress: Progress
    private lateinit var speaker: Speaker
    private lateinit var content: LinearLayout
    private lateinit var scroll: ScrollView
    private lateinit var action: MaterialButton
    private lateinit var title: TextView

    private enum class Phase { SETUP, ASK, REVIEW, SUMMARY }
    private var phase = Phase.SETUP
    private var set: List<IQuestion> = emptyList()
    private var idx = 0
    private var readAloud = true
    private var started = 0L
    private var spoke = 0
    private val scores = mutableListOf<Int>()
    private val checks = mutableListOf<CheckBox>()
    private var timerView: TextView? = null
    private val handler = Handler(Looper.getMainLooper())
    private val tick = object : Runnable {
        override fun run() {
            val s = ((System.currentTimeMillis() - started) / 1000).toInt()
            timerView?.text = fmtClock(s)
            timerView?.setTextColor(col(when { s < 30 -> R.color.muted; s <= 120 -> R.color.good; else -> R.color.amber }))
            handler.postDelayed(this, 500)
        }
    }

    private val modes = listOf(
        "Help desk interview" to listOf("HR & General", "Behavioral (STAR)", "Help Desk Technical", "Help Desk Scenarios"),
        "HR & behavioral only" to listOf("HR & General", "Behavioral (STAR)"),
        "Technical & scenarios" to listOf("Help Desk Technical", "Help Desk Scenarios"),
        "Cybersecurity / SOC" to listOf("Cybersecurity", "Behavioral (STAR)", "HR & General"),
        "Cyber internship" to listOf("Internship", "Cybersecurity", "HR & General"),
        "Everything (random)" to emptyList(),
    )
    private var mode = 0
    private var count = 6

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_page)
        window.addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        Practice.load(this)
        progress = Progress(this)
        speaker = Speaker(this)
        readAloud = progress.autoRead
        content = findViewById(R.id.content)
        scroll = findViewById(R.id.scroll)
        action = findViewById(R.id.action)
        title = findViewById(R.id.bar_title)
        title.text = "Mock Interview"
        findViewById<ImageButton>(R.id.back).setOnClickListener { finish() }
        findViewById<ImageButton>(R.id.speak).setOnClickListener { if (phase != Phase.SETUP && idx < set.size) speaker.speak(set[idx].q) }
        action.setOnClickListener { onAction() }
        setup()
    }

    override fun onPause() { super.onPause(); speaker.stop() }
    override fun onDestroy() { super.onDestroy(); handler.removeCallbacks(tick); speaker.shutdown() }

    private fun button(text: String, color: Int = col(R.color.accent)) {
        action.text = text
        action.backgroundTintList = ColorStateList.valueOf(color)
        action.setTextColor(col(R.color.bg))
    }

    private fun fmtClock(s: Int) = "%d:%02d".format(s / 60, s % 60)

    private fun option(text: String, on: Boolean, click: () -> kotlin.Unit) = label(text, 16f, col(R.color.text), on).apply {
        background = roundBg(if (on) col(R.color.card2) else col(R.color.card), if (on) col(R.color.accent) else col(R.color.accent_dim))
        setPadding(dp(16), dp(13), dp(16), dp(13))
        setOnClickListener { click() }
    }

    // ------------------------------------------------------------ setup

    private fun setup() {
        phase = Phase.SETUP
        content.removeAllViews()
        content.addView(label("🎤", 48f), lp(top = dp(8)))
        content.addView(label("Practice like it's the real thing", 22f, col(R.color.text), true), lp(top = dp(4)))
        content.addView(label("The interviewer asks a question. Answer OUT LOUD (aim for 1–2 minutes), then tap Done to see tips, the example answer, and check yourself.", 15f, col(R.color.muted)), lp(top = dp(8)))

        content.addView(label("INTERVIEW TYPE", 12f, col(R.color.accent), true), lp(top = dp(22)))
        modes.forEachIndexed { i, (name, _) ->
            content.addView(option(name, i == mode) { mode = i; setup() }, lp(top = dp(8)))
        }
        content.addView(label("HOW MANY QUESTIONS", 12f, col(R.color.accent), true), lp(top = dp(22)))
        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        listOf(3, 6, 10).forEachIndexed { i, n ->
            row.addView(option("$n", n == count) { count = n; setup() }.apply { gravity = Gravity.CENTER },
                LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply { if (i > 0) marginStart = dp(10) })
        }
        content.addView(row, lp(top = dp(8)))
        val sw = MaterialSwitch(this).apply {
            text = "Read questions and tips aloud"; isChecked = readAloud
            setTextColor(col(R.color.text)); textSize = 15f
            setOnCheckedChangeListener { _, b -> readAloud = b }
        }
        content.addView(sw, lp(top = dp(18)))
        if (progress.mockCount > 0)
            content.addView(label("Mock interviews done: ${progress.mockCount} · best score ${progress.mockBest}%", 13f, col(R.color.muted)), lp(top = dp(12)))
        button("Start interview ▶")
    }

    private fun start() {
        val cats = modes[mode].second
        val pool = Practice.questions.filter { cats.isEmpty() || it.cat in cats }.shuffled()
        // Open with "Tell me about yourself" like a real interview, when it's in the pool.
        val opener = pool.firstOrNull { it.q.startsWith("Tell me about yourself") }
        set = (listOfNotNull(opener) + pool.filter { it != opener }).take(count)
        idx = 0; scores.clear()
        ask()
    }

    // ------------------------------------------------------------ asking

    private fun ask() {
        phase = Phase.ASK
        val q = set[idx]
        title.text = "Question ${idx + 1} of ${set.size}"
        content.removeAllViews()
        content.addView(chipView(q.cat, col(R.color.accent), col(R.color.card2)).apply { }, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply { topMargin = dp(8) })
        content.addView(label("Interviewer:", 14f, col(R.color.muted)), lp(top = dp(18)))
        content.addView(label("“${q.q}”", 25f, col(R.color.text), true), lp(top = dp(4)))
        if (q.star) content.addView(label("⭐ Behavioral — use STAR: Situation, Task, Action, Result", 14f, col(R.color.amber)), lp(top = dp(14)))
        content.addView(label("Answer out loud now", 14f, col(R.color.muted)).apply { gravity = Gravity.CENTER }, lp(top = dp(36)))
        val tv = label("0:00", 54f, col(R.color.muted), true).apply { gravity = Gravity.CENTER }
        timerView = tv
        content.addView(tv, lp(top = dp(4)))
        content.addView(label("Aim for 1–2 minutes", 13f, col(R.color.muted)).apply { gravity = Gravity.CENTER }, lp())
        content.addView(label("Tip: take a breath before you start. A 2-second pause looks confident, not slow.", 13f, col(R.color.muted)), lp(top = dp(28)))
        scroll.scrollTo(0, 0)
        if (readAloud) speaker.speak(q.q)
        started = System.currentTimeMillis()
        handler.removeCallbacks(tick); handler.post(tick)
        button("I'm done answering")
    }

    // ------------------------------------------------------------ review

    private fun review() {
        phase = Phase.REVIEW
        handler.removeCallbacks(tick)
        speaker.stop()
        spoke = ((System.currentTimeMillis() - started) / 1000).toInt()
        val q = set[idx]
        content.removeAllViews()
        checks.clear()
        content.addView(label("“${q.q}”", 19f, col(R.color.text), true), lp(top = dp(8)))
        val timeMsg = when {
            spoke < 20 -> "⏱ ${fmtClock(spoke)} — that was quick. Could you add a specific example?"
            spoke <= 120 -> "⏱ ${fmtClock(spoke)} — great length!"
            else -> "⏱ ${fmtClock(spoke)} — a bit long. Try to land it in under 2 minutes."
        }
        content.addView(label(timeMsg, 15f, col(if (spoke in 20..120) R.color.good else R.color.amber), true), lp(top = dp(10)))

        content.addView(label("HOW TO ANSWER", 12f, col(R.color.accent), true), lp(top = dp(18)))
        content.addView(label(q.how, 15f).apply { background = roundBg(col(R.color.card)); setPadding(dp(14), dp(12), dp(14), dp(12)) }, lp(top = dp(6)))
        content.addView(label("EXAMPLE ANSWER  🔊", 12f, col(R.color.accent), true).apply { setOnClickListener { speaker.speak(q.model) } }, lp(top = dp(18)))
        content.addView(label(q.model, 15f).apply { background = roundBg(col(R.color.card)); setPadding(dp(14), dp(12), dp(14), dp(12)) }, lp(top = dp(6)))

        content.addView(label("CHECK YOURSELF — did you…", 12f, col(R.color.accent), true), lp(top = dp(18)))
        val items = if (q.star) listOf(
            "Set up the Situation and Task briefly",
            "Spend most of the time on what YOU did (Action)",
            "End with a clear Result (numbers if possible)",
            "Keep it around 1–2 minutes",
        ) else listOf(
            "Answer the actual question directly",
            "Give a specific example or proof",
            "Connect it back to this job",
            "Sound calm and confident (no rambling)",
        )
        items.forEachIndexed { i, t ->
            val cb = MaterialCheckBox(this).apply {
                text = t; setTextColor(col(R.color.text)); textSize = 15f
                buttonTintList = ColorStateList.valueOf(col(R.color.good))
                if (q.star && i == 3) isChecked = spoke in 20..135
            }
            checks += cb
            content.addView(cb, lp(top = dp(2)))
        }
        scroll.scrollTo(0, 0)
        if (readAloud) speaker.speak("${timeMsg.removePrefix("⏱ ")}. How to answer: ${q.how}. Example answer: ${q.model}")
        button(if (idx + 1 < set.size) "Next question ▶" else "See my results", col(R.color.good))
    }

    private fun summary() {
        phase = Phase.SUMMARY
        title.text = "Results"
        val total = if (scores.isEmpty()) 0 else scores.sum() * 100 / (scores.size * 4)
        progress.mockCount = progress.mockCount + 1
        if (total > progress.mockBest) progress.mockBest = total
        set.forEach { progress.setPracticed(it.id) }
        val xp = 5 * set.size
        progress.addXp(xp); progress.markPracticed()
        content.removeAllViews()
        content.addView(label(if (total >= 75) "🏆" else "💪", 56f).apply { gravity = Gravity.CENTER }, lp(top = dp(24)))
        content.addView(label("Interview score: $total%", 26f, col(R.color.text), true).apply { gravity = Gravity.CENTER }, lp(top = dp(6)))
        content.addView(label("+$xp XP · 🔥 ${progress.streak} day streak", 15f, col(R.color.amber), true).apply { gravity = Gravity.CENTER }, lp(top = dp(6)))
        val msg = when {
            total >= 85 -> "You're interview-ready. Keep practicing so it stays natural."
            total >= 60 -> "Solid! Look at the questions below with the lowest score and practice those again."
            else -> "Good start. Rework your weakest answers in the Answers tab, then try another mock."
        }
        content.addView(label(msg, 15f).apply { gravity = Gravity.CENTER }, lp(top = dp(14)))
        if (readAloud) speaker.speak("Your interview score is $total percent. $msg")
        content.addView(label("YOUR ANSWERS", 12f, col(R.color.accent), true), lp(top = dp(22)))
        set.forEachIndexed { i, q ->
            val s = scores.getOrElse(i) { 0 }
            content.addView(label("${"★".repeat(s)}${"☆".repeat(4 - s)}   ${q.q}", 15f).apply {
                background = roundBg(col(R.color.card)); setPadding(dp(14), dp(12), dp(14), dp(12))
                setOnClickListener { startActivity(android.content.Intent(this@MockActivity, QuestionActivity::class.java).putExtra("id", q.id)) }
            }, lp(top = dp(8)))
        }
        content.addView(label("Tap a question to rework your answer.", 13f, col(R.color.muted)), lp(top = dp(8)))
        scroll.scrollTo(0, 0)
        button("Done")
    }

    private fun onAction() {
        speaker.stop()
        when (phase) {
            Phase.SETUP -> start()
            Phase.ASK -> review()
            Phase.REVIEW -> {
                scores += checks.count { it.isChecked }
                idx++
                if (idx < set.size) ask() else summary()
            }
            Phase.SUMMARY -> finish()
        }
    }
}

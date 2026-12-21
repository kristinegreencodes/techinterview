package com.kristinegreen.techinterview

import android.content.res.ColorStateList
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.widget.EditText
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.ScrollView
import android.widget.TextView
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder

/** Mimo-style lesson player: one card at a time, Check → feedback → Continue. */
class LessonActivity : AppCompatActivity() {
    private lateinit var lesson: Lesson
    private lateinit var progress: Progress
    private lateinit var speaker: Speaker
    private lateinit var content: LinearLayout
    private lateinit var scroll: ScrollView
    private lateinit var bar: ProgressBar
    private lateinit var action: MaterialButton

    private val queue = mutableListOf<Int>()     // step indices; missed questions get re-added once
    private val retried = mutableSetOf<Int>()
    private var pos = 0
    private var checking = false                  // true while feedback is showing
    private var finished = false
    private var graded = 0
    private var firstTryRight = 0
    private val seenOnce = mutableSetOf<Int>()

    // per-step state
    private var selected = -1
    private val optionViews = mutableListOf<TextView>()
    private val placed = mutableListOf<String>()
    private val pool = mutableListOf<String>()
    private var editor: EditText? = null
    private var speakText = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_lesson)
        Practice.load(this)
        progress = Progress(this)
        speaker = Speaker(this)
        lesson = Practice.lesson(intent.getStringExtra("id")!!)
        queue += lesson.steps.indices
        content = findViewById(R.id.content)
        scroll = findViewById(R.id.scroll)
        bar = findViewById(R.id.progress)
        action = findViewById(R.id.action)
        findViewById<ImageButton>(R.id.close).setOnClickListener { askQuit() }
        val spk = findViewById<ImageButton>(R.id.speak)
        spk.alpha = if (progress.autoRead) 1f else 0.45f
        spk.setOnClickListener { speaker.speak(speakText) }
        spk.setOnLongClickListener {
            progress.autoRead = !progress.autoRead
            spk.alpha = if (progress.autoRead) 1f else 0.45f
            if (!progress.autoRead) speaker.stop() else speaker.speak(speakText)
            android.widget.Toast.makeText(this, if (progress.autoRead) "🔊 Read aloud automatically: ON" else "🔇 Read aloud automatically: OFF (tap 🔊 to hear a card)", android.widget.Toast.LENGTH_SHORT).show()
            true
        }
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() = askQuit()
        })
        action.setOnClickListener { onAction() }
        render()
    }

    override fun onPause() { super.onPause(); saveWriting(); speaker.stop() }
    override fun onDestroy() { super.onDestroy(); speaker.shutdown() }

    private fun askQuit() {
        if (finished) { finish(); return }
        MaterialAlertDialogBuilder(this)
            .setTitle("Leave this lesson?")
            .setMessage("Your progress in this lesson won't be saved (written answers are kept).")
            .setPositiveButton("Leave") { _, _ -> finish() }
            .setNegativeButton("Keep going", null)
            .show()
    }

    private val step get() = lesson.steps[queue[pos]]
    private fun writeKey() = "${lesson.id}_${queue[pos]}"

    // ------------------------------------------------------------ rendering

    private fun setButton(text: String, enabled: Boolean, color: Int = col(R.color.accent)) {
        action.text = text
        action.isEnabled = enabled
        action.backgroundTintList = ColorStateList.valueOf(if (enabled) color else col(R.color.card2))
        action.setTextColor(if (enabled) col(R.color.bg) else col(R.color.muted))
    }

    private fun kicker(t: String) = content.addView(label(t.uppercase(), 12f, col(R.color.accent), true).apply { letterSpacing = 0.08f }, lp(top = dp(8)))
    private fun heading(t: CharSequence, size: Float = 21f) = content.addView(label(t, size, col(R.color.text), true), lp(top = dp(10)))

    private fun render() {
        checking = false
        selected = -1; optionViews.clear(); placed.clear(); pool.clear(); editor = null
        content.removeAllViews()
        bar.progress = pos * 1000 / queue.size
        scroll.scrollTo(0, 0)
        val again = queue[pos] in retried && pos >= lesson.steps.size
        when (val s = step) {
            is Step.Learn -> {
                kicker("Learn")
                heading(s.title, 24f)
                content.addView(label(html(s.body), 17f), lp(top = dp(14)))
                speakText = "${s.title}. ${s.body}"
                setButton("Continue", true)
                speaker.auto(speakText)
            }
            is Step.Mcq -> {
                kicker(if (again) "Try again" else "Choose the best answer")
                heading(s.q)
                s.options.forEachIndexed { i, o ->
                    val v = label(o, 16f).apply {
                        setPadding(dp(16), dp(14), dp(16), dp(14))
                        setOnClickListener { if (!checking) { selected = i; paintOptions(); setButton("Check", true) } }
                    }
                    optionViews += v
                    content.addView(v, lp(top = dp(10)))
                }
                paintOptions()
                speakText = s.q + ". " + s.options.mapIndexed { i, o -> "Option ${i + 1}: $o" }.joinToString(". ")
                setButton("Check", false)
                speaker.auto(speakText)
            }
            is Step.Order -> {
                kicker(if (again) "Try again" else "Tap the pieces in order")
                heading(s.q)
                pool += s.items.shuffled().let { if (it == s.items && it.size > 1) it.reversed() else it }
                speakText = s.q + ". Tap the pieces in the right order."
                drawOrder()
                speaker.auto(speakText)
            }
            is Step.Write -> {
                kicker("Your turn — write your answer")
                heading(s.q)
                if (s.hints.isNotEmpty()) {
                    content.addView(label("Use these prompts:", 14f, col(R.color.muted), true), lp(top = dp(12)))
                    s.hints.forEach { content.addView(label("•  $it", 15f, col(R.color.text)), lp(top = dp(4))) }
                }
                val e = EditText(this).apply {
                    setText(progress.written(writeKey()))
                    hint = "Type your answer here… (it's saved for later)"
                    setHintTextColor(col(R.color.muted)); setTextColor(col(R.color.text)); textSize = 16f
                    inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE or InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
                    minLines = 6; gravity = Gravity.TOP or Gravity.START
                    background = roundBg(col(R.color.card), col(R.color.accent_dim))
                    setPadding(dp(14), dp(12), dp(14), dp(12))
                }
                editor = e
                content.addView(e, lp(top = dp(14)))
                content.addView(label("Tip: say it out loud too — interviews are spoken, not written.", 13f, col(R.color.muted)), lp(top = dp(8)))
                speakText = s.q + ". " + s.hints.joinToString(". ")
                setButton("Compare with example", true)
                speaker.auto(speakText)
            }
        }
    }

    private fun paintOptions(s: Step.Mcq? = null) {
        optionViews.forEachIndexed { i, v ->
            val (fill, stroke) = when {
                s != null && i == s.answer -> col(R.color.good_bg) to col(R.color.good)
                s != null && i == selected -> col(R.color.bad_bg) to col(R.color.bad)
                i == selected -> col(R.color.card2) to col(R.color.accent)
                else -> col(R.color.card) to col(R.color.accent_dim)
            }
            v.background = roundBg(fill, stroke)
        }
    }

    private fun drawOrder(result: Boolean? = null) {
        // keep heading + kicker (first 2 views), rebuild the rest
        while (content.childCount > 2) content.removeViewAt(2)
        content.addView(label("Your order", 13f, col(R.color.muted), true), lp(top = dp(16)))
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = roundBg(col(R.color.card), when (result) { true -> col(R.color.good); false -> col(R.color.bad); null -> col(R.color.accent_dim) })
            setPadding(dp(10), dp(10), dp(10), dp(10)); minimumHeight = dp(70)
        }
        if (placed.isEmpty()) box.addView(label("Tap a piece below to place it here.", 14f, col(R.color.muted)), lp())
        placed.forEachIndexed { i, t ->
            box.addView(label("${i + 1}.  $t", 15f).apply {
                background = roundBg(col(R.color.card2), radius = 12)
                setPadding(dp(12), dp(10), dp(12), dp(10))
                if (result == null) setOnClickListener { placed.removeAt(i); pool.add(t); drawOrder() }
            }, lp(top = if (i == 0) 0 else dp(6)))
        }
        content.addView(box, lp(top = dp(6)))
        if (pool.isNotEmpty()) {
            content.addView(label("Pieces", 13f, col(R.color.muted), true), lp(top = dp(16)))
            pool.toList().forEach { t ->
                content.addView(label(t, 15f).apply {
                    background = roundBg(col(R.color.card), col(R.color.accent_dim), radius = 12)
                    setPadding(dp(12), dp(10), dp(12), dp(10))
                    setOnClickListener { pool.remove(t); placed.add(t); drawOrder() }
                }, lp(top = dp(8)))
            }
        }
        if (result == null) setButton("Check", pool.isEmpty())
    }

    private fun feedback(title: String, body: CharSequence, good: Boolean?) {
        val (fg, bg) = when (good) {
            true -> col(R.color.good) to col(R.color.good_bg)
            false -> col(R.color.bad) to col(R.color.bad_bg)
            null -> col(R.color.accent) to col(R.color.card2)
        }
        val panel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = roundBg(bg, fg)
            setPadding(dp(16), dp(14), dp(16), dp(16))
        }
        panel.addView(label(title, 18f, fg, true), lp())
        if (body.isNotEmpty()) panel.addView(label(body, 15f), lp(top = dp(6)))
        content.addView(panel, lp(top = dp(18)))
        speakText = "$title. $body"
        speaker.auto(speakText)
        scroll.post { scroll.smoothScrollTo(0, panel.top) }
        setButton("Continue", true, fg.takeIf { good != null } ?: col(R.color.accent))
    }

    // ------------------------------------------------------------ actions

    private fun grade(right: Boolean) {
        val idx = queue[pos]
        if (idx !in seenOnce) { seenOnce += idx; graded++; if (right) firstTryRight++ }
        if (!right && idx !in retried) { retried += idx; queue += idx }
    }

    private fun onAction() {
        speaker.stop()
        if (finished) { finish(); return }
        if (checking || step is Step.Learn) { advance(); return }
        checking = true
        when (val s = step) {
            is Step.Mcq -> {
                val right = selected == s.answer
                grade(right)
                paintOptions(s)
                feedback(if (right) praise() else "Not quite", s.explain, right)
            }
            is Step.Order -> {
                val right = placed == s.items
                grade(right)
                drawOrder(right)
                val body = if (right) s.explain else
                    "Correct order:\n" + s.items.mapIndexed { i, t -> "${i + 1}. $t" }.joinToString("\n") + "\n\n" + s.explain
                feedback(if (right) praise() else "Not quite — here's the right order", body, right)
            }
            is Step.Write -> {
                saveWriting()
                editor?.isEnabled = false
                feedback("Compare with this example", s.model + "\n\nMake it yours: use your own real story, numbers and words. Your answer is saved.", null)
            }
            else -> advance()
        }
    }

    private fun praise() = listOf("Correct! 🎉", "Nice work! ✨", "Exactly right!", "You got it! 💪", "Great answer!").random()

    private fun saveWriting() {
        val e = editor ?: return
        if (step is Step.Write) progress.setWritten(writeKey(), e.text.toString())
    }

    private fun advance() {
        pos++
        if (pos >= queue.size) done() else render()
    }

    private fun done() {
        finished = true
        bar.progress = 1000
        val wasDone = progress.isLessonDone(lesson.id)
        val xp = (if (wasDone) 5 else 10) + firstTryRight * 5
        progress.setLessonDone(lesson.id)
        progress.addXp(xp)
        progress.markPracticed()
        content.removeAllViews()
        content.gravity = Gravity.CENTER_HORIZONTAL
        content.addView(label("🎉", 64f).apply { gravity = Gravity.CENTER }, lp(top = dp(40)))
        content.addView(label("Lesson complete!", 26f, col(R.color.text), true).apply { gravity = Gravity.CENTER }, lp(top = dp(8)))
        content.addView(label(lesson.title, 16f, col(R.color.muted)).apply { gravity = Gravity.CENTER }, lp(top = dp(4)))
        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        fun stat(big: String, small: String, color: Int) = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER
            background = roundBg(col(R.color.card), color)
            setPadding(dp(8), dp(14), dp(8), dp(14))
            addView(label(big, 22f, color, true).apply { gravity = Gravity.CENTER })
            addView(label(small, 12f, col(R.color.muted)).apply { gravity = Gravity.CENTER })
        }
        val acc = if (graded == 0) 100 else firstTryRight * 100 / graded
        listOf(stat("+$xp", "XP", col(R.color.amber)), stat("$acc%", "accuracy", col(R.color.good)),
            stat("🔥 ${progress.streak}", "day streak", col(R.color.accent))).forEachIndexed { i, v ->
            row.addView(v, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply { if (i > 0) marginStart = dp(10) })
        }
        content.addView(row, lp(top = dp(28)))
        val msg = when {
            acc == 100 -> "Perfect score! You're getting interview-ready."
            acc >= 70 -> "Great job — review the ones you missed before your interview."
            else -> "Good effort. Replay this lesson tomorrow to lock it in."
        }
        content.addView(label(msg, 15f, col(R.color.text)).apply { gravity = Gravity.CENTER }, lp(top = dp(22)))
        speakText = "Lesson complete. You earned $xp X P. $msg"
        speaker.auto(speakText)
        setButton("Continue", true, col(R.color.good))
    }
}

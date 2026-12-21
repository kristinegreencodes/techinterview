package com.kristinegreen.techinterview

import android.content.Intent
import android.content.res.ColorStateList
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.widget.EditText
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton

/** One interview question: why they ask, how to answer, an example, and your own answer. */
class QuestionActivity : AppCompatActivity() {
    private lateinit var q: IQuestion
    private lateinit var progress: Progress
    private lateinit var speaker: Speaker
    private lateinit var content: LinearLayout
    private lateinit var mine: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_page)
        Practice.load(this)
        progress = Progress(this)
        speaker = Speaker(this)
        q = Practice.question(intent.getStringExtra("id")!!)
        content = findViewById(R.id.content)
        findViewById<TextView>(R.id.bar_title).text = q.cat
        findViewById<ImageButton>(R.id.back).setOnClickListener { finish() }
        findViewById<ImageButton>(R.id.speak).setOnClickListener { speaker.speak(q.q) }
        build()
        speaker.auto("${q.q}. How to answer: ${q.how}")
        val action = findViewById<MaterialButton>(R.id.action)
        action.backgroundTintList = ColorStateList.valueOf(col(R.color.accent))
        action.setTextColor(col(R.color.bg))
        action.text = if (progress.isPracticed(q.id)) "✓ Practiced — next question" else "I practiced this out loud ✓"
        action.setOnClickListener {
            if (!progress.isPracticed(q.id)) {
                progress.setPracticed(q.id); progress.addXp(3); progress.markPracticed()
                Toast.makeText(this, "+3 XP — nice!", Toast.LENGTH_SHORT).show()
            }
            val list = Practice.questions.filter { it.cat == q.cat }
            val next = list.getOrNull(list.indexOf(q) + 1) ?: Practice.questions.getOrNull(Practice.questions.indexOf(q) + 1)
            if (next != null) startActivity(Intent(this, QuestionActivity::class.java).putExtra("id", next.id))
            finish()
        }
    }

    override fun onPause() { super.onPause(); progress.setWritten("q_${q.id}", mine.text.toString()); speaker.stop() }
    override fun onDestroy() { super.onDestroy(); speaker.shutdown() }

    private fun section(title: String, body: String, listen: Boolean = true): TextView {
        val head = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        head.addView(label(title.uppercase(), 12f, col(R.color.accent), true).apply { letterSpacing = 0.08f },
            LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        if (listen) head.addView(label("🔊 Listen", 13f, col(R.color.accent)).apply {
            setPadding(dp(8), dp(4), dp(4), dp(4)); setOnClickListener { speaker.speak(body) }
        })
        content.addView(head, lp(top = dp(20)))
        val t = label(body, 16f).apply {
            background = roundBg(col(R.color.card))
            setPadding(dp(14), dp(12), dp(14), dp(12))
        }
        content.addView(t, lp(top = dp(6)))
        return t
    }

    private fun build() {
        val chips = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        chips.addView(chipView(q.cat, col(R.color.accent), col(R.color.card2)))
        if (q.star) chips.addView(chipView("⭐ Use STAR", col(R.color.amber), col(R.color.card2)),
            LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply { marginStart = dp(8) })
        content.addView(chips, lp(top = dp(4)))
        content.addView(label("“${q.q}”", 24f, col(R.color.text), true), lp(top = dp(12)))

        section("Why they ask", q.why, listen = false)
        section("How to answer", q.how)

        content.addView(label("MY ANSWER", 12f, col(R.color.accent), true).apply { letterSpacing = 0.08f }, lp(top = dp(20)))
        mine = EditText(this).apply {
            setText(progress.written("q_${q.id}"))
            hint = "Write your own version first, then compare with the example…"
            setHintTextColor(col(R.color.muted)); setTextColor(col(R.color.text)); textSize = 16f
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE or InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
            minLines = 4; gravity = Gravity.TOP or Gravity.START
            background = roundBg(col(R.color.card), col(R.color.accent_dim))
            setPadding(dp(14), dp(12), dp(14), dp(12))
        }
        content.addView(mine, lp(top = dp(6)))
        content.addView(label("🔊 Hear my answer", 14f, col(R.color.accent)).apply {
            setPadding(0, dp(8), 0, dp(4)); setOnClickListener { speaker.speak(mine.text.toString()) }
        }, lp())

        val reveal = MaterialButton(this, null, com.google.android.material.R.attr.materialButtonOutlinedStyle).apply {
            text = "Show example answer"; isAllCaps = false; setTextColor(col(R.color.accent))
        }
        content.addView(reveal, lp(top = dp(14)))
        reveal.setOnClickListener {
            content.removeView(reveal)
            section("Example answer", q.model)
            speaker.auto("Example answer. ${q.model}")
            content.addView(label("Personalize it: swap in your own real stories, numbers and words. Practice until it sounds natural, not memorized.", 13f, col(R.color.muted)), lp(top = dp(8)))
        }
    }
}

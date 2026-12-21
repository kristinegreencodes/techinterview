package com.kristinegreen.techinterview

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.speech.tts.TextToSpeech
import android.text.Html
import android.text.Spanned
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import org.json.JSONArray
import org.json.JSONObject
import java.util.Locale
import java.util.TimeZone

// ---------------------------------------------------------------- lesson content

sealed class Step {
    data class Learn(val title: String, val body: String) : Step()
    data class Mcq(val q: String, val options: List<String>, val answer: Int, val explain: String) : Step()
    data class Order(val q: String, val items: List<String>, val explain: String) : Step()
    data class Write(val q: String, val hints: List<String>, val model: String) : Step()
}

data class Lesson(val id: String, val title: String, val steps: List<Step>, val unitId: String)
data class PUnit(val id: String, val title: String, val subtitle: String, val icon: String, val lessons: List<Lesson>)

data class IQuestion(
    val id: String, val cat: String, val q: String, val why: String,
    val how: String, val model: String, val star: Boolean,
)

private fun JSONArray.strings() = (0 until length()).map { getString(it) }

object Practice {
    lateinit var units: List<PUnit>
    lateinit var qCats: List<String>
    lateinit var questions: List<IQuestion>
    private var loaded = false

    fun load(ctx: Context) {
        if (loaded) return
        val lj = JSONObject(ctx.assets.open("lessons.json").bufferedReader().use { it.readText() })
        val ua = lj.getJSONArray("units")
        units = (0 until ua.length()).map { i ->
            val u = ua.getJSONObject(i)
            val uid = u.getString("id")
            val la = u.getJSONArray("lessons")
            PUnit(uid, u.getString("title"), u.optString("subtitle"), u.optString("icon"),
                (0 until la.length()).map { j ->
                    val l = la.getJSONObject(j)
                    val sa = l.getJSONArray("steps")
                    Lesson(l.getString("id"), l.getString("title"), (0 until sa.length()).map { k ->
                        val s = sa.getJSONObject(k)
                        when (s.getString("type")) {
                            "learn" -> Step.Learn(s.getString("title"), s.getString("body"))
                            "mcq" -> Step.Mcq(s.getString("q"), s.getJSONArray("options").strings(), s.getInt("answer"), s.optString("explain"))
                            "order" -> Step.Order(s.getString("q"), s.getJSONArray("items").strings(), s.optString("explain"))
                            else -> Step.Write(s.getString("q"), s.optJSONArray("hints")?.strings() ?: emptyList(), s.optString("model"))
                        }
                    }, uid)
                })
        }
        val qj = JSONObject(ctx.assets.open("questions.json").bufferedReader().use { it.readText() })
        qCats = qj.getJSONArray("categories").strings()
        val qa = qj.getJSONArray("questions")
        questions = (0 until qa.length()).map { i ->
            val o = qa.getJSONObject(i)
            IQuestion(o.getString("id"), o.getString("cat"), o.getString("q"), o.optString("why"),
                o.optString("how"), o.optString("model"), o.optBoolean("star"))
        }
        loaded = true
    }

    val allLessons get() = units.flatMap { it.lessons }
    fun lesson(id: String) = allLessons.first { it.id == id }
    fun unitOf(l: Lesson) = units.first { it.id == l.unitId }
    fun question(id: String) = questions.first { it.id == id }

    /** First lesson of every unit is open; the rest unlock in order. */
    fun isUnlocked(l: Lesson, p: Progress): Boolean {
        val u = unitOf(l)
        val i = u.lessons.indexOf(l)
        return i == 0 || p.isLessonDone(u.lessons[i - 1].id)
    }

    fun nextLesson(p: Progress): Lesson? = allLessons.firstOrNull { !p.isLessonDone(it.id) && isUnlocked(it, p) }

    fun searchQuestions(q: String): List<IQuestion> {
        val words = q.lowercase().split(" ").filter { it.isNotBlank() }
        if (words.isEmpty()) return emptyList()
        return questions.filter { x -> val h = "${x.q} ${x.cat} ${x.how}".lowercase(); words.all { h.contains(it) } }
    }
}

// ---------------------------------------------------------------- progress

class Progress(ctx: Context) {
    private val p = ctx.getSharedPreferences("hireready_practice", Context.MODE_PRIVATE)

    private fun today(): Long {
        val now = System.currentTimeMillis()
        return (now + TimeZone.getDefault().getOffset(now)) / 86_400_000L
    }

    val xp get() = p.getInt("xp", 0)
    fun addXp(n: Int) = p.edit().putInt("xp", xp + n).apply()

    /** Streak counts only if you practiced today or yesterday. */
    val streak: Int get() {
        val last = p.getLong("last_day", -10)
        return if (today() - last <= 1) p.getInt("streak", 0) else 0
    }
    val practicedToday get() = p.getLong("last_day", -10) == today()

    fun markPracticed() {
        val t = today()
        val last = p.getLong("last_day", -10)
        val s = when (t - last) { 0L -> p.getInt("streak", 0); 1L -> p.getInt("streak", 0) + 1; else -> 1 }
        p.edit().putLong("last_day", t).putInt("streak", s).putInt("best_streak", maxOf(s, bestStreak)).apply()
    }
    val bestStreak get() = p.getInt("best_streak", 0)

    private fun set(key: String) = p.getStringSet(key, emptySet())!!.toMutableSet()
    fun isLessonDone(id: String) = set("lessons").contains(id)
    fun setLessonDone(id: String) { val s = set("lessons"); s.add(id); p.edit().putStringSet("lessons", s).apply() }
    val lessonsDone get() = set("lessons").size
    fun unitDone(u: PUnit) = u.lessons.count { isLessonDone(it.id) }

    fun written(key: String) = p.getString("w_$key", "") ?: ""
    fun setWritten(key: String, text: String) = p.edit().putString("w_$key", text).apply()

    fun isPracticed(qid: String) = set("practiced_q").contains(qid)
    fun setPracticed(qid: String) { val s = set("practiced_q"); s.add(qid); p.edit().putStringSet("practiced_q", s).apply() }
    val practicedCount get() = set("practiced_q").size

    var mockCount: Int
        get() = p.getInt("mock_count", 0)
        set(v) = p.edit().putInt("mock_count", v).apply()
    var mockBest: Int
        get() = p.getInt("mock_best", 0)
        set(v) = p.edit().putInt("mock_best", v).apply()

    var speechRate: Float
        get() = p.getFloat("speech_rate", 1.0f)
        set(v) = p.edit().putFloat("speech_rate", v).apply()

    /** Text-to-speech reads lessons, questions and tips automatically (ON by default). */
    var autoRead: Boolean
        get() = p.getBoolean("auto_read", true)
        set(v) = p.edit().putBoolean("auto_read", v).apply()
}

// ---------------------------------------------------------------- text to speech

class Speaker(ctx: Context) {
    private var ready = false
    private var pending: String? = null       // text asked for before the voice engine finished starting
    private val progress = Progress(ctx)
    private lateinit var tts: TextToSpeech

    init {
        tts = TextToSpeech(ctx.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val r = tts.setLanguage(Locale.US)
                if (r == TextToSpeech.LANG_MISSING_DATA || r == TextToSpeech.LANG_NOT_SUPPORTED) tts.setLanguage(Locale.ENGLISH)
                tts.setSpeechRate(progress.speechRate)
                ready = true
                pending?.let { pending = null; speak(it) }
            }
        }
    }

    fun speak(text: String) {
        if (!ready) { pending = text; return }
        val clean = html(text).toString().replace("•", "").replace("→", ", then ").replace("✓", "").replace("⭐", "")
        tts.setSpeechRate(progress.speechRate)
        tts.speak(clean, TextToSpeech.QUEUE_FLUSH, null, "hr")
    }

    /** Speak only if automatic read-aloud is on (the default). */
    fun auto(text: String) { if (progress.autoRead) speak(text) }

    fun stop() { pending = null; if (ready) tts.stop() }
    fun shutdown() { tts.stop(); tts.shutdown() }
    val isReady get() = ready
}

// ---------------------------------------------------------------- small UI helpers

fun html(s: String): Spanned = Html.fromHtml(s.replace("\n", "<br>"), Html.FROM_HTML_MODE_COMPACT)

fun Context.dp(v: Int) = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v.toFloat(), resources.displayMetrics).toInt()
fun Context.col(id: Int) = ContextCompat.getColor(this, id)

fun Context.roundBg(fill: Int, stroke: Int = 0, radius: Int = 16, strokeW: Int = 2) = GradientDrawable().apply {
    setColor(fill); cornerRadius = dp(radius).toFloat()
    if (stroke != 0) setStroke(dp(strokeW), stroke)
}

fun Context.label(text: CharSequence, sizeSp: Float = 16f, color: Int = col(R.color.text), bold: Boolean = false): TextView =
    TextView(this).apply {
        this.text = text; setTextColor(color); textSize = sizeSp
        if (bold) typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
        setLineSpacing(0f, 1.15f)
    }

fun lp(w: Int = LinearLayout.LayoutParams.MATCH_PARENT, h: Int = LinearLayout.LayoutParams.WRAP_CONTENT, top: Int = 0) =
    LinearLayout.LayoutParams(w, h).apply { topMargin = top }

fun Context.chipView(text: String, fg: Int, bg: Int): TextView = label(text, 12f, fg, true).apply {
    background = roundBg(bg, radius = 10)
    setPadding(dp(10), dp(3), dp(10), dp(3))
    gravity = Gravity.CENTER
}

fun View.show(on: Boolean) { visibility = if (on) View.VISIBLE else View.GONE }

val TRANSPARENT = Color.TRANSPARENT

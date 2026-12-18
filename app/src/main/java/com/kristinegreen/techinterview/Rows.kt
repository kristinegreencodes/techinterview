package com.kristinegreen.techinterview

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.google.android.material.button.MaterialButton

sealed class Row {
    data class Header(val text: String) : Row()
    data class Note(val text: String) : Row()
    data class CourseRow(val course: Course) : Row()
    data class VideoRow(val video: Video, val showCourse: Boolean = false) : Row()
    data class Button(val text: String, val onClick: () -> Unit) : Row()
    data class Link(val title: String, val desc: String, val url: String) : Row()
    data class Stats(val big: String, val small: String, val pct: Int) : Row()
    data class Notes(val videoId: String) : Row()
    data class UnitRow(val unit: PUnit) : Row()
    data class LessonRow(val lesson: Lesson, val index: Int) : Row()
    data class QuestionRow(val q: IQuestion) : Row()
    data class Action(val icon: String, val title: String, val desc: String, val onClick: () -> kotlin.Unit) : Row()
}

class RowAdapter(private val ctx: Context, private val prefs: Prefs) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {
    private val progress = Progress(ctx)
    var rows: List<Row> = emptyList()
        set(v) { field = v; notifyDataSetChanged() }

    var onVideo: (Video) -> Unit = { v -> openPlayer(ctx, v.id) }

    override fun getItemCount() = rows.size
    override fun getItemViewType(position: Int) = when (rows[position]) {
        is Row.Header -> 0; is Row.Note -> 1; is Row.CourseRow -> 2; is Row.VideoRow -> 3
        is Row.Button -> 4; is Row.Link -> 5; is Row.Stats -> 6; is Row.Notes -> 7
        is Row.UnitRow -> 8; is Row.LessonRow -> 9; is Row.QuestionRow -> 10; is Row.Action -> 11
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val layout = when (viewType) {
            0 -> R.layout.item_header; 1 -> R.layout.item_note; 2 -> R.layout.item_course
            3 -> R.layout.item_video; 4 -> R.layout.item_button; 5 -> R.layout.item_link
            6 -> R.layout.item_stats; 7 -> R.layout.item_notes_edit
            8 -> R.layout.item_unit; 9 -> R.layout.item_lesson; 10 -> R.layout.item_question; else -> R.layout.item_action
        }
        val v = LayoutInflater.from(parent.context).inflate(layout, parent, false)
        return object : RecyclerView.ViewHolder(v) {}
    }

    override fun onBindViewHolder(h: RecyclerView.ViewHolder, position: Int) {
        val v = h.itemView
        when (val r = rows[position]) {
            is Row.Header -> (v.findViewById<TextView>(R.id.text)).text = r.text
            is Row.Note -> (v.findViewById<TextView>(R.id.text)).text = r.text
            is Row.CourseRow -> bindCourse(v, r.course)
            is Row.VideoRow -> bindVideo(v, r)
            is Row.Button -> v.findViewById<MaterialButton>(R.id.btn).apply {
                text = r.text; setOnClickListener { r.onClick() }
            }
            is Row.Link -> {
                v.findViewById<TextView>(R.id.ltitle).text = r.title
                v.findViewById<TextView>(R.id.ldesc).text = r.desc
                v.setOnClickListener { openUrl(ctx, r.url) }
            }
            is Row.Stats -> {
                v.findViewById<TextView>(R.id.big).text = r.big
                v.findViewById<TextView>(R.id.small).text = r.small
                v.findViewById<ProgressBar>(R.id.progress).progress = r.pct
            }
            is Row.Notes -> {
                val e = v.findViewById<EditText>(R.id.notes)
                (e.tag as? TextWatcher)?.let { e.removeTextChangedListener(it) }
                e.setText(prefs.notes(r.videoId))
                val w = object : TextWatcher {
                    override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
                    override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
                    override fun afterTextChanged(s: Editable?) { prefs.setNotes(r.videoId, s?.toString() ?: "") }
                }
                e.addTextChangedListener(w); e.tag = w
            }
            is Row.UnitRow -> {
                val u = r.unit
                val done = progress.unitDone(u)
                v.findViewById<TextView>(R.id.icon).apply {
                    text = u.icon; background = ctx.roundBg(ctx.col(R.color.card), radius = 14)
                }
                v.findViewById<TextView>(R.id.utitle).text = u.title
                v.findViewById<TextView>(R.id.usub).text = u.subtitle
                v.findViewById<TextView>(R.id.ucount).text = if (done == u.lessons.size) "✓ Done" else "$done/${u.lessons.size}"
                v.findViewById<ProgressBar>(R.id.progress).progress = done * 100 / u.lessons.size.coerceAtLeast(1)
            }
            is Row.LessonRow -> bindLesson(v, r)
            is Row.QuestionRow -> {
                v.findViewById<TextView>(R.id.qtext).text = r.q.q
                v.findViewById<TextView>(R.id.qmeta).text = r.q.cat + (if (r.q.star) " · ⭐ STAR" else "") +
                    (if (progress.written("q_${r.q.id}").isNotBlank()) " · ✎ your answer saved" else "")
                v.findViewById<TextView>(R.id.qdone).visibility = if (progress.isPracticed(r.q.id)) View.VISIBLE else View.INVISIBLE
                v.setOnClickListener { ctx.startActivity(Intent(ctx, QuestionActivity::class.java).putExtra("id", r.q.id)) }
            }
            is Row.Action -> {
                v.findViewById<TextView>(R.id.aicon).text = r.icon
                v.findViewById<TextView>(R.id.atitle).text = r.title
                v.findViewById<TextView>(R.id.adesc).text = r.desc
                v.setOnClickListener { r.onClick() }
            }
        }
    }

    private fun bindLesson(v: View, r: Row.LessonRow) {
        val l = r.lesson
        val done = progress.isLessonDone(l.id)
        val open = Practice.isUnlocked(l, progress)
        val isNext = !done && open
        val node = v.findViewById<TextView>(R.id.node)
        val (fill, stroke, fg) = when {
            done -> Triple(ctx.col(R.color.good), ctx.col(R.color.good), ctx.col(R.color.bg))
            isNext -> Triple(ctx.col(R.color.accent), ctx.col(R.color.text), ctx.col(R.color.bg))
            else -> Triple(ctx.col(R.color.card), ctx.col(R.color.accent_dim), ctx.col(R.color.muted))
        }
        node.background = android.graphics.drawable.GradientDrawable().apply {
            shape = android.graphics.drawable.GradientDrawable.OVAL; setColor(fill); setStroke(ctx.dp(3), stroke)
        }
        node.setTextColor(fg)
        node.text = when { done -> "✓"; isNext -> "▶"; else -> "🔒" }
        // zig-zag path like Mimo
        val offsets = intArrayOf(18, 48, 78, 48)
        v.setPadding(ctx.dp(offsets[r.index % offsets.size]), v.paddingTop, v.paddingRight, v.paddingBottom)
        v.findViewById<TextView>(R.id.ltitle).apply {
            text = l.title; setTextColor(ctx.col(if (open) R.color.text else R.color.muted))
        }
        val qs = l.steps.count { it !is Step.Learn }
        v.findViewById<TextView>(R.id.lsub).text = when {
            done -> "Completed · tap to replay"
            isNext -> "${l.steps.size} cards · $qs exercises · START"
            else -> "Finish the lesson above to unlock"
        }
        v.setOnClickListener {
            if (open) ctx.startActivity(Intent(ctx, LessonActivity::class.java).putExtra("id", l.id))
            else android.widget.Toast.makeText(ctx, "Finish the lesson above first 🔒", android.widget.Toast.LENGTH_SHORT).show()
        }
    }

    private fun bindCourse(v: View, c: Course) {
        v.findViewById<TextView>(R.id.name).text = c.name
        val cert = v.findViewById<TextView>(R.id.cert)
        cert.visibility = if (c.cert.isBlank()) View.GONE else View.VISIBLE
        cert.text = "🎯 ${c.cert}"
        val total = c.videos.size
        val watched = prefs.watchedCount(c)
        val secs = c.videos.sumOf { it.duration.toLong() }
        v.findViewById<TextView>(R.id.meta).text =
            "$total videos · ${fmtHours(secs)} · $watched watched" + ""
        v.findViewById<ProgressBar>(R.id.progress).progress = if (total == 0) 0 else watched * 100 / total
        v.findViewById<TextView>(R.id.done).visibility = if (prefs.isDone(c.id)) View.VISIBLE else View.GONE
        v.setOnClickListener {
            ctx.startActivity(Intent(ctx, CourseActivity::class.java).putExtra("id", c.id))
        }
    }

    private fun bindVideo(v: View, r: Row.VideoRow) {
        val vid = r.video
        v.findViewById<ImageView>(R.id.thumb).load("https://i.ytimg.com/vi/${vid.id}/mqdefault.jpg") { crossfade(true) }
        v.findViewById<TextView>(R.id.vtitle).text = vid.title
        v.findViewById<TextView>(R.id.dur).apply {
            text = fmtDuration(vid.duration); visibility = if (text.isEmpty()) View.GONE else View.VISIBLE
        }
        val parts = mutableListOf(vid.channel, fmtViews(vid.views))
        if (r.showCourse) parts.add(Repo.course(vid.courseId).name)
        v.findViewById<TextView>(R.id.vmeta).text = parts.filter { it.isNotBlank() }.joinToString(" · ")
        v.findViewById<TextView>(R.id.watched).visibility = if (prefs.isWatched(vid.id)) View.VISIBLE else View.GONE
        val save = v.findViewById<ImageButton>(R.id.save)
        fun paint() = save.setImageResource(if (prefs.isSaved(vid.id)) R.drawable.ic_star else R.drawable.ic_star_off)
        paint()
        save.setOnClickListener { prefs.toggleSaved(vid.id); paint() }
        v.setOnClickListener { onVideo(vid) }
    }
}

fun openPlayer(ctx: Context, id: String) {
    // Reuse the open player (so two videos never play at once).
    ctx.startActivity(Intent(ctx, PlayerActivity::class.java).putExtra("id", id)
        .addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT))
}

fun openUrl(ctx: Context, url: String) {
    try { ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) } catch (_: Exception) {}
}

fun youtubeSearchUrl(q: String) = "https://www.youtube.com/results?search_query=" + Uri.encode(q)

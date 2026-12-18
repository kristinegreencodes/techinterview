package com.kristinegreen.techinterview

import android.content.Context
import org.json.JSONObject

data class Video(
    val id: String,
    val title: String,
    val channel: String,
    val duration: Int,
    val views: Long,
    val courseId: String,
    val topic: String,
)

data class Topic(val name: String, val query: String, val videos: List<Video>)

data class Course(
    val id: String,
    val name: String,
    val category: String,
    val cert: String,
    val description: String,
    val bonus: Boolean,
    val topics: List<Topic>,
) {
    val videos: List<Video> get() = topics.flatMap { it.videos }
}

object Repo {
    lateinit var categories: List<String>
    lateinit var courses: List<Course>
    lateinit var generated: String
    private val byVideo = HashMap<String, Video>()
    private var loaded = false

    fun load(ctx: Context) {
        if (loaded) return
        val text = try {
            ctx.assets.open("courses.json").bufferedReader().use { it.readText() }
        } catch (e: Exception) {
            """{"generated":"","categories":[],"courses":[]}"""
        }
        val root = JSONObject(text)
        generated = root.optString("generated")
        val cats = root.getJSONArray("categories")
        categories = (0 until cats.length()).map { cats.getString(it) }
        val arr = root.getJSONArray("courses")
        courses = (0 until arr.length()).map { i ->
            val c = arr.getJSONObject(i)
            val cid = c.getString("id")
            val ts = c.getJSONArray("topics")
            val topics = (0 until ts.length()).map { j ->
                val t = ts.getJSONObject(j)
                val vs = t.optJSONArray("videos")
                val videos = if (vs == null) emptyList() else (0 until vs.length()).map { k ->
                    val v = vs.getJSONObject(k)
                    Video(
                        v.getString("id"), v.optString("title"), v.optString("channel"),
                        v.optInt("duration"), v.optLong("views"), cid, t.getString("name")
                    )
                }
                Topic(t.getString("name"), t.optString("query"), videos)
            }
            Course(cid, c.getString("name"), c.getString("category"), c.optString("cert"),
                c.optString("description"), c.optBoolean("bonus"), topics)
        }
        courses.forEach { c -> c.videos.forEach { byVideo.putIfAbsent(it.id, it) } }
        loaded = true
    }

    fun course(id: String) = courses.first { it.id == id }
    fun video(id: String) = byVideo[id]
    val totalVideos get() = byVideo.size
    val degreeCourses get() = courses.filter { !it.bonus }

    fun search(q: String): List<Video> {
        val words = q.lowercase().split(" ").filter { it.isNotBlank() }
        if (words.isEmpty()) return emptyList()
        return byVideo.values.filter { v ->
            val c = course(v.courseId)
            val hay = "${v.title} ${v.channel} ${v.topic} ${c.name} ${c.cert}".lowercase()
            words.all { hay.contains(it) }
        }.sortedByDescending { it.views }.take(80)
    }

    fun searchCourses(q: String): List<Course> {
        val s = q.lowercase().trim()
        if (s.isEmpty()) return emptyList()
        return courses.filter { "${it.name} ${it.cert} ${it.description}".lowercase().contains(s) }
    }
}

class Prefs(ctx: Context) {
    private val p = ctx.getSharedPreferences("hireready", Context.MODE_PRIVATE)

    private fun set(key: String) = p.getStringSet(key, emptySet())!!.toMutableSet()
    private fun toggle(key: String, id: String): Boolean {
        val s = set(key)
        val on = if (s.contains(id)) { s.remove(id); false } else { s.add(id); true }
        p.edit().putStringSet(key, s).apply()
        return on
    }

    fun isWatched(id: String) = set("watched").contains(id)
    fun toggleWatched(id: String) = toggle("watched", id)
    fun setWatched(id: String) {
        val s = set("watched"); if (s.add(id)) p.edit().putStringSet("watched", s).apply()
    }
    fun watchedCount(c: Course) = set("watched").let { w -> c.videos.count { w.contains(it.id) } }
    fun watchedTotal() = set("watched").size

    /** Saved videos, newest first. */
    fun saved(): List<String> = p.getString("saved_list", "")!!.split(",").filter { it.isNotBlank() }
    fun isSaved(id: String) = saved().contains(id)
    fun toggleSaved(id: String): Boolean {
        val s = saved()
        val on = !s.contains(id)
        val n = if (on) listOf(id) + s else s.filter { it != id }
        p.edit().putString("saved_list", n.joinToString(",")).apply()
        return on
    }

    fun isDone(cid: String) = set("done").contains(cid)
    fun toggleDone(cid: String) = toggle("done", cid)
    fun doneCount() = set("done").size

    fun notes(id: String) = p.getString("note_$id", "") ?: ""
    fun setNotes(id: String, text: String) = p.edit().putString("note_$id", text).apply()

    /** Recently opened videos, newest first. */
    fun history(): List<String> = p.getString("history", "")!!.split(",").filter { it.isNotBlank() }
    fun addHistory(id: String) {
        val h = listOf(id) + history().filter { it != id }
        p.edit().putString("history", h.take(60).joinToString(",")).apply()
    }
    /** What happens when you leave the app while a video plays: "pip" (floating window) or "audio". */
    var leaveMode: String
        get() = p.getString("leave_mode", "pip") ?: "pip"
        set(v) = p.edit().putString("leave_mode", v).apply()
    var listenLeave: String
        get() = p.getString("listen_leave", "audio") ?: "audio"
        set(v) = p.edit().putString("listen_leave", v).apply()
    var autoplayNext: Boolean
        get() = p.getBoolean("autoplay_next", true)
        set(v) = p.edit().putBoolean("autoplay_next", v).apply()

    fun position(id: String) = p.getFloat("pos_$id", 0f)
    fun setPosition(id: String, sec: Float) = p.edit().putFloat("pos_$id", sec).apply()
}

fun fmtDuration(s: Int): String {
    if (s <= 0) return ""
    val h = s / 3600; val m = (s % 3600) / 60; val sec = s % 60
    return if (h > 0) "%d:%02d:%02d".format(h, m, sec) else "%d:%02d".format(m, sec)
}

fun fmtViews(v: Long): String = when {
    v >= 1_000_000 -> "%.1fM views".format(v / 1_000_000.0)
    v >= 1_000 -> "%.0fK views".format(v / 1_000.0)
    v > 0 -> "$v views"
    else -> ""
}

fun fmtHours(totalSec: Long): String {
    val h = totalSec / 3600.0
    return if (h >= 1) "%.0f hrs".format(h) else "${totalSec / 60} min"
}

/** "Interview Tips" listen-mode playlist: every video about passing help desk / tech interviews. */
object Tips {
    /** group name to course ids */
    val groups = listOf(
        "Help desk interviews" to listOf("helpdesk-qa", "helpdesk-tech", "helpdesk-scenarios", "customer-service"),
        "Tech interview tips" to listOf("tech-interview-tips", "remote-interviews", "next-level-roles"),
        "HR & STAR answers" to listOf("star-method", "hr-questions", "closing-interview"),
        "Mock interviews" to listOf("mock-interviews"),
        "Cyber interviews" to listOf("cyber-interview", "cyber-internship"),
    )

    fun videos(group: String? = null): List<Video> {
        val ids = (if (group == null) groups else groups.filter { it.first == group }).flatMap { it.second }
        val seen = HashSet<String>()
        return ids.mapNotNull { id -> Repo.courses.firstOrNull { it.id == id } }
            .flatMap { it.videos }
            .filter { seen.add(it.id) }
    }
}

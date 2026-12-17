package com.motioneffect.data.project

import com.motioneffect.core.model.*
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

/** JSON codec for the shared Motion Effect Project Interchange v1 format. */
object ProjectInterchange {
    private const val FORMAT = "motion-effect-project"
    private const val VERSION = 1

    fun encode(project: EditorProject): String {
        val tracks = JSONArray()
        project.tracks.forEach { track ->
            val clips = JSONArray()
            track.clips.forEach { clip ->
                val transform = JSONObject()
                    .put("x", clip.transform.x.toDouble()).put("y", clip.transform.y.toDouble())
                    .put("scaleX", clip.transform.scaleX.toDouble()).put("scaleY", clip.transform.scaleY.toDouble())
                    .put("rotation", clip.transform.rotation.toDouble()).put("opacity", clip.transform.opacity.toDouble())
                val keys = JSONArray()
                clip.keyframes.forEach { key ->
                    keys.put(JSONObject().put("id", key.id).put("timeMs", key.timeMs)
                        .put("property", key.property.name).put("value", key.value.toDouble()).put("easing", key.easing.name))
                }
                clips.put(JSONObject().put("id", clip.id).put("sourceUri", clip.sourceUri)
                    .put("displayName", clip.displayName).put("startMs", clip.startMs)
                    .put("sourceStartMs", clip.sourceStartMs).put("durationMs", clip.durationMs)
                    .put("speed", clip.speed.toDouble()).put("transform", transform).put("keyframes", keys))
            }
            tracks.put(JSONObject().put("id", track.id).put("name", track.name).put("type", track.type.name)
                .put("isMuted", track.isMuted).put("isVisible", track.isVisible).put("isLocked", track.isLocked)
                .put("clips", clips))
        }
        val body = JSONObject().put("id", project.id).put("name", project.name)
            .put("width", project.width).put("height", project.height).put("frameRate", project.frameRate)
            .put("durationMs", project.durationMs).put("createdAtMs", project.createdAtMs)
            .put("updatedAtMs", project.updatedAtMs).put("tracks", tracks)
        return JSONObject().put("format", FORMAT).put("version", VERSION).put("project", body).toString(2)
    }

    fun decode(json: String): EditorProject {
        val root = JSONObject(json)
        require(root.optString("format") == FORMAT) { "Unsupported project format" }
        require(root.optInt("version", -1) == VERSION) { "Unsupported project version" }
        val p = root.getJSONObject("project")
        val tracksJson = p.optJSONArray("tracks") ?: JSONArray()
        val tracks = (0 until tracksJson.length()).map { i ->
            val t = tracksJson.getJSONObject(i)
            val clipsJson = t.optJSONArray("clips") ?: JSONArray()
            val clips = (0 until clipsJson.length()).map { j ->
                val c = clipsJson.getJSONObject(j)
                val tr = c.optJSONObject("transform") ?: JSONObject()
                val keyJson = c.optJSONArray("keyframes") ?: JSONArray()
                val keys = (0 until keyJson.length()).map { k ->
                    val key = keyJson.getJSONObject(k)
                    Keyframe(key.optString("id", UUID.randomUUID().toString()), key.optLong("timeMs"),
                        AnimatedProperty.valueOf(key.getString("property")), key.getDouble("value").toFloat(),
                        Easing.valueOf(key.optString("easing", Easing.LINEAR.name)))
                }
                Clip(c.optString("id", UUID.randomUUID().toString()),
                    c.optString("sourceUri").takeIf { it.isNotBlank() && it != "null" },
                    c.optString("displayName", "Untitled media"), c.getLong("startMs"),
                    c.optLong("sourceStartMs", 0L), c.getLong("durationMs"),
                    c.optDouble("speed", 1.0).toFloat(),
                    Transform(tr.optDouble("x", 0.0).toFloat(), tr.optDouble("y", 0.0).toFloat(),
                        tr.optDouble("scaleX", 1.0).toFloat(), tr.optDouble("scaleY", 1.0).toFloat(),
                        tr.optDouble("rotation", 0.0).toFloat(), tr.optDouble("opacity", 1.0).toFloat()), keys)
            }
            Track(t.optString("id", UUID.randomUUID().toString()), t.optString("name", "Track ${i + 1}"),
                TrackType.valueOf(t.getString("type")), clips, t.optBoolean("isMuted", false),
                t.optBoolean("isVisible", true), t.optBoolean("isLocked", false))
        }
        return EditorProject(p.optString("id", UUID.randomUUID().toString()), p.getString("name"),
            p.optInt("width", 1080), p.optInt("height", 1920), p.optInt("frameRate", 30),
            p.optLong("durationMs", 0L), tracks, p.optLong("createdAtMs", System.currentTimeMillis()),
            p.optLong("updatedAtMs", System.currentTimeMillis()))
    }
}

package com.motioneffect

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class MotionEffectUpdate(
    val version: String,
    val downloadUrl: String,
    val releaseUrl: String,
    val notes: String
)

object UpdateChecker {
    private const val RELEASE_API =
        "https://api.github.com/repos/motion-effect/Motion-effect-android/releases/latest"

    suspend fun check(currentVersion: String): MotionEffectUpdate? = withContext(Dispatchers.IO) {
        var connection: HttpURLConnection? = null
        try {
            connection = (URL(RELEASE_API).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 10000
                readTimeout = 10000
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", "Motion-Effect-Android")
            }

            if (connection.responseCode != HttpURLConnection.HTTP_OK) return@withContext null

            val json = connection.inputStream.bufferedReader().use { it.readText() }
            val release = JSONObject(json)
            if (release.optBoolean("draft", false) || release.optBoolean("prerelease", false)) {
                return@withContext null
            }

            val tag = release.optString("tag_name").removePrefix("v").removePrefix("V")
            if (tag.isBlank() || compareVersions(tag, currentVersion) <= 0) return@withContext null

            val assets = release.optJSONArray("assets") ?: return@withContext null
            var apkUrl: String? = null
            for (index in 0 until assets.length()) {
                val asset = assets.optJSONObject(index) ?: continue
                val name = asset.optString("name")
                if (name.endsWith(".apk", ignoreCase = true)) {
                    apkUrl = asset.optString("browser_download_url").takeIf { it.startsWith("https://") }
                    if (apkUrl != null) break
                }
            }

            val download = apkUrl ?: return@withContext null
            MotionEffectUpdate(
                version = tag,
                downloadUrl = download,
                releaseUrl = release.optString(
                    "html_url",
                    "https://github.com/motion-effect/Motion-effect-android/releases"
                ),
                notes = release.optString("body").ifBlank { "Pembaruan dan penyempurnaan Motion Effect." }
            )
        } catch (_: Exception) {
            null
        } finally {
            connection?.disconnect()
        }
    }

    private fun compareVersions(latest: String, current: String): Int {
        val latestParts = latest.substringBefore("-").split(".").map { it.toIntOrNull() ?: 0 }
        val currentParts = current.removePrefix("v").removePrefix("V")
            .substringBefore("-").split(".").map { it.toIntOrNull() ?: 0 }
        for (index in 0 until maxOf(latestParts.size, currentParts.size)) {
            val a = latestParts.getOrElse(index) { 0 }
            val b = currentParts.getOrElse(index) { 0 }
            if (a != b) return a.compareTo(b)
        }
        return 0
    }
}

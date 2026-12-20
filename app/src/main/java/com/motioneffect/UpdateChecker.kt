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
    private const val UPDATE_MANIFEST =
        "https://motion-effect.github.io/latest.json"

    suspend fun check(currentVersion: String): MotionEffectUpdate? = withContext(Dispatchers.IO) {
        var connection: HttpURLConnection? = null
        try {
            connection = (URL(UPDATE_MANIFEST).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 10000
                readTimeout = 10000
                setRequestProperty("Accept", "application/json")
                setRequestProperty("User-Agent", "Motion-Effect-Android")
            }

            if (connection.responseCode != HttpURLConnection.HTTP_OK) return@withContext null

            val json = connection.inputStream.bufferedReader().use { it.readText() }
            val manifest = JSONObject(json)
            if (!manifest.optBoolean("available", false)) return@withContext null

            val tag = manifest.optString("version")
            if (tag.isBlank() || compareVersions(tag, currentVersion) <= 0) return@withContext null

            val download = manifest.optString("apkUrl")
            val downloadUri = android.net.Uri.parse(download)
            if (downloadUri.scheme != "https" ||
                downloadUri.host != "github.com" ||
                !downloadUri.path.orEmpty().startsWith(
                    "/motion-effect/Motion-effect-android/releases/download/"
                )
            ) return@withContext null

            MotionEffectUpdate(
                version = tag,
                downloadUrl = download,
                releaseUrl = download,
                notes = manifest.optString("notes").ifBlank {
                    "Pembaruan dan penyempurnaan Motion Effect."
                }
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

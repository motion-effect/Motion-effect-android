package com.motioneffect.core.media

import android.content.Context
import android.net.Uri
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.transformer.EditedMediaItem
import androidx.media3.transformer.ExportException
import androidx.media3.transformer.ExportResult
import androidx.media3.transformer.Transformer
import java.io.File

/**
 * Owns native media playback and single-source export.
 *
 * Timeline composition and multi-track rendering will be layered on top of this
 * adapter in later engine stages. Keep UI code independent from Media3 classes.
 */
class MediaEngine(context: Context) {
    private val appContext = context.applicationContext
    private var transformer: Transformer? = null

    fun createPreviewPlayer(): ExoPlayer =
        ExoPlayer.Builder(appContext).build().apply {
            playWhenReady = false
            repeatMode = Player.REPEAT_MODE_OFF
        }

    fun setPreviewSource(player: ExoPlayer, uri: Uri, autoplay: Boolean = false) {
        player.setMediaItem(MediaItem.fromUri(uri))
        player.prepare()
        player.playWhenReady = autoplay
    }

    fun exportSingleClip(
        source: Uri,
        outputFile: File,
        onCompleted: (ExportResult) -> Unit,
        onError: (ExportException) -> Unit
    ) {
        check(transformer == null) { "An export is already running" }
        outputFile.parentFile?.mkdirs()
        val editedItem = EditedMediaItem.Builder(MediaItem.fromUri(source)).build()
        val activeTransformer = Transformer.Builder(appContext)
            .addListener(object : Transformer.Listener {
                override fun onCompleted(composition: androidx.media3.transformer.Composition, exportResult: ExportResult) {
                    if (transformer === activeTransformer) transformer = null
                    onCompleted(exportResult)
                }

                override fun onError(
                    composition: androidx.media3.transformer.Composition,
                    exportResult: ExportResult,
                    exportException: ExportException
                ) {
                    if (transformer === activeTransformer) transformer = null
                    onError(exportException)
                }
            })
            .build()
        transformer = activeTransformer
        activeTransformer.start(editedItem, outputFile.absolutePath)
    }

    fun cancelExport() {
        transformer?.cancel()
        transformer = null
    }

    fun release() {
        cancelExport()
    }
}

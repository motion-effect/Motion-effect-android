package com.motioneffect.core.timeline

import com.motioneffect.core.model.Clip
import com.motioneffect.core.model.EditorProject
import com.motioneffect.core.model.Track
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

object TimelineEngine {
    fun projectDuration(tracks: List<Track>): Long =
        tracks.flatMap { it.clips }.maxOfOrNull { it.endMs } ?: 0L

    fun moveClip(clip: Clip, newStartMs: Long): Clip =
        clip.copy(startMs = max(0L, newStartMs))

    fun trimStart(clip: Clip, newStartMs: Long): Clip {
        val boundedStart = newStartMs.coerceIn(0L, clip.endMs - 1L)
        val removed = boundedStart - clip.startMs
        return clip.copy(
            startMs = boundedStart,
            sourceStartMs = clip.sourceStartMs + removed,
            durationMs = clip.durationMs - removed
        )
    }

    fun trimEnd(clip: Clip, newEndMs: Long): Clip {
        val boundedEnd = newEndMs.coerceIn(clip.startMs + 1L, Long.MAX_VALUE)
        return clip.copy(durationMs = boundedEnd - clip.startMs)
    }

    fun findSnapPosition(
        movingClip: Clip,
        proposedStartMs: Long,
        otherClips: List<Clip>,
        thresholdMs: Long = 120L
    ): Long {
        val movingEnd = proposedStartMs + movingClip.durationMs
        val candidates = otherClips.filter { it.id != movingClip.id }
            .flatMap { listOf(it.startMs, it.endMs) } +
            listOf(0L)
        val nearest = candidates.minByOrNull { abs(it - proposedStartMs) }
        val startSnap = nearest?.takeIf { abs(it - proposedStartMs) <= thresholdMs }
        val endTarget = candidates.minByOrNull { abs(it - movingEnd) }
        val endSnap = endTarget?.takeIf { abs(it - movingEnd) <= thresholdMs }
            ?.minus(movingClip.durationMs)
        return startSnap ?: endSnap ?: max(0L, proposedStartMs)
    }

    fun updateProjectDuration(project: EditorProject): EditorProject {
        val duration = projectDuration(project.tracks)
        return project.copy(durationMs = duration, updatedAtMs = System.currentTimeMillis())
    }

    fun visibleClips(track: Track, viewportStartMs: Long, viewportEndMs: Long): List<Clip> {
        require(viewportStartMs <= viewportEndMs)
        return track.clips.filter { it.endMs > viewportStartMs && it.startMs < viewportEndMs }
            .sortedBy { it.startMs }
    }

    fun clampPlayhead(positionMs: Long, durationMs: Long): Long =
        min(max(0L, positionMs), max(0L, durationMs))
}

package com.motioneffect.core.timeline

/**
 * Converts timeline time to horizontal pixels and back.
 * pixelsPerSecond is deliberately explicit so the UI can support pinch-to-zoom.
 */
data class TimelineScale(val pixelsPerSecond: Float = 80f) {
    init { require(pixelsPerSecond > 0f) }

    fun timeToPixels(timeMs: Long): Float =
        (timeMs.coerceAtLeast(0L) / 1000f) * pixelsPerSecond

    fun pixelsToTime(pixels: Float): Long =
        ((pixels.coerceAtLeast(0f) / pixelsPerSecond) * 1000f).toLong()

    fun zoom(factor: Float, min: Float = 20f, max: Float = 600f): TimelineScale {
        require(factor > 0f)
        return copy(pixelsPerSecond = (pixelsPerSecond * factor).coerceIn(min, max))
    }
}

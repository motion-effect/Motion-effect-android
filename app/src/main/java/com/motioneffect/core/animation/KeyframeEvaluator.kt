package com.motioneffect.core.animation

import com.motioneffect.core.model.Easing
import com.motioneffect.core.model.Keyframe

object KeyframeEvaluator {
    fun valueAt(keyframes: List<Keyframe>, timeMs: Long, fallback: Float): Float {
        val frames = keyframes.sortedBy { it.timeMs }
        if (frames.isEmpty()) return fallback
        if (timeMs <= frames.first().timeMs) return frames.first().value
        if (timeMs >= frames.last().timeMs) return frames.last().value

        val rightIndex = frames.indexOfFirst { it.timeMs >= timeMs }
        val left = frames[rightIndex - 1]
        val right = frames[rightIndex]
        val span = (right.timeMs - left.timeMs).toFloat()
        if (span <= 0f) return right.value
        val rawProgress = (timeMs - left.timeMs) / span
        val progress = applyEasing(rawProgress, left.easing)
        return left.value + (right.value - left.value) * progress
    }

    private fun applyEasing(t: Float, easing: Easing): Float {
        val x = t.coerceIn(0f, 1f)
        return when (easing) {
            Easing.LINEAR -> x
            Easing.EASE_IN -> x * x
            Easing.EASE_OUT -> 1f - (1f - x) * (1f - x)
            Easing.EASE_IN_OUT -> if (x < 0.5f) 2f * x * x
                else 1f - (-2f * x + 2f).let { it * it } / 2f
        }
    }
}

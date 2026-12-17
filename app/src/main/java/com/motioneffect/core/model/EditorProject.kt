package com.motioneffect.core.model

import java.util.UUID

enum class TrackType { VIDEO, IMAGE, AUDIO, TEXT, OVERLAY }

data class EditorProject(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val width: Int = 1080,
    val height: Int = 1920,
    val frameRate: Int = 30,
    val durationMs: Long = 0L,
    val tracks: List<Track> = emptyList(),
    val createdAtMs: Long = System.currentTimeMillis(),
    val updatedAtMs: Long = createdAtMs
) {
    init {
        require(name.isNotBlank()) { "Project name cannot be blank" }
        require(width > 0 && height > 0)
        require(frameRate in 1..120)
        require(durationMs >= 0)
    }
}

data class Track(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val type: TrackType,
    val clips: List<Clip> = emptyList(),
    val isMuted: Boolean = false,
    val isVisible: Boolean = true,
    val isLocked: Boolean = false
)

data class Clip(
    val id: String = UUID.randomUUID().toString(),
    val sourceUri: String? = null,
    val displayName: String,
    val startMs: Long,
    val sourceStartMs: Long = 0L,
    val durationMs: Long,
    val speed: Float = 1f,
    val transform: Transform = Transform(),
    val keyframes: List<Keyframe> = emptyList()
) {
    init {
        require(startMs >= 0 && sourceStartMs >= 0 && durationMs > 0)
        require(speed > 0f)
    }
    val endMs: Long get() = startMs + durationMs
}

data class Transform(
    val x: Float = 0f,
    val y: Float = 0f,
    val scaleX: Float = 1f,
    val scaleY: Float = 1f,
    val rotation: Float = 0f,
    val opacity: Float = 1f
)

enum class AnimatedProperty { X, Y, SCALE_X, SCALE_Y, ROTATION, OPACITY }
enum class Easing { LINEAR, EASE_IN, EASE_OUT, EASE_IN_OUT }

data class Keyframe(
    val id: String = UUID.randomUUID().toString(),
    val timeMs: Long,
    val property: AnimatedProperty,
    val value: Float,
    val easing: Easing = Easing.LINEAR
) {
    init { require(timeMs >= 0) }
}

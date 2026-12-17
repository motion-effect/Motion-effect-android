# Motion Effect Project Interchange v1

Portable JSON envelope:
- format: motion-effect-project
- version: 1
- project: id, name, width, height, frameRate, durationMs, createdAtMs, updatedAtMs, tracks

Track fields: id, name, type (VIDEO, IMAGE, AUDIO, TEXT, OVERLAY), isMuted, isVisible, isLocked, clips.

Clip fields: id, sourceUri, displayName, startMs, sourceStartMs, durationMs, speed, transform, keyframes.
Transform: x, y, scaleX, scaleY, rotation, opacity.
Keyframe: id, timeMs, property (X, Y, SCALE_X, SCALE_Y, ROTATION, OPACITY), value, easing (LINEAR, EASE_IN, EASE_OUT, EASE_IN_OUT).

## Media portability
The JSON stores editing metadata and references, not media bytes. Browser IndexedDB asset IDs and Android content URIs are local references, not portable URLs. A later project-package/cloud stage must transfer the actual media and remap references.

## Existing web mapping
The web app stores project cards in localStorage key me_projects, with timeline state under project.editor.clips. Its resolution is a WxH string and fps is the frame-rate value. Preserve legacy metadata when adapting.

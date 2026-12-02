package com.upper.trading.domain.model

enum class FaceLivenessStep {
    CENTER_FACE,
    TURN_LEFT,
    TURN_RIGHT,
    LOOK_UP,
    LOOK_DOWN,
    HOLD_STILL
}

enum class FaceLivenessStatus {
    NO_FACE,
    MULTIPLE_FACES,
    MOVE_CLOSER,
    MOVE_FARTHER,
    CENTER_FACE,
    LOOK_STRAIGHT,
    TURN_LEFT,
    TURN_RIGHT,
    LOOK_UP,
    LOOK_DOWN,
    HOLD_STILL,
    CAPTURING
}

data class FaceMetrics(
    val faceCount: Int,
    val centerXRatio: Float = 0f,
    val centerYRatio: Float = 0f,
    val widthRatio: Float = 0f,
    val yawDegrees: Float = 0f,
    val pitchDegrees: Float = 0f
)

data class FaceLivenessEvaluation(
    val step: FaceLivenessStep,
    val status: FaceLivenessStatus,
    val progress: Float,
    val shouldAutoCapture: Boolean
)

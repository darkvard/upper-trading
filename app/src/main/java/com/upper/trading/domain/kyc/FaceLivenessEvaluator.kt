package com.upper.trading.domain.kyc

import com.upper.trading.domain.model.FaceLivenessEvaluation
import com.upper.trading.domain.model.FaceLivenessStatus
import com.upper.trading.domain.model.FaceLivenessStep
import com.upper.trading.domain.model.FaceMetrics
import kotlin.math.abs

/**
 * Pure Kotlin state machine evaluating 6-step face liveness from normalized ML Kit face metrics.
 *
 * Includes a stabilization hold on [FaceLivenessStep.CENTER_FACE] so the user has time to prepare
 * before directional prompts begin. Never fails out on temporary misalignment — simply guides
 * the user back into position.
 */
class FaceLivenessEvaluator(
    private val steps: List<FaceLivenessStep> = FaceLivenessStep.entries,
    private val prepDurationMs: Long = DEFAULT_PREP_DURATION_MS,
    private val holdDurationMs: Long = DEFAULT_HOLD_DURATION_MS
) {
    private var stepIndex: Int = 0
    private var prepStartMs: Long? = null
    private var holdStartMs: Long? = null
    private var hasTriggeredCapture: Boolean = false

    fun reset() {
        stepIndex = 0
        prepStartMs = null
        holdStartMs = null
        hasTriggeredCapture = false
    }

    /**
     * Resets only the final capture/hold timer while keeping previously passed directional steps,
     * used when a user moves away right as the shutter fires.
     */
    fun resetHoldOnly() {
        holdStartMs = null
        hasTriggeredCapture = false
        stepIndex = steps.lastIndex
    }

    fun evaluate(metrics: FaceMetrics, nowMs: Long): FaceLivenessEvaluation {
        if (hasTriggeredCapture) {
            return FaceLivenessEvaluation(
                step = FaceLivenessStep.HOLD_STILL,
                status = FaceLivenessStatus.CAPTURING,
                progress = 1f,
                shouldAutoCapture = false
            )
        }

        val frameCheck = validateFacePlacement(metrics)
        if (frameCheck != null) {
            prepStartMs = null
            holdStartMs = null
            return evaluationFor(frameCheck, subProgress = 0f)
        }

        val currentStep = steps[stepIndex]
        return when (currentStep) {
            FaceLivenessStep.CENTER_FACE -> evaluatePreparationStep(metrics, nowMs)

            FaceLivenessStep.TURN_LEFT -> evaluateDirectionalStep(
                passed = metrics.yawDegrees >= TURN_THRESHOLD_YAW,
                pendingStatus = FaceLivenessStatus.TURN_LEFT
            )

            FaceLivenessStep.TURN_RIGHT -> evaluateDirectionalStep(
                passed = metrics.yawDegrees <= -TURN_THRESHOLD_YAW,
                pendingStatus = FaceLivenessStatus.TURN_RIGHT
            )

            FaceLivenessStep.LOOK_UP -> evaluateDirectionalStep(
                passed = metrics.pitchDegrees >= LOOK_UP_THRESHOLD_PITCH,
                pendingStatus = FaceLivenessStatus.LOOK_UP
            )

            FaceLivenessStep.LOOK_DOWN -> evaluateDirectionalStep(
                passed = metrics.pitchDegrees <= -LOOK_DOWN_THRESHOLD_PITCH,
                pendingStatus = FaceLivenessStatus.LOOK_DOWN
            )

            FaceLivenessStep.HOLD_STILL -> evaluateHoldStill(metrics, nowMs)
        }
    }

    private fun validateFacePlacement(metrics: FaceMetrics): FaceLivenessStatus? {
        if (metrics.faceCount == 0) return FaceLivenessStatus.NO_FACE
        if (metrics.faceCount > 1) return FaceLivenessStatus.MULTIPLE_FACES
        if (metrics.widthRatio < MIN_FACE_WIDTH_RATIO) return FaceLivenessStatus.MOVE_CLOSER
        if (metrics.widthRatio > MAX_FACE_WIDTH_RATIO) return FaceLivenessStatus.MOVE_FARTHER

        val isInsideCircle = abs(metrics.centerXRatio - TARGET_CENTER_X) <= MAX_CENTER_OFFSET_X &&
            abs(metrics.centerYRatio - TARGET_CENTER_Y) <= MAX_CENTER_OFFSET_Y
        if (!isInsideCircle) return FaceLivenessStatus.CENTER_FACE

        return null
    }

    private fun evaluatePreparationStep(
        metrics: FaceMetrics,
        nowMs: Long
    ): FaceLivenessEvaluation {
        val isLookingStraight = abs(metrics.yawDegrees) <= STRAIGHT_MAX_YAW &&
            abs(metrics.pitchDegrees) <= STRAIGHT_MAX_PITCH
        if (!isLookingStraight) {
            prepStartMs = null
            return evaluationFor(FaceLivenessStatus.LOOK_STRAIGHT, subProgress = 0f)
        }

        val start = prepStartMs ?: nowMs.also { prepStartMs = it }
        val elapsed = (nowMs - start).coerceAtLeast(0L)
        if (elapsed >= prepDurationMs) {
            prepStartMs = null
            advanceStep()
            return evaluationFor(statusForStep(steps[stepIndex]), subProgress = 0f)
        }
        val prepFraction = (elapsed.toFloat() / prepDurationMs.coerceAtLeast(1L)).coerceIn(0f, 1f)
        return evaluationFor(FaceLivenessStatus.CENTER_FACE, subProgress = prepFraction)
    }

    private fun evaluateDirectionalStep(
        passed: Boolean,
        pendingStatus: FaceLivenessStatus
    ): FaceLivenessEvaluation {
        return if (passed) {
            advanceStep()
            evaluationFor(statusForStep(steps[stepIndex]), subProgress = 0f)
        } else {
            evaluationFor(pendingStatus, subProgress = 0f)
        }
    }

    private fun evaluateHoldStill(
        metrics: FaceMetrics,
        nowMs: Long
    ): FaceLivenessEvaluation {
        val isLookingStraight = abs(metrics.yawDegrees) <= STRAIGHT_MAX_YAW &&
            abs(metrics.pitchDegrees) <= STRAIGHT_MAX_PITCH
        if (!isLookingStraight) {
            holdStartMs = null
            return evaluationFor(FaceLivenessStatus.LOOK_STRAIGHT, subProgress = 0f)
        }

        val start = holdStartMs ?: nowMs.also { holdStartMs = it }
        val elapsed = (nowMs - start).coerceAtLeast(0L)
        val holdFraction = (elapsed.toFloat() / holdDurationMs.coerceAtLeast(1L)).coerceIn(0f, 1f)
        if (elapsed >= holdDurationMs) {
            hasTriggeredCapture = true
            return FaceLivenessEvaluation(
                step = FaceLivenessStep.HOLD_STILL,
                status = FaceLivenessStatus.CAPTURING,
                progress = 1f,
                shouldAutoCapture = true
            )
        }
        return evaluationFor(FaceLivenessStatus.HOLD_STILL, subProgress = holdFraction)
    }

    private fun advanceStep() {
        if (stepIndex < steps.lastIndex) {
            stepIndex++
        }
    }

    private fun statusForStep(step: FaceLivenessStep): FaceLivenessStatus = when (step) {
        FaceLivenessStep.CENTER_FACE -> FaceLivenessStatus.CENTER_FACE
        FaceLivenessStep.TURN_LEFT -> FaceLivenessStatus.TURN_LEFT
        FaceLivenessStep.TURN_RIGHT -> FaceLivenessStatus.TURN_RIGHT
        FaceLivenessStep.LOOK_UP -> FaceLivenessStatus.LOOK_UP
        FaceLivenessStep.LOOK_DOWN -> FaceLivenessStatus.LOOK_DOWN
        FaceLivenessStep.HOLD_STILL -> FaceLivenessStatus.HOLD_STILL
    }

    private fun evaluationFor(
        status: FaceLivenessStatus,
        subProgress: Float
    ): FaceLivenessEvaluation {
        val base = stepIndex.toFloat() / steps.size
        val stepWeight = 1f / steps.size
        return FaceLivenessEvaluation(
            step = steps[stepIndex],
            status = status,
            progress = (base + subProgress * stepWeight).coerceIn(0f, 1f),
            shouldAutoCapture = false
        )
    }

    companion object {
        const val DEFAULT_PREP_DURATION_MS = 1_000L
        const val DEFAULT_HOLD_DURATION_MS = 1_500L
        const val MIN_FACE_WIDTH_RATIO = 0.25f
        const val MAX_FACE_WIDTH_RATIO = 0.72f
        const val TARGET_CENTER_X = 0.50f
        const val TARGET_CENTER_Y = 0.36f
        const val MAX_CENTER_OFFSET_X = 0.15f
        const val MAX_CENTER_OFFSET_Y = 0.15f
        const val STRAIGHT_MAX_YAW = 12f
        const val STRAIGHT_MAX_PITCH = 14f
        const val TURN_THRESHOLD_YAW = 16f
        const val LOOK_UP_THRESHOLD_PITCH = 12f
        const val LOOK_DOWN_THRESHOLD_PITCH = 10f

        /**
         * Validates that the final captured JPEG photo still contains a single,
         * centered, straight-looking face (prevents empty/dodged frames at shutter time).
         */
        fun isValidCapturedFace(metrics: FaceMetrics): Boolean {
            if (metrics.faceCount != 1) return false
            if (metrics.widthRatio !in MIN_FACE_WIDTH_RATIO..MAX_FACE_WIDTH_RATIO) return false
            val centered = abs(metrics.centerXRatio - TARGET_CENTER_X) <= MAX_CENTER_OFFSET_X &&
                abs(metrics.centerYRatio - TARGET_CENTER_Y) <= MAX_CENTER_OFFSET_Y
            val straight = abs(metrics.yawDegrees) <= 18f && abs(metrics.pitchDegrees) <= 18f
            return centered && straight
        }
    }
}

package com.upper.trading.domain.kyc

import com.upper.trading.domain.model.FaceLivenessStatus
import com.upper.trading.domain.model.FaceLivenessStep
import com.upper.trading.domain.model.FaceMetrics
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class FaceLivenessEvaluatorTest {

    private lateinit var evaluator: FaceLivenessEvaluator

    @Before
    fun setUp() {
        evaluator = FaceLivenessEvaluator()
    }

    @Test
    fun `no face returns NO_FACE with zero progress`() {
        val result = evaluator.evaluate(FaceMetrics(faceCount = 0), nowMs = 100L)

        assertEquals(FaceLivenessStep.CENTER_FACE, result.step)
        assertEquals(FaceLivenessStatus.NO_FACE, result.status)
        assertEquals(0f, result.progress, 0.001f)
        assertFalse(result.shouldAutoCapture)
    }

    @Test
    fun `multiple faces returns MULTIPLE_FACES`() {
        val result = evaluator.evaluate(FaceMetrics(faceCount = 2), nowMs = 100L)

        assertEquals(FaceLivenessStatus.MULTIPLE_FACES, result.status)
        assertFalse(result.shouldAutoCapture)
    }

    @Test
    fun `small face prompts MOVE_CLOSER and large face prompts MOVE_FARTHER`() {
        val tooSmall = evaluator.evaluate(centeredMetrics(widthRatio = 0.15f), nowMs = 100L)
        assertEquals(FaceLivenessStatus.MOVE_CLOSER, tooSmall.status)

        val tooLarge = evaluator.evaluate(centeredMetrics(widthRatio = 0.85f), nowMs = 200L)
        assertEquals(FaceLivenessStatus.MOVE_FARTHER, tooLarge.status)
    }

    @Test
    fun `face outside tight circle bounds prompts CENTER_FACE`() {
        val offLeft = evaluator.evaluate(centeredMetrics(centerXRatio = 0.30f), nowMs = 100L)
        assertEquals(FaceLivenessStatus.CENTER_FACE, offLeft.status)

        val tooLow = evaluator.evaluate(centeredMetrics(centerYRatio = 0.60f), nowMs = 200L)
        assertEquals(FaceLivenessStatus.CENTER_FACE, tooLow.status)
    }

    @Test
    fun `full 6-step liveness sequence completes with prep hold and auto capture`() {
        val prepStart = evaluator.evaluate(centeredMetrics(), nowMs = 0L)
        assertEquals(FaceLivenessStep.CENTER_FACE, prepStart.step)
        assertEquals(FaceLivenessStatus.CENTER_FACE, prepStart.status)

        val prepMid = evaluator.evaluate(centeredMetrics(), nowMs = 500L)
        assertEquals(FaceLivenessStep.CENTER_FACE, prepMid.step)
        assertTrue(prepMid.progress > 0f)

        val step1Pass = evaluator.evaluate(centeredMetrics(), nowMs = 1_000L)
        assertEquals(FaceLivenessStep.TURN_LEFT, step1Pass.step)
        assertEquals(FaceLivenessStatus.TURN_LEFT, step1Pass.status)
        assertEquals(1f / 6f, step1Pass.progress, 0.001f)

        val step2Pending = evaluator.evaluate(centeredMetrics(yawDegrees = 5f), nowMs = 1_100L)
        assertEquals(FaceLivenessStatus.TURN_LEFT, step2Pending.status)

        val step2Pass = evaluator.evaluate(centeredMetrics(yawDegrees = 18f), nowMs = 1_200L)
        assertEquals(FaceLivenessStep.TURN_RIGHT, step2Pass.step)
        assertEquals(2f / 6f, step2Pass.progress, 0.001f)

        val step3Pass = evaluator.evaluate(centeredMetrics(yawDegrees = -18f), nowMs = 1_300L)
        assertEquals(FaceLivenessStep.LOOK_UP, step3Pass.step)
        assertEquals(3f / 6f, step3Pass.progress, 0.001f)

        val step4Pass = evaluator.evaluate(centeredMetrics(pitchDegrees = 14f), nowMs = 1_400L)
        assertEquals(FaceLivenessStep.LOOK_DOWN, step4Pass.step)
        assertEquals(4f / 6f, step4Pass.progress, 0.001f)

        val step5Pass = evaluator.evaluate(centeredMetrics(pitchDegrees = -12f), nowMs = 1_500L)
        assertEquals(FaceLivenessStep.HOLD_STILL, step5Pass.step)
        assertEquals(5f / 6f, step5Pass.progress, 0.001f)

        val holdStart = evaluator.evaluate(centeredMetrics(), nowMs = 2_000L)
        assertEquals(FaceLivenessStatus.HOLD_STILL, holdStart.status)
        assertFalse(holdStart.shouldAutoCapture)

        val holdMid = evaluator.evaluate(centeredMetrics(), nowMs = 2_750L)
        assertTrue(holdMid.progress > 5f / 6f)
        assertFalse(holdMid.shouldAutoCapture)

        val holdDone = evaluator.evaluate(centeredMetrics(), nowMs = 3_500L)
        assertEquals(FaceLivenessStatus.CAPTURING, holdDone.status)
        assertEquals(1f, holdDone.progress, 0.001f)
        assertTrue(holdDone.shouldAutoCapture)

        val afterDone = evaluator.evaluate(centeredMetrics(), nowMs = 4_000L)
        assertFalse(afterDone.shouldAutoCapture)
    }

    @Test
    fun `turning head during HOLD_STILL resets hold timer without losing completed steps`() {
        evaluator.evaluate(centeredMetrics(), nowMs = 0L)
        evaluator.evaluate(centeredMetrics(), nowMs = 1_000L)
        evaluator.evaluate(centeredMetrics(yawDegrees = 18f), nowMs = 1_200L)
        evaluator.evaluate(centeredMetrics(yawDegrees = -18f), nowMs = 1_300L)
        evaluator.evaluate(centeredMetrics(pitchDegrees = 14f), nowMs = 1_400L)
        evaluator.evaluate(centeredMetrics(pitchDegrees = -12f), nowMs = 1_500L)

        evaluator.evaluate(centeredMetrics(), nowMs = 1_600L)
        val away = evaluator.evaluate(centeredMetrics(yawDegrees = 25f), nowMs = 2_200L)
        assertEquals(FaceLivenessStep.HOLD_STILL, away.step)
        assertEquals(FaceLivenessStatus.LOOK_STRAIGHT, away.status)
        assertEquals(5f / 6f, away.progress, 0.001f)

        val resumed = evaluator.evaluate(centeredMetrics(), nowMs = 2_500L)
        assertFalse(resumed.shouldAutoCapture)

        val midHold = evaluator.evaluate(centeredMetrics(), nowMs = 3_250L)
        assertFalse(midHold.shouldAutoCapture)

        val captured = evaluator.evaluate(centeredMetrics(), nowMs = 4_000L)
        assertTrue(captured.shouldAutoCapture)
    }

    @Test
    fun `resetHoldOnly keeps completed pose steps and re-arms HOLD_STILL`() {
        evaluator.evaluate(centeredMetrics(), nowMs = 0L)
        evaluator.evaluate(centeredMetrics(), nowMs = 1_000L)
        evaluator.evaluate(centeredMetrics(yawDegrees = 18f), nowMs = 1_200L)
        evaluator.evaluate(centeredMetrics(yawDegrees = -18f), nowMs = 1_300L)
        evaluator.evaluate(centeredMetrics(pitchDegrees = 14f), nowMs = 1_400L)
        evaluator.evaluate(centeredMetrics(pitchDegrees = -12f), nowMs = 1_500L)
        evaluator.evaluate(centeredMetrics(), nowMs = 1_600L)
        assertTrue(evaluator.evaluate(centeredMetrics(), nowMs = 3_100L).shouldAutoCapture)

        evaluator.resetHoldOnly()

        val retryStart = evaluator.evaluate(centeredMetrics(), nowMs = 4_000L)
        assertEquals(FaceLivenessStep.HOLD_STILL, retryStart.step)
        assertFalse(retryStart.shouldAutoCapture)
        assertTrue(evaluator.evaluate(centeredMetrics(), nowMs = 5_500L).shouldAutoCapture)
    }

    @Test
    fun `isValidCapturedFace rejects missing, off-center, and turned faces`() {
        assertFalse(FaceLivenessEvaluator.isValidCapturedFace(FaceMetrics(faceCount = 0)))
        assertFalse(FaceLivenessEvaluator.isValidCapturedFace(centeredMetrics(centerXRatio = 0.20f)))
        assertFalse(FaceLivenessEvaluator.isValidCapturedFace(centeredMetrics(yawDegrees = 30f)))
        assertTrue(FaceLivenessEvaluator.isValidCapturedFace(centeredMetrics()))
    }

    @Test
    fun `reset returns evaluator to CENTER_FACE with zero progress`() {
        evaluator.evaluate(centeredMetrics(), nowMs = 0L)
        evaluator.evaluate(centeredMetrics(), nowMs = 1_000L)
        evaluator.reset()

        val result = evaluator.evaluate(FaceMetrics(faceCount = 0), nowMs = 1_200L)
        assertEquals(FaceLivenessStep.CENTER_FACE, result.step)
        assertEquals(0f, result.progress, 0.001f)
    }

    private fun centeredMetrics(
        centerXRatio: Float = 0.50f,
        centerYRatio: Float = 0.36f,
        widthRatio: Float = 0.45f,
        yawDegrees: Float = 0f,
        pitchDegrees: Float = 0f
    ) = FaceMetrics(
        faceCount = 1,
        centerXRatio = centerXRatio,
        centerYRatio = centerYRatio,
        widthRatio = widthRatio,
        yawDegrees = yawDegrees,
        pitchDegrees = pitchDegrees
    )
}

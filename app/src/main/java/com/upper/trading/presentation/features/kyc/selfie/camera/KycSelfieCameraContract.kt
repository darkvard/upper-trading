package com.upper.trading.presentation.features.kyc.selfie.camera

import androidx.annotation.StringRes
import com.upper.trading.R
import com.upper.trading.core.utils.UiText
import com.upper.trading.domain.model.FaceLivenessStatus
import com.upper.trading.domain.model.KycIdDocumentType
import com.upper.trading.presentation.base.UiEffect
import com.upper.trading.presentation.base.UiIntent
import com.upper.trading.presentation.base.UiState

typealias FaceLivenessStep = com.upper.trading.domain.model.FaceLivenessStep

enum class FaceGuideStatus(
    @param:StringRes val messageRes: Int,
    val isFaceAligned: Boolean
) {
    NO_FACE(R.string.kyc_selfie_step_no_face, false),
    MULTIPLE_FACES(R.string.kyc_selfie_step_multiple_faces, false),
    MOVE_CLOSER(R.string.kyc_selfie_step_move_closer, false),
    MOVE_FARTHER(R.string.kyc_selfie_step_move_farther, false),
    CENTER_FACE(R.string.kyc_selfie_step_center, false),
    LOOK_STRAIGHT(R.string.kyc_selfie_step_look_straight, false),
    TURN_LEFT(R.string.kyc_selfie_step_turn_left, false),
    TURN_RIGHT(R.string.kyc_selfie_step_turn_right, false),
    LOOK_UP(R.string.kyc_selfie_step_look_up, false),
    LOOK_DOWN(R.string.kyc_selfie_step_look_down, false),
    HOLD_STILL(R.string.kyc_selfie_step_hold_still, true),
    CAPTURING(R.string.kyc_selfie_step_capturing, true)
}

fun FaceLivenessStatus.toFaceGuideStatus(): FaceGuideStatus = when (this) {
    FaceLivenessStatus.NO_FACE -> FaceGuideStatus.NO_FACE
    FaceLivenessStatus.MULTIPLE_FACES -> FaceGuideStatus.MULTIPLE_FACES
    FaceLivenessStatus.MOVE_CLOSER -> FaceGuideStatus.MOVE_CLOSER
    FaceLivenessStatus.MOVE_FARTHER -> FaceGuideStatus.MOVE_FARTHER
    FaceLivenessStatus.CENTER_FACE -> FaceGuideStatus.CENTER_FACE
    FaceLivenessStatus.LOOK_STRAIGHT -> FaceGuideStatus.LOOK_STRAIGHT
    FaceLivenessStatus.TURN_LEFT -> FaceGuideStatus.TURN_LEFT
    FaceLivenessStatus.TURN_RIGHT -> FaceGuideStatus.TURN_RIGHT
    FaceLivenessStatus.LOOK_UP -> FaceGuideStatus.LOOK_UP
    FaceLivenessStatus.LOOK_DOWN -> FaceGuideStatus.LOOK_DOWN
    FaceLivenessStatus.HOLD_STILL -> FaceGuideStatus.HOLD_STILL
    FaceLivenessStatus.CAPTURING -> FaceGuideStatus.CAPTURING
}

data class KycSelfieCameraState(
    val currentStep: FaceLivenessStep = FaceLivenessStep.CENTER_FACE,
    val guideStatus: FaceGuideStatus = FaceGuideStatus.CENTER_FACE,
    val progress: Float = 0f,
    val capturedBytes: ByteArray? = null,
    val cachedSelfieKey: String? = null,
    val isCheckingCache: Boolean = true,
    val isCapturing: Boolean = false,
    val isUploading: Boolean = false,
    val isUsingBackCamera: Boolean = false
) : UiState {
    val isPreviewMode: Boolean get() = capturedBytes != null

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is KycSelfieCameraState) return false
        return currentStep == other.currentStep &&
            guideStatus == other.guideStatus &&
            progress == other.progress &&
            capturedBytes.contentEquals(other.capturedBytes) &&
            cachedSelfieKey == other.cachedSelfieKey &&
            isCheckingCache == other.isCheckingCache &&
            isCapturing == other.isCapturing &&
            isUploading == other.isUploading &&
            isUsingBackCamera == other.isUsingBackCamera
    }

    override fun hashCode(): Int {
        var result = currentStep.hashCode()
        result = 31 * result + guideStatus.hashCode()
        result = 31 * result + progress.hashCode()
        result = 31 * result + (capturedBytes?.contentHashCode() ?: 0)
        result = 31 * result + (cachedSelfieKey?.hashCode() ?: 0)
        result = 31 * result + isCheckingCache.hashCode()
        result = 31 * result + isCapturing.hashCode()
        result = 31 * result + isUploading.hashCode()
        result = 31 * result + isUsingBackCamera.hashCode()
        return result
    }
}

sealed interface KycSelfieCameraIntent : UiIntent {
    data class FaceEvaluated(
        val step: FaceLivenessStep,
        val guideStatus: FaceGuideStatus,
        val progress: Float,
        val shouldAutoCapture: Boolean
    ) : KycSelfieCameraIntent

    data class PhotoCaptured(val jpegBytes: ByteArray) : KycSelfieCameraIntent {
        override fun equals(other: Any?): Boolean {
            if (this === other) return true
            if (other !is PhotoCaptured) return false
            return jpegBytes.contentEquals(other.jpegBytes)
        }

        override fun hashCode(): Int = jpegBytes.contentHashCode()
    }

    data object CaptureFailed : KycSelfieCameraIntent
    data object CaptureFaceInvalid : KycSelfieCameraIntent
    data object CameraUnavailable : KycSelfieCameraIntent
    data object BackCameraFallbackUsed : KycSelfieCameraIntent
    data object RetakePhoto : KycSelfieCameraIntent
    data object ConfirmUsePhoto : KycSelfieCameraIntent
}

sealed interface KycSelfieCameraEffect : UiEffect {
    data object TriggerCapture : KycSelfieCameraEffect
    data class ShowInfo(val message: UiText) : KycSelfieCameraEffect
    data class ShowError(val message: UiText) : KycSelfieCameraEffect
    data class SelfieSaved(
        val selfieKey: String,
        val cachedDocumentType: KycIdDocumentType? = null
    ) : KycSelfieCameraEffect
}

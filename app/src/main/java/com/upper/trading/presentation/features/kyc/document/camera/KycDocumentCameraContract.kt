package com.upper.trading.presentation.features.kyc.document.camera

import com.upper.trading.core.utils.UiText
import com.upper.trading.domain.model.KycIdDocumentType
import com.upper.trading.presentation.base.UiEffect
import com.upper.trading.presentation.base.UiIntent
import com.upper.trading.presentation.base.UiState

enum class DocumentScanSide {
    FRONT,
    BACK
}

enum class DocumentCameraUiStage {
    CAMERA,
    PROCESSING,
    PREVIEW
}

enum class DocumentCardScanStatus {
    QUEUED,
    SCANNING,
    VERIFIED,
    FAILED
}

data class KycDocumentCameraState(
    val documentType: KycIdDocumentType = KycIdDocumentType.NATIONAL_ID,
    val selfieKey: String = "",
    val uiStage: DocumentCameraUiStage = DocumentCameraUiStage.CAMERA,
    val activeSide: DocumentScanSide = DocumentScanSide.FRONT,
    val previewSelectedSide: DocumentScanSide = DocumentScanSide.FRONT,
    val frontBytes: ByteArray? = null,
    val backBytes: ByteArray? = null,
    val cachedFrontKey: String? = null,
    val cachedBackKey: String? = null,
    val frontScanStatus: DocumentCardScanStatus = DocumentCardScanStatus.QUEUED,
    val backScanStatus: DocumentCardScanStatus = DocumentCardScanStatus.QUEUED,
    val processingProgress: Float = 0f,
    val processingActiveCheckIndex: Int = 0,
    val processingError: UiText? = null,
    val isFlashOn: Boolean = false,
    val isCheckingCache: Boolean = true,
    val isCapturing: Boolean = false,
    val isSubmitting: Boolean = false
) : UiState {
    val requiresBackSide: Boolean
        get() = documentType != KycIdDocumentType.PASSPORT

    val totalSides: Int
        get() = if (requiresBackSide) 2 else 1

    val currentSideNumber: Int
        get() = if (activeSide == DocumentScanSide.FRONT) 1 else 2

    val hasProcessingFailure: Boolean
        get() = frontScanStatus == DocumentCardScanStatus.FAILED ||
            (requiresBackSide && backScanStatus == DocumentCardScanStatus.FAILED)

    val isProcessingComplete: Boolean
        get() = !hasProcessingFailure && processingProgress >= 1f &&
            frontScanStatus == DocumentCardScanStatus.VERIFIED &&
            (!requiresBackSide || backScanStatus == DocumentCardScanStatus.VERIFIED)

    val frameAspectRatio: Float
        get() = if (documentType == KycIdDocumentType.PASSPORT) 1.42f else 1.586f

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is KycDocumentCameraState) return false
        return documentType == other.documentType &&
            selfieKey == other.selfieKey &&
            uiStage == other.uiStage &&
            activeSide == other.activeSide &&
            previewSelectedSide == other.previewSelectedSide &&
            frontBytes.contentEquals(other.frontBytes) &&
            backBytes.contentEquals(other.backBytes) &&
            cachedFrontKey == other.cachedFrontKey &&
            cachedBackKey == other.cachedBackKey &&
            frontScanStatus == other.frontScanStatus &&
            backScanStatus == other.backScanStatus &&
            processingProgress == other.processingProgress &&
            processingActiveCheckIndex == other.processingActiveCheckIndex &&
            processingError == other.processingError &&
            isFlashOn == other.isFlashOn &&
            isCheckingCache == other.isCheckingCache &&
            isCapturing == other.isCapturing &&
            isSubmitting == other.isSubmitting
    }

    override fun hashCode(): Int {
        var result = documentType.hashCode()
        result = 31 * result + selfieKey.hashCode()
        result = 31 * result + uiStage.hashCode()
        result = 31 * result + activeSide.hashCode()
        result = 31 * result + previewSelectedSide.hashCode()
        result = 31 * result + (frontBytes?.contentHashCode() ?: 0)
        result = 31 * result + (backBytes?.contentHashCode() ?: 0)
        result = 31 * result + (cachedFrontKey?.hashCode() ?: 0)
        result = 31 * result + (cachedBackKey?.hashCode() ?: 0)
        result = 31 * result + frontScanStatus.hashCode()
        result = 31 * result + backScanStatus.hashCode()
        result = 31 * result + processingProgress.hashCode()
        result = 31 * result + processingActiveCheckIndex
        result = 31 * result + (processingError?.hashCode() ?: 0)
        result = 31 * result + isFlashOn.hashCode()
        result = 31 * result + isCheckingCache.hashCode()
        result = 31 * result + isCapturing.hashCode()
        result = 31 * result + isSubmitting.hashCode()
        return result
    }
}

sealed interface KycDocumentCameraIntent : UiIntent {
    data class Initialize(
        val documentType: KycIdDocumentType,
        val selfieKey: String,
        val forceNewScan: Boolean = false
    ) : KycDocumentCameraIntent

    data object ManualCaptureClick : KycDocumentCameraIntent
    data object OpenGalleryClick : KycDocumentCameraIntent
    data object GalleryImportStarted : KycDocumentCameraIntent

    data class PhotoCaptured(val jpegBytes: ByteArray) : KycDocumentCameraIntent {
        override fun equals(other: Any?): Boolean {
            if (this === other) return true
            if (other !is PhotoCaptured) return false
            return jpegBytes.contentEquals(other.jpegBytes)
        }

        override fun hashCode(): Int = jpegBytes.contentHashCode()
    }

    data object CaptureFailed : KycDocumentCameraIntent
    data object GalleryLoadFailed : KycDocumentCameraIntent
    data object CameraUnavailable : KycDocumentCameraIntent
    data object FrontCameraFallbackUsed : KycDocumentCameraIntent
    data object ToggleFlash : KycDocumentCameraIntent
    data object AdvanceToPreviewClick : KycDocumentCameraIntent
    data class SelectPreviewSide(val side: DocumentScanSide) : KycDocumentCameraIntent
    data object RetakeClick : KycDocumentCameraIntent
    data object RetakeToSelectorClick : KycDocumentCameraIntent
    data object SubmitKycClick : KycDocumentCameraIntent
}

sealed interface KycDocumentCameraEffect : UiEffect {
    data object TriggerCapture : KycDocumentCameraEffect
    data object OpenGalleryPicker : KycDocumentCameraEffect
    data class ShowInfo(val message: UiText) : KycDocumentCameraEffect
    data class ShowError(val message: UiText) : KycDocumentCameraEffect
    data object NavigateBackToSelector : KycDocumentCameraEffect
    data object SubmissionCompleted : KycDocumentCameraEffect
}

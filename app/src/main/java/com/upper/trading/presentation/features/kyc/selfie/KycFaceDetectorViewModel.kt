package com.upper.trading.presentation.features.kyc.selfie

import com.upper.trading.presentation.base.BaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class KycFaceDetectorViewModel @Inject constructor() :
    BaseViewModel<KycFaceDetectorState, KycFaceDetectorIntent, KycFaceDetectorEffect>(
        initialState = KycFaceDetectorState()
    ) {

    override fun onIntent(intent: KycFaceDetectorIntent) {
        when (intent) {
            KycFaceDetectorIntent.TakeSelfieClick -> {
                sendEffect(KycFaceDetectorEffect.RequestCameraPermission)
            }

            KycFaceDetectorIntent.CameraPermissionGranted -> {
                sendEffect(KycFaceDetectorEffect.NavigateToSelfieCamera)
            }
        }
    }
}

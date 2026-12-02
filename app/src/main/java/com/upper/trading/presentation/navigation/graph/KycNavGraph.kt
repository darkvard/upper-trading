package com.upper.trading.presentation.navigation.graph

import androidx.navigation3.runtime.EntryProviderScope
import com.upper.trading.presentation.features.kyc.document.KycDocumentScanRoute
import com.upper.trading.presentation.features.kyc.selfie.KycFaceDetectorRoute
import com.upper.trading.presentation.features.kyc.selfie.camera.KycSelfieCameraRoute
import com.upper.trading.presentation.navigation.AppNavKey
import com.upper.trading.presentation.navigation.KycNavKey
import com.upper.trading.presentation.navigation.Navigator
import com.upper.trading.presentation.navigation.closeStepToHubOrHome
import com.upper.trading.presentation.navigation.stepEntry

fun EntryProviderScope<AppNavKey>.kycGraph(navigator: Navigator<AppNavKey>) {
    stepEntry<KycNavKey.FaceDetector> { entry ->
        KycFaceDetectorRoute(
            onBackClick = { navigator.pop() },
            onCloseClick = { navigator.closeStepToHubOrHome(entry.isStandalone) },
            onNextClick = {
                navigator.push(KycNavKey.SelfieCamera(isStandalone = entry.isStandalone))
            }
        )
    }
    stepEntry<KycNavKey.SelfieCamera> { entry ->
        KycSelfieCameraRoute(
            onBackClick = { navigator.pop() },
            onCloseClick = { navigator.closeStepToHubOrHome(entry.isStandalone) },
            onSelfieSaved = { selfieKey ->
                navigator.push(
                    KycNavKey.DocumentScan(
                        isStandalone = entry.isStandalone,
                        selfieKey = selfieKey
                    )
                )
            }
        )
    }
    stepEntry<KycNavKey.DocumentScan> { entry ->
        KycDocumentScanRoute(
            onBackClick = { navigator.pop() },
            onCloseClick = { navigator.closeStepToHubOrHome(entry.isStandalone) },
            onNextClick = {
                navigator.closeStepToHubOrHome(isStandalone = true)
            }
        )
    }
}

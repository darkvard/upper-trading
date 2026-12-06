package com.upper.trading.presentation.features.kyc.document

import app.cash.turbine.test
import com.upper.trading.domain.model.KycIdDocumentType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class KycDocumentScanViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var viewModel: KycDocumentScanViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        viewModel = KycDocumentScanViewModel()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `default selected type is NATIONAL_ID and updates on SelectDocumentType`() {
        assertEquals(KycIdDocumentType.NATIONAL_ID, viewModel.state.value.selectedDocumentType)

        viewModel.onIntent(KycDocumentScanIntent.SelectDocumentType(KycIdDocumentType.PASSPORT))
        assertEquals(KycIdDocumentType.PASSPORT, viewModel.state.value.selectedDocumentType)
    }

    @Test
    fun `StartScanClick requests camera permission then navigates with selected documentType`() =
        runTest {
            viewModel.onIntent(
                KycDocumentScanIntent.SelectDocumentType(KycIdDocumentType.DRIVER_LICENSE)
            )

            viewModel.effect.test {
                viewModel.onIntent(KycDocumentScanIntent.StartScanClick)
                assertEquals(KycDocumentScanEffect.RequestCameraPermission, awaitItem())

                viewModel.onIntent(KycDocumentScanIntent.CameraPermissionGranted)
                assertEquals(
                    KycDocumentScanEffect.NavigateToDocumentCamera(KycIdDocumentType.DRIVER_LICENSE),
                    awaitItem()
                )
            }
        }
}

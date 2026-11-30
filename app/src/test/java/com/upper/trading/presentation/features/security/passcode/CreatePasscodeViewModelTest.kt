package com.upper.trading.presentation.features.security.passcode

import app.cash.turbine.test
import com.upper.trading.domain.model.ActiveDevice
import com.upper.trading.domain.model.PasscodeVerifyResult
import com.upper.trading.domain.repository.SecurityRepository
import com.upper.trading.domain.usecase.security.CreatePasscodeUseCase
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CreatePasscodeViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var fakeSecurityRepository: FakeSecurityRepository
    private lateinit var viewModel: CreatePasscodeViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        fakeSecurityRepository = FakeSecurityRepository()
        viewModel = CreatePasscodeViewModel(CreatePasscodeUseCase(fakeSecurityRepository))
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `entering fewer than 4 digits stays on CREATE step`() = runTest {
        viewModel.onIntent(CreatePasscodeIntent.OnDigitsChanged(persistentListOf(5, 8, 7)))
        advanceUntilIdle()

        assertEquals(PasscodeSetupStep.CREATE, viewModel.state.value.step)
        assertTrue(viewModel.state.value.hasUnsavedInput)
        assertNull(fakeSecurityRepository.createdPasscode)
    }

    @Test
    fun `entering 4 digits advances to CONFIRM and clears digits`() = runTest {
        viewModel.onIntent(CreatePasscodeIntent.OnDigitsChanged(persistentListOf(5, 8, 7, 1)))
        advanceUntilIdle()

        assertEquals(PasscodeSetupStep.CONFIRM, viewModel.state.value.step)
        assertEquals("5871", viewModel.state.value.firstPasscode)
        assertTrue(viewModel.state.value.digits.isEmpty())
    }

    @Test
    fun `mismatched confirm digits show error and auto reset without calling API`() = runTest {
        viewModel.onIntent(CreatePasscodeIntent.OnDigitsChanged(persistentListOf(5, 8, 7, 1)))
        advanceUntilIdle()

        viewModel.onIntent(CreatePasscodeIntent.OnDigitsChanged(persistentListOf(1, 1, 1, 1)))
        assertEquals(false, viewModel.state.value.isValid)
        assertNotNull(viewModel.state.value.errorMessage)
        assertNull(fakeSecurityRepository.createdPasscode)

        advanceTimeBy(800)
        assertTrue(viewModel.state.value.digits.isEmpty())
        assertNull(viewModel.state.value.isValid)
    }

    @Test
    fun `BackToCreateStep resets back to CREATE step`() = runTest {
        viewModel.onIntent(CreatePasscodeIntent.OnDigitsChanged(persistentListOf(5, 8, 7, 1)))
        advanceUntilIdle()

        viewModel.onIntent(CreatePasscodeIntent.BackToCreateStep)

        assertEquals(PasscodeSetupStep.CREATE, viewModel.state.value.step)
        assertEquals("", viewModel.state.value.firstPasscode)
        assertTrue(viewModel.state.value.digits.isEmpty())
        assertFalse(viewModel.state.value.hasUnsavedInput)
    }

    @Test
    fun `matching confirm digits call createPasscode and emit NavigateNext`() = runTest {
        viewModel.onIntent(CreatePasscodeIntent.OnDigitsChanged(persistentListOf(5, 8, 7, 1)))
        advanceUntilIdle()

        viewModel.effect.test {
            viewModel.onIntent(CreatePasscodeIntent.OnDigitsChanged(persistentListOf(5, 8, 7, 1)))
            advanceUntilIdle()

            assertEquals(CreatePasscodeEffect.NavigateNext, awaitItem())
            assertEquals("5871", fakeSecurityRepository.createdPasscode)
            assertEquals(PasscodeSetupStep.CREATE, viewModel.state.value.step)
            assertTrue(viewModel.state.value.digits.isEmpty())
            assertNull(viewModel.state.value.isValid)
        }
    }

    @Test
    fun `API failure clears digits and emits ShowToast error`() = runTest {
        fakeSecurityRepository.shouldFail = true
        viewModel.onIntent(CreatePasscodeIntent.OnDigitsChanged(persistentListOf(5, 8, 7, 1)))
        advanceUntilIdle()

        viewModel.effect.test {
            viewModel.onIntent(CreatePasscodeIntent.OnDigitsChanged(persistentListOf(5, 8, 7, 1)))
            advanceUntilIdle()

            val effect = awaitItem() as CreatePasscodeEffect.ShowToast
            assertTrue(effect.isError)
            assertEquals(false, viewModel.state.value.isValid)
            assertTrue(viewModel.state.value.digits.isEmpty())
        }
    }

    private class FakeSecurityRepository : SecurityRepository {
        var createdPasscode: String? = null
        var shouldFail: Boolean = false

        override suspend fun createPasscode(passcode: String): Result<Unit> {
            return if (shouldFail) {
                Result.failure(RuntimeException("Network error"))
            } else {
                createdPasscode = passcode
                Result.success(Unit)
            }
        }

        override suspend fun changePasscode(oldPasscode: String, newPasscode: String): Result<Unit> =
            Result.success(Unit)

        override suspend fun verifyPasscode(passcode: String): Result<PasscodeVerifyResult> =
            Result.success(PasscodeVerifyResult("tok", 300))

        override suspend fun enrollBiometricKey(publicKeyPem: String, passcode: String): Result<Unit> =
            Result.success(Unit)

        override suspend fun getActiveDevices(): Result<List<ActiveDevice>> = Result.success(emptyList())
        override fun observeHasPasscode(): Flow<Boolean> = flowOf(createdPasscode != null)
    }
}

package com.upper.trading.presentation.features.account.hub

import app.cash.turbine.test
import com.upper.trading.domain.model.ActiveDevice
import com.upper.trading.domain.model.CachedKycDocuments
import com.upper.trading.domain.model.CachedKycSelfie
import com.upper.trading.domain.model.KycIdDocumentType
import com.upper.trading.domain.model.KycPresignedDocumentType
import com.upper.trading.domain.model.KycPresignedUrl
import com.upper.trading.domain.model.KycStatus
import com.upper.trading.domain.model.KycTier
import com.upper.trading.domain.model.OtpChannel
import com.upper.trading.domain.model.PasscodeVerifyResult
import com.upper.trading.domain.model.UpdateProfileParams
import com.upper.trading.domain.model.UserAddress
import com.upper.trading.domain.model.UserProfile
import com.upper.trading.domain.model.UserSecurityFlags
import com.upper.trading.domain.repository.KycRepository
import com.upper.trading.domain.repository.ProfileRepository
import com.upper.trading.domain.repository.SecurityRepository
import com.upper.trading.domain.storage.UserSessionDataStorage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AccountSetupHubViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var profileFlow: MutableStateFlow<UserProfile?>
    private lateinit var passcodeFlow: MutableStateFlow<Boolean>
    private lateinit var kycTierFlow: MutableStateFlow<KycTier>
    private lateinit var linkedCardFlow: MutableStateFlow<Boolean>
    private lateinit var completedContactFlow: MutableStateFlow<Boolean>
    private lateinit var viewModel: AccountSetupHubViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        profileFlow = MutableStateFlow(null)
        passcodeFlow = MutableStateFlow(false)
        kycTierFlow = MutableStateFlow(KycTier.TIER_0_UNVERIFIED)
        linkedCardFlow = MutableStateFlow(false)
        completedContactFlow = MutableStateFlow(false)

        viewModel = AccountSetupHubViewModel(
            profileRepository = FakeProfileRepository(profileFlow),
            securityRepository = FakeSecurityRepository(passcodeFlow),
            kycRepository = FakeKycRepository(kycTierFlow),
            userSessionDataStorage = FakeUserSessionDataStorage(
                linkedCardFlow,
                completedContactFlow
            )
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial state unlocks only step 1 and locks steps 2 to 4`() = runTest {
        advanceUntilIdle()
        val steps = viewModel.state.value.steps
        assertEquals(4, steps.size)
        assertEquals(SetupStepStatus.CURRENT, steps[0].status)
        assertEquals(SetupStepStatus.LOCKED, steps[1].status)
        assertEquals(SetupStepStatus.LOCKED, steps[2].status)
        assertEquals(SetupStepStatus.LOCKED, steps[3].status)
        assertFalse(viewModel.state.value.allCompleted)
    }

    @Test
    fun `completing steps sequentially unlocks next step and enables continue at 4 of 4`() =
        runTest {
            advanceUntilIdle()

            profileFlow.value = UserProfile(
                userId = "u1",
                email = "a@b.com",
                phoneNumber = "+84912345678",
                fullName = "Robert Robson",
                username = "@rob",
                avatarUrl = null,
                dateOfBirth = "2000-01-01",
                address = UserAddress("123 Street", "Paris", "75001", "FR"),
                security = UserSecurityFlags(),
                kycTier = KycTier.TIER_0_UNVERIFIED,
                createdAt = null
            )
            completedContactFlow.value = true
            advanceUntilIdle()
            assertEquals(SetupStepStatus.COMPLETED, viewModel.state.value.steps[0].status)
            assertEquals(SetupStepStatus.CURRENT, viewModel.state.value.steps[1].status)
            assertEquals(1, viewModel.state.value.completedCount)

            passcodeFlow.value = true
            kycTierFlow.value = KycTier.TIER_1_PENDING
            linkedCardFlow.value = true
            advanceUntilIdle()

            assertTrue(viewModel.state.value.allCompleted)
            assertEquals(4, viewModel.state.value.completedCount)
        }

    @Test
    fun `clicking locked step emits ShowLockedToast`() = runTest {
        advanceUntilIdle()
        viewModel.effect.test {
            viewModel.onIntent(AccountSetupHubIntent.OnStepClick(SetupStepType.PASSCODE))
            advanceUntilIdle()
            assertEquals(AccountSetupHubEffect.ShowLockedToast(1), awaitItem())
        }
    }

    @Test
    fun `clicking continue when all completed emits NavigateToWelcome`() = runTest {
        profileFlow.value = UserProfile(
            userId = "u1",
            email = "a@b.com",
            phoneNumber = "+84912345678",
            fullName = "Rob",
            username = "@rob",
            avatarUrl = null,
            dateOfBirth = "2000-05-15",
            address = UserAddress("123", "Paris", "75001", "FR"),
            security = UserSecurityFlags(),
            kycTier = KycTier.TIER_2_VERIFIED,
            createdAt = null
        )
        completedContactFlow.value = true
        passcodeFlow.value = true
        kycTierFlow.value = KycTier.TIER_2_VERIFIED
        linkedCardFlow.value = true
        advanceUntilIdle()

        viewModel.effect.test {
            viewModel.onIntent(AccountSetupHubIntent.OnContinueClick)
            advanceUntilIdle()
            assertEquals(AccountSetupHubEffect.NavigateToWelcome, awaitItem())
        }
    }

    private class FakeProfileRepository(private val flow: Flow<UserProfile?>) : ProfileRepository {
        override suspend fun getProfile(): Result<UserProfile> = error("unused")
        override suspend fun updateProfile(params: UpdateProfileParams): Result<UserProfile> =
            error("unused")

        override suspend fun updateAddress(address: UserAddress): Result<UserProfile> =
            error("unused")

        override fun observeCachedProfile(): Flow<UserProfile?> = flow
    }

    private class FakeSecurityRepository(private val flow: Flow<Boolean>) : SecurityRepository {
        override suspend fun createPasscode(passcode: String): Result<Unit> = Result.success(Unit)
        override suspend fun changePasscode(
            oldPasscode: String,
            newPasscode: String
        ): Result<Unit> = Result.success(Unit)

        override suspend fun verifyPasscode(passcode: String): Result<PasscodeVerifyResult> =
            error("unused")

        override suspend fun enrollBiometricKey(
            publicKeyPem: String,
            passcode: String
        ): Result<Unit> = Result.success(Unit)

        override suspend fun getActiveDevices(): Result<List<ActiveDevice>> =
            Result.success(emptyList())

        override fun observeHasPasscode(): Flow<Boolean> = flow
    }

    private class FakeKycRepository(private val flow: Flow<KycTier>) : KycRepository {
        override suspend fun getKycStatus(): Result<KycStatus> = error("unused")
        override suspend fun createPresignedUrl(
            documentType: KycPresignedDocumentType,
            contentType: String
        ): Result<KycPresignedUrl> = error("unused")

        override suspend fun uploadToPresignedUrl(
            uploadUrl: String,
            documentType: KycPresignedDocumentType,
            fileKey: String,
            imageBytes: ByteArray,
            contentType: String
        ): Result<Unit> = Result.success(Unit)

        override suspend fun submitDocuments(
            idDocumentType: KycIdDocumentType,
            idFrontKey: String,
            idBackKey: String?,
            selfieKey: String
        ): Result<Unit> = Result.success(Unit)

        override fun observeKycTier(): Flow<KycTier> = flow
        override fun observeSavedSelfiePath(): Flow<String> = MutableStateFlow("")
        override suspend fun getCachedSelfie(): CachedKycSelfie? = null
        override suspend fun saveSubmittedDocumentMetadata(
            documentType: KycIdDocumentType,
            signature: String
        ) {
        }

        override suspend fun getCachedDocuments(): CachedKycDocuments? = null
    }

    private class FakeUserSessionDataStorage(
        override val hasLinkedCard: Flow<Boolean>,
        override val hasCompletedContactStep: Flow<Boolean> = MutableStateFlow(false)
    ) : UserSessionDataStorage {
        override val verifiedContactChannel: Flow<OtpChannel?> = MutableStateFlow(null)
        override suspend fun setVerifiedContactChannel(channel: OtpChannel?) {}
        override val accessToken: Flow<String> = MutableStateFlow("")
        override val userId: Flow<String?> = MutableStateFlow(null)
        override suspend fun setAccessToken(token: String) {}
        override suspend fun startSession(accessToken: String, refreshToken: String, userId: String) {}
        override val refreshToken: Flow<String> = MutableStateFlow("")
        override suspend fun setRefreshToken(token: String) {}
        override val isBalanceHidden: Flow<Boolean> = MutableStateFlow(false)
        override suspend fun setBalanceHidden(isHidden: Boolean) {}
        override fun getDeviceId(): String = "dev-1"
        override val isBiometricEnabled: Flow<Boolean> = MutableStateFlow(false)
        override suspend fun setBiometricEnabled(isEnabled: Boolean) {}
        override val hasPasscode: Flow<Boolean> = MutableStateFlow(false)
        override suspend fun setHasPasscode(hasPasscode: Boolean) {}
        override val kycTier: Flow<String> = MutableStateFlow("TIER_0_UNVERIFIED")
        override suspend fun setKycTier(kycTier: String) {}
        override val kycSelfieLocalPath: Flow<String> = MutableStateFlow("")
        override suspend fun setKycSelfieLocalPath(path: String) {}
        override val kycSelfieFileKey: Flow<String> = MutableStateFlow("")
        override suspend fun setKycSelfieFileKey(fileKey: String) {}
        override val kycDocumentType: Flow<String> = MutableStateFlow("")
        override suspend fun setKycDocumentType(documentType: String) {}
        override val kycIdFrontLocalPath: Flow<String> = MutableStateFlow("")
        override suspend fun setKycIdFrontLocalPath(path: String) {}
        override val kycIdFrontFileKey: Flow<String> = MutableStateFlow("")
        override suspend fun setKycIdFrontFileKey(fileKey: String) {}
        override val kycIdBackLocalPath: Flow<String> = MutableStateFlow("")
        override suspend fun setKycIdBackLocalPath(path: String) {}
        override val kycIdBackFileKey: Flow<String> = MutableStateFlow("")
        override suspend fun setKycIdBackFileKey(fileKey: String) {}
        override val kycSubmittedSignature: Flow<String> = MutableStateFlow("")
        override suspend fun setKycSubmittedSignature(signature: String) {}
        override val cachedProfileJson: Flow<String> = MutableStateFlow("")
        override suspend fun setCachedProfileJson(profileJson: String) {}
        override suspend fun setHasLinkedCard(hasCard: Boolean) {}
        override suspend fun setHasCompletedContactStep(completed: Boolean) {}
        override suspend fun clearSession() {}
    }
}

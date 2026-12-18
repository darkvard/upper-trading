package com.upper.trading.presentation.navigation

import androidx.navigation3.runtime.NavKey
import com.upper.trading.domain.model.KycIdDocumentType
import com.upper.trading.presentation.features.auth.signin.AuthInputMode
import kotlinx.serialization.Serializable

@Serializable
sealed interface AppNavKey : NavKey

/** Identifies destinations whose background should extend behind the status bar. */
internal fun AppNavKey.drawsBehindStatusBar(): Boolean = when (this) {
    SplashNavKey,
    is KycNavKey.FaceDetector,
    is KycNavKey.SelfieCamera,
    is KycNavKey.DocumentScan,
    is KycNavKey.DocumentCamera -> true

    else -> false
}

@Serializable
data object SplashNavKey : AppNavKey

@Serializable
sealed interface OnboardingNavKey : AppNavKey {
    @Serializable
    data object Intro : OnboardingNavKey
    @Serializable
    data object Theme : OnboardingNavKey
    @Serializable
    data object Registration : OnboardingNavKey
}

@Serializable
enum class OtpFlowType {
    SIGN_IN,
    ONBOARDING,
    FORGOT_PASSWORD,
    ACCOUNT_CONTACT,
    ADD_CARD
}

@Serializable
sealed interface AuthNavKey : AppNavKey {

    @Serializable
    data class SignIn(
        val isSignUp: Boolean = false,
        val showProgressBar: Boolean = true,
        val isSkipTransitionAnimation: Boolean = true,
    ) : AuthNavKey

    @Serializable
    data class Otp(
        val inputMode: AuthInputMode = AuthInputMode.EMAIL,
        val email: String = "",
        val phoneNumber: String = "",
        val dialCode: Int = 0,
        val flowType: OtpFlowType = OtpFlowType.ONBOARDING,
        val cardId: String = "",
        val isStandalone: Boolean = true,
        val autoSendOtp: Boolean = false,
        val isSkipTransitionAnimation: Boolean = true
    ) : AuthNavKey

    @Serializable
    data class ForgotPassword(
        val isFromSignIn: Boolean = true,
        val showProgressBar: Boolean = true,
        val isSkipTransitionAnimation: Boolean = true
    ) : AuthNavKey

    @Serializable
    data class CreatePassword(
        val actionToken: String = "",
        val showProgressBar: Boolean = true,
        val isSkipTransitionAnimation: Boolean = true
    ) : AuthNavKey
}

@Serializable
sealed interface ProfileNavKey : AppNavKey {
    @Serializable
    data object SetupHub : ProfileNavKey
    @Serializable
    data class AccountSetup(val isStandalone: Boolean = false) : ProfileNavKey
    @Serializable
    data class AccountAddress(val isStandalone: Boolean = false) : ProfileNavKey
    @Serializable
    data class AccountContact(val isStandalone: Boolean = false) : ProfileNavKey
    @Serializable
    data object Welcome : ProfileNavKey
}

@Serializable
sealed interface KycNavKey : AppNavKey {
    @Serializable
    data class FaceDetector(val isStandalone: Boolean = false) : KycNavKey
    @Serializable
    data class SelfieCamera(val isStandalone: Boolean = false) : KycNavKey
    @Serializable
    data class DocumentScan(
        val isStandalone: Boolean = false,
        val selfieKey: String = ""
    ) : KycNavKey
    @Serializable
    data class DocumentCamera(
        val isStandalone: Boolean = false,
        val documentType: KycIdDocumentType = KycIdDocumentType.NATIONAL_ID,
        val selfieKey: String = "",
        val forceNewScan: Boolean = false
    ) : KycNavKey
    @Serializable
    data class Processing(val isStandalone: Boolean = false) : KycNavKey
}

@Serializable
sealed interface SecurityNavKey : AppNavKey {
    @Serializable
    data class CreatePasscode(val isStandalone: Boolean = false) : SecurityNavKey
    @Serializable
    data class AddEmail(val isStandalone: Boolean = true) : SecurityNavKey
    @Serializable
    data class VerifyEmailOtp(val email: String) : SecurityNavKey
    @Serializable
    data class AddPhone(val isStandalone: Boolean = true) : SecurityNavKey
    @Serializable
    data class VerifyPhoneOtp(val phone: String) : SecurityNavKey
}

@Serializable
sealed interface CardNavKey : AppNavKey {
    @Serializable
    data class AddCard(val isStandalone: Boolean = false) : CardNavKey
    @Serializable
    data class List(
        val isStandalone: Boolean = false,
        val addedCardId: String? = null
    ) : CardNavKey
}

@Serializable
sealed interface MainNavKey : AppNavKey {
    @Serializable
    data object Shell : MainNavKey

    @Serializable
    data class MarketDetail(
        val symbolId: String = "",
        val symbol: String,
        val isFavorite: Boolean = false,
    ) : MainNavKey

    @Serializable
    data class TradingTerminal(
        val symbol: String,
    ) : MainNavKey
}

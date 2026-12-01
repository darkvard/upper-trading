package com.upper.trading.presentation.features.auth.signin

import androidx.annotation.StringRes
import androidx.biometric.BiometricPrompt
import androidx.compose.runtime.Immutable
import com.upper.trading.R
import com.upper.trading.core.utils.UiText
import com.upper.trading.domain.model.Country
import com.upper.trading.domain.model.CountryPickerData
import com.upper.trading.domain.model.OtpChannel
import com.upper.trading.presentation.base.UiEffect
import com.upper.trading.presentation.base.UiIntent
import com.upper.trading.presentation.base.UiState
import com.upper.trading.presentation.navigation.AuthNavKey
import com.upper.trading.presentation.navigation.OtpFlowType

enum class AuthTab(@param:StringRes val titleRes: Int) {
    SIGN_IN(R.string.sign_in),
    SIGN_UP(R.string.sign_up)
}

enum class AuthInputMode(@param:StringRes val titleRes: Int) {
    EMAIL(R.string.email),
    PHONE(R.string.phone_number);

    fun getOtpChannel(): OtpChannel = when (this) {
        EMAIL -> OtpChannel.Email
        PHONE -> OtpChannel.Sms
    }

    /** Formats the OTP/auth destination consistently across Auth screens. */
    fun formatDestination(
        email: String,
        dialCode: Int,
        phoneNumber: String
    ): String = when (this) {
        EMAIL -> email.trim()
        PHONE -> {
            val trimmed = phoneNumber.trim()
            if (trimmed.startsWith("+") || dialCode <= 0) trimmed else "+$dialCode $trimmed"
        }
    }
}

/** Extracts digits from a dial code string (e.g. "+84" -> 84), falling back to 0 when invalid. */
fun String.toDialCodeIntOrDefault(): Int =
    filter { it.isDigit() }.toIntOrNull() ?: 0

@Immutable
data class SignInFormState(
    val inputMode: AuthInputMode = AuthInputMode.EMAIL,
    val email: String = "",
    val phoneNumber: String = "",
    val country: Country = Country(),
    val isShowCountryBottomSheet: Boolean = false,
    val password: String = "",
    val isPasswordHidden: Boolean = true,
    val hasSubmitted: Boolean = false,
    val emailError: UiText? = null,
    val phoneError: UiText? = null,
    val passwordError: UiText? = null,
) {
    fun toOtpNavKey(flowType: OtpFlowType = OtpFlowType.ONBOARDING): AuthNavKey.Otp = AuthNavKey.Otp(
        inputMode = inputMode,
        email = email,
        phoneNumber = phoneNumber,
        dialCode = country.dialCode.toDialCodeIntOrDefault(),
        flowType = flowType
    )
}

@Immutable
data class SignUpFormState(
    val inputMode: AuthInputMode = AuthInputMode.EMAIL,
    val email: String = "",
    val phoneNumber: String = "",
    val country: Country = Country(),
    val isShowCountryBottomSheet: Boolean = false,
    val password: String = "",
    val confirmPassword: String = "",
    val isPasswordHidden: Boolean = true,
    val isConfirmPasswordHidden: Boolean = true,
    val isAgreeTerms: Boolean = false,
    val hasSubmitted: Boolean = false,
    val emailError: UiText? = null,
    val phoneError: UiText? = null,
    val passwordError: UiText? = null,
    val confirmPasswordError: UiText? = null,
) {
    fun toOtpNavKey(flowType: OtpFlowType = OtpFlowType.ONBOARDING): AuthNavKey.Otp = AuthNavKey.Otp(
        inputMode = inputMode,
        email = email,
        phoneNumber = phoneNumber,
        dialCode = country.dialCode.toDialCodeIntOrDefault(),
        flowType = flowType
    )
}

@Immutable
data class AuthSignInState(
    val authTab: AuthTab = AuthTab.SIGN_IN,
    val isLoading: Boolean = false,
    val isBiometricAvailable: Boolean = false,
    val showBiometricEnrollDialog: Boolean = false,
    val generalError: UiText? = null,
    val countryPicker: CountryPickerData = CountryPickerData(),
    val signInForm: SignInFormState = SignInFormState(),
    val signUpForm: SignUpFormState = SignUpFormState(),
    val isShowProgressBar: Boolean = false
) : UiState {

    companion object {
        fun from(isSignUp: Boolean, isFromOnboarding: Boolean): AuthSignInState {
            return AuthSignInState().copy(
                authTab = if (isSignUp) AuthTab.SIGN_UP else AuthTab.SIGN_IN,
                isShowProgressBar = isFromOnboarding
            )
        }
    }

    val isCurrentFormOpenCountryBottomSheet: Boolean
        get() = if (authTab == AuthTab.SIGN_IN) {
            signInForm.isShowCountryBottomSheet
        } else {
            signUpForm.isShowCountryBottomSheet
        }

    val currentCountrySelected: Country
        get() = if (authTab == AuthTab.SIGN_IN) {
            signInForm.country
        } else {
            signUpForm.country
        }
}

sealed interface AuthSignInIntent : UiIntent {
    // Tab and mode switching
    data class ChangeTab(val tab: AuthTab) : AuthSignInIntent
    data class ChangeInputMode(val mode: AuthInputMode) : AuthSignInIntent

    // Form text changes
    data class OnEmailChanged(val email: String) : AuthSignInIntent
    data class OnPhoneChanged(val phone: String) : AuthSignInIntent
    data class SelectedCountry(val country: Country) : AuthSignInIntent
    data class OnPasswordChanged(val password: String) : AuthSignInIntent
    data class OnConfirmPasswordChanged(val confirmPassword: String) : AuthSignInIntent

    data class OnSearchCountry(val query: String) : AuthSignInIntent

    // Form actions
    data object TogglePasswordVisibility : AuthSignInIntent
    data object ToggleConfirmPasswordVisibility : AuthSignInIntent
    data class ToggleAgreeTerms(val isChecked: Boolean) : AuthSignInIntent
    data object ToggleCountryBottomSheetVisibility : AuthSignInIntent

    // Submission actions
    data object Submit : AuthSignInIntent
    data object SignInWithGoogle : AuthSignInIntent
    data class OnGoogleSignInSuccess(val idToken: String) : AuthSignInIntent
    data class OnGoogleSignInFailed(val error: UiText) : AuthSignInIntent
    data object SignInWithApple : AuthSignInIntent
    data class OnAppleSignInSuccess(val idToken: String) : AuthSignInIntent
    data class OnAppleSignInFailed(val error: UiText) : AuthSignInIntent
    data object SignInWithBiometric : AuthSignInIntent
    data class OnBiometricSuccess(val signatureString: String, val challengeNonce: String) : AuthSignInIntent

    data class OnBiometricFailed(val errorMessage: UiText) : AuthSignInIntent
    data object DismissBiometricEnrollDialog : AuthSignInIntent
    data object ConfirmBiometricEnrollment : AuthSignInIntent
    data object CheckBiometricOnResume : AuthSignInIntent
    data object ForgotPasswordClick : AuthSignInIntent

    // Navigation triggers
    data object BackClick : AuthSignInIntent
    data object CloseClick : AuthSignInIntent
}


sealed interface AuthSignInEffect : UiEffect {
    data class NavigateOTPScreen(val otpKey: AuthNavKey.Otp) : AuthSignInEffect
    data object NavigateCreatedSuccessScreen : AuthSignInEffect
    data object NavigateHome : AuthSignInEffect
    data object NavigateForgotPassword : AuthSignInEffect
    data object NavigateBack : AuthSignInEffect

    // System interactions
    data class ShowToast(val message: UiText, val isError: Boolean = false) : AuthSignInEffect
    data class LaunchBiometricPrompt(
        val cryptoObject: BiometricPrompt.CryptoObject,
        val challengeNonce: String
    ) : AuthSignInEffect

    data object NavigateToBiometricEnrollment : AuthSignInEffect
    data object LaunchGoogleSignIn : AuthSignInEffect
    data object LaunchAppleSignIn : AuthSignInEffect
}

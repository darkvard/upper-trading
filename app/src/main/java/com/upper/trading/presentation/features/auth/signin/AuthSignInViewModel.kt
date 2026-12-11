package com.upper.trading.presentation.features.auth.signin

import androidx.lifecycle.viewModelScope
import com.upper.trading.R
import com.upper.trading.core.biometric.BiometricAuthManager
import com.upper.trading.core.biometric.BiometricStatus
import com.upper.trading.core.utils.UiText
import com.upper.trading.domain.model.SignInCredentials
import com.upper.trading.domain.model.SignUpCredentials
import com.upper.trading.domain.repository.AuthRepository
import com.upper.trading.domain.usecase.auth.SignInUseCase
import com.upper.trading.domain.usecase.auth.SignUpUseCase
import com.upper.trading.domain.usecase.country.GetCountryUseCase
import com.upper.trading.domain.usecase.country.SearchCountryUseCase
import com.upper.trading.domain.validator.UserCredentialValidator
import com.upper.trading.presentation.base.BaseViewModel
import com.upper.trading.presentation.features.auth.signin.AuthSignInEffect.ShowToast
import com.upper.trading.presentation.navigation.OtpFlowType
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.collections.immutable.toPersistentMap
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

private const val IS_SIGN_UP_QUALIFIER = "IS_SIGN_UP_QUALIFIER"
private const val IS_FROM_ONBOARDING_QUALIFIER = "IS_FROM_ONBOARDING_QUALIFIER"

@HiltViewModel(assistedFactory = AuthSignInViewModel.Factory::class)
class AuthSignInViewModel @AssistedInject constructor(
    @Assisted(IS_SIGN_UP_QUALIFIER) private val isSignUp: Boolean,
    @Assisted(IS_FROM_ONBOARDING_QUALIFIER) private val fromOnboarding: Boolean,
    private val validator: UserCredentialValidator,
    private val signInUseCase: SignInUseCase,
    private val signUpUseCase: SignUpUseCase,
    private val authRepository: AuthRepository,
    private val biometricAuthManager: BiometricAuthManager,
    private val getCountryUseCase: GetCountryUseCase,
    private val searchCountryUseCase: SearchCountryUseCase
) : BaseViewModel<AuthSignInState, AuthSignInIntent, AuthSignInEffect>(
    initialState = AuthSignInState.from(isSignUp, fromOnboarding)
) {
    @AssistedFactory
    interface Factory {
        fun create(
            @Assisted(IS_SIGN_UP_QUALIFIER) isSignUp: Boolean,
            @Assisted(IS_FROM_ONBOARDING_QUALIFIER) fromOnboarding: Boolean
        ): AuthSignInViewModel
    }

    private var emailValidationJob: Job? = null
    private var phoneValidationJob: Job? = null
    private var passwordValidationJob: Job? = null
    private var confirmPasswordValidationJob: Job? = null

    companion object {
        private const val TYPING_DEBOUNCE_MS = 300L
    }

    private var isAwaitingEnrollment: Boolean = false

    init {
        setupInitialCountries()
        checkBiometricAvailability()
    }

    private fun checkBiometricAvailability() {
        val canAuth = biometricAuthManager.canAuthenticate()
        setState { copy(isBiometricAvailable = canAuth) }
    }

    private fun setupInitialCountries() {
        viewModelScope.launch {
            val countryData = getCountryUseCase()
            setState {
                copy(
                    countryPicker = countryData.pickerData,
                    signInForm = signInForm.copy(country = countryData.defaultCountry),
                    signUpForm = signUpForm.copy(country = countryData.defaultCountry)
                )
            }
        }
    }

    override fun onIntent(intent: AuthSignInIntent) {
        when (intent) {
            is AuthSignInIntent.ChangeTab -> {
                cancelAllValidationJobs()
                val fromTab = currentState.authTab
                val toTab = intent.tab
                if (fromTab == toTab) return

                setState {
                    copy(
                        authTab = toTab,
                        generalError = null,
                        signInForm = signInForm.copy(hasSubmitted = false),
                        signUpForm = signUpForm.copy(hasSubmitted = false)
                    )
                }
            }

            is AuthSignInIntent.ChangeInputMode -> {
                cancelJobs(emailValidationJob, phoneValidationJob)
                setState {
                    if (authTab == AuthTab.SIGN_IN) {
                        copy(
                            signInForm = signInForm.copy(
                                inputMode = intent.mode,
                                emailError = null,
                                phoneError = null
                            ),
                            generalError = null
                        )
                    } else {
                        copy(
                            signUpForm = signUpForm.copy(
                                inputMode = intent.mode,
                                emailError = null,
                                phoneError = null
                            ),
                            generalError = null
                        )
                    }
                }
            }

            is AuthSignInIntent.OnEmailChanged -> {
                val isSignIn = currentState.authTab == AuthTab.SIGN_IN
                val hasSubmitted =
                    if (isSignIn) currentState.signInForm.hasSubmitted else currentState.signUpForm.hasSubmitted
                if (isSignIn) {
                    setState { copy(signInForm = signInForm.copy(email = intent.email)) }
                } else {
                    setState { copy(signUpForm = signUpForm.copy(email = intent.email)) }
                }
                emailValidationJob = emailValidationJob.launchDebounced(TYPING_DEBOUNCE_MS) {
                    val result = validator.validateEmail(intent.email, isSubmit = hasSubmitted)
                    setState {
                        if (authTab == AuthTab.SIGN_IN) {
                            copy(signInForm = signInForm.copy(emailError = result.errorMessage))
                        } else {
                            copy(signUpForm = signUpForm.copy(emailError = result.errorMessage))
                        }
                    }
                }
            }

            is AuthSignInIntent.OnPhoneChanged -> {
                val isSignIn = currentState.authTab == AuthTab.SIGN_IN
                val hasSubmitted =
                    if (isSignIn) currentState.signInForm.hasSubmitted else currentState.signUpForm.hasSubmitted
                if (isSignIn) {
                    setState { copy(signInForm = signInForm.copy(phoneNumber = intent.phone)) }
                } else {
                    setState { copy(signUpForm = signUpForm.copy(phoneNumber = intent.phone)) }
                }
                phoneValidationJob = phoneValidationJob.launchDebounced(TYPING_DEBOUNCE_MS) {
                    val result = validator.validatePhone(intent.phone, isSubmit = hasSubmitted)
                    setState {
                        if (authTab == AuthTab.SIGN_IN) {
                            copy(signInForm = signInForm.copy(phoneError = result.errorMessage))
                        } else {
                            copy(signUpForm = signUpForm.copy(phoneError = result.errorMessage))
                        }
                    }
                }
            }

            is AuthSignInIntent.OnPasswordChanged -> {
                if (currentState.authTab == AuthTab.SIGN_IN) {
                    val hasSubmitted = currentState.signInForm.hasSubmitted
                    setState { copy(signInForm = signInForm.copy(password = intent.password)) }
                    passwordValidationJob =
                        passwordValidationJob.launchDebounced(TYPING_DEBOUNCE_MS) {
                            val result =
                                validator.validatePassword(intent.password, isSubmit = hasSubmitted)
                            setState { copy(signInForm = signInForm.copy(passwordError = result.errorMessage)) }
                        }
                } else {
                    val hasSubmitted = currentState.signUpForm.hasSubmitted
                    setState { copy(signUpForm = signUpForm.copy(password = intent.password)) }
                    passwordValidationJob =
                        passwordValidationJob.launchDebounced(TYPING_DEBOUNCE_MS) {
                            val result =
                                validator.validatePassword(intent.password, isSubmit = hasSubmitted)
                            setState { copy(signUpForm = signUpForm.copy(passwordError = result.errorMessage)) }
                        }
                    // Re-validate confirm password if it was already filled or if form was submitted
                    val confirmPassword = currentState.signUpForm.confirmPassword
                    if (confirmPassword.isNotEmpty() || hasSubmitted) {
                        confirmPasswordValidationJob =
                            confirmPasswordValidationJob.launchDebounced(TYPING_DEBOUNCE_MS) {
                                val result = validator.validateConfirmPassword(
                                    password = intent.password,
                                    confirmPassword = confirmPassword,
                                    isSubmit = hasSubmitted
                                )
                                setState { copy(signUpForm = signUpForm.copy(confirmPasswordError = result.errorMessage)) }
                            }
                    }
                }
            }

            is AuthSignInIntent.OnConfirmPasswordChanged -> {
                val hasSubmitted = currentState.signUpForm.hasSubmitted
                setState { copy(signUpForm = signUpForm.copy(confirmPassword = intent.confirmPassword)) }
                confirmPasswordValidationJob =
                    confirmPasswordValidationJob.launchDebounced(TYPING_DEBOUNCE_MS) {
                        val result = validator.validateConfirmPassword(
                            password = currentState.signUpForm.password,
                            confirmPassword = intent.confirmPassword,
                            isSubmit = hasSubmitted
                        )
                        setState { copy(signUpForm = signUpForm.copy(confirmPasswordError = result.errorMessage)) }
                    }
            }

            AuthSignInIntent.TogglePasswordVisibility -> {
                setState {
                    if (authTab == AuthTab.SIGN_IN) {
                        copy(signInForm = signInForm.copy(isPasswordHidden = !signInForm.isPasswordHidden))
                    } else {
                        copy(signUpForm = signUpForm.copy(isPasswordHidden = !signUpForm.isPasswordHidden))
                    }
                }
            }

            AuthSignInIntent.ToggleConfirmPasswordVisibility -> {
                setState {
                    copy(signUpForm = signUpForm.copy(isConfirmPasswordHidden = !signUpForm.isConfirmPasswordHidden))
                }
            }

            is AuthSignInIntent.OnSearchCountry -> {
                viewModelScope.launch {
                    val filtered = searchCountryUseCase(intent.query)
                    setState {
                        copy(countryPicker = countryPicker.copy(groupedCountries = filtered.toPersistentMap()))
                    }
                }
            }

            is AuthSignInIntent.SelectedCountry -> {
                setState {
                    if (authTab == AuthTab.SIGN_IN) {
                        copy(signInForm = signInForm.copy(country = intent.country))
                    } else {
                        copy(signUpForm = signUpForm.copy(country = intent.country))
                    }
                }
            }

            AuthSignInIntent.ToggleCountryBottomSheetVisibility -> {
                val nextVisible = !currentState.isCurrentFormOpenCountryBottomSheet
                setState {
                    if (authTab == AuthTab.SIGN_IN) {
                        copy(signInForm = signInForm.copy(isShowCountryBottomSheet = nextVisible))
                    } else {
                        copy(signUpForm = signUpForm.copy(isShowCountryBottomSheet = nextVisible))
                    }
                }
                if (!nextVisible) {
                    viewModelScope.launch {
                        val reset = searchCountryUseCase("")
                        setState {
                            copy(countryPicker = countryPicker.copy(groupedCountries = reset.toPersistentMap()))
                        }
                    }
                }
            }

            is AuthSignInIntent.ToggleAgreeTerms -> {
                setState {
                    copy(
                        signUpForm = signUpForm.copy(isAgreeTerms = intent.isChecked),
                        generalError = null
                    )
                }
            }

            AuthSignInIntent.BackClick -> {
                sendEffect(AuthSignInEffect.NavigateBack)
            }

            AuthSignInIntent.CloseClick -> {
                sendEffect(AuthSignInEffect.NavigateHome)
            }

            AuthSignInIntent.ForgotPasswordClick -> {
                sendEffect(AuthSignInEffect.NavigateForgotPassword)
            }

            AuthSignInIntent.Submit -> {
                cancelAllValidationJobs()
                val state = currentState
                when (state.authTab) {
                    AuthTab.SIGN_IN -> handleSignIn(state.signInForm)
                    AuthTab.SIGN_UP -> handleSignUp(state.signUpForm)
                }
            }

            AuthSignInIntent.SignInWithGoogle -> {
                sendEffect(AuthSignInEffect.LaunchGoogleSignIn)
            }

            is AuthSignInIntent.OnGoogleSignInSuccess -> {
                handleGoogleSignIn(intent.idToken)
            }

            is AuthSignInIntent.OnGoogleSignInFailed -> {
                setState { copy(isLoading = false, generalError = intent.error) }
                sendEffect(ShowToast(intent.error, isError = true))
            }

            AuthSignInIntent.SignInWithApple -> {
                sendEffect(AuthSignInEffect.LaunchAppleSignIn)
            }

            is AuthSignInIntent.OnAppleSignInSuccess -> {
                handleAppleSignIn(intent.idToken)
            }

            is AuthSignInIntent.OnAppleSignInFailed -> {
                setState { copy(isLoading = false, generalError = intent.error) }
                sendEffect(ShowToast(intent.error, isError = true))
            }

            AuthSignInIntent.SignInWithBiometric -> {
                when (biometricAuthManager.getBiometricStatus()) {
                    BiometricStatus.READY -> {
                        handleBiometricInitiation()
                    }

                    BiometricStatus.NOT_ENROLLED -> {
                        setState { copy(showBiometricEnrollDialog = true) }
                    }

                    BiometricStatus.NO_HARDWARE,
                    BiometricStatus.HARDWARE_UNAVAILABLE -> {
                        val error = UiText.StringResource(R.string.error_biometric_no_hardware)
                        sendEffect(ShowToast(error, isError = true))
                    }

                    BiometricStatus.SECURITY_UPDATE_REQUIRED -> {
                        val error = UiText.StringResource(R.string.error_biometric_security_update)
                        sendEffect(ShowToast(error, isError = true))
                    }
                }
            }

            AuthSignInIntent.DismissBiometricEnrollDialog -> {
                setState { copy(showBiometricEnrollDialog = false) }
            }

            AuthSignInIntent.ConfirmBiometricEnrollment -> {
                setState { copy(showBiometricEnrollDialog = false) }
                isAwaitingEnrollment = true
                sendEffect(AuthSignInEffect.NavigateToBiometricEnrollment)
            }

            AuthSignInIntent.CheckBiometricOnResume -> {
                if (isAwaitingEnrollment) {
                    if (biometricAuthManager.getBiometricStatus() == BiometricStatus.READY) {
                        isAwaitingEnrollment = false
                        handleBiometricInitiation()
                    }
                }
            }

            is AuthSignInIntent.OnBiometricSuccess -> {
                handleBiometricLogin(
                    signatureString = intent.signatureString,
                    challengeNonce = intent.challengeNonce
                )
            }

            is AuthSignInIntent.OnBiometricFailed -> {
                setState { copy(isLoading = false, generalError = intent.errorMessage) }
                sendEffect(ShowToast(intent.errorMessage, isError = true))
            }
        }
    }

    private fun cancelAllValidationJobs() {
        cancelJobs(
            emailValidationJob,
            phoneValidationJob,
            passwordValidationJob,
            confirmPasswordValidationJob
        )
    }

    private fun handleSignIn(form: SignInFormState) {
        val validation = validator.validateSignIn(
            isEmailMode = form.inputMode == AuthInputMode.EMAIL,
            email = form.email,
            phone = form.phoneNumber,
            password = form.password
        )
        if (validation.hasError) {
            setState {
                copy(
                    signInForm = signInForm.copy(
                        hasSubmitted = true,
                        emailError = validation.emailError,
                        phoneError = validation.phoneError,
                        passwordError = validation.passwordError
                    )
                )
            }
            return
        }

        viewModelScope.launch {
            setState {
                copy(
                    isLoading = true,
                    generalError = null,
                    signInForm = signInForm.copy(
                        emailError = null,
                        phoneError = null,
                        passwordError = null
                    )
                )
            }
            signInUseCase(form.toCredentials())
                .onSuccess {
                    setState { copy(isLoading = false) }
                    sendEffect(
                        AuthSignInEffect.ShowToast(
                            UiText.StringResource(R.string.msg_sign_in_success),
                            isError = false
                        )
                    )
                    if (fromOnboarding) {
                        sendEffect(
                            AuthSignInEffect.NavigateOTPScreen(
                                form.toOtpNavKey(flowType = OtpFlowType.ONBOARDING)
                            )
                        )
                    } else {
                        sendEffect(AuthSignInEffect.NavigateHome)
                    }
                }
                .onFailure { error ->
                    val errorMsg = UiText.DynamicString(error.message ?: "Sign in failed")
                    setState {
                        copy(
                            isLoading = false,
                            generalError = errorMsg
                        )
                    }
                    sendEffect(ShowToast(message = errorMsg, isError = true))
                }
        }
    }

    private fun handleGoogleSignIn(idToken: String) {
        viewModelScope.launch {
            setState { copy(isLoading = true, generalError = null) }
            signInUseCase(SignInCredentials.Google(idToken))
                .onSuccess {
                    setState { copy(isLoading = false) }
                    sendEffect(
                        ShowToast(
                            UiText.StringResource(R.string.msg_sign_in_success),
                            isError = false
                        )
                    )
                    sendEffect(AuthSignInEffect.NavigateHome)
                }
                .onFailure { error ->
                    val errorMsg = UiText.DynamicString(error.message ?: "Google Sign In failed")
                    setState {
                        copy(
                            isLoading = false,
                            generalError = errorMsg
                        )
                    }
                    sendEffect(ShowToast(message = errorMsg, isError = true))
                }
        }
    }

    private fun handleAppleSignIn(idToken: String) {
        viewModelScope.launch {
            setState { copy(isLoading = true, generalError = null) }
            signInUseCase(SignInCredentials.Apple(idToken))
                .onSuccess {
                    setState { copy(isLoading = false) }
                    sendEffect(
                        ShowToast(
                            UiText.StringResource(R.string.msg_sign_in_success),
                            isError = false
                        )
                    )
                    sendEffect(AuthSignInEffect.NavigateHome)
                }
                .onFailure { error ->
                    val errorMsg = UiText.DynamicString(error.message ?: "Apple Sign In failed")
                    setState {
                        copy(
                            isLoading = false,
                            generalError = errorMsg
                        )
                    }
                    sendEffect(ShowToast(message = errorMsg, isError = true))
                }
        }
    }

    private fun handleBiometricInitiation() {
        viewModelScope.launch {
            setState { copy(isLoading = true, generalError = null) }
            authRepository.getBiometricChallenge()
                .onSuccess { nonce ->
                    val cryptoObject = biometricAuthManager.createCryptoObject()
                    if (cryptoObject != null) {
                        setState { copy(isLoading = false) }
                        sendEffect(AuthSignInEffect.LaunchBiometricPrompt(cryptoObject, nonce))
                    } else {
                        val error = UiText.StringResource(R.string.error_biometric_init_failed)
                        setState { copy(isLoading = false, generalError = error) }
                        sendEffect(ShowToast(error, isError = true))
                    }
                }
                .onFailure { error ->
                    val errorMsg =
                        UiText.DynamicString(error.message ?: "Failed to get biometric challenge")
                    setState { copy(isLoading = false, generalError = errorMsg) }
                    sendEffect(ShowToast(errorMsg, isError = true))
                }
        }
    }

    private fun handleBiometricLogin(signatureString: String, challengeNonce: String) {
        viewModelScope.launch {
            setState { copy(isLoading = true, generalError = null) }
            val credentials = SignInCredentials.Biometric(
                challengeNonce = challengeNonce,
                signature = signatureString
            )
            signInUseCase(credentials)
                .onSuccess {
                    setState { copy(isLoading = false) }
                    sendEffect(
                        ShowToast(
                            UiText.StringResource(R.string.msg_sign_in_success),
                            isError = false
                        )
                    )
                    sendEffect(AuthSignInEffect.NavigateHome)
                }
                .onFailure { error ->
                    val errorMsg = UiText.DynamicString(error.message ?: "Biometric sign-in failed")
                    setState { copy(isLoading = false, generalError = errorMsg) }
                    sendEffect(ShowToast(errorMsg, isError = true))
                }
        }
    }

    private fun handleSignUp(form: SignUpFormState) {
        val validation = validator.validateSignUp(
            isEmailMode = form.inputMode == AuthInputMode.EMAIL,
            email = form.email,
            phone = form.phoneNumber,
            password = form.password,
            confirmPassword = form.confirmPassword,
            isAgreeTerms = form.isAgreeTerms
        )
        if (validation.hasError) {
            validation.termsError?.let { sendEffect(ShowToast(it, isError = true)) }
            setState {
                copy(
                    signUpForm = signUpForm.copy(
                        hasSubmitted = true,
                        emailError = validation.emailError,
                        phoneError = validation.phoneError,
                        passwordError = validation.passwordError,
                        confirmPasswordError = validation.confirmPasswordError
                    )
                )
            }
            return
        }

        viewModelScope.launch {
            setState {
                copy(
                    isLoading = true,
                    generalError = null,
                    signUpForm = signUpForm.copy(
                        emailError = null,
                        phoneError = null,
                        passwordError = null,
                        confirmPasswordError = null
                    )
                )
            }
            signUpUseCase(form.toCredentials())
                .onSuccess {
                    val isEmail = form.inputMode == AuthInputMode.EMAIL
                    setState {
                        copy(
                            isLoading = false,
                            // If signed up with email: switch tab to Sign In and autofill registered email
                            authTab = if (isEmail) AuthTab.SIGN_IN else authTab,
                            signInForm = signInForm.copy(
                                inputMode = form.inputMode,
                                email = form.email,
                                phoneNumber = form.phoneNumber,
                                country = form.country,
                                emailError = null,
                                phoneError = null,
                                passwordError = null
                            )
                        )
                    }
                    sendEffect(
                        ShowToast(
                            UiText.StringResource(R.string.msg_sign_up_success),
                            isError = false
                        )
                    )
                    if (!isEmail) {
                        // Phone sign up requires OTP verification (account is pending OTP)
                        sendEffect(
                            AuthSignInEffect.NavigateOTPScreen(
                                form.toOtpNavKey(
                                    flowType = if (fromOnboarding) OtpFlowType.ONBOARDING else OtpFlowType.SIGN_IN
                                )
                            )
                        )
                    }
                }
                .onFailure { error ->
                    val errorMsg = UiText.DynamicString(error.message ?: "Sign up failed")
                    setState {
                        copy(
                            isLoading = false,
                            generalError = errorMsg
                        )
                    }
                    sendEffect(ShowToast(message = errorMsg, isError = true))
                }
        }
    }

    private fun SignInFormState.toCredentials(): SignInCredentials {
        return if (inputMode == AuthInputMode.EMAIL) {
            SignInCredentials.Email(email = email.trim(), password = password)
        } else {
            SignInCredentials.Phone(
                countryDialCode = country.code,
                phone = phoneNumber.trim(),
                password = password
            )
        }
    }

    private fun SignUpFormState.toCredentials(): SignUpCredentials {
        return if (inputMode == AuthInputMode.EMAIL) {
            SignUpCredentials.Email(email = email.trim(), password = password)
        } else {
            SignUpCredentials.Phone(
                countryDialCode = country.code,
                phone = phoneNumber.trim(),
                password = password
            )
        }
    }
}

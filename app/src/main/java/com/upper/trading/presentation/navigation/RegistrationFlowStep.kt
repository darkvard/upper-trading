package com.upper.trading.presentation.navigation

import com.upper.trading.presentation.components.layout.ProgressBarState

enum class RegistrationFlowStep(val step: Float, val total: Float = 3f) {
    SIGN_UP(1f),
    OTP(2f),
    WELCOME(3f);

    fun toProgressBarState() = ProgressBarState(current = step, total = total)
}

enum class ForgotPasswordFlowStep(val step: Float, val total: Float = 3f) {
    FORGOT_PASSWORD(1f),
    OTP(2f),
    CREATE_PASSWORD(3f);

    fun toProgressBarState() = ProgressBarState(current = step, total = total)
}

enum class OnboardingSetupFlowStep(val step: Float, val total: Float = 9f) {
    ACCOUNT_PERSONAL(1f),
    ACCOUNT_ADDRESS(2f),
    PASSCODE_CREATE(3f),
    PASSCODE_CONFIRM(4f),
    KYC_SELFIE(5f),
    KYC_DOCUMENT(6f),
    KYC_PROCESSING(7f),
    CARD_INFO(8f),
    CARD_VERIFY(9f);

    fun toProgressBarState() = ProgressBarState(current = step, total = total)
}

enum class StandalonePasscodeFlowStep(val step: Float, val total: Float = 2f) {
    CREATE(1f),
    CONFIRM(2f);

    fun toProgressBarState() = ProgressBarState(current = step, total = total)
}

enum class StandaloneAccountSetupFlowStep(val step: Float, val total: Float = 2f) {
    PERSONAL_INFO(1f),
    HOME_ADDRESS(2f);

    fun toProgressBarState() = ProgressBarState(current = step, total = total)
}

enum class VerifyEmailFlowStep(val step: Float, val total: Float = 2f) {
    EMAIL(1f),
    OTP(2f);

    fun toProgressBarState() = ProgressBarState(current = step, total = total)
}

enum class VerifyPhoneFlowStep(val step: Float, val total: Float = 2f) {
    PHONE(1f),
    OTP(2f);

    fun toProgressBarState() = ProgressBarState(current = step, total = total)
}

enum class StandaloneKycFlowStep(val step: Float, val total: Float = 3f) {
    SELFIE(1f),
    DOCUMENT(2f),
    PROCESSING(3f);

    fun toProgressBarState() = ProgressBarState(current = step, total = total)
}

enum class StandaloneCardFlowStep(val step: Float, val total: Float = 2f) {
    CARD_INFO(1f),
    CARD_VERIFY(2f);

    fun toProgressBarState() = ProgressBarState(current = step, total = total)
}

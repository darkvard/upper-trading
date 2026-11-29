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

enum class OnboardingSetupFlowStep(val step: Float, val total: Float = 10f) {
    ACCOUNT_PERSONAL(1f),
    ACCOUNT_ADDRESS(2f),
    ACCOUNT_COUNTRY(3f),
    PASSCODE_CREATE(4f),
    PASSCODE_CONFIRM(5f),
    KYC_SELFIE(6f),
    KYC_DOCUMENT(7f),
    KYC_PROCESSING(8f),
    CARD_INFO(9f),
    CARD_VERIFY(10f);

    fun toProgressBarState() = ProgressBarState(current = step, total = total)
}

enum class StandalonePasscodeFlowStep(val step: Float, val total: Float = 2f) {
    CREATE(1f),
    CONFIRM(2f);

    fun toProgressBarState() = ProgressBarState(current = step, total = total)
}

enum class StandaloneAccountSetupFlowStep(val step: Float, val total: Float = 3f) {
    PERSONAL_INFO(1f),
    HOME_ADDRESS(2f),
    COUNTRY(3f);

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

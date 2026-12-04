package com.upper.trading.presentation.navigation

import com.upper.trading.presentation.components.layout.ProgressBarState

enum class SignInFlowStep(val step: Float, val total: Float = 2f) {
    SIGN_IN(1f),
    OTP(2f);

    fun toProgressBarState() = ProgressBarState(current = step, total = total)
}

enum class RegistrationFlowStep(val step: Float, val total: Float = 4f) {
    SIGN_UP(1f),
    OTP(2f),
    SETUP_HUB(3f),
    WELCOME(4f);

    fun toProgressBarState() = ProgressBarState(current = step, total = total)
}

enum class ForgotPasswordFlowStep(val step: Float, val total: Float = 3f) {
    FORGOT_PASSWORD(1f),
    OTP(2f),
    CREATE_PASSWORD(3f);

    fun toProgressBarState() = ProgressBarState(current = step, total = total)
}

enum class StandalonePasscodeFlowStep(val step: Float, val total: Float = 2f) {
    CREATE(1f),
    CONFIRM(2f);

    fun toProgressBarState() = ProgressBarState(current = step, total = total)
}

enum class StandaloneAccountSetupFlowStep(val step: Float, val total: Float = 4f) {
    PERSONAL_INFO(1f),
    HOME_ADDRESS(2f),
    CONTACT_INFO(3f),
    CONTACT_OTP(4f);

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

enum class StandaloneKycFlowStep(val step: Float, val total: Float = 4f) {
    FACE_DETECTOR(1f),
    SELFIE_CAMERA(2f),
    DOCUMENT(3f),
    DOCUMENT_CAMERA(4f);

    fun toProgressBarState() = ProgressBarState(current = step, total = total)
}

enum class StandaloneCardFlowStep(val step: Float, val total: Float = 3f) {
    CARD_INFO(1f),
    CARD_VERIFY(2f),
    CARD_LIST(3f);

    fun toProgressBarState() = ProgressBarState(current = step, total = total)
}

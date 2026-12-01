package com.upper.trading.presentation.features.card.add

import androidx.lifecycle.viewModelScope
import com.upper.trading.R
import com.upper.trading.core.utils.UiText
import com.upper.trading.domain.model.AddCardParams
import com.upper.trading.domain.model.CardBrand
import com.upper.trading.domain.model.CardType
import com.upper.trading.domain.repository.CardRepository
import com.upper.trading.domain.usecase.card.AddCardUseCase
import com.upper.trading.domain.usecase.card.CheckDuplicateCardUseCase
import com.upper.trading.domain.usecase.card.GetCardBrandsUseCase
import com.upper.trading.domain.usecase.card.SearchCardBrandsUseCase
import com.upper.trading.domain.usecase.profile.GetProfileUseCase
import com.upper.trading.domain.validator.CardValidator
import com.upper.trading.presentation.base.BaseViewModel
import com.upper.trading.presentation.features.auth.signin.AuthInputMode
import com.upper.trading.presentation.navigation.AuthNavKey
import com.upper.trading.presentation.navigation.OtpFlowType
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.collections.immutable.toImmutableMap
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AddCardViewModel @Inject constructor(
    private val getCardBrandsUseCase: GetCardBrandsUseCase,
    private val searchCardBrandsUseCase: SearchCardBrandsUseCase,
    private val checkDuplicateCardUseCase: CheckDuplicateCardUseCase,
    private val addCardUseCase: AddCardUseCase,
    private val getProfileUseCase: GetProfileUseCase,
    private val cardRepository: CardRepository,
    private val cardValidator: CardValidator
) : BaseViewModel<AddCardState, AddCardIntent, AddCardEffect>(AddCardState()) {

    init {
        loadInitialData()
    }

    private fun loadInitialData() {
        viewModelScope.launch {
            setState { copy(isInitialLoading = true) }
            val selectionData = getCardBrandsUseCase()
            setState {
                copy(
                    cardSelection = selectionData,
                    isCvvValid = selectionData.defaultCard.type.isCvvOptional,
                    isInitialLoading = false
                )
            }
        }
    }

    override fun onIntent(intent: AddCardIntent) {
        when (intent) {
            AddCardIntent.ToggleCardBrandBottomSheet -> toggleBrandBottomSheet()
            is AddCardIntent.SelectedCardBrand -> onBrandSelected(intent.brand)
            is AddCardIntent.OnSearchCardBrand -> onSearchBrand(intent.query)
            is AddCardIntent.OnCardNumberChanged -> onCardNumberChanged(intent.input)
            is AddCardIntent.OnNameOfCardChanged -> onNameChanged(intent.input)
            is AddCardIntent.OnExpChanged -> onExpChanged(intent.input)
            is AddCardIntent.OnCVVChanged -> onCvvChanged(intent.input)
            AddCardIntent.Submit -> submitCard()
        }
    }

    private fun toggleBrandBottomSheet() {
        val nextVisible = !currentState.isShowCardBrandBottomSheet
        setState {
            copy(
                isShowCardBrandBottomSheet = nextVisible,
                isCardBrandsLoading = nextVisible && cardSelection.pickerData.groupedCards.isEmpty()
            )
        }
        if (!nextVisible) {
            onSearchBrand("")
        }
    }

    private fun onBrandSelected(brand: CardBrand) {
        val digits = currentState.cardNumber.filter { it.isDigit() }.take(brand.type.maxPanLength)
        val formattedNumber = cardValidator.formatCardNumber(digits, brand.type)
        val cvvDigits = currentState.cvv.filter { it.isDigit() }.take(brand.type.cvvLength)

        val numberValidation = cardValidator.validateCardNumber(
            rawNumber = formattedNumber,
            cardType = brand.type,
            isSubmit = currentState.hasSubmitted
        )
        val cvvValidation = cardValidator.validateCvv(
            rawCvv = cvvDigits,
            cardType = brand.type,
            isSubmit = currentState.hasSubmitted
        )

        setState {
            copy(
                cardSelection = cardSelection.copy(defaultCard = brand),
                isManualBrandSelected = true,
                isShowCardBrandBottomSheet = false,
                cardNumber = formattedNumber,
                cvv = cvvDigits,
                isCardNumberValid = numberValidation.successful,
                errorCardNumber = if (formattedNumber.isEmpty() && !hasSubmitted) null else numberValidation.errorMessage,
                isCvvValid = cvvValidation.successful,
                errorCvv = if (cvvDigits.isEmpty() && !hasSubmitted) null else cvvValidation.errorMessage
            )
        }
    }

    private fun onSearchBrand(query: String) {
        viewModelScope.launch {
            val grouped = searchCardBrandsUseCase(query).toImmutableMap()
            setState {
                copy(
                    cardSelection = cardSelection.copy(
                        pickerData = cardSelection.pickerData.copy(groupedCards = grouped)
                    ),
                    isCardBrandsLoading = false
                )
            }
        }
    }

    private fun onCardNumberChanged(rawInput: String) {
        val rawDigits = rawInput.filter { it.isDigit() }
        val resolvedBrand = if (!currentState.isManualBrandSelected) {
            val detected = cardValidator.detectCardType(rawDigits)
            cardRepository.getCardBrandByType(detected)
        } else {
            currentState.selectedBrand
        }

        val limitedDigits = rawDigits.take(resolvedBrand.type.maxPanLength)
        val formattedNumber = cardValidator.formatCardNumber(limitedDigits, resolvedBrand.type)
        val cvvDigits = currentState.cvv.filter { it.isDigit() }.take(resolvedBrand.type.cvvLength)

        val numberValidation = cardValidator.validateCardNumber(
            rawNumber = formattedNumber,
            cardType = resolvedBrand.type,
            isSubmit = currentState.hasSubmitted
        )
        val cvvValidation = cardValidator.validateCvv(
            rawCvv = cvvDigits,
            cardType = resolvedBrand.type,
            isSubmit = currentState.hasSubmitted
        )

        setState {
            copy(
                cardSelection = cardSelection.copy(defaultCard = resolvedBrand),
                cardNumber = formattedNumber,
                cvv = cvvDigits,
                isCardNumberValid = numberValidation.successful,
                errorCardNumber = numberValidation.errorMessage,
                isCvvValid = cvvValidation.successful,
                errorCvv = if (cvvDigits.isEmpty() && !hasSubmitted) null else cvvValidation.errorMessage
            )
        }
    }

    private fun onNameChanged(rawName: String) {
        val validation = cardValidator.validateNameOnCard(rawName, isSubmit = currentState.hasSubmitted)
        setState {
            copy(
                name = rawName,
                isNameValid = validation.successful,
                errorName = validation.errorMessage
            )
        }
    }

    private fun onExpChanged(rawExp: String) {
        val prevExp = currentState.exp
        val isDeletingTrailingSlash =
            prevExp.length == 3 && prevExp.endsWith("/") && rawExp.length == 2 && !rawExp.contains("/")
        val digits = if (isDeletingTrailingSlash) {
            rawExp.filter { it.isDigit() }.dropLast(1)
        } else {
            rawExp.filter { it.isDigit() }.take(4)
        }
        val formatted = cardValidator.formatExpiry(
            digits = digits,
            appendTrailingSlashAtTwo = !isDeletingTrailingSlash
        )
        val validation = cardValidator.validateExpiry(formatted, isSubmit = currentState.hasSubmitted)
        setState {
            copy(
                exp = formatted,
                isExpValid = validation.successful,
                errorExp = validation.errorMessage
            )
        }
    }

    private fun onCvvChanged(rawCvv: String) {
        val cardType = currentState.selectedBrand.type
        val digits = rawCvv.filter { it.isDigit() }.take(cardType.cvvLength)
        val validation = cardValidator.validateCvv(
            rawCvv = digits,
            cardType = cardType,
            isSubmit = currentState.hasSubmitted
        )
        setState {
            copy(
                cvv = digits,
                isCvvValid = validation.successful,
                errorCvv = validation.errorMessage
            )
        }
    }

    private fun submitCard() {
        val state = currentState
        if (state.isLoading) return

        val cardType = state.selectedBrand.type
        val numRes = cardValidator.validateCardNumber(state.cardNumber, cardType, isSubmit = true)
        val nameRes = cardValidator.validateNameOnCard(state.name, isSubmit = true)
        val expRes = cardValidator.validateExpiry(state.exp, isSubmit = true)
        val cvvRes = cardValidator.validateCvv(state.cvv, cardType, isSubmit = true)

        setState {
            copy(
                hasSubmitted = true,
                isCardNumberValid = numRes.successful,
                isNameValid = nameRes.successful,
                isExpValid = expRes.successful,
                isCvvValid = cvvRes.successful,
                errorCardNumber = numRes.errorMessage,
                errorName = nameRes.errorMessage,
                errorExp = expRes.errorMessage,
                errorCvv = cvvRes.errorMessage
            )
        }

        val firstError = numRes.errorMessage ?: nameRes.errorMessage ?: expRes.errorMessage ?: cvvRes.errorMessage
        if (firstError != null) {
            sendEffect(AddCardEffect.ShowToast(isSuccess = false, message = firstError))
            return
        }

        viewModelScope.launch {
            setState { copy(isLoading = true) }

            if (checkDuplicateCardUseCase(state.cardNumber)) {
                val duplicateError = UiText.StringResource(R.string.error_duplicate_card)
                setState {
                    copy(
                        isLoading = false,
                        isCardNumberValid = false,
                        errorCardNumber = duplicateError
                    )
                }
                sendEffect(AddCardEffect.ShowToast(isSuccess = false, message = duplicateError))
                return@launch
            }

            val profile = getProfileUseCase.observeCached().firstOrNull()
                ?: getProfileUseCase().getOrNull()
            val phone = profile?.phoneNumber?.trim().orEmpty()
            val email = profile?.email?.trim().orEmpty()

            if (phone.isEmpty() && email.isEmpty()) {
                setState { copy(isLoading = false) }
                sendEffect(
                    AddCardEffect.ShowToast(
                        isSuccess = false,
                        message = UiText.StringResource(R.string.error_missing_contact_for_card_otp)
                    )
                )
                return@launch
            }

            val inputMode = if (phone.isNotEmpty()) AuthInputMode.PHONE else AuthInputMode.EMAIL

            addCardUseCase(
                AddCardParams(
                    cardNumber = state.cardNumber,
                    nameOnCard = state.name,
                    expiryMmYy = state.exp,
                    cvv = state.cvv
                )
            ).fold(
                onSuccess = { cardId ->
                    setState { copy(isLoading = false) }
                    sendEffect(
                        AddCardEffect.NavigateToOtp(
                            AuthNavKey.Otp(
                                inputMode = inputMode,
                                email = email,
                                phoneNumber = phone,
                                dialCode = 0,
                                flowType = OtpFlowType.ADD_CARD,
                                cardId = cardId,
                                autoSendOtp = false
                            )
                        )
                    )
                },
                onFailure = { error ->
                    setState { copy(isLoading = false) }
                    val errorMessage = error.message?.takeIf { it.isNotBlank() }
                        ?.let { UiText.DynamicString(it) }
                        ?: UiText.StringResource(R.string.error_generic)
                    sendEffect(AddCardEffect.ShowToast(isSuccess = false, message = errorMessage))
                }
            )
        }
    }
}

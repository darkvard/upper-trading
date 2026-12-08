package com.upper.trading.presentation.features.onboarding

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.upper.trading.R
import com.upper.trading.core.utils.ObserveAsEvents
import com.upper.trading.core.utils.ThemePreviews
import com.upper.trading.core.utils.TradingPreview
import com.upper.trading.domain.model.IntroSlide
import com.upper.trading.presentation.components.button.AppPrimaryButton
import com.upper.trading.presentation.components.layout.ImageActionLayout
import com.upper.trading.presentation.features.onboarding.components.HorizontalPagerIndicator
import kotlinx.collections.immutable.persistentListOf

@Composable
fun OnboardingIntroRoute(
    onNavigateToRegistration: () -> Unit,
    onNavigateToMainShell: () -> Unit,
    viewModel: OnboardingViewModel = hiltViewModel(
        creationCallback = { factory: OnboardingViewModel.Factory ->
            factory.create(isSystemDarkTheme = false)
        }
    )
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    ObserveAsEvents(viewModel.effect) { effect ->
        when (effect) {
            OnboardingEffect.NavigateOnboardingRegistration -> {
                onNavigateToRegistration()
            }

            OnboardingEffect.NavigateMainShell -> {
                onNavigateToMainShell()
            }

            else -> Unit
        }
    }

    OnboardingIntroScreen(
        state = state,
        onIntent = viewModel::onIntent
    )
}

@Composable
fun OnboardingIntroScreen(
    state: OnboardingState,
    onIntent: (OnboardingIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val currentSlide = state.introSlides.getOrNull(state.currentSlideIndex) ?: return

    ImageActionLayout(
        imagePainter = painterResource(currentSlide.imageRes),
        actionText = stringResource(R.string.skip),
        onActionClick = { onIntent(OnboardingIntent.SkipOnboardingIntro) },
        modifier = modifier
    ) {
        HorizontalPagerIndicator(
            pageCount = state.introSlides.size,
            currentPage = state.currentSlideIndex
        )

        Text(
            text = stringResource(currentSlide.titleRes),
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )

        AppPrimaryButton(
            text = stringResource(R.string.next),
            onClick = {
                if (state.currentSlideIndex < state.introSlides.size - 1) {
                    onIntent(OnboardingIntent.UpdateSlideIntro(state.currentSlideIndex + 1))
                } else {
                    onIntent(OnboardingIntent.CompleteIntro)
                }
            },
            isThrottled = false,
            shape = RoundedCornerShape(OnboardingThemeDefault.TextNextCorner),
            height = OnboardingThemeDefault.TextNextHeight
        )
    }
}

@ThemePreviews
@Composable
fun PreviewOnboardingIntroScreen() {
    val mockSlides = persistentListOf(
        IntroSlide(R.drawable.img_onboarding_trusted, R.string.intro_desc_1),
        IntroSlide(R.drawable.img_onboarding_any_currency, R.string.intro_desc_2),
        IntroSlide(R.drawable.img_onboarding_invest_and_earn, R.string.intro_desc_3)
    )

    TradingPreview {
        OnboardingIntroScreen(
            state = OnboardingState(
                currentSlideIndex = 0,
                introSlides = mockSlides
            ),
            onIntent = {}
        )
    }
}

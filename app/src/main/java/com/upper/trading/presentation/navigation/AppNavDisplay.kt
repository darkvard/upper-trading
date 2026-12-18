package com.upper.trading.presentation.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ExitToApp
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import androidx.navigation3.ui.defaultPredictivePopTransitionSpec
import com.upper.trading.R
import com.upper.trading.core.utils.UiText
import com.upper.trading.core.utils.findActivity
import com.upper.trading.presentation.components.layout.FlowProgressState
import com.upper.trading.presentation.components.layout.LocalFlowProgress
import com.upper.trading.presentation.components.state.LocalAppState
import com.upper.trading.presentation.navigation.graph.authGraph
import com.upper.trading.presentation.navigation.graph.cardGraph
import com.upper.trading.presentation.navigation.graph.mainGraph
import com.upper.trading.presentation.navigation.graph.kycGraph
import com.upper.trading.presentation.navigation.graph.onboardingGraph
import com.upper.trading.presentation.navigation.graph.profileGraph
import com.upper.trading.presentation.navigation.graph.securityGraph
import com.upper.trading.presentation.navigation.graph.splashGraph

@Composable
fun AppNavDisplay(
    navigator: Navigator<AppNavKey> = rememberAppNavigator(startDestination = SplashNavKey)
) {
    val flowProgress = remember { FlowProgressState() }
    val context = LocalContext.current
    val snackbar = LocalAppState.current.snackbar
    val drawBehindStatusBar = navigator.backStack.lastOrNull()?.drawsBehindStatusBar() == true
    var lastBackPressTime by remember { mutableLongStateOf(0L) }

    // Intercept back when at root screen (Double-back to exit)
    BackHandler(enabled = navigator.backStack.size <= 1) {
        val now = System.currentTimeMillis()
        if (now - lastBackPressTime < 2000L) {
            context.findActivity()?.finish()
        } else {
            lastBackPressTime = now
            snackbar.showInfo(
                title = UiText.StringResource(R.string.msg_press_back_again_to_exit),
                icon = Icons.AutoMirrored.Rounded.ExitToApp
            )
        }
    }

    CompositionLocalProvider(LocalFlowProgress provides flowProgress) {
        NavDisplay(
            modifier = Modifier
                .fillMaxSize()
                .then(if (drawBehindStatusBar) Modifier else Modifier.statusBarsPadding()),
            backStack = navigator.backStack,
            onBack = { navigator.pop() },
            entryDecorators = listOf(
                rememberSaveableStateHolderNavEntryDecorator(),
                rememberViewModelStoreNavEntryDecorator()
            ),
            transitionSpec = {
                if (initialState.metadata.isSplash()) {
                    noAnimationContentTransform()
                } else {
                    fadeContentTransform()
                }
            },
            entryProvider = entryProvider {
                splashGraph(navigator)
                onboardingGraph(navigator)
                authGraph(navigator)
                mainGraph(navigator)
                profileGraph(navigator)
                securityGraph(navigator)
                kycGraph(navigator)
                cardGraph(navigator)
            }
        )
    }
}


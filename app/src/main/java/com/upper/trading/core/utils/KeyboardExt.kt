package com.upper.trading.core.utils

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.ime
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private class PendingKeyboardActionRef(var job: Job? = null)

/**
 * Wraps [action] so focus is cleared and the soft keyboard is hidden before navigation proceeds,
 * avoiding lingering IME overlays when popping screens.
 */
@Composable
fun rememberKeyboardSafeAction(
    hideDelayMs: Long = 120L,
    action: () -> Unit
): () -> Unit {
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val density = LocalDensity.current
    val isImeVisible = WindowInsets.ime.getBottom(density) > 0
    val currentIsImeVisible by rememberUpdatedState(isImeVisible)
    val currentAction by rememberUpdatedState(action)
    val scope = rememberCoroutineScope()
    val pendingAction = remember { PendingKeyboardActionRef() }

    return remember(focusManager, keyboardController, scope, hideDelayMs, pendingAction) {
        {
            if (pendingAction.job?.isActive != true) {
                focusManager.clearFocus(force = true)
                keyboardController?.hide()
                if (currentIsImeVisible) {
                    pendingAction.job = scope.launch {
                        delay(hideDelayMs)
                        currentAction()
                    }
                } else {
                    currentAction()
                }
            }
        }
    }
}

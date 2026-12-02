package com.upper.trading.presentation.features.kyc.selfie.components

import android.Manifest
import android.content.Context
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.upper.trading.R
import com.upper.trading.core.utils.UiText
import com.upper.trading.core.utils.findActivity
import com.upper.trading.core.utils.hasCameraPermission
import com.upper.trading.core.utils.openAppSettings
import com.upper.trading.core.utils.shouldShowCameraPermissionRationale
import com.upper.trading.presentation.components.dialog.AppDialogData
import com.upper.trading.presentation.components.dialog.AppDialogHostState
import com.upper.trading.presentation.components.dialog.DialogType
import com.upper.trading.presentation.components.snackbar.AppSnackbarHostState

/**
 * Remembers and manages the 2-phase camera permission flow (rationale/settings dialog
 * followed by system permission prompt) before opening the KYC selfie camera screen.
 */
@Composable
fun rememberSelfieCameraPermissionHandler(
    appDialog: AppDialogHostState,
    snackbar: AppSnackbarHostState,
    onPermissionGranted: () -> Unit
): () -> Unit {
    val context = LocalContext.current
    var hasRequestedPermission by rememberSaveable { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            onPermissionGranted()
        } else {
            hasRequestedPermission = true
            snackbar.showError(
                title = UiText.StringResource(R.string.kyc_camera_permission_error),
                actionLabel = UiText.StringResource(R.string.open_settings),
                retryAction = { context.openAppSettings() }
            )
        }
    }

    val handler = remember(context, appDialog, snackbar, permissionLauncher) {
        SelfieCameraPermissionHandler(
            context = context,
            appDialog = appDialog,
            snackbar = snackbar,
            permissionLauncher = permissionLauncher,
            hasRequestedPermission = { hasRequestedPermission },
            setHasRequestedPermission = { hasRequestedPermission = it }
        )
    }

    return remember(handler, onPermissionGranted) {
        { handler.handlePermission(onPermissionGranted) }
    }
}

private class SelfieCameraPermissionHandler(
    private val context: Context,
    private val appDialog: AppDialogHostState,
    private val snackbar: AppSnackbarHostState,
    private val permissionLauncher: ActivityResultLauncher<String>,
    private val hasRequestedPermission: () -> Boolean,
    private val setHasRequestedPermission: (Boolean) -> Unit
) {
    fun handlePermission(onGranted: () -> Unit) {
        if (context.hasCameraPermission()) {
            onGranted()
            return
        }

        val activity = context.findActivity()
        val isPermanentlyDenied = activity != null &&
            !activity.shouldShowCameraPermissionRationale() &&
            hasRequestedPermission()

        appDialog.show(
            AppDialogData(
                type = DialogType.CONFIRMATION,
                icon = Icons.Rounded.CameraAlt,
                title = UiText.StringResource(R.string.kyc_camera_permission_title),
                description = UiText.StringResource(
                    if (isPermanentlyDenied) {
                        R.string.kyc_camera_permission_denied_desc
                    } else {
                        R.string.kyc_camera_permission_desc
                    }
                ),
                confirmName = UiText.StringResource(
                    if (isPermanentlyDenied) {
                        R.string.open_settings
                    } else {
                        R.string.kyc_allow_camera
                    }
                ),
                dismissName = UiText.StringResource(R.string.cancel),
                onConfirm = {
                    if (isPermanentlyDenied) {
                        context.openAppSettings()
                    } else {
                        setHasRequestedPermission(true)
                        permissionLauncher.launch(Manifest.permission.CAMERA)
                    }
                },
                onDismiss = {
                    snackbar.showError(
                        title = UiText.StringResource(R.string.kyc_camera_permission_error),
                        retryAction = { handlePermission(onGranted) }
                    )
                }
            )
        )
    }
}

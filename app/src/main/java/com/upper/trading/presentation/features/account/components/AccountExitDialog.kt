package com.upper.trading.presentation.features.account.components

import com.upper.trading.R
import com.upper.trading.core.utils.UiText
import com.upper.trading.presentation.components.dialog.AppDialogData
import com.upper.trading.presentation.components.dialog.AppDialogHostState
import com.upper.trading.presentation.components.dialog.DialogType

/**
 * Displays a confirmation dialog before leaving an Account Setup screen so users
 * do not accidentally lose unsaved input.
 */
fun showAccountSetupCancelDialog(
    appDialog: AppDialogHostState,
    onConfirmAction: () -> Unit
) {
    appDialog.show(
        AppDialogData(
            type = DialogType.CONFIRMATION,
            title = UiText.StringResource(R.string.dialog_cancel_account_setup_title),
            description = UiText.StringResource(R.string.dialog_cancel_account_setup_desc),
            confirmName = UiText.StringResource(R.string.dialog_leave),
            dismissName = UiText.StringResource(R.string.dialog_stay),
            onConfirm = {
                appDialog.dismiss()
                onConfirmAction()
            },
            onDismiss = { appDialog.dismiss() }
        )
    )
}

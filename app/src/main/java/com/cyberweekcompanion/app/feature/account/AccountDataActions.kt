package com.cyberweekcompanion.app.feature.account

internal enum class AccountDataAction { CLEAR_NETWORKING, CLEAR_NOTIFICATION_HISTORY, RESET_PREFERENCES }

/** Destructive local-data actions are executable only after the UI confirmation step. */
internal fun confirmedAccountDataAction(action: AccountDataAction, confirmed: Boolean): AccountDataAction? =
    action.takeIf { confirmed }

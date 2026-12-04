package com.cyberweekcompanion.app.feature.account

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AccountDataActionsTest {
    @Test fun localDataActionsDoNothingBeforeConfirmation() {
        AccountDataAction.entries.forEach { action ->
            assertNull(confirmedAccountDataAction(action, confirmed = false))
        }
    }

    @Test fun confirmedActionsResolveIndependently() {
        AccountDataAction.entries.forEach { action ->
            assertEquals(action, confirmedAccountDataAction(action, confirmed = true))
        }
    }
}

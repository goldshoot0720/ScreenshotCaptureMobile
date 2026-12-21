package com.example.screencapture

import org.junit.Assert.*
import org.junit.Test

class CapturePermissionTest {
    @Test fun notificationDismissalWaitsForExplicitRetry() {
        assertEquals(NotificationStep.ASK, notificationStep(false, false, false))
        assertEquals(NotificationStep.RETURN_HOME, notificationStep(false, true, true))
        assertEquals(NotificationStep.REQUEST_CAPTURE, notificationStep(false, true, false))
    }

    @Test fun grantedNotificationAllowsProjectionPrompt() {
        assertEquals(NotificationStep.REQUEST_CAPTURE, notificationStep(true, false, true))
        assertEquals(NotificationStep.REQUEST_CAPTURE, notificationStep(true, false, false))
    }

    @Test fun canceledOrIncompleteProjectionCannotStartCapture() {
        val unexpectedCheck = { error("Cancellation should finish immediately") }
        assertEquals(ProjectionStep.CANCELLED, projectionStep(false, Any(), unexpectedCheck))
        assertEquals(ProjectionStep.CANCELLED, projectionStep(false, null, unexpectedCheck))
        assertEquals(ProjectionStep.CANCELLED, projectionStep(true, null, unexpectedCheck))
    }

    @Test fun overlayRevokedDuringConsentRequiresFreshAuthorization() {
        assertEquals(ProjectionStep.OVERLAY_REQUIRED, projectionStep(true, Any()) { false })
        assertEquals(ProjectionStep.START, projectionStep(true, Any()) { true })
    }

    @Test fun availableAppSettingsDoNotOpenAnotherPage() {
        val attempts = mutableListOf<Boolean>()
        assertTrue(openOverlaySettings { attempts.add(it) })
        assertEquals(listOf(true), attempts)
    }

    @Test fun missingAppSettingsFallBackToSystemList() {
        val attempts = mutableListOf<Boolean>()
        assertTrue(openOverlaySettings {
            attempts.add(it)
            !it
        })
        assertEquals(listOf(true, false), attempts)
    }

    @Test fun unavailableSettingsReturnFailureWithoutLooping() {
        var attempts = 0
        assertFalse(openOverlaySettings {
            attempts++
            false
        })
        assertEquals(2, attempts)
    }
}

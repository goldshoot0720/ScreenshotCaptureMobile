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
}

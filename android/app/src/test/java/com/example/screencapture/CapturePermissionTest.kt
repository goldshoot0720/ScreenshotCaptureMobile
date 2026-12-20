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
        val token = Any()
        assertNull(approvedProjection(false, token))
        assertNull(approvedProjection(false, null))
        assertNull(approvedProjection<Any>(true, null))
        assertSame(token, approvedProjection(true, token))
    }
}

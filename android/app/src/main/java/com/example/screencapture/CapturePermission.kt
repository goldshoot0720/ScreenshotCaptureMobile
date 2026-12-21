package com.example.screencapture

internal enum class NotificationStep { ASK, RETURN_HOME, REQUEST_CAPTURE }

internal fun notificationStep(granted: Boolean, declined: Boolean, fromResult: Boolean) = when {
    granted -> NotificationStep.REQUEST_CAPTURE
    fromResult -> NotificationStep.RETURN_HOME
    declined -> NotificationStep.REQUEST_CAPTURE
    else -> NotificationStep.ASK
}

internal enum class ProjectionStep { CANCELLED, OVERLAY_REQUIRED, START }

internal fun projectionStep(approved: Boolean, data: Any?, overlayAllowed: () -> Boolean) = when {
    !approved || data == null -> ProjectionStep.CANCELLED
    !overlayAllowed() -> ProjectionStep.OVERLAY_REQUIRED
    else -> ProjectionStep.START
}

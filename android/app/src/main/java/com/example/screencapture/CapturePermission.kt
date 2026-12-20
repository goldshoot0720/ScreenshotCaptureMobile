package com.example.screencapture

internal enum class NotificationStep { ASK, RETURN_HOME, REQUEST_CAPTURE }

internal fun notificationStep(granted: Boolean, declined: Boolean, fromResult: Boolean) = when {
    granted -> NotificationStep.REQUEST_CAPTURE
    fromResult -> NotificationStep.RETURN_HOME
    declined -> NotificationStep.REQUEST_CAPTURE
    else -> NotificationStep.ASK
}

internal fun <T : Any> approvedProjection(approved: Boolean, data: T?): T? =
    data.takeIf { approved }

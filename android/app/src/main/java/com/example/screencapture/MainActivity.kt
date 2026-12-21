package com.example.screencapture

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.media.projection.MediaProjectionManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val bars = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        enableEdgeToEdge(statusBarStyle = bars, navigationBarStyle = bars)
        setContent { CaptureHome() }
    }

    @Composable
    private fun CaptureHome() {
        val running by FloatingCaptureService.running.collectAsState()
        var feedback by rememberSaveable { mutableStateOf<String?>(null) }
        val overlayHint = "請在系統設定允許「顯示在其他應用程式上層」，再啟用工具列。"
        val manager = getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
        val projection = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            val data = result.data
            val step = projectionStep(result.resultCode == RESULT_OK, data) { Settings.canDrawOverlays(this) }
            when (step) {
                ProjectionStep.CANCELLED -> feedback = "已取消螢幕擷取授權。準備好時，可再次啟用。"
                ProjectionStep.OVERLAY_REQUIRED -> feedback = overlayHint
                ProjectionStep.START -> ContextCompat.startForegroundService(
                    this, FloatingCaptureService.startIntent(this, result.resultCode, requireNotNull(data))
                )
            }
        }
        var notificationDeclined by rememberSaveable { mutableStateOf(false) }
        val notification = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            notificationDeclined = !granted
            if (notificationStep(granted, notificationDeclined, fromResult = true) == NotificationStep.RETURN_HOME) {
                feedback = "未開啟通知。再次點選啟用可繼續授權，屆時可回首頁停用工具列。"
            } else {
                projection.launch(manager.createScreenCaptureIntent())
            }
        }
        val requestCapture = {
            val granted = Build.VERSION.SDK_INT < 33 ||
                checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
            if (notificationStep(granted, notificationDeclined, fromResult = false) == NotificationStep.ASK) {
                notification.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                projection.launch(manager.createScreenCaptureIntent())
            }
        }
        val overlay = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            if (Settings.canDrawOverlays(this)) requestCapture()
            else feedback = overlayHint
        }
        CaptureScreen(
            running = running,
            feedback = feedback,
            onToggle = {
                feedback = null
                if (running) {
                    startService(FloatingCaptureService.stopIntent(this))
                } else if (Settings.canDrawOverlays(this)) {
                    requestCapture()
                } else {
                    val opened = openOverlaySettings { appSpecific ->
                        val intent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION)
                        if (appSpecific) intent.data = Uri.parse("package:$packageName")
                        try {
                            overlay.launch(intent)
                            true
                        } catch (_: ActivityNotFoundException) {
                            false
                        } catch (_: SecurityException) {
                            false
                        }
                    }
                    if (!opened) {
                        feedback = "無法開啟授權頁面。請到系統設定搜尋「顯示在其他應用程式上層」，允許螢幕擷取後再試。"
                    }
                }
            },
            onOpenFolder = {
                try {
                    startActivity(FloatingCaptureService.folderIntent())
                } catch (_: ActivityNotFoundException) {
                    feedback = "無法開啟資料夾。可在檔案管理員查看 Pictures/Screenshot Capture。"
                }
            }
        )
    }
}

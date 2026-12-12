package com.example

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.hardware.usb.UsbManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.diagnostics.ServiceDiagnosticViewModel
import com.example.ui.ArotipConsoleScreen
import com.example.ui.theme.ArotipServiceTheme

class MainActivity : ComponentActivity() {

  private val viewModel: ServiceDiagnosticViewModel by viewModels {
    ServiceDiagnosticViewModel.Factory(application)
  }

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge(
      statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
      navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
    )

    setContent {
      val uiState by viewModel.uiState.collectAsStateWithLifecycle()

      DisposableEffect(Unit) {
        val receiver =
          object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
              viewModel.refreshUsbDevices(openSheet = false)
            }
          }
        val filter =
          IntentFilter().apply {
            addAction(UsbManager.ACTION_USB_DEVICE_ATTACHED)
            addAction(UsbManager.ACTION_USB_DEVICE_DETACHED)
          }
        ContextCompat.registerReceiver(
          this@MainActivity,
          receiver,
          filter,
          ContextCompat.RECEIVER_NOT_EXPORTED,
        )
        onDispose { unregisterReceiver(receiver) }
      }

      ArotipServiceTheme {
        ArotipConsoleScreen(
          uiState = uiState,
          onOpenDeviceInfo = viewModel::openDeviceInfo,
          onScanUsbDevices = { viewModel.refreshUsbDevices(openSheet = true) },
          onCheckAppleConnectivity = viewModel::checkAppleConnectivity,
          onOpenActivationGuide = viewModel::openActivationGuide,
          onOpenRecoveryGuide = viewModel::openRecoveryGuide,
          onDismissSheet = viewModel::dismissSheet,
          onBuildReport = viewModel::buildCopyableReport,
        )
      }
    }
  }
}

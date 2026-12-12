package com.example.diagnostics

data class HostDeviceInfo(
  val manufacturer: String,
  val brand: String,
  val model: String,
  val device: String,
  val hardware: String,
  val androidVersion: String,
  val sdkInt: Int,
  val securityPatch: String,
  val supportedAbis: String,
)

data class UsbDeviceItem(
  val deviceName: String,
  val vendorId: Int,
  val productId: Int,
  val vendorHex: String,
  val productHex: String,
  val manufacturerName: String?,
  val productName: String?,
  val interfaceCount: Int,
  val deviceClassLabel: String,
  val isAppleVendor: Boolean,
)

sealed interface AppleConnectivityState {
  data object Idle : AppleConnectivityState

  data object Checking : AppleConnectivityState

  data class Reachable(
    val httpCode: Int,
    val latencyMs: Long,
    val targetUrl: String,
  ) : AppleConnectivityState

  data class Unreachable(
    val errorType: String,
    val detail: String,
    val latencyMs: Long,
  ) : AppleConnectivityState
}

enum class DiagnosticSheet {
  DEVICE_INFO,
  USB_DEVICES,
  APPLE_CONNECTIVITY,
  ACTIVATION_GUIDE,
  RECOVERY_GUIDE,
}

data class ServiceConsoleUiState(
  val hostDeviceInfo: HostDeviceInfo,
  val usbDevices: List<UsbDeviceItem> = emptyList(),
  val usbHostSupported: Boolean = true,
  val isScanningUsb: Boolean = false,
  val appleConnectivity: AppleConnectivityState = AppleConnectivityState.Idle,
  val statusMessage: String = "Ready. Connect a device or choose a diagnostic tool.",
  val activeSheet: DiagnosticSheet? = null,
)

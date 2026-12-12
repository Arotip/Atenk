package com.example.diagnostics

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ServiceDiagnosticViewModel(
  private val repository: DiagnosticDataSource,
) : ViewModel() {

  private val _uiState =
    MutableStateFlow(
      ServiceConsoleUiState(
        hostDeviceInfo = repository.readHostDeviceInfo(),
        usbDevices = repository.scanUsbDevices(),
        usbHostSupported = repository.isUsbHostSupported(),
      )
    )
  val uiState: StateFlow<ServiceConsoleUiState> = _uiState.asStateFlow()

  fun openDeviceInfo() {
    val info = repository.readHostDeviceInfo()
    _uiState.update {
      it.copy(
        hostDeviceInfo = info,
        statusMessage = "Loaded host info: ${info.manufacturer} ${info.model} (Android ${info.androidVersion}, SDK ${info.sdkInt}).",
        activeSheet = DiagnosticSheet.DEVICE_INFO,
      )
    }
  }

  fun refreshUsbDevices(openSheet: Boolean = true) {
    _uiState.update {
      it.copy(
        isScanningUsb = true,
        statusMessage = "Scanning USB OTG bus…",
      )
    }
    val devices = repository.scanUsbDevices()
    val hostSupported = repository.isUsbHostSupported()
    val status =
      when {
        !hostSupported -> "USB Host (OTG) feature is not reported by this Android device."
        devices.isEmpty() -> "No USB devices currently visible to Android."
        devices.any { it.isAppleVendor } ->
          "Detected ${devices.size} USB device(s), including an Apple USB interface (VID 0x05AC)."
        else -> "Detected ${devices.size} USB device(s) on the Android host bus."
      }
    _uiState.update {
      it.copy(
        usbDevices = devices,
        usbHostSupported = hostSupported,
        isScanningUsb = false,
        statusMessage = status,
        activeSheet = if (openSheet) DiagnosticSheet.USB_DEVICES else it.activeSheet,
      )
    }
  }

  fun checkAppleConnectivity() {
    _uiState.update {
      it.copy(
        appleConnectivity = AppleConnectivityState.Checking,
        statusMessage = "Checking connection to apple.com…",
        activeSheet = DiagnosticSheet.APPLE_CONNECTIVITY,
      )
    }
    viewModelScope.launch {
      val result = repository.checkAppleConnectivity()
      val message =
        when (result) {
          is AppleConnectivityState.Reachable ->
            "Connection successful. apple.com returned HTTP ${result.httpCode} in ${result.latencyMs} ms."
          is AppleConnectivityState.Unreachable ->
            "Could not reach apple.com (${result.errorType}). Check internet access and try again."
          AppleConnectivityState.Idle,
          AppleConnectivityState.Checking -> "Checking connection to apple.com…"
        }
      _uiState.update {
        it.copy(
          appleConnectivity = result,
          statusMessage = message,
        )
      }
    }
  }

  fun openActivationGuide() {
    _uiState.update {
      it.copy(
        statusMessage = "Opened official Activation Lock recovery checklist.",
        activeSheet = DiagnosticSheet.ACTIVATION_GUIDE,
      )
    }
  }

  fun openRecoveryGuide() {
    _uiState.update {
      it.copy(
        statusMessage = "Opened official iOS update & restore workflow.",
        activeSheet = DiagnosticSheet.RECOVERY_GUIDE,
      )
    }
  }

  fun dismissSheet() {
    _uiState.update { it.copy(activeSheet = null) }
  }

  fun buildCopyableReport(sheet: DiagnosticSheet): String {
    val state = _uiState.value
    return when (sheet) {
      DiagnosticSheet.DEVICE_INFO -> buildString {
        val d = state.hostDeviceInfo
        appendLine("AROTIP DIAGNOSTIC REPORT — HOST DEVICE")
        appendLine("Manufacturer: ${d.manufacturer}")
        appendLine("Brand: ${d.brand}")
        appendLine("Model: ${d.model}")
        appendLine("Device: ${d.device}")
        appendLine("Hardware: ${d.hardware}")
        appendLine("Android Version: ${d.androidVersion}")
        appendLine("SDK Level: ${d.sdkInt}")
        appendLine("Security Patch: ${d.securityPatch}")
        appendLine("ABIs: ${d.supportedAbis}")
      }
      DiagnosticSheet.USB_DEVICES -> buildString {
        appendLine("AROTIP DIAGNOSTIC REPORT — USB OTG SCAN")
        appendLine("USB Host Supported: ${state.usbHostSupported}")
        if (state.usbDevices.isEmpty()) {
          appendLine("No USB devices visible to Android.")
        } else {
          state.usbDevices.forEachIndexed { idx, u ->
            appendLine("[${idx + 1}] ${u.deviceName}")
            appendLine("  Vendor ID: ${u.vendorId} (${u.vendorHex})")
            appendLine("  Product ID: ${u.productId} (${u.productHex})")
            u.manufacturerName?.let { appendLine("  Manufacturer: $it") }
            u.productName?.let { appendLine("  Product: $it") }
            appendLine("  Class: ${u.deviceClassLabel}")
            appendLine("  Interfaces: ${u.interfaceCount}")
          }
        }
      }
      DiagnosticSheet.APPLE_CONNECTIVITY -> buildString {
        appendLine("AROTIP DIAGNOSTIC REPORT — APPLE CONNECTIVITY")
        when (val c = state.appleConnectivity) {
          is AppleConnectivityState.Reachable -> {
            appendLine("Target: ${c.targetUrl}")
            appendLine("Status: Reachable (HTTP ${c.httpCode})")
            appendLine("Latency: ${c.latencyMs} ms")
          }
          is AppleConnectivityState.Unreachable -> {
            appendLine("Status: Unreachable")
            appendLine("Error: ${c.errorType}")
            appendLine("Detail: ${c.detail}")
          }
          else -> appendLine("Status: Pending")
        }
      }
      DiagnosticSheet.ACTIVATION_GUIDE ->
        "Activation Lock Official Options:\n" +
          "1. Enter the Apple Account and password previously used on the device.\n" +
          "2. Use Apple account recovery at https://iforgot.apple.com.\n" +
          "3. For second-hand devices, ask the previous owner to remove it from their account.\n" +
          "4. With valid proof of purchase, contact Apple Support for an Activation Lock support request."
      DiagnosticSheet.RECOVERY_GUIDE ->
        "iOS Recovery Official Process:\n" +
          "1. Back up data first if the device is accessible.\n" +
          "2. Use a Mac (Finder) or Windows PC (Apple Devices app) for supported workflows.\n" +
          "3. Choose Update first when offered to reinstall iOS while attempting to keep data.\n" +
          "4. Restore erases the device and may still require the associated Apple Account."
    }
  }

  class Factory(private val application: Application) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
      return ServiceDiagnosticViewModel(AndroidDiagnosticRepository(application)) as T
    }
  }
}

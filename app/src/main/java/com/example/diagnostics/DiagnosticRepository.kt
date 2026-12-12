package com.example.diagnostics

import android.content.Context
import android.content.pm.PackageManager
import android.hardware.usb.UsbConstants
import android.hardware.usb.UsbDevice
import android.hardware.usb.UsbManager
import android.os.Build
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request

interface DiagnosticDataSource {
  fun readHostDeviceInfo(): HostDeviceInfo

  fun isUsbHostSupported(): Boolean

  fun scanUsbDevices(): List<UsbDeviceItem>

  suspend fun checkAppleConnectivity(): AppleConnectivityState
}

class AndroidDiagnosticRepository(
  private val context: Context,
  private val httpClient: OkHttpClient =
    OkHttpClient.Builder()
      .connectTimeout(7, TimeUnit.SECONDS)
      .readTimeout(7, TimeUnit.SECONDS)
      .followRedirects(true)
      .build(),
) : DiagnosticDataSource {

  override fun readHostDeviceInfo(): HostDeviceInfo {
    val securityPatch =
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
        Build.VERSION.SECURITY_PATCH.ifBlank { "Unknown" }
      } else {
        "N/A"
      }
    return HostDeviceInfo(
      manufacturer = Build.MANUFACTURER.ifBlank { "Unknown" },
      brand = Build.BRAND.ifBlank { "Unknown" },
      model = Build.MODEL.ifBlank { "Unknown" },
      device = Build.DEVICE.ifBlank { "Unknown" },
      hardware = Build.HARDWARE.ifBlank { "Unknown" },
      androidVersion = Build.VERSION.RELEASE.ifBlank { "Unknown" },
      sdkInt = Build.VERSION.SDK_INT,
      securityPatch = securityPatch,
      supportedAbis = Build.SUPPORTED_ABIS.joinToString(", ").ifBlank { "Unknown" },
    )
  }

  override fun isUsbHostSupported(): Boolean =
    context.packageManager.hasSystemFeature(PackageManager.FEATURE_USB_HOST)

  override fun scanUsbDevices(): List<UsbDeviceItem> {
    val manager = context.getSystemService(Context.USB_SERVICE) as? UsbManager ?: return emptyList()
    val devices = manager.deviceList ?: return emptyList()
    return devices.values
      .map { device -> device.toUsbDeviceItem() }
      .sortedBy { it.deviceName }
  }

  override suspend fun checkAppleConnectivity(): AppleConnectivityState =
    withContext(Dispatchers.IO) {
      val targetUrl = "https://www.apple.com/"
      val startNs = System.nanoTime()
      try {
        val request = Request.Builder().url(targetUrl).head().build()
        httpClient.newCall(request).execute().use { response ->
          val elapsedMs = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startNs).coerceAtLeast(1L)
          AppleConnectivityState.Reachable(
            httpCode = response.code,
            latencyMs = elapsedMs,
            targetUrl = targetUrl,
          )
        }
      } catch (e: Exception) {
        val elapsedMs = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startNs).coerceAtLeast(1L)
        AppleConnectivityState.Unreachable(
          errorType = e::class.java.simpleName.ifBlank { "NetworkError" },
          detail = e.localizedMessage ?: "Unable to reach apple.com",
          latencyMs = elapsedMs,
        )
      }
    }

  private fun UsbDevice.toUsbDeviceItem(): UsbDeviceItem {
    val vendorHex = String.format(Locale.US, "0x%04X", vendorId)
    val productHex = String.format(Locale.US, "0x%04X", productId)
    return UsbDeviceItem(
      deviceName = deviceName,
      vendorId = vendorId,
      productId = productId,
      vendorHex = vendorHex,
      productHex = productHex,
      manufacturerName = runCatching { manufacturerName }.getOrNull(),
      productName = runCatching { productName }.getOrNull(),
      interfaceCount = interfaceCount,
      deviceClassLabel = usbClassLabel(deviceClass),
      isAppleVendor = vendorId == APPLE_VENDOR_ID,
    )
  }

  private fun usbClassLabel(deviceClass: Int): String =
    when (deviceClass) {
      UsbConstants.USB_CLASS_PER_INTERFACE -> "Per-Interface"
      UsbConstants.USB_CLASS_COMM -> "Communication"
      UsbConstants.USB_CLASS_HID -> "HID"
      UsbConstants.USB_CLASS_MASS_STORAGE -> "Mass Storage"
      UsbConstants.USB_CLASS_HUB -> "USB Hub"
      UsbConstants.USB_CLASS_VIDEO -> "Video"
      UsbConstants.USB_CLASS_AUDIO -> "Audio"
      UsbConstants.USB_CLASS_VENDOR_SPEC -> "Vendor Specific"
      else -> "Class $deviceClass"
    }

  companion object {
    const val APPLE_VENDOR_ID = 0x05AC // 1452
  }
}

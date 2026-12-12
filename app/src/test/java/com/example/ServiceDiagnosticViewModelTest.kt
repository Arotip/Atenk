package com.example

import com.example.diagnostics.AppleConnectivityState
import com.example.diagnostics.DiagnosticDataSource
import com.example.diagnostics.DiagnosticSheet
import com.example.diagnostics.HostDeviceInfo
import com.example.diagnostics.ServiceDiagnosticViewModel
import com.example.diagnostics.UsbDeviceItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ServiceDiagnosticViewModelTest {

  private val dispatcher = StandardTestDispatcher()

  @Before
  fun setUp() {
    Dispatchers.setMain(dispatcher)
  }

  @After
  fun tearDown() {
    Dispatchers.resetMain()
  }

  private fun fakeDataSource(
    usbDevices: List<UsbDeviceItem> = emptyList(),
    appleResult: AppleConnectivityState =
      AppleConnectivityState.Reachable(httpCode = 200, latencyMs = 42, targetUrl = "https://www.apple.com/"),
  ) =
    object : DiagnosticDataSource {
      override fun readHostDeviceInfo() =
        HostDeviceInfo(
          manufacturer = "Google",
          brand = "google",
          model = "Pixel",
          device = "husky",
          hardware = "husky",
          androidVersion = "15",
          sdkInt = 35,
          securityPatch = "2026-01-01",
          supportedAbis = "arm64-v8a",
        )

      override fun isUsbHostSupported() = true

      override fun scanUsbDevices() = usbDevices

      override suspend fun checkAppleConnectivity() = appleResult
    }

  @Test
  fun `openDeviceInfo updates activeSheet and formats report`() {
    val vm = ServiceDiagnosticViewModel(fakeDataSource())
    vm.openDeviceInfo()
    assertEquals(DiagnosticSheet.DEVICE_INFO, vm.uiState.value.activeSheet)
    val report = vm.buildCopyableReport(DiagnosticSheet.DEVICE_INFO)
    assertTrue(report.contains("Google"))
    assertTrue(report.contains("Pixel"))
    vm.dismissSheet()
    assertNull(vm.uiState.value.activeSheet)
  }

  @Test
  fun `refreshUsbDevices detects Apple vendor ID`() {
    val appleUsb =
      UsbDeviceItem(
        deviceName = "/dev/bus/usb/001/002",
        vendorId = 0x05AC,
        productId = 0x12A8,
        vendorHex = "0x05AC",
        productHex = "0x12A8",
        manufacturerName = "Apple Inc.",
        productName = "iPhone",
        interfaceCount = 3,
        deviceClassLabel = "Per-Interface",
        isAppleVendor = true,
      )
    val vm = ServiceDiagnosticViewModel(fakeDataSource(usbDevices = listOf(appleUsb)))
    vm.refreshUsbDevices(openSheet = true)
    assertEquals(DiagnosticSheet.USB_DEVICES, vm.uiState.value.activeSheet)
    assertTrue(vm.uiState.value.statusMessage.contains("0x05AC"))
  }

  @Test
  fun `checkAppleConnectivity updates state to reachable`() = runTest {
    val vm = ServiceDiagnosticViewModel(fakeDataSource())
    vm.checkAppleConnectivity()
    advanceUntilIdle()
    val apple = vm.uiState.value.appleConnectivity
    assertTrue(apple is AppleConnectivityState.Reachable)
    assertEquals(200, (apple as AppleConnectivityState.Reachable).httpCode)
  }
}

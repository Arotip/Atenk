package com.example.ui

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.Usb
import androidx.compose.material.icons.filled.UsbOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.diagnostics.AppleConnectivityState
import com.example.diagnostics.DiagnosticSheet
import com.example.diagnostics.HostDeviceInfo
import com.example.diagnostics.ServiceConsoleUiState
import com.example.diagnostics.UsbDeviceItem
import com.example.ui.theme.ArotipAmber
import com.example.ui.theme.ArotipAmberContainer
import com.example.ui.theme.ArotipAmberOutline
import com.example.ui.theme.ArotipBlue
import com.example.ui.theme.ArotipBlueBright
import com.example.ui.theme.ArotipBlueContainer
import com.example.ui.theme.ArotipGreen
import com.example.ui.theme.ArotipGreenContainer
import com.example.ui.theme.ArotipOutline
import com.example.ui.theme.ArotipRed
import com.example.ui.theme.ArotipRedContainer
import com.example.ui.theme.ArotipSurface
import com.example.ui.theme.ArotipSurfaceContainer
import com.example.ui.theme.ArotipSurfaceContainerHigh
import com.example.ui.theme.JetBrainsMonoFontFamily

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArotipDetailSheet(
  sheet: DiagnosticSheet,
  uiState: ServiceConsoleUiState,
  onDismiss: () -> Unit,
  onRefreshUsb: () -> Unit,
  onRetryAppleCheck: () -> Unit,
  onBuildReport: (DiagnosticSheet) -> String,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  val context = LocalContext.current
  val clipboardManager = LocalClipboardManager.current
  val copiedMessage = stringResource(R.string.copied_toast)

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = ArotipSurface,
    contentColor = MaterialTheme.colorScheme.onSurface,
    dragHandle = null,
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .navigationBarsPadding()
          .padding(horizontal = 20.dp, vertical = 18.dp)
          .verticalScroll(rememberScrollState()),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      SheetHeader(
        sheet = sheet,
        onDismiss = onDismiss,
      )

      HorizontalDivider(color = ArotipOutline.copy(alpha = 0.5f))

      when (sheet) {
        DiagnosticSheet.DEVICE_INFO -> DeviceInfoContent(uiState.hostDeviceInfo)
        DiagnosticSheet.USB_DEVICES ->
          UsbDevicesContent(
            usbHostSupported = uiState.usbHostSupported,
            devices = uiState.usbDevices,
          )
        DiagnosticSheet.APPLE_CONNECTIVITY ->
          AppleConnectivityContent(uiState.appleConnectivity)
        DiagnosticSheet.ACTIVATION_GUIDE ->
          ActivationGuideContent(
            onOpenUrl = { url ->
              runCatching {
                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
              }
            }
          )
        DiagnosticSheet.RECOVERY_GUIDE ->
          RecoveryGuideContent(
            onOpenUrl = { url ->
              runCatching {
                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
              }
            }
          )
      }

      Row(
        modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        OutlinedButton(
          onClick = {
            clipboardManager.setText(AnnotatedString(onBuildReport(sheet)))
            Toast.makeText(context, copiedMessage, Toast.LENGTH_SHORT).show()
          },
          modifier = Modifier.weight(1f).height(48.dp).testTag("sheet_copy_button"),
          border = BorderStroke(1.dp, ArotipOutline),
          colors = ButtonDefaults.outlinedButtonColors(contentColor = ArotipBlueBright),
        ) {
          Icon(
            imageVector = Icons.Filled.ContentCopy,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(text = stringResource(R.string.button_copy_report))
        }

        when (sheet) {
          DiagnosticSheet.USB_DEVICES -> {
            Button(
              onClick = onRefreshUsb,
              modifier = Modifier.weight(1f).height(48.dp).testTag("sheet_refresh_usb_button"),
              colors = ButtonDefaults.buttonColors(containerColor = ArotipBlue),
            ) {
              Icon(
                imageVector = Icons.Filled.Refresh,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(text = stringResource(R.string.button_refresh))
            }
          }
          DiagnosticSheet.APPLE_CONNECTIVITY -> {
            Button(
              onClick = onRetryAppleCheck,
              enabled = uiState.appleConnectivity !is AppleConnectivityState.Checking,
              modifier = Modifier.weight(1f).height(48.dp).testTag("sheet_retry_apple_button"),
              colors = ButtonDefaults.buttonColors(containerColor = ArotipBlue),
            ) {
              Icon(
                imageVector = Icons.Filled.Refresh,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(text = stringResource(R.string.button_refresh))
            }
          }
          else -> {
            Button(
              onClick = onDismiss,
              modifier = Modifier.weight(1f).height(48.dp).testTag("sheet_close_button"),
              colors = ButtonDefaults.buttonColors(containerColor = ArotipBlue),
            ) {
              Text(text = stringResource(R.string.button_close))
            }
          }
        }
      }
    }
  }
}

@Composable
private fun SheetHeader(
  sheet: DiagnosticSheet,
  onDismiss: () -> Unit,
) {
  val (icon, title, subtitle) =
    when (sheet) {
      DiagnosticSheet.DEVICE_INFO ->
        Triple(Icons.Filled.PhoneAndroid, "Device Information", "Android Host Hardware & OS")
      DiagnosticSheet.USB_DEVICES ->
        Triple(Icons.Filled.Usb, "USB Device Detection", "USB OTG Host Bus Enumeration")
      DiagnosticSheet.APPLE_CONNECTIVITY ->
        Triple(Icons.Filled.Public, "Apple Service Connectivity", "HTTPS Reachability Check")
      DiagnosticSheet.ACTIVATION_GUIDE ->
        Triple(Icons.Filled.Security, "Activation Lock", "Official Apple Recovery Options")
      DiagnosticSheet.RECOVERY_GUIDE ->
        Triple(Icons.Filled.SystemUpdate, "iOS Recovery", "Official Update & Restore Workflow")
    }

  Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Surface(
      shape = RoundedCornerShape(12.dp),
      color = ArotipBlueContainer,
      modifier = Modifier.size(44.dp),
    ) {
      Box(contentAlignment = Alignment.Center) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = ArotipBlueBright,
          modifier = Modifier.size(22.dp),
        )
      }
    }
    Spacer(modifier = Modifier.width(12.dp))
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
    IconButton(
      onClick = onDismiss,
      modifier = Modifier.size(48.dp).testTag("sheet_dismiss_icon_button"),
    ) {
      Icon(
        imageVector = Icons.Filled.Close,
        contentDescription = stringResource(R.string.button_close),
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@Composable
private fun DeviceInfoContent(info: HostDeviceInfo) {
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = ArotipSurfaceContainer,
    border = BorderStroke(1.dp, ArotipOutline.copy(alpha = 0.7f)),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      KeyValueRow("Manufacturer", info.manufacturer)
      KeyValueRow("Brand", info.brand)
      KeyValueRow("Model", info.model)
      KeyValueRow("Device", info.device)
      KeyValueRow("Hardware", info.hardware)
      KeyValueRow("Android Version", info.androidVersion)
      KeyValueRow("SDK Level", "API ${info.sdkInt}")
      KeyValueRow("Security Patch", info.securityPatch)
      KeyValueRow("ABIs", info.supportedAbis)
    }
  }

  InfoCallout(
    text = "This describes the Android phone running this app, not a connected iPhone.",
    tint = ArotipBlueBright,
    container = ArotipBlueContainer.copy(alpha = 0.6f),
    border = ArotipBlue.copy(alpha = 0.4f),
  )
}

@Composable
private fun UsbDevicesContent(
  usbHostSupported: Boolean,
  devices: List<UsbDeviceItem>,
) {
  Surface(
    shape = RoundedCornerShape(12.dp),
    color = if (usbHostSupported) ArotipGreenContainer else ArotipAmberContainer,
    border =
      BorderStroke(
        1.dp,
        if (usbHostSupported) ArotipGreen.copy(alpha = 0.4f) else ArotipAmberOutline,
      ),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Icon(
        imageVector = if (usbHostSupported) Icons.Filled.CheckCircle else Icons.Filled.Info,
        contentDescription = null,
        tint = if (usbHostSupported) ArotipGreen else ArotipAmber,
        modifier = Modifier.size(18.dp),
      )
      Spacer(modifier = Modifier.width(10.dp))
      Text(
        text =
          if (usbHostSupported) {
            "USB Host (OTG) API is supported on this Android host."
          } else {
            "USB Host (OTG) feature is not reported by this Android host."
          },
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurface,
      )
    }
  }

  if (devices.isEmpty()) {
    Surface(
      shape = RoundedCornerShape(16.dp),
      color = ArotipSurfaceContainer,
      border = BorderStroke(1.dp, ArotipOutline.copy(alpha = 0.7f)),
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Icon(
          imageVector = Icons.Filled.UsbOff,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.size(34.dp),
        )
        Text(
          text = "No USB devices visible to Android",
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text =
            "Use a data-capable cable and an OTG adapter if supported. Some iPhone service interfaces are not exposed to Android.",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  } else {
    devices.forEach { device ->
      Surface(
        shape = RoundedCornerShape(16.dp),
        color = ArotipSurfaceContainer,
        border =
          BorderStroke(
            1.dp,
            if (device.isAppleVendor) ArotipBlue.copy(alpha = 0.7f) else ArotipOutline,
          ),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(14.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text(
              text = device.productName ?: device.deviceName,
              style = MaterialTheme.typography.titleSmall,
              color = MaterialTheme.colorScheme.onSurface,
              modifier = Modifier.weight(1f),
            )
            if (device.isAppleVendor) {
              Surface(
                shape = RoundedCornerShape(6.dp),
                color = ArotipBlueContainer,
              ) {
                Text(
                  text = "APPLE VID",
                  style = MaterialTheme.typography.labelSmall,
                  color = ArotipBlueBright,
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                )
              }
            }
          }
          KeyValueRow("Device Path", device.deviceName)
          KeyValueRow("Vendor ID", "${device.vendorId} (${device.vendorHex})")
          KeyValueRow("Product ID", "${device.productId} (${device.productHex})")
          device.manufacturerName?.let { KeyValueRow("Manufacturer", it) }
          KeyValueRow("USB Class", device.deviceClassLabel)
          KeyValueRow("Interfaces", device.interfaceCount.toString())
        }
      }
    }
  }
}

@Composable
private fun AppleConnectivityContent(state: AppleConnectivityState) {
  when (state) {
    AppleConnectivityState.Idle,
    AppleConnectivityState.Checking -> {
      Surface(
        shape = RoundedCornerShape(16.dp),
        color = ArotipSurfaceContainer,
        border = BorderStroke(1.dp, ArotipOutline),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(20.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          CircularProgressIndicator(
            modifier = Modifier.size(26.dp),
            strokeWidth = 2.5.dp,
            color = ArotipBlue,
          )
          Column {
            Text(
              text = "Testing HTTPS reachability…",
              style = MaterialTheme.typography.titleSmall,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = "Sending HEAD request to https://www.apple.com/",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    }
    is AppleConnectivityState.Reachable -> {
      Surface(
        shape = RoundedCornerShape(16.dp),
        color = ArotipGreenContainer,
        border = BorderStroke(1.dp, ArotipGreen.copy(alpha = 0.5f)),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Filled.CheckCircle,
              contentDescription = null,
              tint = ArotipGreen,
              modifier = Modifier.size(22.dp),
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
              text = "Connection Successful",
              style = MaterialTheme.typography.titleSmall,
              color = ArotipGreen,
            )
          }
          KeyValueRow("Target", state.targetUrl)
          KeyValueRow("HTTP Status", "HTTP ${state.httpCode}")
          KeyValueRow("Latency", "${state.latencyMs} ms")
        }
      }
      InfoCallout(
        text =
          "This checks basic website reachability only; it does not verify an iPhone's Activation Lock status.",
        tint = ArotipBlueBright,
        container = ArotipBlueContainer.copy(alpha = 0.6f),
        border = ArotipBlue.copy(alpha = 0.4f),
      )
    }
    is AppleConnectivityState.Unreachable -> {
      Surface(
        shape = RoundedCornerShape(16.dp),
        color = ArotipRedContainer,
        border = BorderStroke(1.dp, ArotipRed.copy(alpha = 0.5f)),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Filled.ErrorOutline,
              contentDescription = null,
              tint = ArotipRed,
              modifier = Modifier.size(22.dp),
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
              text = "Could Not Reach apple.com",
              style = MaterialTheme.typography.titleSmall,
              color = ArotipRed,
            )
          }
          KeyValueRow("Error Type", state.errorType)
          KeyValueRow("Elapsed", "${state.latencyMs} ms")
          Text(
            text = "Check internet access and try again.\nDetail: ${state.detail}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }
  }
}

@Composable
private fun ActivationGuideContent(onOpenUrl: (String) -> Unit) {
  val steps =
    listOf(
      "Enter the Apple Account and password previously used on the device.",
      "If you forgot the password, use Apple's account recovery at iforgot.apple.com.",
      "If you bought it second-hand, ask the previous owner to remove the device from their account using Apple's official process.",
      "If you have valid proof of purchase, contact Apple Support and ask about an Activation Lock support request.",
    )

  Surface(
    shape = RoundedCornerShape(16.dp),
    color = ArotipSurfaceContainer,
    border = BorderStroke(1.dp, ArotipOutline.copy(alpha = 0.7f)),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Text(
        text = "If this is your iPhone:",
        style = MaterialTheme.typography.titleSmall,
        color = ArotipBlueBright,
      )
      steps.forEachIndexed { index, step ->
        NumberedStepRow(index = index + 1, text = step)
      }
    }
  }

  InfoCallout(
    text = "Do not share your password or verification codes with a third party.",
    tint = ArotipAmber,
    container = ArotipAmberContainer,
    border = ArotipAmberOutline,
  )

  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    OutlinedButton(
      onClick = { onOpenUrl("https://iforgot.apple.com") },
      modifier = Modifier.weight(1f).height(48.dp).testTag("open_iforgot_button"),
      border = BorderStroke(1.dp, ArotipBlue.copy(alpha = 0.5f)),
    ) {
      Icon(
        imageVector = Icons.AutoMirrored.Filled.OpenInNew,
        contentDescription = null,
        modifier = Modifier.size(16.dp),
      )
      Spacer(modifier = Modifier.width(6.dp))
      Text(text = stringResource(R.string.button_open_iforgot), maxLines = 1)
    }
  }
}

@Composable
private fun RecoveryGuideContent(onOpenUrl: (String) -> Unit) {
  val bullets =
    listOf(
      "Back up data first if the device is accessible.",
      "Use a Mac (Finder) or Windows PC (Apple Devices app) for supported update or recovery workflows.",
      "Choose Update when offered if you want to reinstall iOS while attempting to keep data.",
      "Restore erases the device and may still require the Apple Account associated with Activation Lock.",
    )

  Surface(
    shape = RoundedCornerShape(16.dp),
    color = ArotipSurfaceContainer,
    border = BorderStroke(1.dp, ArotipOutline.copy(alpha = 0.7f)),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Text(
        text = "For an iPhone you own or are authorized to service:",
        style = MaterialTheme.typography.titleSmall,
        color = ArotipBlueBright,
      )
      bullets.forEachIndexed { index, bullet ->
        NumberedStepRow(index = index + 1, text = bullet)
      }
    }
  }

  InfoCallout(
    text = "This Android app cannot install iOS, read private device data, or remove Activation Lock.",
    tint = ArotipAmber,
    container = ArotipAmberContainer,
    border = ArotipAmberOutline,
  )

  OutlinedButton(
    onClick = { onOpenUrl("https://support.apple.com/en-us/118106") },
    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("open_apple_recovery_support_button"),
    border = BorderStroke(1.dp, ArotipBlue.copy(alpha = 0.5f)),
  ) {
    Icon(
      imageVector = Icons.AutoMirrored.Filled.OpenInNew,
      contentDescription = null,
      modifier = Modifier.size(16.dp),
    )
    Spacer(modifier = Modifier.width(8.dp))
    Text(text = stringResource(R.string.button_open_apple_support))
  }
}

@Composable
private fun KeyValueRow(label: String, value: String) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.Top,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      modifier = Modifier.padding(end = 12.dp),
    )
    Text(
      text = value,
      style =
        MaterialTheme.typography.bodySmall.copy(
          fontFamily = JetBrainsMonoFontFamily,
          fontWeight = FontWeight.Medium,
        ),
      color = MaterialTheme.colorScheme.onSurface,
    )
  }
}

@Composable
private fun NumberedStepRow(index: Int, text: String) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.Top,
  ) {
    Surface(
      shape = RoundedCornerShape(6.dp),
      color = ArotipSurfaceContainerHigh,
      modifier = Modifier.size(24.dp),
    ) {
      Box(contentAlignment = Alignment.Center) {
        Text(
          text = index.toString(),
          style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
          color = ArotipBlueBright,
        )
      }
    }
    Spacer(modifier = Modifier.width(12.dp))
    Text(
      text = text,
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurface,
      modifier = Modifier.weight(1f),
    )
  }
}

@Composable
private fun InfoCallout(
  text: String,
  tint: Color,
  container: Color,
  border: Color,
  icon: ImageVector = Icons.Filled.Info,
) {
  Surface(
    shape = RoundedCornerShape(14.dp),
    color = container,
    border = BorderStroke(1.dp, border),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      verticalAlignment = Alignment.Top,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = tint,
        modifier = Modifier.size(18.dp).padding(top = 1.dp),
      )
      Spacer(modifier = Modifier.width(10.dp))
      Text(
        text = text,
        style = MaterialTheme.typography.bodySmall,
        color = tint,
      )
    }
  }
}

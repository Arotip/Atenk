package com.example.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MonitorHeart
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.Usb
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.diagnostics.AppleConnectivityState
import com.example.diagnostics.DiagnosticSheet
import com.example.diagnostics.ServiceConsoleUiState
import com.example.ui.theme.ArotipAmber
import com.example.ui.theme.ArotipAmberContainer
import com.example.ui.theme.ArotipAmberOutline
import com.example.ui.theme.ArotipBackground
import com.example.ui.theme.ArotipBlue
import com.example.ui.theme.ArotipBlueBright
import com.example.ui.theme.ArotipBlueContainer
import com.example.ui.theme.ArotipCyan
import com.example.ui.theme.ArotipGreen
import com.example.ui.theme.ArotipGreenContainer
import com.example.ui.theme.ArotipOutline
import com.example.ui.theme.ArotipRed
import com.example.ui.theme.ArotipRedContainer
import com.example.ui.theme.ArotipSurface
import com.example.ui.theme.ArotipSurfaceContainer
import com.example.ui.theme.ArotipSurfaceContainerHigh
import com.example.ui.theme.JetBrainsMonoFontFamily

@Composable
fun ArotipConsoleScreen(
  uiState: ServiceConsoleUiState,
  onOpenDeviceInfo: () -> Unit,
  onScanUsbDevices: () -> Unit,
  onCheckAppleConnectivity: () -> Unit,
  onOpenActivationGuide: () -> Unit,
  onOpenRecoveryGuide: () -> Unit,
  onDismissSheet: () -> Unit,
  onBuildReport: (DiagnosticSheet) -> String,
  modifier: Modifier = Modifier,
) {
  Scaffold(
    modifier = modifier.fillMaxSize(),
    containerColor = ArotipBackground,
    contentWindowInsets = WindowInsets.safeDrawing,
  ) { innerPadding ->
    Box(
      modifier =
        Modifier.fillMaxSize()
          .drawBehind {
            drawRect(color = ArotipBackground)
            drawCircle(
              brush =
                Brush.radialGradient(
                  colors = listOf(ArotipBlue.copy(alpha = 0.16f), Color.Transparent),
                  center = Offset(size.width * 0.88f, size.height * 0.08f),
                  radius = size.minDimension * 0.72f,
                )
            )
            drawCircle(
              brush =
                Brush.radialGradient(
                  colors = listOf(ArotipCyan.copy(alpha = 0.08f), Color.Transparent),
                  center = Offset(size.width * 0.1f, size.height * 0.55f),
                  radius = size.minDimension * 0.65f,
                )
            )
          }
          .padding(innerPadding),
      contentAlignment = Alignment.TopCenter,
    ) {
      LazyColumn(
        modifier = Modifier.fillMaxSize().widthIn(max = 640.dp),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        item {
          BrandHeader(
            usbCount = uiState.usbDevices.size,
            hasAppleUsb = uiState.usbDevices.any { it.isAppleVendor },
          )
        }

        item {
          Spacer(modifier = Modifier.height(4.dp))
          HeroConsoleCard(uiState = uiState)
        }

        item {
          Spacer(modifier = Modifier.height(2.dp))
          DiagnosticActionCard(
            number = stringResource(R.string.action_device_info_num),
            title = stringResource(R.string.action_device_info_title),
            subtitle = stringResource(R.string.action_device_info_subtitle),
            icon = Icons.Filled.PhoneAndroid,
            badgeText = "API ${uiState.hostDeviceInfo.sdkInt}",
            badgeColor = ArotipBlueBright,
            badgeContainer = ArotipBlueContainer,
            testTag = "action_device_info",
            onClick = onOpenDeviceInfo,
          )
        }

        item {
          val usbCount = uiState.usbDevices.size
          val usbBadge =
            if (usbCount == 0) stringResource(R.string.usb_none_badge)
            else stringResource(R.string.usb_connected_badge, usbCount)
          DiagnosticActionCard(
            number = stringResource(R.string.action_usb_num),
            title = stringResource(R.string.action_usb_title),
            subtitle = stringResource(R.string.action_usb_subtitle),
            icon = Icons.Filled.Usb,
            badgeText = usbBadge,
            badgeColor =
              if (usbCount > 0) ArotipGreen else MaterialTheme.colorScheme.onSurfaceVariant,
            badgeContainer = if (usbCount > 0) ArotipGreenContainer else ArotipSurfaceContainerHigh,
            testTag = "action_usb_devices",
            onClick = onScanUsbDevices,
          )
        }

        item {
          val (appleBadge, appleColor, appleContainer) =
            when (val apple = uiState.appleConnectivity) {
              AppleConnectivityState.Idle ->
                Triple("READY", MaterialTheme.colorScheme.onSurfaceVariant, ArotipSurfaceContainerHigh)
              AppleConnectivityState.Checking -> Triple("CHECKING", ArotipBlueBright, ArotipBlueContainer)
              is AppleConnectivityState.Reachable ->
                Triple("${apple.httpCode} OK", ArotipGreen, ArotipGreenContainer)
              is AppleConnectivityState.Unreachable -> Triple("OFFLINE", ArotipRed, ArotipRedContainer)
            }
          DiagnosticActionCard(
            number = stringResource(R.string.action_apple_num),
            title = stringResource(R.string.action_apple_title),
            subtitle = stringResource(R.string.action_apple_subtitle),
            icon = Icons.Filled.Public,
            badgeText = appleBadge,
            badgeColor = appleColor,
            badgeContainer = appleContainer,
            testTag = "action_apple_connectivity",
            onClick = onCheckAppleConnectivity,
          )
        }

        item {
          DiagnosticActionCard(
            number = stringResource(R.string.action_activation_num),
            title = stringResource(R.string.action_activation_title),
            subtitle = stringResource(R.string.action_activation_subtitle),
            icon = Icons.Filled.Security,
            badgeText = "GUIDE",
            badgeColor = ArotipBlueBright,
            badgeContainer = ArotipBlueContainer,
            testTag = "action_activation_guide",
            onClick = onOpenActivationGuide,
          )
        }

        item {
          DiagnosticActionCard(
            number = stringResource(R.string.action_recovery_num),
            title = stringResource(R.string.action_recovery_title),
            subtitle = stringResource(R.string.action_recovery_subtitle),
            icon = Icons.Filled.SystemUpdate,
            badgeText = "GUIDE",
            badgeColor = ArotipBlueBright,
            badgeContainer = ArotipBlueContainer,
            testTag = "action_recovery_guide",
            onClick = onOpenRecoveryGuide,
          )
        }

        item {
          Spacer(modifier = Modifier.height(4.dp))
          StatusConsoleCard(
            statusMessage = uiState.statusMessage,
            isBusy =
              uiState.isScanningUsb ||
                uiState.appleConnectivity is AppleConnectivityState.Checking,
          )
        }

        item {
          NoticeBannerCard(noticeText = stringResource(R.string.notice_disclaimer))
        }
      }
    }
  }

  val activeSheet = uiState.activeSheet
  if (activeSheet != null) {
    ArotipDetailSheet(
      sheet = activeSheet,
      uiState = uiState,
      onDismiss = onDismissSheet,
      onRefreshUsb = onScanUsbDevices,
      onRetryAppleCheck = onCheckAppleConnectivity,
      onBuildReport = onBuildReport,
    )
  }
}

@Composable
private fun BrandHeader(
  usbCount: Int,
  hasAppleUsb: Boolean,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = stringResource(R.string.brand_name),
        style = MaterialTheme.typography.displaySmall,
        color = ArotipBlue,
      )
      Text(
        text = stringResource(R.string.brand_subtitle),
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }

    val badgeContainer by
      animateColorAsState(
        targetValue =
          when {
            hasAppleUsb -> ArotipBlueContainer
            usbCount > 0 -> ArotipGreenContainer
            else -> ArotipSurfaceContainer
          },
        label = "usbBadgeContainer",
      )
    val badgeDotColor =
      when {
        hasAppleUsb -> ArotipBlueBright
        usbCount > 0 -> ArotipGreen
        else -> MaterialTheme.colorScheme.onSurfaceVariant
      }

    Surface(
      shape = RoundedCornerShape(50),
      color = badgeContainer,
      border = BorderStroke(1.dp, badgeDotColor.copy(alpha = 0.4f)),
    ) {
      Row(
        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Box(modifier = Modifier.size(8.dp).background(badgeDotColor, CircleShape))
        Text(
          text =
            when {
              hasAppleUsb -> "APPLE USB"
              usbCount > 0 -> stringResource(R.string.usb_connected_badge, usbCount)
              else -> stringResource(R.string.usb_none_badge)
            },
          style = MaterialTheme.typography.labelSmall,
          color = badgeDotColor,
        )
      }
    }
  }
}

@Composable
private fun HeroConsoleCard(uiState: ServiceConsoleUiState) {
  Surface(
    shape = RoundedCornerShape(18.dp),
    color = ArotipSurfaceContainer,
    border = BorderStroke(1.dp, ArotipOutline),
    tonalElevation = 2.dp,
  ) {
    Box(
      modifier =
        Modifier.fillMaxWidth()
          .background(
            Brush.linearGradient(
              colors = listOf(ArotipBlueContainer.copy(alpha = 0.45f), ArotipSurfaceContainer)
            )
          )
          .padding(18.dp)
    ) {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = ArotipBlue.copy(alpha = 0.2f),
            modifier = Modifier.size(36.dp),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Icon(
                imageVector = Icons.Filled.MonitorHeart,
                contentDescription = null,
                tint = ArotipBlueBright,
                modifier = Modifier.size(20.dp),
              )
            }
          }
          Column {
            Text(
              text = stringResource(R.string.console_title),
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = stringResource(R.string.console_subtitle),
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          ConsoleSpecChip(
            label =
              "${uiState.hostDeviceInfo.manufacturer} ${uiState.hostDeviceInfo.model}".trim(),
            modifier = Modifier.weight(1f),
          )
          ConsoleSpecChip(
            label = "Android ${uiState.hostDeviceInfo.androidVersion}",
          )
        }
      }
    }
  }
}

@Composable
private fun ConsoleSpecChip(label: String, modifier: Modifier = Modifier) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(8.dp),
    color = ArotipSurface.copy(alpha = 0.85f),
    border = BorderStroke(1.dp, ArotipOutline.copy(alpha = 0.6f)),
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
    )
  }
}

@Composable
private fun DiagnosticActionCard(
  number: String,
  title: String,
  subtitle: String,
  icon: ImageVector,
  badgeText: String,
  badgeColor: Color,
  badgeContainer: Color,
  testTag: String,
  onClick: () -> Unit,
) {
  Surface(
    onClick = onClick,
    modifier = Modifier.fillMaxWidth().testTag(testTag),
    shape = RoundedCornerShape(16.dp),
    color = ArotipSurfaceContainer,
    border = BorderStroke(1.dp, ArotipOutline.copy(alpha = 0.75f)),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 14.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Surface(
        shape = RoundedCornerShape(12.dp),
        color = ArotipSurfaceContainerHigh,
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

      Spacer(modifier = Modifier.width(14.dp))

      Column(modifier = Modifier.weight(1f)) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Text(
            text = number,
            style =
              MaterialTheme.typography.labelMedium.copy(
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
              ),
            color = ArotipBlue,
          )
          Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
      }

      Spacer(modifier = Modifier.width(10.dp))

      Surface(
        shape = RoundedCornerShape(8.dp),
        color = badgeContainer,
      ) {
        Text(
          text = badgeText,
          style = MaterialTheme.typography.labelSmall,
          color = badgeColor,
          modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
        )
      }

      Spacer(modifier = Modifier.width(4.dp))

      Icon(
        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.size(20.dp),
      )
    }
  }
}

@Composable
private fun StatusConsoleCard(
  statusMessage: String,
  isBusy: Boolean,
) {
  val infiniteTransition = rememberInfiniteTransition(label = "consolePulse")
  val pulseAlpha by
    infiniteTransition.animateFloat(
      initialValue = 0.45f,
      targetValue = 1f,
      animationSpec = infiniteRepeatable(tween(700), RepeatMode.Reverse),
      label = "pulseAlpha",
    )

  Surface(
    modifier = Modifier.fillMaxWidth().testTag("status_console_card"),
    shape = RoundedCornerShape(14.dp),
    color = ArotipSurface,
    border = BorderStroke(1.dp, ArotipOutline.copy(alpha = 0.85f)),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Icon(
          imageVector = Icons.Filled.Terminal,
          contentDescription = null,
          tint = ArotipBlueBright,
          modifier = Modifier.size(16.dp),
        )
        Text(
          text = stringResource(R.string.status_console_label),
          style = MaterialTheme.typography.labelMedium,
          color = ArotipBlueBright,
          modifier = Modifier.weight(1f),
        )
        Box(
          modifier =
            Modifier.size(8.dp)
              .alpha(if (isBusy) pulseAlpha else 1f)
              .background(if (isBusy) ArotipBlue else ArotipGreen, CircleShape)
        )
      }

      Text(
        text = statusMessage,
        style =
          MaterialTheme.typography.bodySmall.copy(
            fontFamily = JetBrainsMonoFontFamily,
          ),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@Composable
private fun NoticeBannerCard(noticeText: String) {
  Surface(
    modifier = Modifier.fillMaxWidth().testTag("notice_banner_card"),
    shape = RoundedCornerShape(14.dp),
    color = ArotipAmberContainer,
    border = BorderStroke(1.dp, ArotipAmberOutline),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      verticalAlignment = Alignment.Top,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Icon(
        imageVector = Icons.Filled.Info,
        contentDescription = null,
        tint = ArotipAmber,
        modifier = Modifier.size(18.dp).padding(top = 1.dp),
      )
      Text(
        text = noticeText,
        style = MaterialTheme.typography.bodySmall,
        color = ArotipAmber,
      )
    }
  }
}

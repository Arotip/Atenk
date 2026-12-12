package com.example

import android.Manifest
import android.app.TimePickerDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.booster.ProductBoosterViewModel
import com.example.ui.ProductBoosterScreen
import com.example.ui.theme.ProductBoosterTheme
import java.util.Calendar

class MainActivity : ComponentActivity() {

  private val viewModel: ProductBoosterViewModel by viewModels {
    ProductBoosterViewModel.Factory(application)
  }

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge(
      statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
      navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
    )

    setContent {
      val uiState by viewModel.uiState.collectAsStateWithLifecycle()

      val notificationPermissionLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
          if (!granted) {
            Toast.makeText(
                this,
                "Izin notifikasi ditolak; pengingat mungkin tidak tampil di bilah status.",
                Toast.LENGTH_LONG,
              )
              .show()
          }
        }

      LaunchedEffect(Unit) {
        if (
          Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
              this@MainActivity,
              Manifest.permission.POST_NOTIFICATIONS,
            ) != PackageManager.PERMISSION_GRANTED
        ) {
          notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
      }

      ProductBoosterTheme {
        ProductBoosterScreen(
          uiState = uiState,
          onOpenAddProduct = viewModel::openAddProduct,
          onOpenEditProduct = viewModel::openEditProduct,
          onRequestDeleteProduct = viewModel::requestDeleteProduct,
          onConfirmDeleteProduct = viewModel::confirmDeleteProduct,
          onCancelDeleteProduct = viewModel::cancelDeleteProduct,
          onSaveProduct = { name, price, link, note ->
            viewModel.saveProduct(name, price, link, note)
          },
          onDismissProductSheet = viewModel::dismissProductSheet,
          onOpenReminderPicker = { showReminderTimePicker() },
          onOpenCalculator = viewModel::openCalculator,
          onDismissCalculator = viewModel::dismissCalculator,
          onOpenProductLink = { link -> openShopeeLink(link) },
        )
      }
    }
  }

  private fun showReminderTimePicker() {
    val now = Calendar.getInstance()
    TimePickerDialog(
        this,
        { _, hour, minute ->
          val formatted = viewModel.scheduleReminder(hour, minute)
          Toast.makeText(this, "Pengingat dipasang untuk $formatted.", Toast.LENGTH_LONG).show()
        },
        now.get(Calendar.HOUR_OF_DAY),
        now.get(Calendar.MINUTE),
        true,
      )
      .show()
  }

  private fun openShopeeLink(link: String) {
    val trimmed = link.trim()
    val targetUrl =
      when {
        trimmed.isBlank() -> "https://shopee.co.id"
        trimmed.startsWith("http://", ignoreCase = true) ||
          trimmed.startsWith("https://", ignoreCase = true) -> trimmed
        else -> "https://$trimmed"
      }
    try {
      startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(targetUrl)))
    } catch (_: Exception) {
      Toast.makeText(
          this,
          "Link tidak valid atau tidak ada aplikasi yang mendukung.",
          Toast.LENGTH_LONG,
        )
        .show()
    }
  }
}

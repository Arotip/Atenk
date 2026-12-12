package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.booster.Product
import com.example.booster.RoasCalculator
import com.example.ui.theme.BoosterEmerald
import com.example.ui.theme.BoosterEmeraldContainer
import com.example.ui.theme.BoosterEmeraldDarkText
import com.example.ui.theme.BoosterOutline
import com.example.ui.theme.BoosterPanel
import com.example.ui.theme.BoosterRed
import com.example.ui.theme.BoosterRedContainer
import com.example.ui.theme.BoosterSurface
import com.example.ui.theme.BoosterTextPrimary
import com.example.ui.theme.JetBrainsMonoFontFamily
import java.util.Locale
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditProductSheet(
  editingProduct: Product?,
  onDismiss: () -> Unit,
  onSave: (name: String, price: Int, link: String, note: String) -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var name by remember(editingProduct) { mutableStateOf(editingProduct?.name.orEmpty()) }
  var priceText by remember(editingProduct) {
    mutableStateOf(editingProduct?.price?.toString().orEmpty())
  }
  var link by remember(editingProduct) { mutableStateOf(editingProduct?.link.orEmpty()) }
  var note by remember(editingProduct) { mutableStateOf(editingProduct?.note.orEmpty()) }
  var validationError by remember { mutableStateOf<String?>(null) }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = BoosterSurface,
    contentColor = BoosterTextPrimary,
    dragHandle = null,
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .navigationBarsPadding()
          .padding(horizontal = 20.dp, vertical = 18.dp)
          .verticalScroll(rememberScrollState()),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Icon(
          imageVector = Icons.Filled.Inventory2,
          contentDescription = null,
          tint = BoosterEmerald,
          modifier = Modifier.size(22.dp),
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
          text = if (editingProduct == null) "Tambah Produk" else "Edit Produk",
          style = MaterialTheme.typography.titleMedium,
          modifier = Modifier.weight(1f),
        )
        IconButton(
          onClick = onDismiss,
          modifier = Modifier.size(48.dp).testTag("close_product_sheet_button"),
        ) {
          Icon(
            imageVector = Icons.Filled.Close,
            contentDescription = "Tutup",
          )
        }
      }

      HorizontalDivider(color = BoosterOutline.copy(alpha = 0.6f))

      BoosterTextField(
        value = name,
        onValueChange = {
          name = it
          validationError = null
        },
        label = "Nama produk *",
        placeholder = "Contoh: Daster Rayon Motif Bunga",
        testTag = "product_name_input",
      )

      BoosterTextField(
        value = priceText,
        onValueChange = { input ->
          priceText = input.filter { it.isDigit() }
          validationError = null
        },
        label = "Harga jual (Rp) *",
        placeholder = "Contoh: 50000",
        keyboardType = KeyboardType.Number,
        testTag = "product_price_input",
      )

      BoosterTextField(
        value = link,
        onValueChange = { link = it },
        label = "Link produk Shopee (opsional)",
        placeholder = "https://shopee.co.id/...",
        keyboardType = KeyboardType.Uri,
        testTag = "product_link_input",
      )

      BoosterTextField(
        value = note,
        onValueChange = { note = it },
        label = "Catatan / motif / ukuran (opsional)",
        placeholder = "Contoh: Stok warna navy 12 pcs",
        testTag = "product_note_input",
      )

      if (validationError != null) {
        Text(
          text = validationError!!,
          style = MaterialTheme.typography.bodySmall,
          color = BoosterRed,
        )
      }

      Row(
        modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        OutlinedButton(
          onClick = onDismiss,
          modifier = Modifier.weight(1f).height(48.dp).testTag("cancel_product_button"),
          border = BorderStroke(1.dp, BoosterOutline),
        ) {
          Text("Batal")
        }
        Button(
          onClick = {
            val parsedPrice = priceText.toIntOrNull() ?: 0
            if (name.isBlank() || parsedPrice <= 0) {
              validationError = "Nama dan harga produk wajib diisi dengan benar."
            } else {
              onSave(name, parsedPrice, link, note)
            }
          },
          modifier = Modifier.weight(1f).height(48.dp).testTag("save_product_button"),
          colors =
            ButtonDefaults.buttonColors(
              containerColor = BoosterEmerald,
              contentColor = BoosterEmeraldDarkText,
            ),
        ) {
          Text("Simpan", fontWeight = FontWeight.Bold)
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoasCalculatorSheet(onDismiss: () -> Unit) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var sellText by remember { mutableStateOf("50000") }
  var costText by remember { mutableStateOf("38000") }
  var feeText by remember { mutableStateOf("8") }
  var adText by remember { mutableStateOf("5000") }

  val result =
    remember(sellText, costText, feeText, adText) {
      RoasCalculator.calculate(
        sellPrice = sellText.toDoubleOrNull() ?: 0.0,
        costPrice = costText.toDoubleOrNull() ?: 0.0,
        feePercent = feeText.toDoubleOrNull() ?: 0.0,
        adSpend = adText.toDoubleOrNull() ?: 0.0,
      )
    }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = BoosterSurface,
    contentColor = BoosterTextPrimary,
    dragHandle = null,
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .navigationBarsPadding()
          .padding(horizontal = 20.dp, vertical = 18.dp)
          .verticalScroll(rememberScrollState()),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Icon(
          imageVector = Icons.Filled.Calculate,
          contentDescription = null,
          tint = BoosterEmerald,
          modifier = Modifier.size(22.dp),
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
          text = "Kalkulator Laba & ROAS",
          style = MaterialTheme.typography.titleMedium,
          modifier = Modifier.weight(1f),
        )
        IconButton(
          onClick = onDismiss,
          modifier = Modifier.size(48.dp).testTag("close_calculator_icon"),
        ) {
          Icon(imageVector = Icons.Filled.Close, contentDescription = "Tutup")
        }
      }

      HorizontalDivider(color = BoosterOutline.copy(alpha = 0.6f))

      BoosterTextField(
        value = sellText,
        onValueChange = { sellText = it.filter { c -> c.isDigit() } },
        label = "Harga jual (Rp)",
        placeholder = "50000",
        keyboardType = KeyboardType.Number,
        testTag = "calc_sell_input",
      )

      BoosterTextField(
        value = costText,
        onValueChange = { costText = it.filter { c -> c.isDigit() } },
        label = "Modal produk (Rp)",
        placeholder = "38000",
        keyboardType = KeyboardType.Number,
        testTag = "calc_cost_input",
      )

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        BoosterTextField(
          value = feeText,
          onValueChange = { feeText = it.filter { c -> c.isDigit() || c == '.' } },
          label = "Potongan Shopee (%)",
          placeholder = "8",
          keyboardType = KeyboardType.Decimal,
          testTag = "calc_fee_input",
          modifier = Modifier.weight(1f),
        )
        BoosterTextField(
          value = adText,
          onValueChange = { adText = it.filter { c -> c.isDigit() } },
          label = "Iklan / order (Rp)",
          placeholder = "5000",
          keyboardType = KeyboardType.Number,
          testTag = "calc_ad_input",
          modifier = Modifier.weight(1f),
        )
      }

      val isPositive = result.netProfitAfterAds >= 0.0
      Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (isPositive) BoosterEmeraldContainer else BoosterRedContainer,
        border =
          BorderStroke(
            1.dp,
            if (isPositive) BoosterEmerald.copy(alpha = 0.5f) else BoosterRed.copy(alpha = 0.5f),
          ),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          CalcResultRow(
            label = "Potongan Shopee",
            value = RoasCalculator.formatRupiah(result.shopeeFeeAmount.roundToInt()),
          )
          CalcResultRow(
            label = "Laba setelah iklan",
            value = RoasCalculator.formatRupiah(result.netProfitAfterAds.roundToInt()),
            highlightColor = if (isPositive) BoosterEmerald else BoosterRed,
          )
          CalcResultRow(
            label = "ROAS impas",
            value =
              result.breakEvenRoas?.let { String.format(Locale.US, "%.2fx", it) }
                ?: "Tidak tersedia",
            highlightColor = BoosterTextPrimary,
          )
          result.netMarginPercent?.let { margin ->
            CalcResultRow(
              label = "Margin bersih",
              value = String.format(Locale.US, "%.1f%%", margin),
            )
          }
        }
      }

      Button(
        onClick = onDismiss,
        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("close_calculator_button"),
        colors =
          ButtonDefaults.buttonColors(
            containerColor = BoosterEmerald,
            contentColor = BoosterEmeraldDarkText,
          ),
      ) {
        Text("Tutup", fontWeight = FontWeight.Bold)
      }
    }
  }
}

@Composable
fun DeleteProductDialog(
  product: Product,
  onDismiss: () -> Unit,
  onConfirm: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = BoosterSurface,
    titleContentColor = BoosterTextPrimary,
    textContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
    icon = {
      Icon(
        imageVector = Icons.Filled.DeleteOutline,
        contentDescription = null,
        tint = BoosterRed,
      )
    },
    title = { Text("Hapus produk?") },
    text = { Text("Hapus ${product.name} dari katalog toko?") },
    dismissButton = {
      TextButton(
        onClick = onDismiss,
        modifier = Modifier.testTag("cancel_delete_button"),
      ) {
        Text("Batal")
      }
    },
    confirmButton = {
      Button(
        onClick = onConfirm,
        modifier = Modifier.testTag("confirm_delete_button"),
        colors = ButtonDefaults.buttonColors(containerColor = BoosterRed),
      ) {
        Text("Hapus")
      }
    },
  )
}

@Composable
private fun BoosterTextField(
  value: String,
  onValueChange: (String) -> Unit,
  label: String,
  placeholder: String,
  testTag: String,
  modifier: Modifier = Modifier,
  keyboardType: KeyboardType = KeyboardType.Text,
) {
  OutlinedTextField(
    value = value,
    onValueChange = onValueChange,
    label = { Text(label) },
    placeholder = { Text(placeholder) },
    singleLine = true,
    keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
    shape = RoundedCornerShape(12.dp),
    colors =
      OutlinedTextFieldDefaults.colors(
        focusedBorderColor = BoosterEmerald,
        unfocusedBorderColor = BoosterOutline,
        focusedContainerColor = BoosterPanel,
        unfocusedContainerColor = BoosterPanel,
        focusedLabelColor = BoosterEmerald,
      ),
    modifier = modifier.fillMaxWidth().testTag(testTag),
  )
}

@Composable
private fun CalcResultRow(
  label: String,
  value: String,
  highlightColor: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.onSurfaceVariant,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Text(
      text = value,
      style =
        MaterialTheme.typography.titleSmall.copy(
          fontFamily = JetBrainsMonoFontFamily,
          fontWeight = FontWeight.Bold,
        ),
      color = highlightColor,
    )
  }
}

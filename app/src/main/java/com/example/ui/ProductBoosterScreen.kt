package com.example.ui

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.booster.Product
import com.example.booster.ProductBoosterUiState
import com.example.booster.RoasCalculator
import com.example.ui.theme.BoosterAmber
import com.example.ui.theme.BoosterAmberContainer
import com.example.ui.theme.BoosterBg
import com.example.ui.theme.BoosterEmerald
import com.example.ui.theme.BoosterEmeraldContainer
import com.example.ui.theme.BoosterEmeraldDarkText
import com.example.ui.theme.BoosterOutline
import com.example.ui.theme.BoosterPanel
import com.example.ui.theme.BoosterPanelHigh
import com.example.ui.theme.BoosterRed
import com.example.ui.theme.BoosterSecondaryBtn
import com.example.ui.theme.BoosterSurface
import com.example.ui.theme.BoosterTextPrimary
import com.example.ui.theme.JetBrainsMonoFontFamily

@Composable
fun ProductBoosterScreen(
  uiState: ProductBoosterUiState,
  onOpenAddProduct: () -> Unit,
  onOpenEditProduct: (Product) -> Unit,
  onRequestDeleteProduct: (Product) -> Unit,
  onConfirmDeleteProduct: () -> Unit,
  onCancelDeleteProduct: () -> Unit,
  onSaveProduct: (name: String, price: Int, link: String, note: String) -> Unit,
  onDismissProductSheet: () -> Unit,
  onOpenReminderPicker: () -> Unit,
  onOpenCalculator: () -> Unit,
  onDismissCalculator: () -> Unit,
  onOpenProductLink: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  Scaffold(
    modifier = modifier.fillMaxSize(),
    containerColor = BoosterBg,
    contentWindowInsets = WindowInsets.safeDrawing,
  ) { innerPadding ->
    Box(
      modifier =
        Modifier.fillMaxSize()
          .drawBehind {
            drawRect(color = BoosterBg)
            drawCircle(
              brush =
                Brush.radialGradient(
                  colors = listOf(BoosterEmerald.copy(alpha = 0.14f), Color.Transparent),
                  center = Offset(size.width * 0.9f, size.height * 0.07f),
                  radius = size.minDimension * 0.7f,
                )
            )
          }
          .padding(innerPadding),
      contentAlignment = Alignment.TopCenter,
    ) {
      LazyColumn(
        modifier = Modifier.fillMaxSize().widthIn(max = 640.dp),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        item {
          HeaderSection(activeReminderTime = uiState.activeReminderTime)
        }

        item {
          DashboardSummaryCard(
            productCount = uiState.products.size,
            totalCatalogValue = uiState.products.sumOf { it.price },
          )
        }

        item {
          Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(
              onClick = onOpenAddProduct,
              modifier = Modifier.fillMaxWidth().height(50.dp).testTag("add_product_button"),
              shape = RoundedCornerShape(14.dp),
              colors =
                ButtonDefaults.buttonColors(
                  containerColor = BoosterEmerald,
                  contentColor = BoosterEmeraldDarkText,
                ),
            ) {
              Icon(
                imageVector = Icons.Filled.Add,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = stringResource(R.string.btn_add_product),
                style = MaterialTheme.typography.labelLarge,
              )
            }

            Button(
              onClick = onOpenReminderPicker,
              modifier = Modifier.fillMaxWidth().height(48.dp).testTag("set_reminder_button"),
              shape = RoundedCornerShape(14.dp),
              colors =
                ButtonDefaults.buttonColors(
                  containerColor = BoosterSecondaryBtn,
                  contentColor = BoosterTextPrimary,
                ),
            ) {
              Icon(
                imageVector = Icons.Filled.NotificationsActive,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = stringResource(R.string.btn_set_reminder),
                style = MaterialTheme.typography.labelLarge,
              )
            }

            Button(
              onClick = onOpenCalculator,
              modifier = Modifier.fillMaxWidth().height(48.dp).testTag("open_calculator_button"),
              shape = RoundedCornerShape(14.dp),
              colors =
                ButtonDefaults.buttonColors(
                  containerColor = BoosterSecondaryBtn,
                  contentColor = BoosterTextPrimary,
                ),
            ) {
              Icon(
                imageVector = Icons.Filled.Calculate,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = stringResource(R.string.btn_calculator),
                style = MaterialTheme.typography.labelLarge,
              )
            }
          }
        }

        item {
          Spacer(modifier = Modifier.height(6.dp))
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text(
              text = stringResource(R.string.section_products_title),
              style = MaterialTheme.typography.titleMedium,
              color = BoosterTextPrimary,
            )
            Text(
              text = "${uiState.products.size} item",
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }

        if (uiState.products.isEmpty()) {
          item { EmptyCatalogCard() }
        } else {
          items(items = uiState.products, key = { it.id }) { product ->
            ProductItemCard(
              product = product,
              onOpenShopee = { onOpenProductLink(product.link) },
              onEdit = { onOpenEditProduct(product) },
              onDelete = { onRequestDeleteProduct(product) },
            )
          }
        }

        item {
          Spacer(modifier = Modifier.height(6.dp))
          SellerDisclaimerCard()
        }
      }
    }
  }

  if (uiState.isAddProductSheetOpen) {
    AddEditProductSheet(
      editingProduct = uiState.editingProduct,
      onDismiss = onDismissProductSheet,
      onSave = onSaveProduct,
    )
  }

  if (uiState.isCalculatorSheetOpen) {
    RoasCalculatorSheet(onDismiss = onDismissCalculator)
  }

  uiState.productPendingDelete?.let { product ->
    DeleteProductDialog(
      product = product,
      onDismiss = onCancelDeleteProduct,
      onConfirm = onConfirmDeleteProduct,
    )
  }
}

@Composable
private fun HeaderSection(activeReminderTime: String?) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.Top,
  ) {
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = stringResource(R.string.brand_title),
        style = MaterialTheme.typography.headlineSmall,
        color = BoosterTextPrimary,
      )
      Spacer(modifier = Modifier.height(2.dp))
      Text(
        text = stringResource(R.string.brand_subtitle),
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }

    if (activeReminderTime != null) {
      Surface(
        shape = RoundedCornerShape(50),
        color = BoosterEmeraldContainer,
        border = BorderStroke(1.dp, BoosterEmerald.copy(alpha = 0.45f)),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
          Icon(
            imageVector = Icons.Filled.Alarm,
            contentDescription = null,
            tint = BoosterEmerald,
            modifier = Modifier.size(14.dp),
          )
          Text(
            text = activeReminderTime,
            style = MaterialTheme.typography.labelSmall,
            color = BoosterEmerald,
          )
        }
      }
    }
  }
}

@Composable
private fun DashboardSummaryCard(
  productCount: Int,
  totalCatalogValue: Int,
) {
  Surface(
    modifier = Modifier.fillMaxWidth().testTag("dashboard_summary_card"),
    shape = RoundedCornerShape(18.dp),
    color = BoosterPanel,
    border = BorderStroke(1.dp, BoosterOutline),
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .background(
            Brush.linearGradient(
              colors = listOf(BoosterEmeraldContainer.copy(alpha = 0.5f), BoosterPanel)
            )
          )
          .padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Box(modifier = Modifier.size(8.dp).background(BoosterEmerald, CircleShape))
        Text(
          text = stringResource(R.string.dashboard_tag),
          style = MaterialTheme.typography.labelMedium,
          color = BoosterEmerald,
        )
      }

      Text(
        text = stringResource(R.string.dashboard_products_count, productCount),
        style = MaterialTheme.typography.headlineSmall,
        color = BoosterTextPrimary,
      )

      if (productCount > 0) {
        Text(
          text = "Total nilai harga jual: ${RoasCalculator.formatRupiah(totalCatalogValue)}",
          style =
            MaterialTheme.typography.labelSmall.copy(
              fontFamily = JetBrainsMonoFontFamily,
            ),
          color = BoosterEmerald,
        )
      }

      Text(
        text = stringResource(R.string.dashboard_desc),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@Composable
private fun EmptyCatalogCard() {
  Surface(
    modifier = Modifier.fillMaxWidth().testTag("empty_catalog_card"),
    shape = RoundedCornerShape(16.dp),
    color = BoosterPanel,
    border = BorderStroke(1.dp, BoosterOutline.copy(alpha = 0.7f)),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(22.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Surface(
        shape = RoundedCornerShape(12.dp),
        color = BoosterPanelHigh,
        modifier = Modifier.size(48.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = Icons.Filled.Inventory2,
            contentDescription = null,
            tint = BoosterEmerald,
            modifier = Modifier.size(24.dp),
          )
        }
      }
      Text(
        text = stringResource(R.string.empty_products_title),
        style = MaterialTheme.typography.titleSmall,
        color = BoosterTextPrimary,
      )
      Text(
        text = stringResource(R.string.empty_products_desc),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@Composable
private fun ProductItemCard(
  product: Product,
  onOpenShopee: () -> Unit,
  onEdit: () -> Unit,
  onDelete: () -> Unit,
) {
  Surface(
    modifier = Modifier.fillMaxWidth().testTag("product_card_${product.id}"),
    shape = RoundedCornerShape(16.dp),
    color = BoosterPanel,
    border = BorderStroke(1.dp, BoosterOutline.copy(alpha = 0.85f)),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top,
      ) {
        Row(
          modifier = Modifier.weight(1f),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = BoosterPanelHigh,
            modifier = Modifier.size(38.dp),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Icon(
                imageVector = Icons.Filled.Storefront,
                contentDescription = null,
                tint = BoosterEmerald,
                modifier = Modifier.size(20.dp),
              )
            }
          }
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = product.name,
              style = MaterialTheme.typography.titleSmall,
              color = BoosterTextPrimary,
              maxLines = 2,
              overflow = TextOverflow.Ellipsis,
            )
            Text(
              text = RoasCalculator.formatRupiah(product.price),
              style =
                MaterialTheme.typography.labelLarge.copy(
                  fontFamily = JetBrainsMonoFontFamily,
                ),
              color = BoosterEmerald,
            )
          }
        }

        IconButton(
          onClick = onEdit,
          modifier = Modifier.size(48.dp).testTag("edit_product_${product.id}"),
        ) {
          Icon(
            imageVector = Icons.Filled.Edit,
            contentDescription = stringResource(R.string.btn_edit),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp),
          )
        }
      }

      if (product.note.isNotBlank()) {
        Text(
          text = product.note,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Button(
          onClick = onOpenShopee,
          modifier = Modifier.weight(1f).height(48.dp).testTag("open_shopee_${product.id}"),
          shape = RoundedCornerShape(10.dp),
          colors =
            ButtonDefaults.buttonColors(
              containerColor = BoosterPanelHigh,
              contentColor = BoosterTextPrimary,
            ),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.OpenInNew,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = stringResource(R.string.btn_open_shopee),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
          )
        }

        OutlinedButton(
          onClick = onDelete,
          modifier = Modifier.height(48.dp).testTag("delete_product_${product.id}"),
          shape = RoundedCornerShape(10.dp),
          border = BorderStroke(1.dp, BoosterRed.copy(alpha = 0.45f)),
          colors = ButtonDefaults.outlinedButtonColors(contentColor = BoosterRed),
        ) {
          Icon(
            imageVector = Icons.Filled.DeleteOutline,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
          )
          Spacer(modifier = Modifier.width(4.dp))
          Text(
            text = stringResource(R.string.btn_delete),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
          )
        }
      }
    }
  }
}

@Composable
private fun SellerDisclaimerCard() {
  Surface(
    modifier = Modifier.fillMaxWidth().testTag("seller_disclaimer_card"),
    shape = RoundedCornerShape(14.dp),
    color = BoosterSurface,
    border = BorderStroke(1.dp, BoosterOutline.copy(alpha = 0.7f)),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Icon(
          imageVector = Icons.Filled.Info,
          contentDescription = null,
          tint = BoosterEmerald,
          modifier = Modifier.size(16.dp),
        )
        Text(
          text = stringResource(R.string.section_note_title),
          style = MaterialTheme.typography.labelMedium,
          color = BoosterEmerald,
        )
      }
      Text(
        text = stringResource(R.string.section_note_body),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

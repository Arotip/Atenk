package com.example.booster

import java.text.NumberFormat
import java.util.Locale

data class Product(
  val id: Long,
  val name: String,
  val price: Int,
  val link: String,
  val note: String,
)

data class RoasResult(
  val sellPrice: Double,
  val costPrice: Double,
  val feePercent: Double,
  val adSpend: Double,
  val shopeeFeeAmount: Double,
  val profitBeforeAds: Double,
  val netProfitAfterAds: Double,
  val breakEvenRoas: Double?,
  val netMarginPercent: Double?,
)

object RoasCalculator {
  fun calculate(
    sellPrice: Double,
    costPrice: Double,
    feePercent: Double,
    adSpend: Double,
  ): RoasResult {
    val feeAmount = sellPrice * (feePercent / 100.0)
    val beforeAds = sellPrice - costPrice - feeAmount
    val netAfterAds = beforeAds - adSpend
    val breakEven = if (beforeAds > 0.0 && sellPrice > 0.0) sellPrice / beforeAds else null
    val marginPct = if (sellPrice > 0.0) (netAfterAds / sellPrice) * 100.0 else null
    return RoasResult(
      sellPrice = sellPrice,
      costPrice = costPrice,
      feePercent = feePercent,
      adSpend = adSpend,
      shopeeFeeAmount = feeAmount,
      profitBeforeAds = beforeAds,
      netProfitAfterAds = netAfterAds,
      breakEvenRoas = breakEven,
      netMarginPercent = marginPct,
    )
  }

  fun formatRupiah(amount: Int): String {
    val formatter = NumberFormat.getNumberInstance(Locale.forLanguageTag("id-ID"))
    return if (amount < 0) {
      "-Rp${formatter.format(-amount)}"
    } else {
      "Rp${formatter.format(amount)}"
    }
  }
}

data class ProductBoosterUiState(
  val products: List<Product> = emptyList(),
  val activeReminderTime: String? = null,
  val isAddProductSheetOpen: Boolean = false,
  val editingProduct: Product? = null,
  val productPendingDelete: Product? = null,
  val isCalculatorSheetOpen: Boolean = false,
)

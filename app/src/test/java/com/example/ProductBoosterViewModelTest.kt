package com.example

import com.example.booster.Product
import com.example.booster.ProductBoosterViewModel
import com.example.booster.ProductStore
import com.example.booster.RoasCalculator
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ProductBoosterViewModelTest {

  private class InMemoryProductStore(initial: List<Product> = emptyList()) : ProductStore {
    var storedProducts: List<Product> = initial
    var storedReminder: String? = null

    override fun loadProducts(): List<Product> = storedProducts

    override fun saveProducts(products: List<Product>) {
      storedProducts = products
    }

    override fun loadReminderTime(): String? = storedReminder

    override fun saveReminderTime(timeLabel: String?) {
      storedReminder = timeLabel
    }

    override fun scheduleReminderAlarm(hour: Int, minute: Int): String {
      val formatted = String.format(Locale.US, "%02d:%02d", hour, minute)
      storedReminder = formatted
      return formatted
    }
  }

  @Test
  fun `add edit and delete product updates state and store`() {
    val store = InMemoryProductStore()
    val vm = ProductBoosterViewModel(store)

    assertFalse(vm.saveProduct("", 50000, "", ""))
    assertTrue(vm.saveProduct("Daster Rayon", 50000, "https://shopee.co.id/item", "Navy"))
    assertEquals(1, vm.uiState.value.products.size)
    assertEquals(1, store.storedProducts.size)

    val added = vm.uiState.value.products.first()
    vm.openEditProduct(added)
    assertTrue(vm.saveProduct("Daster Rayon Premium", 55000, "", "Navy L"))
    assertEquals("Daster Rayon Premium", vm.uiState.value.products.first().name)
    assertEquals(55000, vm.uiState.value.products.first().price)

    vm.requestDeleteProduct(vm.uiState.value.products.first())
    assertNotNull(vm.uiState.value.productPendingDelete)
    vm.confirmDeleteProduct()
    assertTrue(vm.uiState.value.products.isEmpty())
    assertNull(vm.uiState.value.productPendingDelete)
  }

  @Test
  fun `roas calculator computes net profit and break even roas accurately`() {
    val res =
      RoasCalculator.calculate(
        sellPrice = 50000.0,
        costPrice = 38000.0,
        feePercent = 8.0,
        adSpend = 5000.0,
      )
    assertEquals(4000.0, res.shopeeFeeAmount, 0.01)
    assertEquals(3000.0, res.netProfitAfterAds, 0.01)
    assertEquals(6.25, res.breakEvenRoas!!, 0.01)
  }

  @Test
  fun `scheduleReminder saves formatted time`() {
    val store = InMemoryProductStore()
    val vm = ProductBoosterViewModel(store)
    val result = vm.scheduleReminder(9, 5)
    assertEquals("09:05", result)
    assertEquals("09:05", vm.uiState.value.activeReminderTime)
  }
}

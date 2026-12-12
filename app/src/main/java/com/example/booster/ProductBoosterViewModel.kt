package com.example.booster

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class ProductBoosterViewModel(
  private val store: ProductStore,
) : ViewModel() {

  private val _uiState =
    MutableStateFlow(
      ProductBoosterUiState(
        products = store.loadProducts(),
        activeReminderTime = store.loadReminderTime(),
      )
    )
  val uiState: StateFlow<ProductBoosterUiState> = _uiState.asStateFlow()

  fun openAddProduct() {
    _uiState.update { it.copy(isAddProductSheetOpen = true, editingProduct = null) }
  }

  fun openEditProduct(product: Product) {
    _uiState.update { it.copy(isAddProductSheetOpen = true, editingProduct = product) }
  }

  fun dismissProductSheet() {
    _uiState.update { it.copy(isAddProductSheetOpen = false, editingProduct = null) }
  }

  fun saveProduct(
    name: String,
    price: Int,
    link: String,
    note: String,
  ): Boolean {
    val cleanName = name.trim()
    if (cleanName.isBlank() || price <= 0) return false

    val editing = _uiState.value.editingProduct
    val updatedList =
      if (editing != null) {
        _uiState.value.products.map { item ->
          if (item.id == editing.id) {
            item.copy(
              name = cleanName,
              price = price,
              link = link.trim(),
              note = note.trim(),
            )
          } else {
            item
          }
        }
      } else {
        _uiState.value.products +
          Product(
            id = System.currentTimeMillis(),
            name = cleanName,
            price = price,
            link = link.trim(),
            note = note.trim(),
          )
      }

    store.saveProducts(updatedList)
    _uiState.update {
      it.copy(
        products = updatedList,
        isAddProductSheetOpen = false,
        editingProduct = null,
      )
    }
    return true
  }

  fun requestDeleteProduct(product: Product) {
    _uiState.update { it.copy(productPendingDelete = product) }
  }

  fun cancelDeleteProduct() {
    _uiState.update { it.copy(productPendingDelete = null) }
  }

  fun confirmDeleteProduct() {
    val target = _uiState.value.productPendingDelete ?: return
    val updatedList = _uiState.value.products.filterNot { it.id == target.id }
    store.saveProducts(updatedList)
    _uiState.update {
      it.copy(
        products = updatedList,
        productPendingDelete = null,
      )
    }
  }

  fun scheduleReminder(hour: Int, minute: Int): String {
    val formatted = store.scheduleReminderAlarm(hour, minute)
    _uiState.update { it.copy(activeReminderTime = formatted) }
    return formatted
  }

  fun openCalculator() {
    _uiState.update { it.copy(isCalculatorSheetOpen = true) }
  }

  fun dismissCalculator() {
    _uiState.update { it.copy(isCalculatorSheetOpen = false) }
  }

  class Factory(private val application: Application) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
      return ProductBoosterViewModel(SharedPrefsProductStore(application)) as T
    }
  }
}

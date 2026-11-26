package ir.wordpressdashboard.ui.salesengines

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.wordpressdashboard.model.Products
import ir.wordpressdashboard.model.TorobPriceInfo
import ir.wordpressdashboard.usecase.GetProductUseCase
import ir.wordpressdashboard.usecase.GetTorobPriceUseCase
import kotlinx.coroutines.launch
import javax.inject.Inject

/** وضعیت قیمت ترب برای هر محصول. */
sealed interface TorobPriceState {
    data object Loading : TorobPriceState
    data class Success(val info: TorobPriceInfo) : TorobPriceState
    data class Error(val message: String) : TorobPriceState
}

@HiltViewModel
class SalesEnginesViewModel @Inject constructor(
    private val getProducts: GetProductUseCase,
    private val getTorobPrice: GetTorobPriceUseCase,
) : ViewModel() {

    var products by mutableStateOf<List<Products>>(emptyList())
        private set

    var isLoading by mutableStateOf(false)
        private set

    var error by mutableStateOf<String?>(null)
        private set

    // productId -> وضعیت قیمت ترب (به‌صورت جداگانه برای هر محصول جریان می‌یابد)
    val priceStates = mutableStateMapOf<Int, TorobPriceState>()

    // جستجو بر اساس نام محصول
    var searchQuery by mutableStateOf("")
        private set

    val displayedProducts: List<Products>
        get() = if (searchQuery.isBlank()) products
        else products.filter { it.name.contains(searchQuery.trim(), ignoreCase = true) }

    fun onSearchQueryChange(query: String) {
        searchQuery = query
    }

    init { load() }

    fun load() {
        if (isLoading) return
        viewModelScope.launch {
            isLoading = true
            error = null
            try {
                val list = getProducts(page = 1, perPage = 20)
                products = list
                isLoading = false
                // قیمت ترب هر محصول به‌صورت موازی و «تلاش حداکثری» گرفته می‌شود
                list.forEach { product ->
                    launch { fetchTorob(product) }
                }
            } catch (e: Exception) {
                error = "خطا در بارگذاری محصولات: ${e.message}"
                isLoading = false
            }
        }
    }

    private suspend fun fetchTorob(product: Products) {
        priceStates[product.id] = TorobPriceState.Loading
        priceStates[product.id] = try {
            TorobPriceState.Success(getTorobPrice(product.name))
        } catch (e: Exception) {
            TorobPriceState.Error(e.message ?: "خطا در دریافت قیمت ترب")
        }
    }

    fun refresh() {
        if (isLoading) return
        priceStates.clear()
        load()
    }
}

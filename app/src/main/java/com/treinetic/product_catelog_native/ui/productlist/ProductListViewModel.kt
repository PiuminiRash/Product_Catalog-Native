package com.treinetic.product_catelog_native.ui.productlist

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.treinetic.product_catelog_native.data.model.Product
import com.treinetic.product_catelog_native.data.repository.ProductRepository
import com.treinetic.product_catelog_native.ui.common.LoadStatus
import com.treinetic.product_catelog_native.ui.common.toDataError
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class ProductListViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    private val repository: ProductRepository,
) : ViewModel() {

    val searchQuery: StateFlow<String> = savedStateHandle.getStateFlow(KEY_SEARCH_QUERY, "")

    private val selectedCategory: StateFlow<String?> =
        savedStateHandle.getStateFlow(KEY_CATEGORY, null)

    private val loadStatus = MutableStateFlow(LoadStatus())

    val uiState: StateFlow<ProductListUiState> = combine(
        repository.products,
        repository.favoriteIds,
        loadStatus,
        searchQuery,
        selectedCategory,
    ) { products, favoriteIds, status, query, category ->
        when {
            products.isNotEmpty() -> {
                val categories = products
                    .map { it.category }
                    .filter { it.isNotBlank() }
                    .distinct()
                    .sorted()
                val activeCategory = category?.takeIf { it in categories }
                ProductListUiState.Success(
                    products = products.matching(query, activeCategory),
                    categories = categories,
                    selectedCategory = activeCategory,
                    favoriteIds = favoriteIds,
                    isRefreshing = status.isLoading,
                    refreshError = status.error,
                )
            }
            status.isLoading -> ProductListUiState.Loading
            status.error != null -> ProductListUiState.Error(status.error)
            else -> ProductListUiState.Empty
        }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, ProductListUiState.Loading)

    private var refreshJob: Job? = null

    init {
        refresh()
    }

    fun refresh() {
        refreshJob?.cancel()
        loadStatus.value = LoadStatus()
        refreshJob = viewModelScope.launch {
            try {
                repository.refreshProducts()
                loadStatus.value = LoadStatus(isLoading = false)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                loadStatus.value = LoadStatus(isLoading = false, error = e.toDataError())
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        savedStateHandle[KEY_SEARCH_QUERY] = query
    }

    fun onCategorySelected(category: String?) {
        savedStateHandle[KEY_CATEGORY] = category
    }

    fun onRefreshErrorShown() {
        loadStatus.update { it.copy(error = null) }
    }

    fun toggleFavorite(productId: Int) {
        viewModelScope.launch { repository.toggleFavorite(productId) }
    }

    private companion object {
        const val KEY_SEARCH_QUERY = "searchQuery"
        const val KEY_CATEGORY = "category"
    }
}

private fun List<Product>.matching(query: String, category: String?): List<Product> {
    val text = query.trim()
    return filter { product ->
        (category == null || product.category == category) &&
            product.title.contains(text, ignoreCase = true)
    }
}

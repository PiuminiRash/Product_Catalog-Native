package com.treinetic.product_catelog_native.ui.productdetail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.treinetic.product_catelog_native.data.model.Product
import com.treinetic.product_catelog_native.data.repository.ProductRepository
import com.treinetic.product_catelog_native.navigation.Screen
import com.treinetic.product_catelog_native.ui.common.DataError
import com.treinetic.product_catelog_native.ui.common.LoadStatus
import com.treinetic.product_catelog_native.ui.common.productRepository
import com.treinetic.product_catelog_native.ui.common.toDataError
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface ProductDetailUiState {
    data object Loading : ProductDetailUiState
    data class Success(val product: Product, val isFavorite: Boolean = false) : ProductDetailUiState
    data object NotFound : ProductDetailUiState
    data class Error(val error: DataError) : ProductDetailUiState
}

class ProductDetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: ProductRepository,
) : ViewModel() {

    private val productId: Int = checkNotNull(savedStateHandle[Screen.ProductDetail.ARG_PRODUCT_ID])

    private val loadStatus = MutableStateFlow(LoadStatus())

    val uiState: StateFlow<ProductDetailUiState> = combine(
        repository.observeProduct(productId),
        repository.favoriteIds,
        loadStatus,
    ) { product, ids, status ->
        when {
            product != null -> ProductDetailUiState.Success(product, productId in ids)
            status.isLoading -> ProductDetailUiState.Loading
            status.error != null -> ProductDetailUiState.Error(status.error)
            else -> ProductDetailUiState.NotFound
        }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, ProductDetailUiState.Loading)

    init {
        load()
    }

    fun load() {
        loadStatus.value = LoadStatus()
        viewModelScope.launch {
            try {
                repository.refreshProduct(productId)
                loadStatus.value = LoadStatus(isLoading = false)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                loadStatus.value = LoadStatus(isLoading = false, error = e.toDataError())
            }
        }
    }

    fun toggleFavorite() {
        viewModelScope.launch { repository.toggleFavorite(productId) }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer { ProductDetailViewModel(createSavedStateHandle(), productRepository) }
        }
    }
}

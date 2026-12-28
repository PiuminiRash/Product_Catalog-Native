package com.treinetic.product_catelog_native.ui.favorites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.treinetic.product_catelog_native.data.model.Product
import com.treinetic.product_catelog_native.data.repository.ProductRepository
import com.treinetic.product_catelog_native.ui.common.productRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface FavoritesUiState {
    data object Loading : FavoritesUiState
    data object Empty : FavoritesUiState
    data class Success(val products: List<Product>) : FavoritesUiState
}

class FavoritesViewModel(
    private val repository: ProductRepository,
) : ViewModel() {

    val uiState: StateFlow<FavoritesUiState> = repository.favorites
        .map { if (it.isEmpty()) FavoritesUiState.Empty else FavoritesUiState.Success(it) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, FavoritesUiState.Loading)

    fun toggleFavorite(productId: Int) {
        viewModelScope.launch { repository.toggleFavorite(productId) }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer { FavoritesViewModel(productRepository) }
        }
    }
}

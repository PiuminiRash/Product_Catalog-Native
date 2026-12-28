package com.treinetic.product_catelog_native.ui.productlist

import com.treinetic.product_catelog_native.data.model.Product
import com.treinetic.product_catelog_native.ui.common.DataError

sealed interface ProductListUiState {
    data object Loading : ProductListUiState

    data class Success(
        val products: List<Product>,
        val isRefreshing: Boolean = false,
        val refreshError: DataError? = null,
    ) : ProductListUiState

    data class Empty(val isRefreshing: Boolean = false) : ProductListUiState

    data class Error(val error: DataError) : ProductListUiState
}

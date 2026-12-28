package com.treinetic.product_catelog_native.ui.productdetail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import com.treinetic.product_catelog_native.data.model.Product
import com.treinetic.product_catelog_native.data.repository.ProductRepository
import com.treinetic.product_catelog_native.navigation.Screen
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class ProductDetailViewModel @JvmOverloads constructor(
    savedStateHandle: SavedStateHandle,
    repository: ProductRepository = ProductRepository(),
) : ViewModel() {

    // Navigation puts the route argument into SavedStateHandle
    private val productId: Int = checkNotNull(savedStateHandle[Screen.ProductDetail.ARG_PRODUCT_ID])

    private val _product = MutableStateFlow(repository.getProductById(productId))
    val product: StateFlow<Product?> = _product.asStateFlow()
}

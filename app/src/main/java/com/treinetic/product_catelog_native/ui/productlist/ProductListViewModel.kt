package com.treinetic.product_catelog_native.ui.productlist

import androidx.lifecycle.ViewModel
import com.treinetic.product_catelog_native.data.model.Product
import com.treinetic.product_catelog_native.data.repository.ProductRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class ProductListViewModel @JvmOverloads constructor(
    repository: ProductRepository = ProductRepository(),
) : ViewModel() {

    private val _products = MutableStateFlow(repository.getProducts())
    val products: StateFlow<List<Product>> = _products.asStateFlow()
}

package com.treinetic.product_catelog_native.ui.common

import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewmodel.CreationExtras
import com.treinetic.product_catelog_native.ProductCatalogApplication
import com.treinetic.product_catelog_native.data.repository.ProductRepository

val CreationExtras.productRepository: ProductRepository
    get() = (checkNotNull(this[APPLICATION_KEY]) as ProductCatalogApplication).productRepository

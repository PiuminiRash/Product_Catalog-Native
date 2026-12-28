package com.treinetic.product_catelog_native.data.repository

import com.treinetic.product_catelog_native.data.model.Product
import kotlinx.coroutines.flow.Flow

interface ProductRepository {

    val products: Flow<List<Product>>

    fun observeProduct(id: Int): Flow<Product?>

    suspend fun refreshProducts()

    suspend fun refreshProduct(id: Int)
}

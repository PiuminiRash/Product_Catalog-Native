package com.treinetic.product_catelog_native.data.repository

import com.treinetic.product_catelog_native.data.model.Product
import kotlinx.coroutines.flow.Flow

interface ProductRepository {

    val products: Flow<List<Product>>
    val favorites: Flow<List<Product>>
    val favoriteIds: Flow<Set<Int>>

    fun observeProduct(id: Int): Flow<Product?>

    suspend fun refreshProducts()

    suspend fun refreshProduct(id: Int)

    suspend fun toggleFavorite(id: Int)
}

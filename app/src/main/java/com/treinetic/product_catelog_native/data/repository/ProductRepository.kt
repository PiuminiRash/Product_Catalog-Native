package com.treinetic.product_catelog_native.data.repository

import com.treinetic.product_catelog_native.data.model.Product

interface ProductRepository {

    suspend fun getProducts(): List<Product>

    suspend fun getProductById(id: Int): Product?
}

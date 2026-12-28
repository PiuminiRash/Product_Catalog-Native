package com.treinetic.product_catelog_native.data.model

/** Field names match https://dummyjson.com/products, which replaces the dummy data in Task 2. */
data class Product(
    val id: Int,
    val title: String,
    val description: String,
    val category: String,
    val price: Double,
    val rating: Double,
)

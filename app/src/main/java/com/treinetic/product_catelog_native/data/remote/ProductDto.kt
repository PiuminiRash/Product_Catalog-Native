package com.treinetic.product_catelog_native.data.remote

import com.treinetic.product_catelog_native.data.model.Product

data class ProductsResponse(val products: List<ProductDto>?)

data class ProductDto(
    val id: Int?,
    val title: String?,
    val description: String?,
    val category: String?,
    val price: Double?,
    val rating: Double?,
    val thumbnail: String?,
) {
    fun toProduct(): Product? {
        if (id == null || title == null) return null
        return Product(
            id = id,
            title = title,
            description = description.orEmpty(),
            category = category.orEmpty(),
            price = price ?: 0.0,
            rating = rating ?: 0.0,
            thumbnail = thumbnail.orEmpty(),
        )
    }
}

package com.treinetic.product_catelog_native.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.treinetic.product_catelog_native.data.model.Product

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey val id: Int,
    val title: String,
    val description: String,
    val category: String,
    val price: Double,
    val rating: Double,
    val thumbnail: String,
) {
    fun toProduct() = Product(id, title, description, category, price, rating, thumbnail)
}

fun Product.toEntity() =
    ProductEntity(id, title, description, category, price, rating, thumbnail)

@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey val productId: Int,
)

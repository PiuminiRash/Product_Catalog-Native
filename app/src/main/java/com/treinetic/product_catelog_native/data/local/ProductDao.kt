package com.treinetic.product_catelog_native.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface ProductDao {

    @Query("SELECT * FROM products ORDER BY id")
    fun observeProducts(): Flow<List<ProductEntity>>

    @Query("SELECT * FROM products WHERE id = :id")
    fun observeProduct(id: Int): Flow<ProductEntity?>

    @Query(
        "SELECT products.* FROM products " +
            "INNER JOIN favorites ON products.id = favorites.productId ORDER BY products.id",
    )
    fun observeFavorites(): Flow<List<ProductEntity>>

    @Query("SELECT productId FROM favorites")
    fun observeFavoriteIds(): Flow<List<Int>>

    @Upsert
    suspend fun upsertProducts(products: List<ProductEntity>)

    @Query("DELETE FROM products")
    suspend fun deleteProducts()

    @Query("DELETE FROM products WHERE id = :id")
    suspend fun deleteProduct(id: Int)

    @Transaction
    suspend fun replaceProducts(products: List<ProductEntity>) {
        deleteProducts()
        upsertProducts(products)
    }

    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE productId = :id)")
    suspend fun isFavorite(id: Int): Boolean

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun addFavorite(favorite: FavoriteEntity)

    @Query("DELETE FROM favorites WHERE productId = :id")
    suspend fun removeFavorite(id: Int)

    @Transaction
    suspend fun toggleFavorite(id: Int) {
        if (isFavorite(id)) removeFavorite(id) else addFavorite(FavoriteEntity(id))
    }
}

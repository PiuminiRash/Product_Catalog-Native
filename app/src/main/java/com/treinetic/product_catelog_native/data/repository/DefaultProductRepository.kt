package com.treinetic.product_catelog_native.data.repository

import com.treinetic.product_catelog_native.data.local.ProductDao
import com.treinetic.product_catelog_native.data.local.ProductEntity
import com.treinetic.product_catelog_native.data.local.toEntity
import com.treinetic.product_catelog_native.data.model.Product
import com.treinetic.product_catelog_native.data.remote.ProductApi
import java.net.HttpURLConnection.HTTP_NOT_FOUND
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import retrofit2.HttpException

class DefaultProductRepository @Inject constructor(
    private val api: ProductApi,
    private val dao: ProductDao,
) : ProductRepository {

    override val products: Flow<List<Product>> =
        dao.observeProducts().map { list -> list.map(ProductEntity::toProduct) }

    override val favorites: Flow<List<Product>> =
        dao.observeFavorites().map { list -> list.map(ProductEntity::toProduct) }

    override val favoriteIds: Flow<Set<Int>> = dao.observeFavoriteIds().map { it.toSet() }

    override fun observeProduct(id: Int): Flow<Product?> =
        dao.observeProduct(id).map { it?.toProduct() }

    override suspend fun refreshProducts() {
        val remote = api.getProducts().products.orEmpty().mapNotNull { it.toProduct() }
        if (remote.isNotEmpty()) dao.replaceProducts(remote.map { it.toEntity() })
    }

    override suspend fun refreshProduct(id: Int) {
        try {
            val product = api.getProduct(id).toProduct() ?: return
            dao.upsertProducts(listOf(product.toEntity()))
        } catch (e: HttpException) {
            if (e.code() != HTTP_NOT_FOUND) throw e
            dao.deleteProduct(id)
        }
    }

    override suspend fun toggleFavorite(id: Int) = dao.toggleFavorite(id)
}

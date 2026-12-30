package com.treinetic.product_catelog_native.data.repository

import com.treinetic.product_catelog_native.data.local.FavoriteEntity
import com.treinetic.product_catelog_native.data.local.ProductDao
import com.treinetic.product_catelog_native.data.local.ProductEntity
import com.treinetic.product_catelog_native.data.remote.ProductApi
import com.treinetic.product_catelog_native.data.remote.ProductDto
import com.treinetic.product_catelog_native.data.remote.ProductsResponse
import io.mockk.coEvery
import io.mockk.mockk
import java.io.IOException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response

private fun httpError(code: Int) = HttpException(Response.error<Any>(code, "".toResponseBody()))

private class FakeDao : ProductDao {
    private val rows = MutableStateFlow<Map<Int, ProductEntity>>(emptyMap())
    private val favoriteRows = MutableStateFlow<Set<Int>>(emptySet())

    override fun observeProducts() = rows.map { it.values.sortedBy(ProductEntity::id) }
    override fun observeProduct(id: Int) = rows.map { it[id] }
    override fun observeFavorites() =
        combine(rows, favoriteRows) { all, ids -> all.values.filter { it.id in ids } }
    override fun observeFavoriteIds() = favoriteRows.map { it.toList() }
    override suspend fun upsertProducts(products: List<ProductEntity>) {
        rows.value = rows.value + products.associateBy { it.id }
    }
    override suspend fun deleteProducts() { rows.value = emptyMap() }
    override suspend fun deleteProduct(id: Int) { rows.value = rows.value - id }
    override suspend fun isFavorite(id: Int) = id in favoriteRows.value
    override suspend fun addFavorite(favorite: FavoriteEntity) {
        favoriteRows.value = favoriteRows.value + favorite.productId
    }
    override suspend fun removeFavorite(id: Int) { favoriteRows.value = favoriteRows.value - id }
}

class DefaultProductRepositoryTest {

    private val api = mockk<ProductApi>()
    private val repository = DefaultProductRepository(api, FakeDao())

    private fun dto(id: Int, title: String = "Product $id") =
        ProductDto(id, title, "Description", "beauty", 9.99, 2.5, "url")

    private fun apiReturns(vararg products: ProductDto) {
        coEvery { api.getProducts(any()) } returns ProductsResponse(products.toList())
    }

    private suspend fun savedTitles() = repository.products.first().map { it.title }

    @Test
    fun refresh_savesApiProducts() = runTest {
        apiReturns(dto(1, "Mascara"))
        repository.refreshProducts()
        assertEquals(listOf("Mascara"), savedTitles())
    }

    @Test
    fun refresh_twice_noDuplicates_andDropsRemovedItems() = runTest {
        apiReturns(dto(1), dto(2), dto(1))
        repository.refreshProducts()
        apiReturns(dto(1))
        repository.refreshProducts()
        assertEquals(listOf("Product 1"), savedTitles())
    }

    @Test
    fun refresh_offline_keepsSavedProducts() = runTest {
        apiReturns(dto(1))
        repository.refreshProducts()
        coEvery { api.getProducts(any()) } throws IOException()
        assertThrows(IOException::class.java) { runBlocking { repository.refreshProducts() } }
        assertEquals(listOf("Product 1"), savedTitles())
    }

    @Test
    fun refresh_skipsBrokenItems() = runTest {
        apiReturns(dto(1), ProductDto(null, null, null, null, null, null, null))
        repository.refreshProducts()
        assertEquals(listOf("Product 1"), savedTitles())
    }

    @Test
    fun refresh_emptyResponse_keepsSavedProducts() = runTest {
        apiReturns(dto(1))
        repository.refreshProducts()
        coEvery { api.getProducts(any()) } returns ProductsResponse(null)
        repository.refreshProducts()
        assertEquals(listOf("Product 1"), savedTitles())
    }

    @Test
    fun refresh_keepsFavorites() = runTest {
        apiReturns(dto(1), dto(2))
        repository.refreshProducts()
        repository.toggleFavorite(2)
        repository.refreshProducts()
        assertEquals(listOf(2), repository.favorites.first().map { it.id })
    }

    @Test
    fun toggleFavorite_twice_removesIt() = runTest {
        repository.toggleFavorite(1)
        repository.toggleFavorite(1)
        assertTrue(repository.favoriteIds.first().isEmpty())
    }

    @Test
    fun refreshProduct_updatesSavedCopy() = runTest {
        apiReturns(dto(1, "Old title"))
        repository.refreshProducts()
        coEvery { api.getProduct(1) } returns dto(1, "New title")
        repository.refreshProduct(1)
        assertEquals(listOf("New title"), savedTitles())
    }

    @Test
    fun refreshProduct_404_removesSavedCopy() = runTest {
        apiReturns(dto(1))
        repository.refreshProducts()
        coEvery { api.getProduct(1) } throws httpError(404)
        repository.refreshProduct(1)
        assertTrue(savedTitles().isEmpty())
    }

    @Test
    fun refreshProduct_serverError_throws() {
        coEvery { api.getProduct(1) } throws httpError(500)
        assertThrows(HttpException::class.java) { runBlocking { repository.refreshProduct(1) } }
    }
}

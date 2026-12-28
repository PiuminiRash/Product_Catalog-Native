package com.treinetic.product_catelog_native.data.repository

import com.treinetic.product_catelog_native.data.local.ProductDao
import com.treinetic.product_catelog_native.data.local.ProductEntity
import com.treinetic.product_catelog_native.data.remote.ProductApi
import com.treinetic.product_catelog_native.data.remote.ProductDto
import com.treinetic.product_catelog_native.data.remote.ProductsResponse
import java.io.IOException
import kotlinx.coroutines.flow.MutableStateFlow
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

private class FakeApi : ProductApi {
    var list: List<ProductDto>? = emptyList()
    var failure: Throwable? = null

    override suspend fun getProducts(limit: Int): ProductsResponse {
        failure?.let { throw it }
        return ProductsResponse(list)
    }

    override suspend fun getProduct(id: Int): ProductDto {
        failure?.let { throw it }
        return list?.find { it.id == id } ?: throw httpError(404)
    }
}

private fun httpError(code: Int) = HttpException(Response.error<Any>(code, "".toResponseBody()))

private class FakeDao : ProductDao {
    private val rows = MutableStateFlow<Map<Int, ProductEntity>>(emptyMap())

    override fun observeProducts() = rows.map { it.values.sortedBy(ProductEntity::id) }
    override fun observeProduct(id: Int) = rows.map { it[id] }
    override suspend fun upsertProducts(products: List<ProductEntity>) {
        rows.value = rows.value + products.associateBy { it.id }
    }
    override suspend fun deleteProducts() { rows.value = emptyMap() }
    override suspend fun deleteProduct(id: Int) { rows.value = rows.value - id }
}

class DefaultProductRepositoryTest {

    private val api = FakeApi()
    private val repository = DefaultProductRepository(api, FakeDao())

    private fun dto(id: Int, title: String = "Product $id") =
        ProductDto(id, title, "Description", "beauty", 9.99, 2.5, "url")

    private suspend fun savedTitles() = repository.products.first().map { it.title }

    @Test
    fun refresh_savesApiProducts() = runTest {
        api.list = listOf(dto(1, "Mascara"))
        repository.refreshProducts()
        assertEquals(listOf("Mascara"), savedTitles())
    }

    @Test
    fun refresh_twice_noDuplicates_andDropsRemovedItems() = runTest {
        api.list = listOf(dto(1), dto(2), dto(1))
        repository.refreshProducts()
        api.list = listOf(dto(1))
        repository.refreshProducts()
        assertEquals(listOf("Product 1"), savedTitles())
    }

    @Test
    fun refresh_offline_keepsSavedProducts() = runTest {
        api.list = listOf(dto(1))
        repository.refreshProducts()
        api.failure = IOException()
        assertThrows(IOException::class.java) { runBlocking { repository.refreshProducts() } }
        assertEquals(listOf("Product 1"), savedTitles())
    }

    @Test
    fun refresh_skipsBrokenItems() = runTest {
        api.list = listOf(dto(1), ProductDto(null, null, null, null, null, null, null))
        repository.refreshProducts()
        assertEquals(listOf("Product 1"), savedTitles())
    }

    @Test
    fun refresh_emptyResponse_keepsSavedProducts() = runTest {
        api.list = listOf(dto(1))
        repository.refreshProducts()
        api.list = null
        repository.refreshProducts()
        assertEquals(listOf("Product 1"), savedTitles())
    }

    @Test
    fun refreshProduct_404_removesSavedCopy() = runTest {
        api.list = listOf(dto(1))
        repository.refreshProducts()
        api.list = emptyList()
        repository.refreshProduct(1)
        assertTrue(savedTitles().isEmpty())
    }

    @Test
    fun refreshProduct_serverError_throws() {
        api.failure = httpError(500)
        assertThrows(HttpException::class.java) { runBlocking { repository.refreshProduct(1) } }
    }
}

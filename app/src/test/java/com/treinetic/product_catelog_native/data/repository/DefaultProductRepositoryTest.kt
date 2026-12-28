package com.treinetic.product_catelog_native.data.repository

import com.treinetic.product_catelog_native.data.remote.ProductApi
import com.treinetic.product_catelog_native.data.remote.ProductDto
import com.treinetic.product_catelog_native.data.remote.ProductsResponse
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response

class DefaultProductRepositoryTest {

    private val dto = ProductDto(1, "Mascara", "Long lasting", "beauty", 9.99, 2.5, "url")

    private fun repository(list: List<ProductDto>? = listOf(dto), errorCode: Int? = null) =
        DefaultProductRepository(object : ProductApi {
            override suspend fun getProducts(limit: Int) = ProductsResponse(list)

            override suspend fun getProduct(id: Int): ProductDto {
                errorCode?.let { throw HttpException(Response.error<Any>(it, "".toResponseBody())) }
                return dto
            }
        })

    @Test
    fun getProducts_mapsApiFields() = runTest {
        val product = repository().getProducts().single()
        assertEquals("Mascara", product.title)
        assertEquals(9.99, product.price, 0.0)
        assertEquals("url", product.thumbnail)
    }

    @Test
    fun getProducts_skipsBrokenAndDuplicateItems() = runTest {
        val broken = ProductDto(null, null, null, null, null, null, null)
        assertEquals(listOf(1), repository(listOf(dto, broken, dto)).getProducts().map { it.id })
    }

    @Test
    fun getProducts_missingList_returnsEmpty() = runTest {
        assertEquals(0, repository(list = null).getProducts().size)
    }

    @Test
    fun getProductById_404_returnsNull() = runTest {
        assertNull(repository(errorCode = 404).getProductById(999))
    }

    @Test(expected = HttpException::class)
    fun getProductById_serverError_throws() = runTest {
        repository(errorCode = 500).getProductById(1)
    }
}

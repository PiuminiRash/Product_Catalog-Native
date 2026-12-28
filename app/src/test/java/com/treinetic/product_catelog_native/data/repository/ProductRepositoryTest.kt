package com.treinetic.product_catelog_native.data.repository

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ProductRepositoryTest {

    private val repository = ProductRepository()

    @Test
    fun products_haveUniqueIds() {
        val ids = repository.getProducts().map { it.id }
        assertTrue(ids.isNotEmpty())
        assertEquals(ids.size, ids.toSet().size)
    }

    @Test
    fun getProductById_returnsMatchingProduct() {
        assertEquals(1, repository.getProductById(1)?.id)
    }

    @Test
    fun getProductById_unknownId_returnsNull() {
        assertNull(repository.getProductById(-1))
    }
}

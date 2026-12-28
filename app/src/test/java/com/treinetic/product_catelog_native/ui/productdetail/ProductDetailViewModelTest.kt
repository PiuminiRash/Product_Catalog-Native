package com.treinetic.product_catelog_native.ui.productdetail

import androidx.lifecycle.SavedStateHandle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ProductDetailViewModelTest {

    private fun viewModelFor(productId: Int) =
        ProductDetailViewModel(SavedStateHandle(mapOf("productId" to productId)))

    @Test
    fun knownId_exposesProduct() {
        assertEquals(2, viewModelFor(2).product.value?.id)
    }

    @Test
    fun unknownId_exposesNull() {
        assertNull(viewModelFor(-1).product.value)
    }
}

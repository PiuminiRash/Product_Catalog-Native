package com.treinetic.product_catelog_native.ui.productdetail

import androidx.lifecycle.SavedStateHandle
import com.treinetic.product_catelog_native.FakeProductRepository
import com.treinetic.product_catelog_native.MainDispatcherRule
import com.treinetic.product_catelog_native.product
import com.treinetic.product_catelog_native.ui.common.DataError
import java.io.IOException
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class ProductDetailViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = FakeProductRepository().apply { remote = listOf(product(2)) }

    private fun viewModelFor(productId: Int) =
        ProductDetailViewModel(SavedStateHandle(mapOf("productId" to productId)), repository)

    @Test
    fun knownId_exposesProduct() {
        assertEquals(ProductDetailUiState.Success(product(2)), viewModelFor(2).uiState.value)
    }

    @Test
    fun unknownId_isNotFound() {
        assertEquals(ProductDetailUiState.NotFound, viewModelFor(-1).uiState.value)
    }

    @Test
    fun noInternet_nothingSaved_isError() {
        repository.failure = IOException()
        assertEquals(ProductDetailUiState.Error(DataError.NO_INTERNET), viewModelFor(2).uiState.value)
    }

    @Test
    fun noInternet_showsSavedProduct() {
        repository.saved.value = listOf(product(2))
        repository.failure = IOException()
        assertEquals(ProductDetailUiState.Success(product(2)), viewModelFor(2).uiState.value)
    }

    @Test
    fun toggleFavorite_marksProduct() {
        val viewModel = viewModelFor(2)
        viewModel.toggleFavorite()
        assertEquals(
            ProductDetailUiState.Success(product(2), isFavorite = true),
            viewModel.uiState.value,
        )
    }
}

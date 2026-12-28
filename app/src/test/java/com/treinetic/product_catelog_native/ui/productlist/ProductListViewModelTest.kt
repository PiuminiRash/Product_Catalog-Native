package com.treinetic.product_catelog_native.ui.productlist

import com.treinetic.product_catelog_native.FakeProductRepository
import com.treinetic.product_catelog_native.MainDispatcherRule
import com.treinetic.product_catelog_native.product
import com.treinetic.product_catelog_native.ui.common.DataError
import java.io.IOException
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class ProductListViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = FakeProductRepository()

    @Test
    fun load_success() {
        repository.remote = listOf(product(1))
        val state = ProductListViewModel(repository).uiState.value
        assertEquals(ProductListUiState.Success(listOf(product(1))), state)
    }

    @Test
    fun load_noProducts_isEmpty() {
        assertEquals(ProductListUiState.Empty, ProductListViewModel(repository).uiState.value)
    }

    @Test
    fun noInternet_nothingSaved_isError() {
        repository.failure = IOException()
        assertEquals(
            ProductListUiState.Error(DataError.NO_INTERNET),
            ProductListViewModel(repository).uiState.value,
        )
    }

    @Test
    fun noInternet_showsSavedProducts() {
        repository.saved.value = listOf(product(1))
        repository.failure = IOException()
        assertEquals(
            ProductListUiState.Success(listOf(product(1)), refreshError = DataError.NO_INTERNET),
            ProductListViewModel(repository).uiState.value,
        )
    }

    @Test
    fun retry_afterError_loadsProducts() {
        repository.failure = IOException()
        val viewModel = ProductListViewModel(repository)
        repository.failure = null
        repository.remote = listOf(product(1))
        viewModel.refresh()
        assertEquals(ProductListUiState.Success(listOf(product(1))), viewModel.uiState.value)
    }

    @Test
    fun toggleFavorite_marksProduct() {
        repository.remote = listOf(product(1))
        val viewModel = ProductListViewModel(repository)
        viewModel.toggleFavorite(1)
        assertEquals(
            ProductListUiState.Success(listOf(product(1)), favoriteIds = setOf(1)),
            viewModel.uiState.value,
        )
    }
}

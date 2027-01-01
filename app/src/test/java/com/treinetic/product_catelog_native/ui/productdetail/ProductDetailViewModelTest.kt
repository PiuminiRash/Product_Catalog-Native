package com.treinetic.product_catelog_native.ui.productdetail

import androidx.lifecycle.SavedStateHandle
import com.treinetic.product_catelog_native.MainDispatcherRule
import com.treinetic.product_catelog_native.data.model.Product
import com.treinetic.product_catelog_native.data.repository.ProductRepository
import com.treinetic.product_catelog_native.product
import com.treinetic.product_catelog_native.ui.common.DataError
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import java.io.IOException
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class ProductDetailViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val savedProduct = MutableStateFlow<Product?>(null)
    private val savedFavoriteIds = MutableStateFlow<Set<Int>>(emptySet())

    private val repository = mockk<ProductRepository>(relaxUnitFun = true) {
        every { observeProduct(2) } returns savedProduct
        every { favoriteIds } returns savedFavoriteIds
    }

    private fun createViewModel() =
        ProductDetailViewModel(SavedStateHandle(mapOf("productId" to 2)), repository)

    @Test
    fun load_showsProductFromApi() {
        coEvery { repository.refreshProduct(2) } answers { savedProduct.value = product(2) }
        assertEquals(ProductDetailUiState.Success(product(2)), createViewModel().uiState.value)
    }

    @Test
    fun load_unknownProduct_isNotFound() {
        assertEquals(ProductDetailUiState.NotFound, createViewModel().uiState.value)
    }

    @Test
    fun noInternet_nothingSaved_isError() {
        coEvery { repository.refreshProduct(2) } throws IOException()
        assertEquals(
            ProductDetailUiState.Error(DataError.NO_INTERNET),
            createViewModel().uiState.value,
        )
    }

    @Test
    fun serverError_nothingSaved_isUnknownError() {
        coEvery { repository.refreshProduct(2) } throws IllegalStateException()
        assertEquals(
            ProductDetailUiState.Error(DataError.UNKNOWN),
            createViewModel().uiState.value,
        )
    }

    @Test
    fun noInternet_showsSavedProduct() {
        savedProduct.value = product(2)
        coEvery { repository.refreshProduct(2) } throws IOException()
        assertEquals(ProductDetailUiState.Success(product(2)), createViewModel().uiState.value)
    }

    @Test
    fun favoriteProduct_isMarked() {
        savedProduct.value = product(2)
        savedFavoriteIds.value = setOf(2)
        assertEquals(
            ProductDetailUiState.Success(product(2), isFavorite = true),
            createViewModel().uiState.value,
        )
    }

    @Test
    fun toggleFavorite_callsRepository() {
        createViewModel().toggleFavorite()
        coVerify(exactly = 1) { repository.toggleFavorite(2) }
    }
}

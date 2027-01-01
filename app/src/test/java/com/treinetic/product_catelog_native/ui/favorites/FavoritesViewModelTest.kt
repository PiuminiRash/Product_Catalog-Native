package com.treinetic.product_catelog_native.ui.favorites

import com.treinetic.product_catelog_native.MainDispatcherRule
import com.treinetic.product_catelog_native.data.model.Product
import com.treinetic.product_catelog_native.data.repository.ProductRepository
import com.treinetic.product_catelog_native.product
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class FavoritesViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val savedFavorites = MutableStateFlow<List<Product>>(emptyList())

    private val repository = mockk<ProductRepository>(relaxUnitFun = true) {
        every { favorites } returns savedFavorites
    }

    @Test
    fun noFavorites_isEmpty() {
        assertEquals(FavoritesUiState.Empty, FavoritesViewModel(repository).uiState.value)
    }

    @Test
    fun favorites_updateWhenRepositoryChanges() {
        val viewModel = FavoritesViewModel(repository)
        savedFavorites.value = listOf(product(1))
        assertEquals(FavoritesUiState.Success(listOf(product(1))), viewModel.uiState.value)
        savedFavorites.value = emptyList()
        assertEquals(FavoritesUiState.Empty, viewModel.uiState.value)
    }

    @Test
    fun toggleFavorite_callsRepository() {
        FavoritesViewModel(repository).toggleFavorite(1)
        coVerify(exactly = 1) { repository.toggleFavorite(1) }
    }
}

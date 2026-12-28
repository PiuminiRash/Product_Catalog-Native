package com.treinetic.product_catelog_native.ui.favorites

import com.treinetic.product_catelog_native.FakeProductRepository
import com.treinetic.product_catelog_native.MainDispatcherRule
import com.treinetic.product_catelog_native.product
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class FavoritesViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = FakeProductRepository().apply { saved.value = listOf(product(1)) }

    @Test
    fun noFavorites_isEmpty() {
        assertEquals(FavoritesUiState.Empty, FavoritesViewModel(repository).uiState.value)
    }

    @Test
    fun toggle_addsThenRemoves() {
        val viewModel = FavoritesViewModel(repository)
        viewModel.toggleFavorite(1)
        assertEquals(FavoritesUiState.Success(listOf(product(1))), viewModel.uiState.value)
        viewModel.toggleFavorite(1)
        assertEquals(FavoritesUiState.Empty, viewModel.uiState.value)
    }
}

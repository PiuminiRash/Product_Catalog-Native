package com.treinetic.product_catelog_native.ui.productlist

import androidx.lifecycle.SavedStateHandle
import com.treinetic.product_catelog_native.FakeProductRepository
import com.treinetic.product_catelog_native.MainDispatcherRule
import com.treinetic.product_catelog_native.data.model.Product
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

    private val catalog = listOf(
        product(1, "Red Lipstick", "beauty"),
        product(2, "Red Shoes", "mens-shoes"),
        product(3, "Powder Canister", "beauty"),
    )

    private fun createViewModel(savedState: SavedStateHandle = SavedStateHandle()) =
        ProductListViewModel(savedState, repository)

    private fun success(
        products: List<Product>,
        favoriteIds: Set<Int> = emptySet(),
        refreshError: DataError? = null,
    ) = ProductListUiState.Success(
        products = products,
        categories = listOf("category"),
        favoriteIds = favoriteIds,
        refreshError = refreshError,
    )

    private fun ProductListViewModel.shownIds() =
        (uiState.value as ProductListUiState.Success).products.map { it.id }

    @Test
    fun load_success() {
        repository.remote = listOf(product(1))
        val state = createViewModel().uiState.value
        assertEquals(success(listOf(product(1))), state)
    }

    @Test
    fun load_noProducts_isEmpty() {
        assertEquals(ProductListUiState.Empty, createViewModel().uiState.value)
    }

    @Test
    fun noInternet_nothingSaved_isError() {
        repository.failure = IOException()
        assertEquals(
            ProductListUiState.Error(DataError.NO_INTERNET),
            createViewModel().uiState.value,
        )
    }

    @Test
    fun noInternet_showsSavedProducts() {
        repository.saved.value = listOf(product(1))
        repository.failure = IOException()
        assertEquals(
            success(listOf(product(1)), refreshError = DataError.NO_INTERNET),
            createViewModel().uiState.value,
        )
    }

    @Test
    fun retry_afterError_loadsProducts() {
        repository.failure = IOException()
        val viewModel = createViewModel()
        repository.failure = null
        repository.remote = listOf(product(1))
        viewModel.refresh()
        assertEquals(success(listOf(product(1))), viewModel.uiState.value)
    }

    @Test
    fun toggleFavorite_marksProduct() {
        repository.remote = listOf(product(1))
        val viewModel = createViewModel()
        viewModel.toggleFavorite(1)
        assertEquals(
            success(listOf(product(1)), favoriteIds = setOf(1)),
            viewModel.uiState.value,
        )
    }

    @Test
    fun categories_areUniqueAndSorted() {
        repository.remote = catalog
        val state = createViewModel().uiState.value as ProductListUiState.Success
        assertEquals(listOf("beauty", "mens-shoes"), state.categories)
    }

    @Test
    fun search_ignoresCaseAndOuterSpaces() {
        repository.remote = catalog
        val viewModel = createViewModel()
        viewModel.onSearchQueryChange("  rEd ")
        assertEquals(listOf(1, 2), viewModel.shownIds())
    }

    @Test
    fun searchAndCategory_workTogether() {
        repository.remote = catalog
        val viewModel = createViewModel()
        viewModel.onSearchQueryChange("red")
        viewModel.onCategorySelected("beauty")
        assertEquals(listOf(1), viewModel.shownIds())
    }

    @Test
    fun clearingFilters_showsAllProducts() {
        repository.remote = catalog
        val viewModel = createViewModel()
        viewModel.onSearchQueryChange("red")
        viewModel.onCategorySelected("beauty")
        viewModel.onSearchQueryChange("")
        viewModel.onCategorySelected(null)
        assertEquals(listOf(1, 2, 3), viewModel.shownIds())
    }

    @Test
    fun search_withoutMatch_showsNoProducts() {
        repository.remote = catalog
        val viewModel = createViewModel()
        viewModel.onSearchQueryChange("laptop")
        assertEquals(emptyList<Int>(), viewModel.shownIds())
    }

    @Test
    fun selectedCategory_missingAfterRefresh_showsAllProducts() {
        repository.remote = catalog
        val viewModel = createViewModel()
        viewModel.onCategorySelected("mens-shoes")
        repository.remote = catalog.filter { it.category == "beauty" }
        viewModel.refresh()
        assertEquals(listOf(1, 3), viewModel.shownIds())
    }

    @Test
    fun filters_areRestoredFromSavedState() {
        repository.remote = catalog
        val savedState = SavedStateHandle()
        createViewModel(savedState).apply {
            onSearchQueryChange("red")
            onCategorySelected("beauty")
        }
        assertEquals(listOf(1), createViewModel(savedState).shownIds())
    }
}

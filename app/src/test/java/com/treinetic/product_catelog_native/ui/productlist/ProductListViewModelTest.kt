package com.treinetic.product_catelog_native.ui.productlist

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

class ProductListViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val savedProducts = MutableStateFlow<List<Product>>(emptyList())
    private val savedFavoriteIds = MutableStateFlow<Set<Int>>(emptySet())

    private val repository = mockk<ProductRepository>(relaxUnitFun = true) {
        every { products } returns savedProducts
        every { favoriteIds } returns savedFavoriteIds
    }

    private val catalog = listOf(
        product(1, "Red Lipstick", "beauty"),
        product(2, "Red Shoes", "mens-shoes"),
        product(3, "Powder Canister", "beauty"),
    )

    private fun apiReturns(products: List<Product>) {
        coEvery { repository.refreshProducts() } answers { savedProducts.value = products }
    }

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
        apiReturns(listOf(product(1)))
        val state = createViewModel().uiState.value
        assertEquals(success(listOf(product(1))), state)
    }

    @Test
    fun load_noProducts_isEmpty() {
        assertEquals(ProductListUiState.Empty, createViewModel().uiState.value)
    }

    @Test
    fun noInternet_nothingSaved_isError() {
        coEvery { repository.refreshProducts() } throws IOException()
        assertEquals(
            ProductListUiState.Error(DataError.NO_INTERNET),
            createViewModel().uiState.value,
        )
    }

    @Test
    fun noInternet_showsSavedProducts() {
        savedProducts.value = listOf(product(1))
        coEvery { repository.refreshProducts() } throws IOException()
        assertEquals(
            success(listOf(product(1)), refreshError = DataError.NO_INTERNET),
            createViewModel().uiState.value,
        )
    }

    @Test
    fun retry_afterError_loadsProducts() {
        coEvery { repository.refreshProducts() } throws IOException()
        val viewModel = createViewModel()
        apiReturns(listOf(product(1)))
        viewModel.refresh()
        assertEquals(success(listOf(product(1))), viewModel.uiState.value)
    }

    @Test
    fun refreshError_isClearedAfterShown() {
        savedProducts.value = listOf(product(1))
        coEvery { repository.refreshProducts() } throws IOException()
        val viewModel = createViewModel()
        viewModel.onRefreshErrorShown()
        assertEquals(success(listOf(product(1))), viewModel.uiState.value)
    }

    @Test
    fun favoriteProducts_areMarked() {
        apiReturns(listOf(product(1)))
        savedFavoriteIds.value = setOf(1)
        assertEquals(
            success(listOf(product(1)), favoriteIds = setOf(1)),
            createViewModel().uiState.value,
        )
    }

    @Test
    fun toggleFavorite_callsRepository() {
        createViewModel().toggleFavorite(1)
        coVerify(exactly = 1) { repository.toggleFavorite(1) }
    }

    @Test
    fun categories_areUniqueAndSorted() {
        apiReturns(catalog)
        val state = createViewModel().uiState.value as ProductListUiState.Success
        assertEquals(listOf("beauty", "mens-shoes"), state.categories)
    }

    @Test
    fun search_ignoresCaseAndOuterSpaces() {
        apiReturns(catalog)
        val viewModel = createViewModel()
        viewModel.onSearchQueryChange("  rEd ")
        assertEquals(listOf(1, 2), viewModel.shownIds())
    }

    @Test
    fun searchAndCategory_workTogether() {
        apiReturns(catalog)
        val viewModel = createViewModel()
        viewModel.onSearchQueryChange("red")
        viewModel.onCategorySelected("beauty")
        assertEquals(listOf(1), viewModel.shownIds())
    }

    @Test
    fun clearingFilters_showsAllProducts() {
        apiReturns(catalog)
        val viewModel = createViewModel()
        viewModel.onSearchQueryChange("red")
        viewModel.onCategorySelected("beauty")
        viewModel.onSearchQueryChange("")
        viewModel.onCategorySelected(null)
        assertEquals(listOf(1, 2, 3), viewModel.shownIds())
    }

    @Test
    fun search_withoutMatch_showsNoProducts() {
        apiReturns(catalog)
        val viewModel = createViewModel()
        viewModel.onSearchQueryChange("laptop")
        assertEquals(emptyList<Int>(), viewModel.shownIds())
    }

    @Test
    fun selectedCategory_missingAfterRefresh_showsAllProducts() {
        apiReturns(catalog)
        val viewModel = createViewModel()
        viewModel.onCategorySelected("mens-shoes")
        apiReturns(catalog.filter { it.category == "beauty" })
        viewModel.refresh()
        assertEquals(listOf(1, 3), viewModel.shownIds())
    }

    @Test
    fun filters_areRestoredFromSavedState() {
        apiReturns(catalog)
        val savedState = SavedStateHandle()
        createViewModel(savedState).apply {
            onSearchQueryChange("red")
            onCategorySelected("beauty")
        }
        assertEquals(listOf(1), createViewModel(savedState).shownIds())
    }
}

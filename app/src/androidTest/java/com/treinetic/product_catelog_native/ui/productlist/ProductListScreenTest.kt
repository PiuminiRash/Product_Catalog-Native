package com.treinetic.product_catelog_native.ui.productlist

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.lifecycle.SavedStateHandle
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.treinetic.product_catelog_native.data.model.Product
import com.treinetic.product_catelog_native.data.repository.ProductRepository
import com.treinetic.product_catelog_native.ui.theme.ProductCatelogNativeTheme
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ProductListScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private var openedProductId: Int? = null
    private var favoritesOpened = false

    @Before
    fun showScreen() {
        val viewModel = ProductListViewModel(SavedStateHandle(), FakeProductRepository())
        composeRule.setContent {
            ProductCatelogNativeTheme {
                ProductListScreen(
                    onProductClick = { openedProductId = it },
                    onFavoritesClick = { favoritesOpened = true },
                    viewModel = viewModel,
                )
            }
        }
    }

    @Test
    fun showsProducts() {
        composeRule.onNodeWithText("Red Lipstick").assertIsDisplayed()
        composeRule.onNodeWithText("Leather Shoes").assertIsDisplayed()
        composeRule.onNodeWithText("$12.99").assertIsDisplayed()
    }

    @Test
    fun search_showsOnlyMatchingProducts() {
        composeRule.onNodeWithText("Search products").performTextInput("lip")
        composeRule.onNodeWithText("Red Lipstick").assertIsDisplayed()
        composeRule.onNodeWithText("Leather Shoes").assertDoesNotExist()
    }

    @Test
    fun search_withoutMatch_showsMessage() {
        composeRule.onNodeWithText("Search products").performTextInput("laptop")
        composeRule.onNodeWithText("No products match your search.").assertIsDisplayed()
    }

    @Test
    fun categoryChip_filtersProducts() {
        composeRule.onNode(hasText("Mens shoes") and isSelectable()).performClick()
        composeRule.onNodeWithText("Leather Shoes").assertIsDisplayed()
        composeRule.onNodeWithText("Red Lipstick").assertDoesNotExist()
    }

    @Test
    fun productClick_opensThatProduct() {
        composeRule.onNodeWithText("Leather Shoes").performClick()
        composeRule.runOnIdle { assertEquals(2, openedProductId) }
    }

    @Test
    fun favoritesIcon_opensFavorites() {
        composeRule.onNodeWithContentDescription("Favorites").performClick()
        composeRule.runOnIdle { assertEquals(true, favoritesOpened) }
    }
}

private class FakeProductRepository : ProductRepository {

    override val products = MutableStateFlow(
        listOf(
            Product(1, "Red Lipstick", "Description", "beauty", 12.99, 4.4, ""),
            Product(2, "Leather Shoes", "Description", "mens-shoes", 49.99, 4.1, ""),
        ),
    )
    override val favoriteIds = MutableStateFlow<Set<Int>>(emptySet())
    override val favorites: Flow<List<Product>> =
        products.map { list -> list.filter { it.id in favoriteIds.value } }

    override fun observeProduct(id: Int): Flow<Product?> =
        products.map { list -> list.find { it.id == id } }

    override suspend fun refreshProducts() = Unit

    override suspend fun refreshProduct(id: Int) = Unit

    override suspend fun toggleFavorite(id: Int) = Unit
}

package com.treinetic.product_catelog_native.ui.productlist

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.treinetic.product_catelog_native.R
import com.treinetic.product_catelog_native.ui.common.LoadingView
import com.treinetic.product_catelog_native.ui.common.MessageView
import com.treinetic.product_catelog_native.ui.components.AppTitle
import com.treinetic.product_catelog_native.ui.components.ProductGrid
import kotlinx.coroutines.Dispatchers

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductListScreen(
    onProductClick: (Int) -> Unit,
    onFavoritesClick: () -> Unit,
    viewModel: ProductListViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery
        .collectAsStateWithLifecycle(context = Dispatchers.Main.immediate)
    val snackbarHostState = remember { SnackbarHostState() }

    val refreshError = (uiState as? ProductListUiState.Success)?.refreshError
    if (refreshError != null) {
        val message = stringResource(refreshError.messageRes)
        LaunchedEffect(refreshError) {
            snackbarHostState.showSnackbar(message)
            viewModel.onRefreshErrorShown()
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { AppTitle(style = MaterialTheme.typography.titleLarge) },
                actions = {
                    IconButton(onClick = onFavoritesClick) {
                        Icon(
                            painter = painterResource(R.drawable.ic_favorite_border),
                            contentDescription = stringResource(R.string.favorites),
                        )
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        val contentModifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)

        when (val state = uiState) {
            ProductListUiState.Loading -> LoadingView(contentModifier)
            is ProductListUiState.Error -> MessageView(
                message = stringResource(state.error.messageRes),
                modifier = contentModifier,
                onRetry = viewModel::refresh,
            )
            ProductListUiState.Empty -> PullToRefreshBox(
                isRefreshing = false,
                onRefresh = viewModel::refresh,
                modifier = contentModifier,
            ) {
                MessageView(message = stringResource(R.string.no_products))
            }
            is ProductListUiState.Success -> Column(modifier = contentModifier) {
                SearchField(
                    query = searchQuery,
                    onQueryChange = viewModel::onSearchQueryChange,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
                CategoryFilter(
                    categories = state.categories,
                    selectedCategory = state.selectedCategory,
                    onCategorySelected = viewModel::onCategorySelected,
                    modifier = Modifier.padding(top = 8.dp),
                )
                PullToRefreshBox(
                    isRefreshing = state.isRefreshing,
                    onRefresh = viewModel::refresh,
                    modifier = Modifier.weight(1f),
                ) {
                    if (state.products.isEmpty()) {
                        MessageView(message = stringResource(R.string.no_matching_products))
                    } else {
                        ProductGrid(
                            products = state.products,
                            favoriteIds = state.favoriteIds,
                            onProductClick = onProductClick,
                            onFavoriteClick = viewModel::toggleFavorite,
                            state = rememberSaveable(
                                searchQuery,
                                state.selectedCategory,
                                saver = LazyGridState.Saver,
                            ) { LazyGridState() },
                            header = if (searchQuery.isBlank() && state.selectedCategory == null) {
                                { WelcomeBanner(imageUrl = state.products.first().thumbnail) }
                            } else {
                                null
                            },
                        )
                    }
                }
            }
        }
    }
}

package com.treinetic.product_catelog_native.ui.productlist

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.treinetic.product_catelog_native.R
import com.treinetic.product_catelog_native.ui.common.LoadingView
import com.treinetic.product_catelog_native.ui.common.MessageView
import com.treinetic.product_catelog_native.ui.components.ProductGrid

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductListScreen(
    onProductClick: (Int) -> Unit,
    onFavoritesClick: () -> Unit,
    viewModel: ProductListViewModel = viewModel(factory = ProductListViewModel.Factory),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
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
            TopAppBar(
                title = { Text(stringResource(R.string.app_name)) },
                actions = {
                    IconButton(onClick = onFavoritesClick) {
                        Icon(
                            painter = painterResource(R.drawable.ic_favorite),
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
            is ProductListUiState.Success -> PullToRefreshBox(
                isRefreshing = state.isRefreshing,
                onRefresh = viewModel::refresh,
                modifier = contentModifier,
            ) {
                ProductGrid(
                    products = state.products,
                    favoriteIds = state.favoriteIds,
                    onProductClick = onProductClick,
                    onFavoriteClick = viewModel::toggleFavorite,
                )
            }
        }
    }
}

package com.treinetic.product_catelog_native.ui.favorites

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
fun FavoritesScreen(
    onProductClick: (Int) -> Unit,
    onBackClick: () -> Unit,
    viewModel: FavoritesViewModel = viewModel(factory = FavoritesViewModel.Factory),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.favorites)) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            painter = painterResource(R.drawable.ic_arrow_back),
                            contentDescription = stringResource(R.string.back),
                        )
                    }
                },
            )
        },
    ) { innerPadding ->
        val contentModifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)

        when (val state = uiState) {
            FavoritesUiState.Loading -> LoadingView(contentModifier)
            FavoritesUiState.Empty -> MessageView(
                message = stringResource(R.string.no_favorites),
                modifier = contentModifier,
            )
            is FavoritesUiState.Success -> ProductGrid(
                products = state.products,
                favoriteIds = state.products.map { it.id }.toSet(),
                onProductClick = onProductClick,
                onFavoriteClick = viewModel::toggleFavorite,
                modifier = contentModifier,
            )
        }
    }
}

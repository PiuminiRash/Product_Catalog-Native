package com.treinetic.product_catelog_native.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.dropUnlessResumed
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.treinetic.product_catelog_native.ui.favorites.FavoritesScreen
import com.treinetic.product_catelog_native.ui.productdetail.ProductDetailScreen
import com.treinetic.product_catelog_native.ui.productlist.ProductListScreen
import com.treinetic.product_catelog_native.ui.splash.SplashScreen

@Composable
fun AppNavHost() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Screen.Splash.route) {
        composable(Screen.Splash.route) {
            SplashScreen(
                onFinished = {
                    navController.navigate(Screen.ProductList.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                },
            )
        }
        composable(Screen.ProductList.route) { entry ->
            ProductListScreen(
                onProductClick = { navController.openProduct(entry, it) },
                onFavoritesClick = dropUnlessResumed {
                    navController.navigate(Screen.Favorites.route)
                },
            )
        }
        composable(Screen.Favorites.route) { entry ->
            FavoritesScreen(
                onProductClick = { navController.openProduct(entry, it) },
                onBackClick = dropUnlessResumed { navController.popBackStack() },
            )
        }
        composable(
            route = Screen.ProductDetail.route,
            arguments = listOf(
                navArgument(Screen.ProductDetail.ARG_PRODUCT_ID) { type = NavType.IntType },
            ),
        ) {
            ProductDetailScreen(onBackClick = dropUnlessResumed { navController.popBackStack() })
        }
    }
}

private fun NavController.openProduct(from: NavBackStackEntry, productId: Int) {
    if (from.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
        navigate(Screen.ProductDetail.createRoute(productId))
    }
}

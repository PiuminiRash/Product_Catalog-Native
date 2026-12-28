package com.treinetic.product_catelog_native.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.dropUnlessResumed
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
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
                        // Back from the list must exit the app, not show the splash again
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                },
            )
        }
        composable(Screen.ProductList.route) { entry ->
            ProductListScreen(
                onProductClick = { productId ->
                    // Ignore taps while a transition is already running
                    if (entry.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
                        navController.navigate(Screen.ProductDetail.createRoute(productId))
                    }
                },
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

package com.campusswap.app.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.campusswap.app.data.repository.AuthRepository
import com.campusswap.app.data.repository.ItemRepository
import com.campusswap.app.ui.auth.AuthScreen
import com.campusswap.app.ui.itemdetail.ItemDetailScreen
import com.campusswap.app.ui.postitem.PostItemScreen
import kotlinx.coroutines.flow.drop

private const val MAIN_ROUTE = "main"

/** Root graph: Auth vs Main, per the plan's architecture. ItemDetail/PostItem sit alongside Main
 * as full-screen destinations so they cover the bottom nav when pushed. */
@Composable
fun CampusSwapNavGraph(authRepository: AuthRepository, itemRepository: ItemRepository) {
    val navController = rememberNavController()
    val startDestination = remember {
        if (authRepository.currentUserId != null) MAIN_ROUTE else Screen.Auth.route
    }

    NavHost(navController = navController, startDestination = startDestination) {
        composable(Screen.Auth.route) {
            AuthScreen(
                authRepository = authRepository,
                onAuthSuccess = {
                    navController.navigate(MAIN_ROUTE) {
                        popUpTo(Screen.Auth.route) { inclusive = true }
                    }
                }
            )
        }
        composable(MAIN_ROUTE) {
            MainScaffold(
                rootNavController = navController,
                authRepository = authRepository,
                itemRepository = itemRepository
            )
        }
        composable(
            route = Screen.ItemDetail.route,
            arguments = listOf(navArgument("itemId") { type = NavType.StringType })
        ) { backStackEntry ->
            val itemId = backStackEntry.arguments?.getString("itemId").orEmpty()
            ItemDetailScreen(
                itemId = itemId,
                itemRepository = itemRepository,
                authRepository = authRepository,
                onBack = { navController.popBackStack() }
            )
        }
        composable(Screen.PostItem.route) {
            PostItemScreen(
                itemRepository = itemRepository,
                authRepository = authRepository,
                onDone = { navController.popBackStack() }
            )
        }
    }

    // Sign-out can happen from Profile (or anywhere) after the graph is built - react to it here
    // rather than only handling the sign-in path, which AuthScreen's onAuthSuccess already covers.
    LaunchedEffect(Unit) {
        authRepository.observeAuthState().drop(1).collect { userId ->
            if (userId == null) {
                navController.navigate(Screen.Auth.route) {
                    popUpTo(0) { inclusive = true }
                }
            }
        }
    }
}

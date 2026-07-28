package com.campusswap.app.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.campusswap.app.data.repository.AuthRepository
import com.campusswap.app.data.repository.ItemRepository
import com.campusswap.app.data.repository.UserRepository
import com.campusswap.app.ui.browse.BrowseScreen
import com.campusswap.app.ui.profile.MyListingsScreen
import com.campusswap.app.ui.profile.ProfileScreen

private val bottomTabs = listOf(Screen.Browse, Screen.MyListings, Screen.Profile)

private fun iconFor(screen: Screen): ImageVector = when (screen) {
    Screen.Browse -> Icons.Default.Search
    Screen.MyListings -> Icons.AutoMirrored.Filled.List
    Screen.Profile -> Icons.Default.Person
    else -> Icons.AutoMirrored.Filled.List
}

private fun labelFor(screen: Screen): String = when (screen) {
    Screen.Browse -> "Browse"
    Screen.MyListings -> "My Listings"
    Screen.Profile -> "Profile"
    else -> ""
}

/** Bottom-nav tabs (Browse / My Listings / Profile) with their own inner NavHost, per the plan's nav design. */
@Composable
fun MainScaffold(
    rootNavController: NavHostController,
    authRepository: AuthRepository,
    itemRepository: ItemRepository,
    userRepository: UserRepository
) {
    val innerNavController = rememberNavController()
    val backStackEntry by innerNavController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    Scaffold(
        bottomBar = {
            NavigationBar {
                bottomTabs.forEach { screen ->
                    NavigationBarItem(
                        selected = currentRoute == screen.route,
                        onClick = {
                            innerNavController.navigate(screen.route) {
                                popUpTo(innerNavController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(iconFor(screen), contentDescription = labelFor(screen)) },
                        label = { Text(labelFor(screen)) }
                    )
                }
            }
        },
        floatingActionButton = {
            if (currentRoute == Screen.Browse.route) {
                FloatingActionButton(onClick = { rootNavController.navigate(Screen.PostItem.route) }) {
                    Icon(Icons.Default.Add, contentDescription = "Post item")
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = innerNavController,
            startDestination = Screen.Browse.route,
            modifier = Modifier.padding(padding)
        ) {
            composable(Screen.Browse.route) {
                BrowseScreen(
                    itemRepository = itemRepository,
                    onItemClick = { id -> rootNavController.navigate(Screen.ItemDetail.createRoute(id)) }
                )
            }
            composable(Screen.MyListings.route) {
                MyListingsScreen(
                    itemRepository = itemRepository,
                    authRepository = authRepository,
                    onItemClick = { id -> rootNavController.navigate(Screen.ItemDetail.createRoute(id)) }
                )
            }
            composable(Screen.Profile.route) {
                ProfileScreen(
                    userRepository = userRepository,
                    authRepository = authRepository,
                    itemRepository = itemRepository,
                    onConversationsClick = { rootNavController.navigate(Screen.ConversationList.route) }
                )
            }
        }
    }
}

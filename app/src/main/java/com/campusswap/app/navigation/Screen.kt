package com.campusswap.app.navigation

sealed class Screen(val route: String) {
    object Auth : Screen("auth")
    object Browse : Screen("browse")
    object MyListings : Screen("my_listings")
    object Profile : Screen("profile")
    object PostItem : Screen("post_item")

    object ItemDetail : Screen("item_detail/{itemId}") {
        fun createRoute(itemId: String) = "item_detail/$itemId"
    }
}

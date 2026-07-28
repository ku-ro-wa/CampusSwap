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

    object ConversationList : Screen("conversation_list")

    object ChatThread : Screen("chat_thread/{conversationId}") {
        fun createRoute(conversationId: String) = "chat_thread/$conversationId"
    }

    object EditItem : Screen("edit_item/{itemId}") {
        fun createRoute(itemId: String) = "edit_item/$itemId"
    }
}

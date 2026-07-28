package com.campusswap.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.campusswap.app.navigation.CampusSwapNavGraph
import com.campusswap.app.ui.theme.CampusSwapTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val container = (application as CampusSwapApp).container

        setContent {
            CampusSwapTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    CampusSwapNavGraph(
                        authRepository = container.authRepository,
                        itemRepository = container.itemRepository,
                        userRepository = container.userRepository,
                        chatRepository = container.chatRepository
                    )
                }
            }
        }
    }
}

package com.campusswap.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.campusswap.app.ui.theme.CampusSwapTheme

// Placeholder entry point - Auth/Browse/nav graph replace this in the next build phase.
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val itemRepository = (application as CampusSwapApp).container.itemRepository

        setContent {
            CampusSwapTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    val items by itemRepository.observeActiveItems().collectAsState(initial = emptyList())
                    Column(
                        modifier = Modifier.fillMaxSize().padding(24.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("CampusSwap", style = MaterialTheme.typography.headlineMedium)
                        Text("Active listings synced from Firestore: ${items.size}")
                    }
                }
            }
        }
    }
}

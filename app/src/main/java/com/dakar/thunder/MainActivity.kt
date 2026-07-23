package com.dakar.thunder

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.dakar.thunder.core.navigation.ThunderNavHost
import com.dakar.thunder.ui.theme.ThunderTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ThunderTheme {
                ThunderNavHost()
            }
        }
    }
}

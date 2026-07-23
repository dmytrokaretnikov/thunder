package com.dakar.thunder.core.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.dakar.thunder.core.ui.ThunderTopAppBar

object ThunderDestinations {
    const val TASK_LIST = "task_list"
}

@Composable
fun ThunderNavHost(navController: NavHostController = rememberNavController()) {
    NavHost(navController = navController, startDestination = ThunderDestinations.TASK_LIST) {
        composable(ThunderDestinations.TASK_LIST) {
            Scaffold(topBar = { ThunderTopAppBar() }) { innerPadding ->
                Box(modifier = Modifier.padding(innerPadding).fillMaxSize())
            }
        }
    }
}

package com.dakar.thunder.core.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.dakar.thunder.feature.tasklist.presentation.list.TaskListScreen

object ThunderDestinations {
    const val TASK_LIST = "task_list"
}

@Composable
fun ThunderNavHost(navController: NavHostController = rememberNavController()) {
    NavHost(navController = navController, startDestination = ThunderDestinations.TASK_LIST) {
        composable(ThunderDestinations.TASK_LIST) {
            TaskListScreen()
        }
    }
}

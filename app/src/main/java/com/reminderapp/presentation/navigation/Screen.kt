package com.reminderapp.presentation.navigation

import androidx.navigation.NamedNavArgument
import androidx.navigation.NavType
import androidx.navigation.navArgument

sealed class Screen(val route: String) {
    object Home : Screen("home")
    
    object CreateReminder : Screen("create_reminder")
    
    object EditReminder : Screen("edit_reminder/{reminderId}") {
        fun createRoute(reminderId: Long): String {
            return "edit_reminder/$reminderId"
        }
        
        val arguments: List<NamedNavArgument> = listOf(
            navArgument("reminderId") {
                type = NavType.LongType
            }
        )
    }
    
    object Settings : Screen("settings")
}
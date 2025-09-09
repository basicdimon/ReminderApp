package com.reminderapp.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.reminderapp.presentation.ui.screen.CreateEditReminderScreen
import com.reminderapp.presentation.ui.screen.HomeScreen
import com.reminderapp.presentation.screen.SettingsScreen

@Composable
fun ReminderNavigation(
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Home.route
    ) {
        composable(Screen.Home.route) {
            HomeScreen(
                onNavigateToCreateReminder = {
                    navController.navigate(Screen.CreateReminder.route)
                },
                onNavigateToReminderDetail = { reminderId ->
                    navController.navigate(Screen.EditReminder.createRoute(reminderId))
                },
                onNavigateToSettings = {
                    navController.navigate(Screen.Settings.route)
                }
            )
        }
        
        composable(Screen.CreateReminder.route) {
            CreateEditReminderScreen(
                reminderId = null,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
        
        composable(
            route = Screen.EditReminder.route,
            arguments = Screen.EditReminder.arguments
        ) { backStackEntry ->
            val reminderId = backStackEntry.arguments?.getLong("reminderId") ?: 0L
            CreateEditReminderScreen(
                reminderId = reminderId,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
        
        composable(Screen.Settings.route) {
            SettingsScreen(
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}
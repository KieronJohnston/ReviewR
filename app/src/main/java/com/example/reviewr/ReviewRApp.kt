package com.example.reviewr

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.reviewr.ui.details.DetailsScreen
import com.example.reviewr.ui.edit.EditEntryScreen
import com.example.reviewr.ui.mylist.MyListScreen
import com.example.reviewr.ui.profile.ProfileScreen
import com.example.reviewr.ui.settings.SettingsScreen

// Page list (which pages exist and how to get between them)
@Composable
fun ReviewRApp() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    // Go back one page (never past the first page, so a double tap can't leave a blank screen)
    fun goBack() {
        if (navController.previousBackStackEntry != null) navController.popBackStack()
    }

    // Switch bottom bar tab (keeps each tab where you left it)
    fun openTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),

        // Bottom bar (only on My List and Profile)
        bottomBar = {
            if (currentRoute == "list" || currentRoute == "profile") {
                NavigationBar {
                    NavigationBarItem(
                        selected = currentRoute == "list",
                        onClick = { openTab("list") },
                        icon = { Icon(imageVector = Icons.AutoMirrored.Filled.List, contentDescription = null) },
                        label = { Text("My List") }
                    )
                    NavigationBarItem(
                        selected = currentRoute == "profile",
                        onClick = { openTab("profile") },
                        icon = { Icon(imageVector = Icons.Filled.Person, contentDescription = null) },
                        label = { Text("Profile") }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "list",
            modifier = Modifier.padding(innerPadding).consumeWindowInsets(innerPadding)
        ) {

            // My List page
            composable("list") {
                MyListScreen(
                    onAddClick = { type -> navController.navigate("edit?type=${type.name}") },
                    onEntryClick = { id -> navController.navigate("details/$id") }
                )
            }

            // Profile page
            composable("profile") {
                ProfileScreen(onOpenSettings = { navController.navigate("settings") })
            }

            // Settings page
            composable("settings") {
                SettingsScreen(onBack = { goBack() })
            }

            // Details page
            composable(
                route = "details/{id}",
                arguments = listOf(navArgument("id") { type = NavType.IntType })
            ) {
                DetailsScreen(
                    onBack = { goBack() },
                    onEdit = { id -> navController.navigate("edit?id=$id") }
                )
            }

            // Add / Edit page
            composable(
                route = "edit?id={id}&type={type}",
                arguments = listOf(
                    navArgument("id") { type = NavType.IntType; defaultValue = -1 },
                    navArgument("type") { type = NavType.StringType; defaultValue = "ANIME" }
                )
            ) {
                EditEntryScreen(onBack = { goBack() })
            }
        }
    }
}

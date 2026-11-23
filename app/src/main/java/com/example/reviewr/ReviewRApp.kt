package com.example.reviewr

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.reviewr.ui.edit.EditEntryScreen
import com.example.reviewr.ui.mylist.MyListScreen

// Page list (which pages exist and how to get between them)
@Composable
fun ReviewRApp() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "list") {

        // My List page
        composable("list") {
            MyListScreen(
                onAddClick = { type -> navController.navigate("edit?type=${type.name}") },
                onEntryClick = { id -> navController.navigate("edit?id=$id") }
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
            EditEntryScreen(onBack = { navController.popBackStack() })
        }
    }
}

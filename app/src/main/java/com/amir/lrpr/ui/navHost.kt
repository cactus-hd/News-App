package com.amir.lrpr.ui

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.amir.lrpr.ui.screen.HomeScreen
import com.amir.lrpr.ui.screen.LoginScreen
import com.amir.lrpr.ui.screen.MainScreen
import com.amir.lrpr.ui.screen.NewsArticlePage
import com.amir.lrpr.ui.screen.NewsViewModel
import com.amir.lrpr.ui.screen.RegisterScreen

@Composable
fun navhost() {
    val navController = rememberNavController()
    val newsViewModel: NewsViewModel = viewModel()

    NavHost(navController = navController, startDestination = "home") {
        composable("login") {
            LoginScreen(navController)
        }
        composable("register") {
            RegisterScreen(navController)
        }
        composable("home") {
            HomeScreen(navController)
        }
        composable("mainscreen") {
            MainScreen(navController = navController, newsViewModel = newsViewModel)
        }
        composable(
            route = "articleDetail?url={url}",
            arguments = listOf(
                navArgument("url") {
                    type = NavType.StringType
                    defaultValue = ""
                }
            )
        ) { backStackEntry ->
            val url = backStackEntry.arguments?.getString("url") ?: ""
            NewsArticlePage(url = url, navController = navController)
        }
    }
}

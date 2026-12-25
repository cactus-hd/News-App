package com.amir.lrpr.ui

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.amir.lrpr.ui.screen.HomeScreen
import com.amir.lrpr.ui.screen.LoginScreen
import com.amir.lrpr.ui.screen.MainScreen
import com.amir.lrpr.ui.screen.RegisterScreen

@Composable
fun navhost() {

    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "home"){
        composable("login"){
            LoginScreen(navController)
        }
        composable("register"){
            RegisterScreen(navController)
        }
        composable("home"){
            HomeScreen(navController)
        }
        composable("mainscreen") {
            MainScreen()
        }

    }



}
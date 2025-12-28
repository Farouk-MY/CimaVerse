package com.farouk.cimaverse.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.farouk.cimaverse.ui.screens.auth.LoginScreen
import com.farouk.cimaverse.ui.screens.auth.RegisterScreen
import com.farouk.cimaverse.ui.screens.details.MovieDetailsScreen
import com.farouk.cimaverse.ui.screens.favorites.FavoritesScreen
import com.farouk.cimaverse.ui.screens.home.HomeScreen
import com.farouk.cimaverse.ui.screens.search.SearchScreen
import com.farouk.cimaverse.ui.screens.splash.SplashScreen

@Composable
fun NavGraph(
    navController: NavHostController,
    startDestination: String
) {
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(Screen.Splash.route) {
            SplashScreen(navController = navController)
        }

        composable(Screen.Login.route) {
            LoginScreen(navController = navController)
        }

        composable(Screen.Register.route) {
            RegisterScreen(navController = navController)
        }

        composable(Screen.Home.route) {
            HomeScreen(navController = navController)
        }

        composable(Screen.Search.route) {
            SearchScreen(navController = navController)
        }

        composable(Screen.Favorites.route) {
            FavoritesScreen(navController = navController)
        }

        composable(
            route = Screen.MovieDetails.route,
            arguments = listOf(
                navArgument("movieId") { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val movieId = backStackEntry.arguments?.getInt("movieId") ?: 0
            MovieDetailsScreen(
                navController = navController,
                movieId = movieId
            )
        }
    }
}
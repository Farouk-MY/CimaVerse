package com.farouk.cimaverse.ui.screens.home

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.farouk.cimaverse.ui.components.LoadingIndicator
import com.farouk.cimaverse.ui.components.MovieRow
import com.farouk.cimaverse.ui.navigation.Screen
import com.farouk.cimaverse.utils.PrefsManager
import com.farouk.cimaverse.viewmodel.AuthViewModel
import com.farouk.cimaverse.viewmodel.HomeViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navController: NavController,
    homeViewModel: HomeViewModel = viewModel(),
    authViewModel: AuthViewModel = viewModel()
) {
    val context = LocalContext.current
    val prefsManager = remember { PrefsManager(context) }

    val trendingMovies by homeViewModel.trendingMovies.collectAsState()
    val popularMovies by homeViewModel.popularMovies.collectAsState()
    val topRatedMovies by homeViewModel.topRatedMovies.collectAsState()
    val nowPlayingMovies by homeViewModel.nowPlayingMovies.collectAsState()
    val isLoading by homeViewModel.isLoading.collectAsState()
    val errorMessage by homeViewModel.errorMessage.collectAsState()

    var showMenu by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("CimaVerse")
                        Text(
                            text = "Welcome, ${prefsManager.username ?: "User"}",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                },
                actions = {
                    // Dark Mode Toggle
                    IconButton(onClick = {
                        prefsManager.isDarkMode = !prefsManager.isDarkMode
                        (context as? android.app.Activity)?.recreate()
                    }) {
                        Icon(
                            imageVector = if (prefsManager.isDarkMode) Icons.Default.LightMode else Icons.Default.DarkMode,
                            contentDescription = "Toggle Theme"
                        )
                    }

                    // Search Icon
                    IconButton(onClick = { navController.navigate(Screen.Search.route) }) {
                        Icon(Icons.Default.Search, contentDescription = "Search")
                    }

                    // Favorites Icon
                    IconButton(onClick = { navController.navigate(Screen.Favorites.route) }) {
                        Icon(Icons.Default.Favorite, contentDescription = "Favorites")
                    }

                    // Menu
                    IconButton(onClick = { showMenu = true }) {
                        Icon(Icons.Default.MoreVert, contentDescription = "Menu")
                    }

                    DropdownMenu(
                        expanded = showMenu,
                        onDismissRequest = { showMenu = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Refresh") },
                            onClick = {
                                homeViewModel.loadAllMovies()
                                showMenu = false
                            },
                            leadingIcon = { Icon(Icons.Default.Refresh, contentDescription = null) }
                        )
                        DropdownMenuItem(
                            text = { Text("Logout") },
                            onClick = {
                                authViewModel.logout()
                                navController.navigate(Screen.Login.route) {
                                    popUpTo(0) { inclusive = true }
                                }
                                showMenu = false
                            },
                            leadingIcon = { Icon(Icons.Default.Logout, contentDescription = null) }
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            if (isLoading && trendingMovies.isEmpty()) {
                LoadingIndicator()
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                ) {
                    Spacer(modifier = Modifier.height(16.dp))

                    // Trending Movies
                    if (trendingMovies.isNotEmpty()) {
                        MovieRow(
                            title = "🔥 Trending This Week",
                            movies = trendingMovies,
                            onMovieClick = { movieId ->
                                navController.navigate(Screen.MovieDetails.createRoute(movieId))
                            }
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                    }

                    // Popular Movies
                    if (popularMovies.isNotEmpty()) {
                        MovieRow(
                            title = "⭐ Popular Movies",
                            movies = popularMovies,
                            onMovieClick = { movieId ->
                                navController.navigate(Screen.MovieDetails.createRoute(movieId))
                            }
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                    }

                    // Top Rated Movies
                    if (topRatedMovies.isNotEmpty()) {
                        MovieRow(
                            title = "🏆 Top Rated",
                            movies = topRatedMovies,
                            onMovieClick = { movieId ->
                                navController.navigate(Screen.MovieDetails.createRoute(movieId))
                            }
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                    }

                    // Now Playing
                    if (nowPlayingMovies.isNotEmpty()) {
                        MovieRow(
                            title = "🎬 Now Playing",
                            movies = nowPlayingMovies,
                            onMovieClick = { movieId ->
                                navController.navigate(Screen.MovieDetails.createRoute(movieId))
                            }
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                    }
                }
            }

            // Error Snackbar
            errorMessage?.let { error ->
                Snackbar(
                    modifier = Modifier.padding(16.dp),
                    action = {
                        TextButton(onClick = { homeViewModel.clearError() }) {
                            Text("Dismiss")
                        }
                    }
                ) {
                    Text(error)
                }
            }
        }
    }
}
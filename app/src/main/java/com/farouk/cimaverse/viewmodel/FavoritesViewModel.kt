package com.farouk.cimaverse.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.farouk.cimaverse.data.local.database.AppDatabase
import com.farouk.cimaverse.data.local.entity.FavoriteMovie
import com.farouk.cimaverse.utils.PrefsManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class FavoritesViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application)
    private val favoriteDao = database.favoriteMovieDao()
    private val prefsManager = PrefsManager(application)

    // Favorites list
    private val _favoriteMovies = MutableStateFlow<List<FavoriteMovie>>(emptyList())
    val favoriteMovies: StateFlow<List<FavoriteMovie>> = _favoriteMovies.asStateFlow()

    // Loading state
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    // Empty state
    private val _isEmpty = MutableStateFlow(false)
    val isEmpty: StateFlow<Boolean> = _isEmpty.asStateFlow()

    init {
        loadFavorites()
    }

    fun loadFavorites() {
        viewModelScope.launch {
            _isLoading.value = true
            val userId = prefsManager.userId

            favoriteDao.getFavoritesByUser(userId).collect { favorites ->
                _favoriteMovies.value = favorites
                _isEmpty.value = favorites.isEmpty()
                _isLoading.value = false
            }
        }
    }

    fun removeFavorite(movie: FavoriteMovie) {
        viewModelScope.launch {
            try {
                favoriteDao.deleteFavorite(movie)
            } catch (e: Exception) {
                // Handle error
            }
        }
    }

    fun clearAllFavorites() {
        viewModelScope.launch {
            try {
                val userId = prefsManager.userId
                favoriteDao.deleteAllFavoritesByUser(userId)
            } catch (e: Exception) {
                // Handle error
            }
        }
    }
}
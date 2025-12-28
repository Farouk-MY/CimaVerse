package com.farouk.cimaverse.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.farouk.cimaverse.data.local.database.AppDatabase
import com.farouk.cimaverse.data.local.entity.FavoriteMovie
import com.farouk.cimaverse.data.remote.api.RetrofitClient
import com.farouk.cimaverse.data.remote.dto.MovieDetails
import com.farouk.cimaverse.utils.Constants
import com.farouk.cimaverse.utils.PrefsManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MovieDetailsViewModel(application: Application) : AndroidViewModel(application) {

    private val apiService = RetrofitClient.apiService
    private val database = AppDatabase.getDatabase(application)
    private val favoriteDao = database.favoriteMovieDao()
    private val prefsManager = PrefsManager(application)

    // Movie details state
    private val _movieDetails = MutableStateFlow<MovieDetails?>(null)
    val movieDetails: StateFlow<MovieDetails?> = _movieDetails.asStateFlow()

    // Favorite state
    private val _isFavorite = MutableStateFlow(false)
    val isFavorite: StateFlow<Boolean> = _isFavorite.asStateFlow()

    // Loading state
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    // Error state
    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    fun loadMovieDetails(movieId: Int) {
        viewModelScope.launch {
            _isLoading.value = true

            try {
                // Load movie details from API
                val details = apiService.getMovieDetails(movieId, Constants.API_KEY)
                _movieDetails.value = details

                // Check if movie is favorite
                val userId = prefsManager.userId
                _isFavorite.value = favoriteDao.isFavorite(movieId, userId)

                _errorMessage.value = null
            } catch (e: Exception) {
                _errorMessage.value = "Failed to load movie details: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun toggleFavorite() {
        viewModelScope.launch {
            val details = _movieDetails.value ?: return@launch
            val userId = prefsManager.userId

            try {
                if (_isFavorite.value) {
                    // Remove from favorites
                    favoriteDao.deleteFavoriteById(details.id, userId)
                    _isFavorite.value = false
                } else {
                    // Add to favorites
                    val favorite = FavoriteMovie(
                        movieId = details.id,
                        userId = userId,
                        title = details.title,
                        posterPath = details.posterPath,
                        releaseDate = details.releaseDate,
                        voteAverage = details.voteAverage,
                        overview = details.overview
                    )
                    favoriteDao.insertFavorite(favorite)
                    _isFavorite.value = true
                }
            } catch (e: Exception) {
                _errorMessage.value = "Failed to update favorites: ${e.message}"
            }
        }
    }

    fun clearError() {
        _errorMessage.value = null
    }
}
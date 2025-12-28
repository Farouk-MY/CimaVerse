package com.farouk.cimaverse.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.farouk.cimaverse.data.remote.api.RetrofitClient
import com.farouk.cimaverse.data.remote.dto.Movie
import com.farouk.cimaverse.utils.Constants
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class HomeViewModel(application: Application) : AndroidViewModel(application) {

    private val apiService = RetrofitClient.apiService

    // State for trending movies
    private val _trendingMovies = MutableStateFlow<List<Movie>>(emptyList())
    val trendingMovies: StateFlow<List<Movie>> = _trendingMovies.asStateFlow()

    // State for popular movies
    private val _popularMovies = MutableStateFlow<List<Movie>>(emptyList())
    val popularMovies: StateFlow<List<Movie>> = _popularMovies.asStateFlow()

    // State for top rated movies
    private val _topRatedMovies = MutableStateFlow<List<Movie>>(emptyList())
    val topRatedMovies: StateFlow<List<Movie>> = _topRatedMovies.asStateFlow()

    // State for now playing movies
    private val _nowPlayingMovies = MutableStateFlow<List<Movie>>(emptyList())
    val nowPlayingMovies: StateFlow<List<Movie>> = _nowPlayingMovies.asStateFlow()

    // Loading state
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    // Error state
    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    init {
        loadAllMovies()
    }

    fun loadAllMovies() {
        loadTrendingMovies()
        loadPopularMovies()
        loadTopRatedMovies()
        loadNowPlayingMovies()
    }

    private fun loadTrendingMovies() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val response = apiService.getTrendingMovies(Constants.API_KEY)
                _trendingMovies.value = response.results
                _errorMessage.value = null
            } catch (e: Exception) {
                _errorMessage.value = "Failed to load trending movies: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    private fun loadPopularMovies() {
        viewModelScope.launch {
            try {
                val response = apiService.getPopularMovies(Constants.API_KEY)
                _popularMovies.value = response.results
            } catch (e: Exception) {
                _errorMessage.value = "Failed to load popular movies"
            }
        }
    }

    private fun loadTopRatedMovies() {
        viewModelScope.launch {
            try {
                val response = apiService.getTopRatedMovies(Constants.API_KEY)
                _topRatedMovies.value = response.results
            } catch (e: Exception) {
                _errorMessage.value = "Failed to load top rated movies"
            }
        }
    }

    private fun loadNowPlayingMovies() {
        viewModelScope.launch {
            try {
                val response = apiService.getNowPlayingMovies(Constants.API_KEY)
                _nowPlayingMovies.value = response.results
            } catch (e: Exception) {
                _errorMessage.value = "Failed to load now playing movies"
            }
        }
    }

    fun clearError() {
        _errorMessage.value = null
    }
}
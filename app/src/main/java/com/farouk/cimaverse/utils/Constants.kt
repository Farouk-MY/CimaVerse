package com.farouk.cimaverse.utils

object Constants {
    const val API_KEY = "1c4befe1d61c7a7dc747270c2dd8631e"
    const val IMAGE_BASE_URL = "https://image.tmdb.org/t/p/"
    const val POSTER_SIZE = "w500"
    const val BACKDROP_SIZE = "w780"
    const val PROFILE_SIZE = "w185"

    const val PREFS_NAME = "cimaverse_prefs"
    const val KEY_USER_ID = "user_id"
    const val KEY_IS_LOGGED_IN = "is_logged_in"
    const val KEY_USERNAME = "username"
    const val KEY_DARK_MODE = "dark_mode"

    fun getPosterUrl(path: String?): String {
        return if (path != null) {
            "${IMAGE_BASE_URL}${POSTER_SIZE}${path}"
        } else {
            "https://via.placeholder.com/500x750?text=No+Poster"
        }
    }

    fun getBackdropUrl(path: String?): String {
        return if (path != null) {
            "${IMAGE_BASE_URL}${BACKDROP_SIZE}${path}"
        } else {
            "https://via.placeholder.com/780x439?text=No+Image"
        }
    }
}
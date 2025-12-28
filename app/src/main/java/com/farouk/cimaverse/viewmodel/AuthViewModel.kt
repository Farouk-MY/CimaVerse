package com.farouk.cimaverse.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.farouk.cimaverse.data.local.database.AppDatabase
import com.farouk.cimaverse.data.local.entity.User
import com.farouk.cimaverse.utils.PrefsManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AuthViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application)
    private val userDao = database.userDao()
    private val prefsManager = PrefsManager(application)

    private val _authState = MutableStateFlow<AuthState>(AuthState.Idle)
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    // State hoisting - form states
    private val _username = MutableStateFlow("")
    val username: StateFlow<String> = _username.asStateFlow()

    private val _email = MutableStateFlow("")
    val email: StateFlow<String> = _email.asStateFlow()

    private val _password = MutableStateFlow("")
    val password: StateFlow<String> = _password.asStateFlow()

    private val _confirmPassword = MutableStateFlow("")
    val confirmPassword: StateFlow<String> = _confirmPassword.asStateFlow()

    // Update functions for state hoisting
    fun updateUsername(value: String) { _username.value = value }
    fun updateEmail(value: String) { _email.value = value }
    fun updatePassword(value: String) { _password.value = value }
    fun updateConfirmPassword(value: String) { _confirmPassword.value = value }

    fun register(username: String, email: String, password: String, confirmPassword: String) {
        viewModelScope.launch {
            _isLoading.value = true

            // Validation
            if (username.isBlank() || email.isBlank() || password.isBlank()) {
                _authState.value = AuthState.Error("All fields are required")
                _isLoading.value = false
                return@launch
            }

            if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                _authState.value = AuthState.Error("Invalid email format")
                _isLoading.value = false
                return@launch
            }

            if (password.length < 6) {
                _authState.value = AuthState.Error("Password must be at least 6 characters")
                _isLoading.value = false
                return@launch
            }

            if (password != confirmPassword) {
                _authState.value = AuthState.Error("Passwords don't match")
                _isLoading.value = false
                return@launch
            }

            // Check if user exists
            val existingUser = userDao.getUserByEmail(email)
            if (existingUser != null) {
                _authState.value = AuthState.Error("Email already registered")
                _isLoading.value = false
                return@launch
            }

            try {
                val user = User(
                    username = username,
                    email = email,
                    password = password // In production, hash this!
                )
                val userId = userDao.insertUser(user)

                // Save session
                prefsManager.userId = userId.toInt()
                prefsManager.username = username
                prefsManager.isLoggedIn = true

                _authState.value = AuthState.Success("Registration successful!")
                _isLoading.value = false
            } catch (e: Exception) {
                _authState.value = AuthState.Error("Registration failed: ${e.message}")
                _isLoading.value = false
            }
        }
    }

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _isLoading.value = true

            // Validation
            if (email.isBlank() || password.isBlank()) {
                _authState.value = AuthState.Error("All fields are required")
                _isLoading.value = false
                return@launch
            }

            try {
                val user = userDao.login(email, password)

                if (user != null) {
                    // Save session
                    prefsManager.userId = user.id
                    prefsManager.username = user.username
                    prefsManager.isLoggedIn = true

                    _authState.value = AuthState.Success("Login successful!")
                } else {
                    _authState.value = AuthState.Error("Invalid email or password")
                }
                _isLoading.value = false
            } catch (e: Exception) {
                _authState.value = AuthState.Error("Login failed: ${e.message}")
                _isLoading.value = false
            }
        }
    }

    fun logout() {
        prefsManager.logout()
        _authState.value = AuthState.Idle
    }

    fun resetAuthState() {
        _authState.value = AuthState.Idle
    }

    fun isUserLoggedIn(): Boolean = prefsManager.isLoggedIn
}

sealed class AuthState {
    object Idle : AuthState()
    data class Success(val message: String) : AuthState()
    data class Error(val message: String) : AuthState()
}
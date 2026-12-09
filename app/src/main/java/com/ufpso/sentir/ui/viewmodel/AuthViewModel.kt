package com.ufpso.sentir.ui.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ufpso.sentir.data.AuthRepository
import com.ufpso.sentir.data.remote.ApiClient
import com.ufpso.sentir.data.remote.RegisterRequest
import com.ufpso.sentir.data.remote.TokenStore
import com.ufpso.sentir.data.remote.UserDto
import kotlinx.coroutines.launch

class AuthViewModel(app: Application) : AndroidViewModel(app) {

    private val tokenStore = TokenStore(app)
    private val repo = AuthRepository(ApiClient.apiService, tokenStore)

    var loginError by mutableStateOf<String?>(null)
        private set
    var registerError by mutableStateOf<String?>(null)
        private set
    var isLoading by mutableStateOf(false)
        private set
    var currentUser by mutableStateOf<UserDto?>(null)
        private set

    fun login(email: String, password: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            isLoading = true
            loginError = null
            repo.login(email, password)
                .onSuccess { currentUser = it; onSuccess() }
                .onFailure { loginError = it.message }
            isLoading = false
        }
    }

    fun register(request: RegisterRequest, onSuccess: () -> Unit) {
        viewModelScope.launch {
            isLoading = true
            registerError = null
            repo.register(request)
                .onSuccess { onSuccess() }
                .onFailure { registerError = it.message }
            isLoading = false
        }
    }

    fun clearErrors() {
        loginError = null
        registerError = null
    }
}

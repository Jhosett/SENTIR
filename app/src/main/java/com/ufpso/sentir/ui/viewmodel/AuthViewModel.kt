package com.ufpso.sentir.ui.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ufpso.sentir.data.local.database.AppDatabase
import com.ufpso.sentir.data.local.entity.UserEntity
import com.ufpso.sentir.data.model.RegisterRequest
import com.ufpso.sentir.data.repository.AuthResult
import com.ufpso.sentir.data.repository.UserRepository
import kotlinx.coroutines.launch

class AuthViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = UserRepository(
        AppDatabase.getInstance(application).userDao()
    )

    var loginError by mutableStateOf<String?>(null)
        private set
    var registerError by mutableStateOf<String?>(null)
        private set
    var isLoading by mutableStateOf(false)
        private set
    var currentUser by mutableStateOf<UserEntity?>(null)
        private set

    fun login(email: String, password: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            isLoading = true
            loginError = null
            try {
                when (val result = repository.login(email, password)) {
                    is AuthResult.Success -> {
                        currentUser = result.user
                        onSuccess()
                    }
                    is AuthResult.Error -> loginError = result.message
                }
            } finally {
                isLoading = false
            }
        }
    }

    fun register(request: RegisterRequest, onSuccess: () -> Unit) {
        viewModelScope.launch {
            isLoading = true
            registerError = null
            try {
                when (val result = repository.register(request)) {
                    is AuthResult.Success -> onSuccess()
                    is AuthResult.Error -> registerError = result.message
                }
            } finally {
                isLoading = false
            }
        }
    }

    fun clearErrors() {
        loginError = null
        registerError = null
    }
}

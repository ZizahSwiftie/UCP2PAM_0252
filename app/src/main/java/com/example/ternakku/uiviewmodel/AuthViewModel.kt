package com.example.ternakku.uiviewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.datarepository.TernakRepository
import kotlinx.coroutines.launch

class AuthViewModel(private val repository: TernakRepository) : ViewModel() {

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    var successMessage by mutableStateOf<String?>(null)
        private set

    fun clearMessages() {
        errorMessage = null
        successMessage = null
    }

    fun login(email: String, password: String, onSuccess: () -> Unit) {
        if (email.isBlank() || password.isBlank()) {
            errorMessage = "Email dan password wajib diisi"
            return
        }
        viewModelScope.launch {
            isLoading = true
            clearMessages()
            val result = repository.login(email.trim(), password)
            isLoading = false
            result.onSuccess { msg ->
                successMessage = msg
                onSuccess()
            }.onFailure { err ->
                errorMessage = err.message
            }
        }
    }

    fun register(username: String, email: String, password: String, onSuccess: () -> Unit) {
        if (username.isBlank() || email.isBlank() || password.isBlank()) {
            errorMessage = "Semua kolom wajib diisi"
            return
        }
        viewModelScope.launch {
            isLoading = true
            clearMessages()
            val result = repository.register(username.trim(), email.trim(), password)
            isLoading = false
            result.onSuccess { msg ->
                successMessage = msg
                onSuccess()
            }.onFailure { err ->
                errorMessage = err.message
            }
        }
    }

    fun logout(onLoggedOut: () -> Unit) {
        viewModelScope.launch {
            repository.logout()
            onLoggedOut()
        }
    }
}
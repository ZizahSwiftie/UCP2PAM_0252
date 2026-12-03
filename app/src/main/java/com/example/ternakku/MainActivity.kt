package com.example.ternakku

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.example.ternakku.datalocal.TokenManager
import com.example.ternakku.dataremote.RetrofitClient
import com.example.ternakku.datarepository.TernakRepository
import com.example.ternakku.ui.theme.TernakKUTheme
import com.example.ternakku.uinavigation.AppNavigation
import com.example.ternakku.uiviewmodel.AuthViewModel
import com.example.ternakku.uiviewmodel.HewanViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val tokenManager = TokenManager(applicationContext)
        val apiService = RetrofitClient.createApiService(tokenManager)
        val repository = TernakRepository(apiService, tokenManager)

        val authViewModel = AuthViewModel(repository)
        val hewanViewModel = HewanViewModel(repository)

        setContent {
            TernakKUTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    var startDestination by remember { mutableStateOf<String?>(null) }

                    LaunchedEffect(Unit) {
                        val savedToken = tokenManager.getToken()
                        startDestination = if (!savedToken.isNullOrBlank()) "home" else "login"
                    }

                    if (startDestination == null) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                    } else {
                        AppNavigation(
                            startDestination = startDestination!!,
                            authViewModel = authViewModel,
                            hewanViewModel = hewanViewModel
                        )
                    }
                }
            }
        }
    }
}
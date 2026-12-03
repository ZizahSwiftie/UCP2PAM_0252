package com.example.ternakku.datamodel

data class LoginRequest(
    val email: String,
    val password: String
)

data class RegisterRequest(
    val username: String,
    val email: String,
    val password: String
)

data class LoginResponse(
    val message: String? = null,
    val token: String? = null,
    val data: AuthData? = null
) {
    fun extractToken(): String? = token ?: data?.token
}

data class AuthData(
    val token: String? = null,
    val user: UserAccount? = null
)

data class UserAccount(
    val id: String? = null,
    val username: String? = null,
    val email: String? = null
)
package com.example.ternakku.datarepository

import com.example.ternakku.datalocal.TokenManager
import com.example.ternakku.datamodel.Hewan
import com.example.ternakku.datamodel.HewanRequest
import com.example.ternakku.datamodel.LoginRequest
import com.example.ternakku.datamodel.RegisterRequest
import com.example.ternakku.dataremote.ApiService
import org.json.JSONObject

class TernakRepository(
    private val apiService: ApiService,
    private val tokenManager: TokenManager
) {
    // Helper untuk membaca pesan error JSON dari backend
    private fun parseError(errorBody: String?): String {
        return try {
            if (errorBody.isNullOrBlank()) "Terjadi kesalahan pada server"
            else JSONObject(errorBody).optString("message", "Permintaan gagal")
        } catch (e: Exception) {
            "Terjadi kesalahan koneksi"
        }
    }

    suspend fun login(email: String, password: String): Result<String> {
        return try {
            val response = apiService.login(LoginRequest(email, password))
            if (response.isSuccessful) {
                val token = response.body()?.extractToken()
                if (!token.isNullOrBlank()) {
                    tokenManager.saveToken(token)
                    Result.success(response.body()?.message ?: "Login berhasil")
                } else {
                    Result.failure(Exception("Token tidak ditemukan dari server"))
                }
            } else {
                Result.failure(Exception(parseError(response.errorBody()?.string())))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal terhubung ke server: ${e.message}"))
        }
    }

    suspend fun register(username: String, email: String, password: String): Result<String> {
        return try {
            val response = apiService.register(RegisterRequest(username, email, password))
            if (response.isSuccessful) {
                Result.success(response.body()?.message ?: "Registrasi berhasil, silakan login")
            } else {
                Result.failure(Exception(parseError(response.errorBody()?.string())))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal terhubung ke server: ${e.message}"))
        }
    }

    suspend fun logout() {
        tokenManager.clearToken()
    }

    suspend fun getAllHewan(): Result<List<Hewan>> {
        return try {
            val response = apiService.getAllHewan()
            if (response.isSuccessful) {
                Result.success(response.body()?.data ?: emptyList())
            } else {
                Result.failure(Exception(parseError(response.errorBody()?.string())))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal memuat data: ${e.message}"))
        }
    }

    suspend fun getHewanById(id: Int): Result<Hewan> {
        return try {
            val response = apiService.getHewanById(id)
            val data = response.body()?.data
            if (response.isSuccessful && data != null) {
                Result.success(data)
            } else {
                Result.failure(Exception(parseError(response.errorBody()?.string())))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal memuat detail: ${e.message}"))
        }
    }

    suspend fun createHewan(request: HewanRequest): Result<String> {
        return try {
            val response = apiService.createHewan(request)
            if (response.isSuccessful) {
                Result.success(response.body()?.message ?: "Hewan berhasil ditambahkan")
            } else {
                Result.failure(Exception(parseError(response.errorBody()?.string())))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal menambah data: ${e.message}"))
        }
    }

    suspend fun updateHewan(id: Int, request: HewanRequest): Result<String> {
        return try {
            val response = apiService.updateHewan(id, request)
            if (response.isSuccessful) {
                Result.success(response.body()?.message ?: "Data berhasil diperbarui")
            } else {
                Result.failure(Exception(parseError(response.errorBody()?.string())))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal mengubah data: ${e.message}"))
        }
    }

    suspend fun deleteHewan(id: Int): Result<String> {
        return try {
            val response = apiService.deleteHewan(id)
            if (response.isSuccessful) {
                Result.success(response.body()?.message ?: "Data berhasil dihapus")
            } else {
                Result.failure(Exception(parseError(response.errorBody()?.string())))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal menghapus data: ${e.message}"))
        }
    }
}
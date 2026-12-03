package com.example.ternakku.uiviewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.datamodel.Hewan
import com.example.ternakku.datamodel.HewanRequest
import com.example.ternakku.datarepository.TernakRepository
import kotlinx.coroutines.launch

class HewanViewModel(private val repository: TernakRepository) : ViewModel() {

    private var allHewanList: List<Hewan> = emptyList()

    var filteredHewanList by mutableStateOf<List<Hewan>>(emptyList())
        private set

    var selectedHewan by mutableStateOf<Hewan?>(null)
        private set

    var searchQuery by mutableStateOf("")
        private set

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    var actionMessage by mutableStateOf<String?>(null)
        private set

    fun clearMessages() {
        errorMessage = null
        actionMessage = null
    }

    fun onSearchQueryChange(query: String) {
        searchQuery = query
        applyFilter()
    }

    private fun applyFilter() {
        filteredHewanList = if (searchQuery.isBlank()) {
            allHewanList
        } else {
            allHewanList.filter { hewan ->
                hewan.nama.contains(searchQuery, ignoreCase = true) ||
                        hewan.jenis.contains(searchQuery, ignoreCase = true) ||
                        hewan.status.contains(searchQuery, ignoreCase = true)
            }
        }
    }

    fun loadAllHewan() {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            val result = repository.getAllHewan()
            isLoading = false
            result.onSuccess { list ->
                allHewanList = list
                applyFilter()
            }.onFailure { err ->
                errorMessage = err.message
            }
        }
    }

    fun loadHewanById(id: Int) {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            selectedHewan = null
            val result = repository.getHewanById(id)
            isLoading = false
            result.onSuccess { hewan ->
                selectedHewan = hewan
            }.onFailure { err ->
                errorMessage = err.message
            }
        }
    }

    fun createHewan(
        nama: String,
        jenis: String,
        tanggalLahir: String,
        harga: String,
        status: String,
        onSuccess: () -> Unit
    ) {
        val hargaInt = harga.toIntOrNull()
        if (nama.isBlank() || jenis.isBlank() || hargaInt == null) {
            errorMessage = "Nama, jenis, dan harga (angka) wajib diisi"
            return
        }
        val request = HewanRequest(
            nama = nama.trim(),
            jenis = jenis.trim(),
            tanggalLahir = tanggalLahir.trim().ifBlank { null },
            harga = hargaInt,
            status = status
        )
        viewModelScope.launch {
            isLoading = true
            clearMessages()
            val result = repository.createHewan(request)
            isLoading = false
            result.onSuccess { msg ->
                actionMessage = msg
                loadAllHewan()
                onSuccess()
            }.onFailure { err ->
                errorMessage = err.message
            }
        }
    }

    fun updateHewan(
        id: Int,
        nama: String,
        jenis: String,
        tanggalLahir: String,
        harga: String,
        status: String,
        onSuccess: () -> Unit
    ) {
        val hargaInt = harga.toIntOrNull()
        if (nama.isBlank() || jenis.isBlank() || hargaInt == null) {
            errorMessage = "Nama, jenis, dan harga (angka) wajib diisi"
            return
        }
        val request = HewanRequest(
            nama = nama.trim(),
            jenis = jenis.trim(),
            tanggalLahir = tanggalLahir.trim().ifBlank { null },
            harga = hargaInt,
            status = status
        )
        viewModelScope.launch {
            isLoading = true
            clearMessages()
            val result = repository.updateHewan(id, request)
            isLoading = false
            result.onSuccess { msg ->
                actionMessage = msg
                loadAllHewan()
                onSuccess()
            }.onFailure { err ->
                errorMessage = err.message
            }
        }
    }

    fun deleteHewan(id: Int, onSuccess: () -> Unit) {
        viewModelScope.launch {
            isLoading = true
            clearMessages()
            val result = repository.deleteHewan(id)
            isLoading = false
            result.onSuccess { msg ->
                actionMessage = msg
                loadAllHewan()
                onSuccess()
            }.onFailure { err ->
                errorMessage = err.message
            }
        }
    }
}
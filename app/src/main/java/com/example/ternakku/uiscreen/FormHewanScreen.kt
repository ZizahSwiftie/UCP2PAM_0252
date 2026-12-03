package com.example.ternakku.uiscreen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.ternakku.uiviewmodel.HewanViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormHewanScreen(
    hewanId: Int?, // null = Tambah Baru, non-null = Edit Data
    hewanViewModel: HewanViewModel,
    onNavigateBack: () -> Unit
) {
    val isEditMode = hewanId != null

    var nama by remember { mutableStateOf("") }
    var jenis by remember { mutableStateOf("") }
    var tanggalLahir by remember { mutableStateOf("") }
    var harga by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("tersedia") }

    // Jika mode edit, isi otomatis form dengan data hewan yang dipilih
    LaunchedEffect(hewanId) {
        hewanViewModel.clearMessages()
        if (isEditMode) {
            val existing = hewanViewModel.selectedHewan
            if (existing != null && existing.id == hewanId) {
                nama = existing.nama
                jenis = existing.jenis
                tanggalLahir = existing.tanggalLahir ?: ""
                harga = existing.harga.toString()
                status = existing.status
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isEditMode) "Edit Data Hewan" else "Tambah Hewan Baru") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = nama,
                onValueChange = { nama = it },
                label = { Text("Nama Hewan (misal: Sapi Limosin)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = jenis,
                onValueChange = { jenis = it },
                label = { Text("Jenis (misal: Sapi, Kambing, Ayam)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = tanggalLahir,
                onValueChange = { tanggalLahir = it },
                label = { Text("Tanggal Lahir (YYYY-MM-DD, opsional)") },
                placeholder = { Text("2025-08-17") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = harga,
                onValueChange = { harga = it },
                label = { Text("Harga (Rupiah, angka saja)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Text("Status Ketersediaan:", style = MaterialTheme.typography.labelLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                FilterChip(
                    selected = status == "tersedia",
                    onClick = { status = "tersedia" },
                    label = { Text("Tersedia") }
                )
                FilterChip(
                    selected = status == "terjual",
                    onClick = { status = "terjual" },
                    label = { Text("Terjual") }
                )
            }

            hewanViewModel.errorMessage?.let { error ->
                Text(text = error, color = MaterialTheme.colorScheme.error)
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    if (isEditMode && hewanId != null) {
                        hewanViewModel.updateHewan(
                            id = hewanId,
                            nama = nama,
                            jenis = jenis,
                            tanggalLahir = tanggalLahir,
                            harga = harga,
                            status = status,
                            onSuccess = onNavigateBack
                        )
                    } else {
                        hewanViewModel.createHewan(
                            nama = nama,
                            jenis = jenis,
                            tanggalLahir = tanggalLahir,
                            harga = harga,
                            status = status,
                            onSuccess = onNavigateBack
                        )
                    }
                },
                enabled = !hewanViewModel.isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                if (hewanViewModel.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text(if (isEditMode) "Simpan Perubahan" else "Tambah Hewan")
                }
            }
        }
    }
}
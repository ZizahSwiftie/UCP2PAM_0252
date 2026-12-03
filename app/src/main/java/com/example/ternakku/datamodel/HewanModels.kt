package com.example.ternakku.datamodel

import com.google.gson.annotations.SerializedName

data class Hewan(
    val id: Int = 0,
    val nama: String = "",
    val jenis: String = "",
    @SerializedName("tanggal_lahir")
    val tanggalLahir: String? = null,
    val harga: Int = 0,
    val status: String = "tersedia"
)

data class HewanRequest(
    val nama: String,
    val jenis: String,
    @SerializedName("tanggal_lahir")
    val tanggalLahir: String?,
    val harga: Int,
    val status: String = "tersedia"
)

data class HewanListResponse(
    val success: Boolean = false,
    val message: String? = null,
    val data: List<Hewan> = emptyList()
)

data class HewanSingleResponse(
    val success: Boolean = false,
    val message: String? = null,
    val data: Hewan? = null
)
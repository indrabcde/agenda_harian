package com.example.data

import com.squareup.moshi.Json

data class Catatan(
  val id: String,
  val judul: String,
  val isi: String,
  val kategori: String? = "Umum",
  val tanggal: String? = "",
  val prioritas: String? = "Sedang",
  val selesai: Boolean? = false,
  @Json(name = "created_at") val createdAt: String? = null,
) {
  val kategoriAktif: String
    get() = kategori?.takeIf { it.isNotBlank() } ?: "Umum"

  val tanggalAktif: String
    get() = tanggal?.trim().orEmpty()

  val prioritasAktif: String
    get() = prioritas?.takeIf { it.isNotBlank() } ?: "Sedang"

  val isSelesai: Boolean
    get() = selesai ?: false
}

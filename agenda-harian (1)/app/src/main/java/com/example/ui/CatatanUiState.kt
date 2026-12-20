package com.example.ui

import com.example.data.Catatan

enum class AgendaTab {
  BERANDA,
  SELESAI,
  TAMBAH,
}

val DAFTAR_KATEGORI = listOf("Umum", "Kerja", "Pribadi", "Kesehatan", "Belanja")
val DAFTAR_PRIORITAS = listOf("Rendah", "Sedang", "Tinggi")

data class CatatanUiState(
  val activeTab: AgendaTab = AgendaTab.BERANDA,
  val editingId: String? = null,
  val judulInput: String = "",
  val isiInput: String = "",
  val kategoriInput: String = "Umum",
  val tanggalInput: String = "",
  val prioritasInput: String = "Sedang",
  val selesaiInput: Boolean = false,
  val daftarCatatan: List<Catatan> = emptyList(),
  val isLoading: Boolean = false,
  val errorMessage: String? = null,
  val infoMessage: String? = null,
  val deleteConfirmItem: Catatan? = null,
) {
  val isEditing: Boolean
    get() = editingId != null
}

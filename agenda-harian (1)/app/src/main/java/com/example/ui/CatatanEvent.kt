package com.example.ui

import com.example.data.Catatan

sealed interface CatatanEvent {
  data class OnTabChange(val tab: AgendaTab) : CatatanEvent

  data class OnJudulChange(val judul: String) : CatatanEvent

  data class OnIsiChange(val isi: String) : CatatanEvent

  data class OnKategoriChange(val kategori: String) : CatatanEvent

  data class OnTanggalChange(val tanggal: String) : CatatanEvent

  data class OnPrioritasChange(val prioritas: String) : CatatanEvent

  data object OnSimpanClick : CatatanEvent

  data class OnEditClick(val catatan: Catatan) : CatatanEvent

  data object OnCancelEditClick : CatatanEvent

  data class OnToggleSelesai(val catatan: Catatan) : CatatanEvent

  data class OnRequestHapusClick(val catatan: Catatan) : CatatanEvent

  data object OnDismissHapusDialog : CatatanEvent

  data object OnConfirmHapusClick : CatatanEvent

  data object OnRefreshClick : CatatanEvent

  data object OnDismissMessage : CatatanEvent
}

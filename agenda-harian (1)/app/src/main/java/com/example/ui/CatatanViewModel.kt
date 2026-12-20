package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.Catatan
import com.example.data.CatatanRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class CatatanViewModel(
  private val repository: CatatanRepository = CatatanRepository(),
) : ViewModel() {

  private val _uiState = MutableStateFlow(CatatanUiState(isLoading = true))
  val uiState: StateFlow<CatatanUiState> = _uiState.asStateFlow()

  init {
    muatDaftarAgenda()
  }

  fun onEvent(event: CatatanEvent) {
    when (event) {
      is CatatanEvent.OnTabChange -> {
        _uiState.update { it.copy(activeTab = event.tab, errorMessage = null) }
      }
      is CatatanEvent.OnJudulChange -> {
        _uiState.update { it.copy(judulInput = event.judul, errorMessage = null) }
      }
      is CatatanEvent.OnIsiChange -> {
        _uiState.update { it.copy(isiInput = event.isi, errorMessage = null) }
      }
      is CatatanEvent.OnKategoriChange -> {
        _uiState.update { it.copy(kategoriInput = event.kategori) }
      }
      is CatatanEvent.OnTanggalChange -> {
        _uiState.update { it.copy(tanggalInput = event.tanggal) }
      }
      is CatatanEvent.OnPrioritasChange -> {
        _uiState.update { it.copy(prioritasInput = event.prioritas) }
      }
      CatatanEvent.OnSimpanClick -> simpanAtauPerbaruiAgenda()
      is CatatanEvent.OnEditClick -> mulaiEdit(event.catatan)
      CatatanEvent.OnCancelEditClick -> resetFormDanKembali()
      is CatatanEvent.OnToggleSelesai -> toggleSelesai(event.catatan)
      is CatatanEvent.OnRequestHapusClick -> {
        _uiState.update { it.copy(deleteConfirmItem = event.catatan) }
      }
      CatatanEvent.OnDismissHapusDialog -> {
        _uiState.update { it.copy(deleteConfirmItem = null) }
      }
      CatatanEvent.OnConfirmHapusClick -> {
        val target = _uiState.value.deleteConfirmItem
        _uiState.update { it.copy(deleteConfirmItem = null) }
        if (target != null) hapusAgenda(target.id)
      }
      CatatanEvent.OnRefreshClick -> muatDaftarAgenda()
      CatatanEvent.OnDismissMessage -> {
        _uiState.update { it.copy(errorMessage = null, infoMessage = null) }
      }
    }
  }

  private fun mulaiEdit(catatan: Catatan) {
    _uiState.update {
      it.copy(
        activeTab = AgendaTab.TAMBAH,
        editingId = catatan.id,
        judulInput = catatan.judul,
        isiInput = catatan.isi,
        kategoriInput = catatan.kategoriAktif,
        tanggalInput = catatan.tanggalAktif,
        prioritasInput = catatan.prioritasAktif,
        selesaiInput = catatan.isSelesai,
        errorMessage = null,
        infoMessage = null,
      )
    }
  }

  private fun resetFormDanKembali() {
    _uiState.update {
      it.copy(
        activeTab = AgendaTab.BERANDA,
        editingId = null,
        judulInput = "",
        isiInput = "",
        kategoriInput = "Umum",
        tanggalInput = "",
        prioritasInput = "Sedang",
        selesaiInput = false,
        errorMessage = null,
      )
    }
  }

  private fun muatDaftarAgenda() {
    viewModelScope.launch {
      _uiState.update { it.copy(isLoading = true, errorMessage = null) }
      try {
        val hasil = repository.ambilSemuaCatatan()
        _uiState.update { it.copy(daftarCatatan = hasil, isLoading = false, errorMessage = null) }
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        _uiState.update {
          it.copy(
            isLoading = false,
            errorMessage = e.message ?: "Gagal memuat data agenda.",
          )
        }
      }
    }
  }

  private fun simpanAtauPerbaruiAgenda() {
    val state = _uiState.value
    if (state.judulInput.isBlank()) {
      _uiState.update { it.copy(errorMessage = "Nama kegiatan tidak boleh kosong") }
      return
    }
    if (state.isiInput.isBlank()) {
      _uiState.update { it.copy(errorMessage = "Deskripsi kegiatan tidak boleh kosong") }
      return
    }

    val editingId = state.editingId
    viewModelScope.launch {
      _uiState.update { it.copy(isLoading = true, errorMessage = null, infoMessage = null) }
      try {
        val result =
          if (editingId == null) {
            repository.tambahCatatanLengkap(
              judul = state.judulInput,
              isi = state.isiInput,
              kategori = state.kategoriInput,
              tanggal = state.tanggalInput,
              prioritas = state.prioritasInput,
              selesai = false,
            )
          } else {
            repository.perbaruiCatatan(
              id = editingId,
              judul = state.judulInput,
              isi = state.isiInput,
              kategori = state.kategoriInput,
              tanggal = state.tanggalInput,
              prioritas = state.prioritasInput,
              selesai = state.selesaiInput,
            )
          }

        val infoText =
          when {
            result.usedFallbackBasicColumns ->
              "Tersimpan (judul & isi). Tambahkan kolom kategori, tanggal, prioritas, selesai di Supabase agar semua kolom ikut tersimpan."
            editingId == null -> "Agenda baru berhasil ditambahkan."
            else -> "Agenda berhasil diperbarui."
          }

        val targetTab = if (state.selesaiInput) AgendaTab.SELESAI else AgendaTab.BERANDA

        _uiState.update {
          it.copy(
            activeTab = targetTab,
            editingId = null,
            judulInput = "",
            isiInput = "",
            kategoriInput = "Umum",
            tanggalInput = "",
            prioritasInput = "Sedang",
            selesaiInput = false,
            daftarCatatan = result.items,
            isLoading = false,
            errorMessage = null,
            infoMessage = infoText,
          )
        }
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        _uiState.update {
          it.copy(
            isLoading = false,
            errorMessage = e.message ?: "Gagal menyimpan agenda.",
          )
        }
      }
    }
  }

  private fun toggleSelesai(catatan: Catatan) {
    viewModelScope.launch {
      _uiState.update { it.copy(isLoading = true, errorMessage = null, infoMessage = null) }
      try {
        val updated = repository.ubahStatusSelesai(catatan.id, !catatan.isSelesai)
        val infoText =
          if (!catatan.isSelesai) {
            "Agenda ditandai selesai dan dipindahkan ke menu Selesai."
          } else {
            "Agenda diaktifkan kembali dan dipindahkan ke Beranda."
          }
        _uiState.update {
          it.copy(
            daftarCatatan = updated,
            isLoading = false,
            infoMessage = infoText,
          )
        }
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        _uiState.update {
          it.copy(
            isLoading = false,
            errorMessage = e.message ?: "Gagal mengubah status agenda.",
          )
        }
      }
    }
  }

  private fun hapusAgenda(id: String) {
    viewModelScope.launch {
      _uiState.update { it.copy(isLoading = true, errorMessage = null, infoMessage = null) }
      try {
        val daftarTerbaru = repository.hapusCatatan(id)
        _uiState.update {
          it.copy(
            daftarCatatan = daftarTerbaru,
            isLoading = false,
            infoMessage = "Agenda berhasil dihapus.",
          )
        }
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        _uiState.update {
          it.copy(
            isLoading = false,
            errorMessage = e.message ?: "Gagal menghapus agenda.",
          )
        }
      }
    }
  }
}

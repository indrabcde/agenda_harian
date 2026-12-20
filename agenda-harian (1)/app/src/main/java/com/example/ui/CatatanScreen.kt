package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.data.Catatan
import com.example.ui.theme.CobaltIndigoAccent
import com.example.ui.theme.CobaltPrimary
import com.example.ui.theme.CoralSecondary
import com.example.ui.theme.MyApplicationTheme
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

@Composable
fun CatatanScreen(
  modifier: Modifier = Modifier,
  viewModel: CatatanViewModel = viewModel(),
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()

  CatatanContent(
    state = uiState,
    onEvent = viewModel::onEvent,
    modifier = modifier,
  )
}

@Composable
fun CatatanContent(
  state: CatatanUiState,
  onEvent: (CatatanEvent) -> Unit,
  modifier: Modifier = Modifier,
) {
  if (state.activeTab != AgendaTab.BERANDA) {
    BackHandler {
      if (state.isEditing) {
        onEvent(CatatanEvent.OnCancelEditClick)
      } else {
        onEvent(CatatanEvent.OnTabChange(AgendaTab.BERANDA))
      }
    }
  }

  Scaffold(
    modifier = modifier.fillMaxSize(),
    containerColor = MaterialTheme.colorScheme.background,
    contentWindowInsets = WindowInsets.safeDrawing,
    bottomBar = {
      NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
      ) {
        val navColors =
          NavigationBarItemDefaults.colors(
            selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
            selectedTextColor = MaterialTheme.colorScheme.primary,
            indicatorColor = MaterialTheme.colorScheme.primaryContainer,
            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        NavigationBarItem(
          selected = state.activeTab == AgendaTab.BERANDA,
          onClick = { onEvent(CatatanEvent.OnTabChange(AgendaTab.BERANDA)) },
          icon = { Icon(Icons.Filled.Home, contentDescription = null) },
          label = { Text(stringResource(R.string.nav_beranda)) },
          colors = navColors,
          modifier = Modifier.testTag("nav_beranda"),
        )
        NavigationBarItem(
          selected = state.activeTab == AgendaTab.SELESAI,
          onClick = { onEvent(CatatanEvent.OnTabChange(AgendaTab.SELESAI)) },
          icon = { Icon(Icons.Filled.CheckCircle, contentDescription = null) },
          label = { Text(stringResource(R.string.nav_selesai)) },
          colors = navColors,
          modifier = Modifier.testTag("nav_selesai"),
        )
        NavigationBarItem(
          selected = state.activeTab == AgendaTab.TAMBAH,
          onClick = { onEvent(CatatanEvent.OnTabChange(AgendaTab.TAMBAH)) },
          icon = { Icon(Icons.Filled.Add, contentDescription = null) },
          label = { Text(stringResource(R.string.nav_tambah)) },
          colors = navColors,
          modifier = Modifier.testTag("nav_tambah"),
        )
      }
    },
  ) { innerPadding ->
    Box(
      modifier = Modifier.fillMaxSize().padding(innerPadding),
      contentAlignment = Alignment.TopCenter,
    ) {
      AnimatedContent(
        targetState = state.activeTab,
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        label = "agenda_tab_transition",
        modifier = Modifier.fillMaxSize().widthIn(max = 600.dp),
      ) { tab ->
        when (tab) {
          AgendaTab.BERANDA -> BerandaTabContent(state = state, onEvent = onEvent)
          AgendaTab.SELESAI -> SelesaiTabContent(state = state, onEvent = onEvent)
          AgendaTab.TAMBAH -> TambahTabContent(state = state, onEvent = onEvent)
        }
      }
    }
  }

  val deleteItem = state.deleteConfirmItem
  if (deleteItem != null) {
    AlertDialog(
      onDismissRequest = { onEvent(CatatanEvent.OnDismissHapusDialog) },
      title = { Text(stringResource(R.string.dialog_hapus_title)) },
      text = { Text(stringResource(R.string.dialog_hapus_body, deleteItem.judul)) },
      confirmButton = {
        Button(
          onClick = { onEvent(CatatanEvent.OnConfirmHapusClick) },
          colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
          modifier = Modifier.testTag("confirm_hapus_button"),
        ) {
          Text(stringResource(R.string.action_hapus))
        }
      },
      dismissButton = {
        TextButton(
          onClick = { onEvent(CatatanEvent.OnDismissHapusDialog) },
          modifier = Modifier.testTag("cancel_hapus_button"),
        ) {
          Text(stringResource(R.string.action_batal))
        }
      },
    )
  }
}

@Composable
private fun BerandaTabContent(
  state: CatatanUiState,
  onEvent: (CatatanEvent) -> Unit,
) {
  val daftarAktif = remember(state.daftarCatatan) {
    state.daftarCatatan.filter { !it.isSelesai }
  }

  LazyColumn(
    modifier = Modifier.fillMaxSize().testTag("agenda_list"),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item(key = "header") {
      AgendaHeaderBanner(
        totalCount = daftarAktif.size,
        isLoading = state.isLoading,
        onRefreshClick = { onEvent(CatatanEvent.OnRefreshClick) },
      )
    }

    item(key = "feedback") {
      FeedbackBanners(state = state, onDismiss = { onEvent(CatatanEvent.OnDismissMessage) })
    }

    item(key = "list_header") {
      Text(
        text = stringResource(R.string.section_list_title),
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onBackground,
        modifier = Modifier.padding(top = 2.dp),
      )
    }

    if (!state.isLoading && daftarAktif.isEmpty()) {
      item(key = "empty") {
        AgendaEmptyState()
      }
    } else {
      items(items = daftarAktif, key = { it.id }) { item ->
        CatatanItemCard(
          catatan = item,
          onToggleSelesai = { onEvent(CatatanEvent.OnToggleSelesai(item)) },
          onEditClick = { onEvent(CatatanEvent.OnEditClick(item)) },
          onHapusClick = { onEvent(CatatanEvent.OnRequestHapusClick(item)) },
        )
      }
    }
  }
}

@Composable
private fun SelesaiTabContent(
  state: CatatanUiState,
  onEvent: (CatatanEvent) -> Unit,
) {
  val daftarSelesai = remember(state.daftarCatatan) {
    state.daftarCatatan.filter { it.isSelesai }
  }

  LazyColumn(
    modifier = Modifier.fillMaxSize().testTag("agenda_selesai_list"),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item(key = "header") {
      AgendaHeaderBanner(
        title = stringResource(R.string.agenda_title_selesai),
        subtitle = stringResource(R.string.agenda_subtitle_selesai),
        totalCount = daftarSelesai.size,
        isLoading = state.isLoading,
        onRefreshClick = { onEvent(CatatanEvent.OnRefreshClick) },
      )
    }

    item(key = "feedback") {
      FeedbackBanners(state = state, onDismiss = { onEvent(CatatanEvent.OnDismissMessage) })
    }

    item(key = "list_header") {
      Text(
        text = stringResource(R.string.section_list_selesai_title),
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onBackground,
        modifier = Modifier.padding(top = 2.dp),
      )
    }

    if (!state.isLoading && daftarSelesai.isEmpty()) {
      item(key = "empty") {
        AgendaEmptyState(
          title = stringResource(R.string.empty_agenda_selesai),
          hint = stringResource(R.string.empty_agenda_selesai_hint),
        )
      }
    } else {
      items(items = daftarSelesai, key = { it.id }) { item ->
        CatatanItemCard(
          catatan = item,
          onToggleSelesai = { onEvent(CatatanEvent.OnToggleSelesai(item)) },
          onEditClick = { onEvent(CatatanEvent.OnEditClick(item)) },
          onHapusClick = { onEvent(CatatanEvent.OnRequestHapusClick(item)) },
        )
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
private fun TambahTabContent(
  state: CatatanUiState,
  onEvent: (CatatanEvent) -> Unit,
) {
  var showDatePicker by remember { mutableStateOf(false) }

  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item(key = "form_header") {
      Column {
        Text(
          text =
            stringResource(
              if (state.isEditing) R.string.section_edit_title else R.string.section_form_title,
            ),
          style = MaterialTheme.typography.headlineSmall,
          color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = stringResource(R.string.agenda_subtitle),
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }

    item(key = "form_feedback") {
      FeedbackBanners(state = state, onDismiss = { onEvent(CatatanEvent.OnDismissMessage) })
    }

    item(key = "form_card") {
      Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = 1.dp,
      ) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
          OutlinedTextField(
            value = state.judulInput,
            onValueChange = { onEvent(CatatanEvent.OnJudulChange(it)) },
            label = { Text(stringResource(R.string.label_nama_kegiatan)) },
            placeholder = { Text(stringResource(R.string.placeholder_nama_kegiatan)) },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            isError = state.errorMessage != null && state.judulInput.isBlank(),
            modifier = Modifier.fillMaxWidth().testTag("judul_input"),
          )

          Spacer(modifier = Modifier.height(12.dp))

          OutlinedTextField(
            value = state.isiInput,
            onValueChange = { onEvent(CatatanEvent.OnIsiChange(it)) },
            label = { Text(stringResource(R.string.label_deskripsi_kegiatan)) },
            placeholder = { Text(stringResource(R.string.placeholder_deskripsi_kegiatan)) },
            minLines = 3,
            maxLines = 5,
            shape = RoundedCornerShape(14.dp),
            isError =
              state.errorMessage != null &&
                state.isiInput.isBlank() &&
                state.judulInput.isNotBlank(),
            modifier = Modifier.fillMaxWidth().heightIn(min = 100.dp).testTag("isi_input"),
          )

          Spacer(modifier = Modifier.height(16.dp))

          Text(
            text = stringResource(R.string.label_kategori),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Spacer(modifier = Modifier.height(6.dp))
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            DAFTAR_KATEGORI.forEach { kategori ->
              FilterChip(
                selected = state.kategoriInput == kategori,
                onClick = { onEvent(CatatanEvent.OnKategoriChange(kategori)) },
                label = { Text(kategori) },
                leadingIcon =
                  if (state.kategoriInput == kategori) {
                    { Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                  } else {
                    null
                  },
                modifier = Modifier.testTag("input_kategori_${kategori.lowercase()}"),
              )
            }
          }

          Spacer(modifier = Modifier.height(14.dp))

          Text(
            text = stringResource(R.string.label_prioritas),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Spacer(modifier = Modifier.height(6.dp))
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            DAFTAR_PRIORITAS.forEach { prio ->
              FilterChip(
                selected = state.prioritasInput == prio,
                onClick = { onEvent(CatatanEvent.OnPrioritasChange(prio)) },
                label = {
                  Text(
                    text = prio,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                  )
                },
                modifier = Modifier.weight(1f).testTag("input_prioritas_${prio.lowercase()}"),
              )
            }
          }

          Spacer(modifier = Modifier.height(14.dp))

          Text(
            text = stringResource(R.string.label_tanggal),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Spacer(modifier = Modifier.height(6.dp))
          OutlinedButton(
            onClick = { showDatePicker = true },
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("pick_date_button"),
          ) {
            Icon(Icons.Filled.DateRange, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text =
                if (state.tanggalInput.isNotBlank()) {
                  formatTanggalTampil(state.tanggalInput)
                } else {
                  stringResource(R.string.action_pilih_tanggal)
                },
            )
          }
          Spacer(modifier = Modifier.height(6.dp))
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
              selected = state.tanggalInput == tanggalHariIni(0),
              onClick = { onEvent(CatatanEvent.OnTanggalChange(tanggalHariIni(0))) },
              label = { Text(stringResource(R.string.action_hari_ini)) },
              modifier = Modifier.testTag("date_today_chip"),
            )
            FilterChip(
              selected = state.tanggalInput == tanggalHariIni(1),
              onClick = { onEvent(CatatanEvent.OnTanggalChange(tanggalHariIni(1))) },
              label = { Text(stringResource(R.string.action_besok)) },
              modifier = Modifier.testTag("date_tomorrow_chip"),
            )
            if (state.tanggalInput.isNotBlank()) {
              FilterChip(
                selected = false,
                onClick = { onEvent(CatatanEvent.OnTanggalChange("")) },
                label = { Text(stringResource(R.string.action_hapus_tanggal)) },
                modifier = Modifier.testTag("date_clear_chip"),
              )
            }
          }

          Spacer(modifier = Modifier.height(18.dp))

          Button(
            onClick = { onEvent(CatatanEvent.OnSimpanClick) },
            enabled = !state.isLoading,
            shape = RoundedCornerShape(14.dp),
            colors =
              ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.secondary,
                contentColor = MaterialTheme.colorScheme.onSecondary,
              ),
            modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp).testTag("simpan_button"),
          ) {
            Icon(
              imageVector = if (state.isEditing) Icons.Filled.Check else Icons.Filled.Add,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text =
                stringResource(
                  if (state.isEditing) R.string.action_perbarui else R.string.action_simpan,
                ),
            )
          }

          if (state.isEditing) {
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(
              onClick = { onEvent(CatatanEvent.OnCancelEditClick) },
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("cancel_edit_button"),
            ) {
              Text(stringResource(R.string.action_batal))
            }
          }
        }
      }
    }
  }

  if (showDatePicker) {
    val pickerState = rememberDatePickerState()
    DatePickerDialog(
      onDismissRequest = { showDatePicker = false },
      confirmButton = {
        TextButton(
          onClick = {
            pickerState.selectedDateMillis?.let { millis ->
              onEvent(CatatanEvent.OnTanggalChange(formatMillisIso(millis)))
            }
            showDatePicker = false
          },
        ) {
          Text(stringResource(R.string.action_ok))
        }
      },
      dismissButton = {
        TextButton(onClick = { showDatePicker = false }) {
          Text(stringResource(R.string.action_batal))
        }
      },
    ) {
      DatePicker(state = pickerState)
    }
  }
}

@Composable
private fun FeedbackBanners(
  state: CatatanUiState,
  onDismiss: () -> Unit,
) {
  val loadingDescription = stringResource(R.string.cd_loading_agenda)

  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    AnimatedVisibility(
      visible = state.isLoading,
      enter = fadeIn() + expandVertically(),
      exit = fadeOut() + shrinkVertically(),
    ) {
      Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.primaryContainer,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          CircularProgressIndicator(
            modifier =
              Modifier
                .size(20.dp)
                .semantics { contentDescription = loadingDescription }
                .testTag("loading_indicator"),
            strokeWidth = 2.5.dp,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
          )
          Text(
            text = stringResource(R.string.loading_sync),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            fontWeight = FontWeight.Medium,
          )
        }
      }
    }

    AnimatedVisibility(
      visible = state.errorMessage != null,
      enter = fadeIn() + expandVertically(),
      exit = fadeOut() + shrinkVertically(),
    ) {
      if (state.errorMessage != null) {
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = MaterialTheme.colorScheme.errorContainer,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.25f)),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.padding(start = 14.dp, top = 8.dp, bottom = 8.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = Icons.Filled.Info,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onErrorContainer,
              modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
              text = state.errorMessage,
              color = MaterialTheme.colorScheme.onErrorContainer,
              style = MaterialTheme.typography.bodySmall,
              fontWeight = FontWeight.Medium,
              modifier = Modifier.weight(1f).testTag("error_message"),
            )
            IconButton(onClick = onDismiss) {
              Icon(
                imageVector = Icons.Filled.Close,
                contentDescription = stringResource(R.string.cd_tutup_pesan),
                tint = MaterialTheme.colorScheme.onErrorContainer,
                modifier = Modifier.size(18.dp),
              )
            }
          }
        }
      }
    }

    AnimatedVisibility(
      visible = state.infoMessage != null && state.errorMessage == null,
      enter = fadeIn() + expandVertically(),
      exit = fadeOut() + shrinkVertically(),
    ) {
      if (state.infoMessage != null) {
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = MaterialTheme.colorScheme.surfaceVariant,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.padding(start = 14.dp, top = 8.dp, bottom = 8.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = Icons.Filled.CheckCircle,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
              text = state.infoMessage,
              color = MaterialTheme.colorScheme.onSurface,
              style = MaterialTheme.typography.bodySmall,
              modifier = Modifier.weight(1f).testTag("info_message"),
            )
            IconButton(onClick = onDismiss) {
              Icon(
                imageVector = Icons.Filled.Close,
                contentDescription = stringResource(R.string.cd_tutup_pesan),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp),
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun AgendaHeaderBanner(
  totalCount: Int,
  isLoading: Boolean,
  onRefreshClick: () -> Unit,
  modifier: Modifier = Modifier,
  title: String = stringResource(R.string.agenda_title),
  subtitle: String = stringResource(R.string.agenda_subtitle),
) {
  val gradientBrush = Brush.linearGradient(colors = listOf(CobaltPrimary, CobaltIndigoAccent))

  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(22.dp),
    shadowElevation = 2.dp,
    color = Color.Transparent,
  ) {
    Box(modifier = Modifier.fillMaxWidth().background(gradientBrush).padding(20.dp)) {
      Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
        Column(modifier = Modifier.weight(1f)) {
          Surface(
            shape = RoundedCornerShape(50),
            color = Color.White.copy(alpha = 0.16f),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Icon(
                imageVector = Icons.Filled.DateRange,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(14.dp),
              )
              Text(
                text = stringResource(R.string.agenda_badge_count, totalCount),
                style = MaterialTheme.typography.labelMedium,
                color = Color.White,
              )
            }
          }
          Spacer(modifier = Modifier.height(10.dp))
          Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            color = Color.White,
          )
          Spacer(modifier = Modifier.height(2.dp))
          Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = Color.White.copy(alpha = 0.85f),
          )
        }
        Surface(shape = CircleShape, color = Color.White.copy(alpha = 0.16f)) {
          IconButton(
            onClick = onRefreshClick,
            enabled = !isLoading,
            modifier = Modifier.testTag("refresh_button"),
          ) {
            Icon(
              imageVector = Icons.Filled.Refresh,
              contentDescription = stringResource(R.string.cd_muat_ulang),
              tint = Color.White,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun AgendaEmptyState(
  modifier: Modifier = Modifier,
  title: String = stringResource(R.string.empty_agenda),
  hint: String = stringResource(R.string.empty_agenda_hint),
) {
  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(18.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 32.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.primaryContainer,
        modifier = Modifier.size(56.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = Icons.Filled.DateRange,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(26.dp),
          )
        }
      }
      Spacer(modifier = Modifier.height(12.dp))
      Text(
        text = title,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurface,
        textAlign = TextAlign.Center,
        modifier = Modifier.testTag("empty_text"),
      )
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = hint,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
      )
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CatatanItemCard(
  catatan: Catatan,
  onToggleSelesai: () -> Unit,
  onEditClick: () -> Unit,
  onHapusClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val done = catatan.isSelesai
  val prio = catatan.prioritasAktif
  val accentColor = if (done) Color(0xFF1F8A56) else priorityColor(prio)
  val toggleDesc =
    stringResource(
      if (done) R.string.cd_batal_selesai_agenda else R.string.cd_selesai_agenda,
      catatan.judul,
    )
  val editDesc = stringResource(R.string.cd_edit_agenda, catatan.judul)
  val deleteDesc = stringResource(R.string.cd_hapus_agenda, catatan.judul)

  Surface(
    modifier = modifier.fillMaxWidth().testTag("agenda_card_${catatan.id}"),
    shape = RoundedCornerShape(16.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    shadowElevation = 0.5.dp,
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(start = 10.dp, end = 4.dp, top = 12.dp, bottom = 12.dp),
      verticalAlignment = Alignment.Top,
    ) {
      Box(
        modifier =
          Modifier
            .padding(top = 6.dp)
            .width(4.dp)
            .height(52.dp)
            .clip(RoundedCornerShape(50))
            .background(accentColor),
      )

      Checkbox(
        checked = done,
        onCheckedChange = { onToggleSelesai() },
        colors =
          CheckboxDefaults.colors(
            checkedColor = Color(0xFF1F8A56),
            uncheckedColor = MaterialTheme.colorScheme.outline,
          ),
        modifier =
          Modifier
            .semantics { contentDescription = toggleDesc }
            .testTag("toggle_selesai_${catatan.id}"),
      )

      Column(modifier = Modifier.weight(1f).padding(top = 6.dp)) {
        Text(
          text = catatan.judul,
          style = MaterialTheme.typography.titleSmall,
          textDecoration = if (done) TextDecoration.LineThrough else TextDecoration.None,
          color = if (done) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
          text = catatan.isi,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(8.dp))
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          MetadataTag(
            text = catatan.kategoriAktif,
            color = MaterialTheme.colorScheme.primary,
          )
          MetadataTag(
            text = prio,
            color = priorityColor(prio),
          )
          if (catatan.tanggalAktif.isNotBlank()) {
            MetadataTag(
              text = formatTanggalTampil(catatan.tanggalAktif),
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }

      Column {
        IconButton(
          onClick = onEditClick,
          modifier =
            Modifier
              .semantics { contentDescription = editDesc }
              .testTag("edit_button_${catatan.id}"),
        ) {
          Icon(
            imageVector = Icons.Filled.Edit,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(19.dp),
          )
        }
        IconButton(
          onClick = onHapusClick,
          modifier =
            Modifier
              .semantics { contentDescription = deleteDesc }
              .testTag("hapus_button_${catatan.id}"),
        ) {
          Icon(
            imageVector = Icons.Filled.Delete,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.error.copy(alpha = 0.85f),
            modifier = Modifier.size(19.dp),
          )
        }
      }
    }
  }
}

@Composable
private fun MetadataTag(
  text: String,
  color: Color,
) {
  Surface(
    shape = RoundedCornerShape(8.dp),
    color = color.copy(alpha = 0.12f),
  ) {
    Text(
      text = text,
      style = MaterialTheme.typography.labelMedium,
      color = color,
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
    )
  }
}

private fun priorityColor(prioritas: String): Color =
  when (prioritas.lowercase(Locale.ROOT)) {
    "tinggi" -> CoralSecondary
    "rendah" -> Color(0xFF1F8A56)
    else -> CobaltPrimary
  }

private fun tanggalHariIni(offsetDays: Int): String {
  val cal = Calendar.getInstance()
  cal.add(Calendar.DAY_OF_YEAR, offsetDays)
  return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
}

private fun formatMillisIso(millis: Long): String {
  val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
  sdf.timeZone = TimeZone.getTimeZone("UTC")
  return sdf.format(millis)
}

private fun formatTanggalTampil(iso: String): String {
  return try {
    val parser = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    val date = parser.parse(iso.trim()) ?: return iso
    SimpleDateFormat("dd MMM yyyy", Locale.forLanguageTag("id-ID")).format(date)
  } catch (_: Exception) {
    iso
  }
}

@Preview(showBackground = true, name = "Beranda Preview")
@Composable
fun CatatanContentPreview() {
  MyApplicationTheme {
    CatatanContent(
      state =
        CatatanUiState(
          daftarCatatan =
            listOf(
              Catatan(
                id = "1",
                judul = "Rapat Tim Produk",
                isi = "Review target sprint mingguan & pembagian tugas desain",
                kategori = "Kerja",
                tanggal = "2026-12-20",
                prioritas = "Tinggi",
                selesai = false,
              ),
              Catatan(
                id = "2",
                judul = "Olahraga Sore",
                isi = "Lari santai 30 menit di taman kota bersama komunitas",
                kategori = "Kesehatan",
                tanggal = "2026-12-19",
                prioritas = "Rendah",
                selesai = true,
              ),
            ),
        ),
      onEvent = {},
    )
  }
}

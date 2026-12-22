package com.binbi.flipclock.productivity

import android.icu.text.MeasureFormat
import android.icu.util.Measure
import android.icu.util.MeasureUnit
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.binbi.flipclock.core.settings.AppLanguage
import com.binbi.flipclock.core.settings.appLocale
import com.binbi.flipclock.core.settings.labelFor
import com.binbi.flipclock.ui.theme.ClockTheme
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale

private const val MAX_TITLE_LENGTH = 30

@Composable
fun CountdownScreen(
    viewModel: CountdownViewModel,
    theme: ClockTheme,
    language: AppLanguage,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var toDelete by remember { mutableStateOf<CountdownTarget?>(null) }
    var showCreate by rememberSaveable { mutableStateOf(false) }
    if (!state.isLoaded) return

    Box(modifier.fillMaxSize()) {
        var isWide by remember { mutableStateOf(false) }
        // Clear of the floating button.
        ToolSurface(bottomSpace = 96.dp) { size ->
            isWide = size.isWide
            val hero = @Composable { heroModifier: Modifier ->
                CountdownHero(state, theme, size, language, viewModel::restorePresets, heroModifier)
            }
            val list = @Composable { listModifier: Modifier ->
                TargetList(
                    state = state,
                    language = language,
                    onSelect = viewModel::selectTarget,
                    onDelete = { toDelete = it },
                    modifier = listModifier,
                )
            }
            if (size.isWide) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(if (size.isShort) 32.dp else 72.dp),
                ) {
                    // As wide as its cards, so the list stays close to them.
                    hero(Modifier.weight(1f, fill = false))
                    Column(Modifier.width(320.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        list(Modifier)
                        FilledTonalButton(onClick = { showCreate = true }) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(labelFor(language, "new_countdown"))
                        }
                    }
                }
            } else {
                hero(Modifier.widthIn(max = 480.dp).fillMaxWidth())
                list(Modifier.widthIn(max = 480.dp).fillMaxWidth())
            }
        }
        if (!isWide) {
            ExtendedFloatingActionButton(
                text = { Text(labelFor(language, "new_countdown")) },
                // The button hides its text from screen readers, so the icon has to say it.
                icon = { Icon(Icons.Rounded.Add, contentDescription = labelFor(language, "new_countdown")) },
                onClick = { showCreate = true },
                modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp),
            )
        }
    }

    toDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { toDelete = null },
            icon = { Icon(Icons.Outlined.Delete, contentDescription = null) },
            title = { Text(labelFor(language, "delete_confirm")) },
            text = { Text(countdownTitle(target, language)) },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteTarget(target.id)
                    toDelete = null
                }) { Text(labelFor(language, "delete"), color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { toDelete = null }) { Text(labelFor(language, "cancel")) }
            },
        )
    }

    if (showCreate) {
        CreateSheet(language, onAdd = viewModel::addTarget, onClose = { showCreate = false })
    }
}

@Composable
private fun CountdownHero(
    state: CountdownUiState,
    theme: ClockTheme,
    size: ToolSize,
    language: AppLanguage,
    onRestorePresets: () -> Unit,
    modifier: Modifier,
) {
    Column(modifier.animateContentSize()) {
        val target = state.selectedTarget
        val type = MaterialTheme.typography
        Text(
            text = target?.let { countdownTitle(it, language) } ?: labelFor(language, "no_target"),
            color = MaterialTheme.colorScheme.onSurface,
            style = if (size.isShort) type.headlineSmall else if (size.isWide) type.displaySmall else type.headlineLarge,
        )
        if (target == null) {
            Spacer(Modifier.height(20.dp))
            Button(onClick = onRestorePresets) { Text(labelFor(language, "restore_presets")) }
            return@Column
        }
        Text(
            formatDate(target.date, language),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = type.bodyLarge,
        )

        val remaining = state.remaining
        Spacer(Modifier.height(if (size.isShort) 12.dp else 24.dp))
        // On the last day the hours take over from the big day cards.
        if (remaining.days > 0) {
            Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                FlipStage(
                    text = remaining.days.toString(),
                    theme = theme,
                    stageHeight = size.height * if (size.isSideBySide) 0.42f else if (size.isWide) 0.32f else 0.28f,
                    modifier = Modifier.weight(1f, fill = false),
                )
                Text(
                    dayUnit(remaining.days, language),
                    color = MaterialTheme.colorScheme.onSurface,
                    style = type.headlineSmall,
                    maxLines = 1,
                )
            }
            Spacer(Modifier.height(if (size.isShort) 12.dp else 20.dp))
        }
        FlipStage(
            text = "%02d:%02d:%02d".format(Locale.ROOT, remaining.hours, remaining.minutes, remaining.seconds),
            theme = theme,
            stageHeight = if (remaining.days > 0) {
                (size.height * 0.12f).coerceIn(48.dp, 100.dp)
            } else {
                size.height * 0.26f
            },
        )
    }
}

@Composable
private fun TargetList(
    state: CountdownUiState,
    language: AppLanguage,
    onSelect: (String) -> Unit,
    onDelete: (CountdownTarget) -> Unit,
    modifier: Modifier,
) {
    Column(modifier.selectableGroup().animateContentSize(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        state.targets.forEach { target ->
            val title = countdownTitle(target, language)
            val selected = target.id == state.selectedTarget?.id
            val days = state.daysLeft[target.id] ?: 0L
            val container by animateColorAsState(
                if (selected) MaterialTheme.colorScheme.secondaryContainer else Color.Transparent,
                label = "target",
            )
            val content = if (selected) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurface
            ListItem(
                headlineContent = { Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                trailingContent = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("$days ${dayUnit(days, language)}", style = MaterialTheme.typography.titleMedium, color = content)
                        IconButton(onClick = { onDelete(target) }) {
                            Icon(
                                Icons.Outlined.Delete,
                                contentDescription = "${labelFor(language, "delete")} $title",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                },
                colors = ListItemDefaults.colors(containerColor = container, headlineColor = content),
                modifier = Modifier
                    .clip(MaterialTheme.shapes.large)
                    .selectable(selected = selected, role = Role.RadioButton) { onSelect(target.id) },
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CreateSheet(language: AppLanguage, onAdd: (String, LocalDate) -> Unit, onClose: () -> Unit) {
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val dateState = remember(language) { DatePickerState(locale = appLocale(language)) }
    var title by rememberSaveable { mutableStateOf("") }
    val date = dateState.selectedDateMillis

    ModalBottomSheet(onDismissRequest = onClose, sheetState = sheetState) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(start = 24.dp, end = 24.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(labelFor(language, "new_countdown"), style = MaterialTheme.typography.headlineSmall)
            OutlinedTextField(
                value = title,
                onValueChange = { title = it.take(MAX_TITLE_LENGTH) },
                label = { Text(labelFor(language, "title")) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            DatePicker(
                state = dateState,
                title = null,
                headline = null,
                showModeToggle = false,
                colors = DatePickerDefaults.colors(containerColor = Color.Transparent),
                modifier = Modifier.align(Alignment.CenterHorizontally),
            )
            Row(Modifier.align(Alignment.End), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                fun close() {
                    scope.launch { sheetState.hide() }.invokeOnCompletion { onClose() }
                }
                TextButton(onClick = ::close) { Text(labelFor(language, "cancel")) }
                Button(
                    enabled = title.isNotBlank() && date != null,
                    onClick = {
                        // The picker reports midnight UTC of the chosen day, whatever the device's zone.
                        if (date != null) onAdd(title, Instant.ofEpochMilli(date).atZone(ZoneOffset.UTC).toLocalDate())
                        close()
                    },
                ) { Text(labelFor(language, "add")) }
            }
        }
    }
}

private fun formatDate(date: LocalDate, language: AppLanguage): String =
    date.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.LONG).withLocale(appLocale(language)))

/** "day" or "days", in the forms the language has. */
fun dayUnit(days: Long, language: AppLanguage): String =
    runCatching {
        val text = MeasureFormat.getInstance(appLocale(language), MeasureFormat.FormatWidth.WIDE)
            .format(Measure(days, MeasureUnit.DAY))
        Regex("[\\p{L}\\p{M}]+").find(text)?.value
    }.getOrNull() ?: labelFor(language, "days")

fun countdownTitle(target: CountdownTarget, language: AppLanguage): String =
    if (!target.isPreset) {
        target.title
    } else {
        when {
            target.id.startsWith("new_year_eve_") -> "new_year_eve"
            target.id.startsWith("new_year_") -> "new_year"
            target.id.startsWith("spring_festival_") -> "spring_festival"
            target.id.startsWith("christmas_") -> "christmas"
            else -> target.title
        }.let { presetKey ->
            when (presetKey) {
                "new_year" -> when (language) {
                    AppLanguage.ZH -> "元旦"
                    AppLanguage.JA -> "元旦"
                    AppLanguage.KO -> "새해"
                    AppLanguage.FR -> "Nouvel An"
                    AppLanguage.DE -> "Neujahr"
                    AppLanguage.ES -> "Año Nuevo"
                    AppLanguage.PT -> "Ano Novo"
                    AppLanguage.RU -> "Новый год"
                    AppLanguage.AR -> "رأس السنة"
                    else -> "New Year"
                }
                "spring_festival" -> when (language) {
                    AppLanguage.ZH -> "春节"
                    AppLanguage.JA -> "春節"
                    AppLanguage.KO -> "춘절"
                    AppLanguage.FR -> "Nouvel An lunaire"
                    AppLanguage.DE -> "Frühlingsfest"
                    AppLanguage.ES -> "Festival de Primavera"
                    AppLanguage.PT -> "Festival da Primavera"
                    AppLanguage.RU -> "Праздник весны"
                    AppLanguage.AR -> "عيد الربيع"
                    else -> "Spring Festival"
                }
                "christmas" -> when (language) {
                    AppLanguage.ZH -> "圣诞节"
                    AppLanguage.JA -> "クリスマス"
                    AppLanguage.KO -> "크리스마스"
                    AppLanguage.FR -> "Noël"
                    AppLanguage.DE -> "Weihnachten"
                    AppLanguage.ES -> "Navidad"
                    AppLanguage.PT -> "Natal"
                    AppLanguage.RU -> "Рождество"
                    AppLanguage.AR -> "عيد الميلاد"
                    else -> "Christmas"
                }
                "new_year_eve" -> when (language) {
                    AppLanguage.ZH -> "跨年夜"
                    AppLanguage.JA -> "大晦日"
                    AppLanguage.KO -> "제야"
                    AppLanguage.FR -> "Saint-Sylvestre"
                    AppLanguage.DE -> "Silvester"
                    AppLanguage.ES -> "Nochevieja"
                    AppLanguage.PT -> "Véspera de Ano Novo"
                    AppLanguage.RU -> "Канун Нового года"
                    AppLanguage.AR -> "ليلة رأس السنة"
                    else -> "New Year's Eve"
                }
                else -> target.title
            }
        }
    }

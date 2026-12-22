package com.binbi.flipclock.productivity

import android.icu.text.MeasureFormat
import android.icu.util.Measure
import android.icu.util.MeasureUnit
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.binbi.flipclock.core.settings.AppLanguage
import com.binbi.flipclock.core.settings.appLocale
import com.binbi.flipclock.core.settings.labelFor
import com.binbi.flipclock.ui.theme.ClockTheme
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale

@Composable
fun CountdownScreen(
    viewModel: CountdownViewModel,
    theme: ClockTheme,
    language: AppLanguage,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.uiState.collectAsState()
    var toDelete by remember { mutableStateOf<CountdownTarget?>(null) }

    ToolSurface(theme, modifier) { size, colors ->
        val hero = @Composable { heroModifier: Modifier ->
            CountdownHero(state, theme, colors, size, language, viewModel::restorePresets, heroModifier)
        }
        val list = @Composable { listModifier: Modifier ->
            TargetList(state, viewModel, language, colors, onDelete = { toDelete = it }, modifier = listModifier)
        }
        if (size.isWide) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(if (size.isShort) 56.dp else 96.dp),
            ) {
                // As wide as its cards, so the list stays close to them.
                hero(Modifier.weight(1f, fill = false))
                list(Modifier.width(320.dp))
            }
        } else {
            hero(Modifier.widthIn(max = 480.dp).fillMaxWidth())
            list(Modifier.widthIn(max = 480.dp).fillMaxWidth())
        }

        toDelete?.let { target ->
            DeleteDialog(
                title = countdownTitle(target, language),
                language = language,
                onDismiss = { toDelete = null },
                onConfirm = {
                    viewModel.deleteTarget(target.id)
                    toDelete = null
                },
            )
        }
    }
}

@Composable
private fun CountdownHero(
    state: CountdownUiState,
    theme: ClockTheme,
    colors: ToolColors,
    size: ToolSize,
    language: AppLanguage,
    onRestorePresets: () -> Unit,
    modifier: Modifier,
) {
    Column(modifier) {
        val target = state.selectedTarget
        val titleSize = if (size.isShort) 26.sp else if (size.isWide) 40.sp else 32.sp
        Text(
            text = target?.let { countdownTitle(it, language) } ?: labelFor(language, "no_target"),
            color = colors.text,
            fontSize = titleSize,
            lineHeight = titleSize * 1.2f,
            fontWeight = FontWeight.Bold,
        )
        if (target == null) {
            Spacer(Modifier.height(20.dp))
            FilledButton(labelFor(language, "restore_presets"), colors, onClick = onRestorePresets)
            return@Column
        }
        Text(formatDate(target.date, language), color = colors.textSoft, fontSize = 16.sp)

        val remaining = state.remaining
        Spacer(Modifier.height(if (size.isShort) 12.dp else 28.dp))
        // On the last day the hours take over from the big day cards.
        if (remaining.days > 0) {
            Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                FlipStage(
                    text = remaining.days.toString(),
                    theme = theme,
                    stageHeight = size.height * if (size.isWide) 0.32f else 0.26f,
                    modifier = Modifier.weight(1f, fill = false),
                )
                Text(
                    dayUnit(remaining.days, language),
                    color = colors.text,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                )
            }
            Spacer(Modifier.height(if (size.isShort) 12.dp else 22.dp))
        }
        FlipStage(
            text = "%02d:%02d:%02d".format(Locale.ROOT, remaining.hours, remaining.minutes, remaining.seconds),
            theme = theme,
            stageHeight = if (remaining.days > 0) {
                (size.height * 0.11f).coerceIn(48.dp, 100.dp)
            } else {
                size.height * 0.24f
            },
        )
    }
}

@Composable
private fun TargetList(
    state: CountdownUiState,
    viewModel: CountdownViewModel,
    language: AppLanguage,
    colors: ToolColors,
    onDelete: (CountdownTarget) -> Unit,
    modifier: Modifier,
) {
    var showCreate by remember { mutableStateOf(false) }

    Column(modifier) {
        state.targets.forEach { target ->
            TargetRow(
                title = countdownTitle(target, language),
                days = state.daysLeft[target.id] ?: 0L,
                selected = target.id == state.selectedTarget?.id,
                language = language,
                colors = colors,
                onSelect = { viewModel.selectTarget(target.id) },
                onDelete = { onDelete(target) },
            )
            HorizontalDivider(color = colors.line)
        }
        if (showCreate) {
            Spacer(Modifier.height(16.dp))
            CreatePanel(state, viewModel, language, colors, onClose = { showCreate = false })
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showCreate = true }
                    .height(56.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(Icons.Filled.Add, contentDescription = null, tint = colors.textSoft, modifier = Modifier.size(20.dp))
                Text(labelFor(language, "custom"), color = colors.textSoft, fontSize = 16.sp)
            }
        }
    }
}

@Composable
private fun TargetRow(
    title: String,
    days: Long,
    selected: Boolean,
    language: AppLanguage,
    colors: ToolColors,
    onSelect: () -> Unit,
    onDelete: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .selectable(selected = selected, onClick = onSelect)
            .heightIn(min = 56.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (selected) {
            // The selected target gets the red mark.
            Box(Modifier.size(width = 3.dp, height = 18.dp).background(colors.mark, CircleShape))
            Spacer(Modifier.width(10.dp))
        }
        Text(
            title,
            modifier = Modifier.weight(1f),
            color = if (selected) colors.text else colors.textSoft,
            fontSize = 16.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.width(16.dp))
        Text(days.toString(), color = colors.text, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
        Text(" ${dayUnit(days, language)}", color = colors.textSoft, fontSize = 14.sp)
        IconButton(onClick = onDelete) {
            Icon(
                Icons.Filled.Close,
                contentDescription = "${labelFor(language, "delete")} $title",
                tint = colors.textSoft.copy(alpha = 0.55f),
                modifier = Modifier.size(16.dp),
            )
        }
    }
}

@Composable
private fun DeleteDialog(title: String, language: AppLanguage, onDismiss: () -> Unit, onConfirm: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(labelFor(language, "delete_confirm"), fontSize = 20.sp, fontWeight = FontWeight.SemiBold) },
        text = { Text(title) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(labelFor(language, "delete"), color = MaterialTheme.colorScheme.error)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(labelFor(language, "cancel")) }
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
private fun CreatePanel(
    state: CountdownUiState,
    viewModel: CountdownViewModel,
    language: AppLanguage,
    colors: ToolColors,
    onClose: () -> Unit,
) {
    var showDatePicker by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState()

    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    // The picker reports midnight UTC of the chosen day, whatever the device's zone.
                    datePickerState.selectedDateMillis?.let { millis ->
                        viewModel.setDateDraft(Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate().toString())
                    }
                    showDatePicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text(labelFor(language, "cancel")) }
            },
        ) {
            DatePicker(state = datePickerState)
        }
    }

    val fieldColors = TextFieldDefaults.colors(
        focusedContainerColor = colors.background,
        unfocusedContainerColor = colors.background,
        disabledContainerColor = colors.background,
        focusedIndicatorColor = Color.Transparent,
        unfocusedIndicatorColor = Color.Transparent,
        disabledIndicatorColor = Color.Transparent,
        focusedLabelColor = colors.textSoft,
        disabledTextColor = colors.text,
        disabledLabelColor = colors.textSoft,
    )
    val fieldShape = RoundedCornerShape(12.dp)

    // On a phone the panel opens at the bottom of the list, under the mode bar.
    val requester = remember { BringIntoViewRequester() }
    var panelSize by remember { mutableStateOf(IntSize.Zero) }
    val barSpace = with(LocalDensity.current) { ModeBarSpace.toPx() }
    LaunchedEffect(Unit) {
        requester.bringIntoView(Rect(0f, 0f, panelSize.width.toFloat(), panelSize.height + barSpace))
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .bringIntoViewRequester(requester)
            .onSizeChanged { panelSize = it }
            .clip(RoundedCornerShape(16.dp))
            .background(colors.panel)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        TextField(
            value = state.titleDraft,
            onValueChange = viewModel::setTitleDraft,
            label = { Text(labelFor(language, "title")) },
            singleLine = true,
            colors = fieldColors,
            shape = fieldShape,
            modifier = Modifier.fillMaxWidth(),
        )
        TextField(
            value = state.dateDraft,
            onValueChange = {},
            enabled = false,
            label = { Text(labelFor(language, "date_hint")) },
            singleLine = true,
            colors = fieldColors,
            shape = fieldShape,
            modifier = Modifier.fillMaxWidth().clip(fieldShape).clickable { showDatePicker = true },
        )
        Row(Modifier.align(Alignment.End), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            WordButton(labelFor(language, "cancel"), colors.textSoft, onClick = onClose)
            FilledButton(
                label = labelFor(language, "add"),
                colors = colors,
                enabled = state.titleDraft.isNotBlank() && state.dateDraft.isNotBlank(),
                onClick = {
                    viewModel.addDraftTarget()
                    onClose()
                },
            )
        }
    }
}

private fun formatDate(date: LocalDate, language: AppLanguage): String =
    date.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.LONG).withLocale(appLocale(language)))

/** "day" or "days", in the forms the language has. */
private fun dayUnit(days: Long, language: AppLanguage): String =
    runCatching {
        val text = MeasureFormat.getInstance(appLocale(language), MeasureFormat.FormatWidth.WIDE)
            .format(Measure(days, MeasureUnit.DAY))
        Regex("[\\p{L}\\p{M}]+").find(text)?.value
    }.getOrNull() ?: labelFor(language, "days")

private fun countdownTitle(target: CountdownTarget, language: AppLanguage): String =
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
                    AppLanguage.ZH -> "除夕"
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

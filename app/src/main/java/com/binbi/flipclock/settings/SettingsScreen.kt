package com.binbi.flipclock.settings

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.binbi.flipclock.R
import com.binbi.flipclock.clock.flip.UnitFlipCard
import com.binbi.flipclock.core.settings.AppLanguage
import com.binbi.flipclock.core.settings.defaultSignatureFor
import com.binbi.flipclock.core.settings.labelFor
import com.binbi.flipclock.core.settings.resolveAppLanguage
import com.binbi.flipclock.core.time.TimeFormat
import com.binbi.flipclock.productivity.ModeBarSpace
import com.binbi.flipclock.productivity.ToolColors
import com.binbi.flipclock.productivity.ToolTheme
import com.binbi.flipclock.productivity.toolColors
import com.binbi.flipclock.ui.theme.ClockTheme
import com.binbi.flipclock.ui.theme.ClockThemePresets
import kotlin.math.roundToInt

private const val MAX_SIGNATURE_LEN = 60

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val settings by viewModel.settings.collectAsState()
    val language = resolveAppLanguage(settings.language)
    val theme = ClockThemePresets.byId(settings.themeId)
    val colors = remember(theme) { toolColors(theme) }

    ToolTheme(colors) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(theme.background)
                .systemBarsPadding(),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = ModeBarSpace),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Column(
                    modifier = Modifier.widthIn(max = 600.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp),
                ) {
                    SettingsHeader(labelFor(language, "settings"), labelFor(language, "back"), colors, onBack)

                    Row(
                        modifier = Modifier
                            .selectableGroup()
                            .semantics { contentDescription = labelFor(language, "theme") },
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        viewModel.themes.forEach { swatch ->
                            ThemeSwatch(
                                theme = swatch,
                                selected = swatch.id == settings.themeId,
                                label = labelFor(language, swatch.id),
                                colors = colors,
                                onClick = { viewModel.setTheme(swatch.id) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }

                    Panel(colors) {
                        SettingRow(labelFor(language, "time_format"), colors) {
                            Segmented(
                                options = listOf(
                                    TimeFormat.H24 to labelFor(language, "h24"),
                                    TimeFormat.H12 to labelFor(language, "h12"),
                                ),
                                selected = settings.timeFormat,
                                colors = colors,
                                onSelect = { viewModel.setTimeFormat(it) },
                            )
                        }
                        HorizontalDivider(color = colors.line)
                        SwitchRow(labelFor(language, "show_seconds"), settings.showSeconds, colors) {
                            viewModel.setShowSeconds(it)
                        }
                        HorizontalDivider(color = colors.line)
                        SizeRow(labelFor(language, "date_font_size"), settings.dateFontSize, 14..40, colors) {
                            viewModel.setDateFontSize(it)
                        }
                    }

                    Panel(colors) {
                        SwitchRow(labelFor(language, "show_signature"), settings.showSignature, colors) {
                            viewModel.setShowSignature(it)
                        }
                        HorizontalDivider(color = colors.line)
                        SettingRow(labelFor(language, "signature"), colors) {
                            SignatureField(settings.signature, defaultSignatureFor(language), colors) {
                                viewModel.setSignature(it)
                            }
                        }
                        HorizontalDivider(color = colors.line)
                        SizeRow(labelFor(language, "signature_font_size"), settings.signatureFontSize, 10..28, colors) {
                            viewModel.setSignatureFontSize(it)
                        }
                    }

                    Panel(colors) {
                        ChoiceRow(
                            label = labelFor(language, "language"),
                            options = viewModel.languages.map {
                                it.id to if (it == AppLanguage.AUTO) labelFor(language, "auto") else it.nativeLabel
                            },
                            selected = settings.language,
                            colors = colors,
                            onSelect = { viewModel.setLanguage(it) },
                        )
                        HorizontalDivider(color = colors.line)
                        val autoZone = "${labelFor(language, "auto")} (${viewModel.detectedTimezone})"
                        ChoiceRow(
                            label = labelFor(language, "timezone"),
                            options = viewModel.timezones.map { it to if (it == "auto") autoZone else it },
                            selected = settings.timezone,
                            colors = colors,
                            onSelect = { viewModel.setTimezone(it) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsHeader(title: String, backLabel: String, colors: ToolColors, onBack: () -> Unit) {
    val context = LocalContext.current
    Row(verticalAlignment = Alignment.CenterVertically) {
        // The arrow lines up with the panels, not the button's edge.
        IconButton(onClick = onBack, modifier = Modifier.offset(x = (-12).dp)) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = backLabel, tint = colors.text)
        }
        Text(
            title,
            modifier = Modifier.weight(1f).offset(x = (-8).dp),
            color = colors.text,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
        )
        IconButton(
            onClick = {
                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/absswds/FlipClock")))
            },
            modifier = Modifier.offset(x = 12.dp),
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_github),
                contentDescription = "GitHub",
                tint = colors.text,
                modifier = Modifier.size(24.dp),
            )
        }
    }
}

/** A tiny flip clock in the theme's own colours. */
@Composable
private fun ThemeSwatch(
    theme: ClockTheme,
    selected: Boolean,
    label: String,
    colors: ToolColors,
    onClick: () -> Unit,
    modifier: Modifier,
) {
    Column(
        modifier = modifier.selectable(
            selected = selected,
            interactionSource = null,
            indication = null,
            role = Role.RadioButton,
            onClick = onClick,
        ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // The gap between the red outline and the swatch.
        val outline = if (selected) colors.mark else Color.Transparent
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .border(2.dp, outline, RoundedCornerShape(19.dp))
                .padding(4.dp)
                .aspectRatio(1.4f)
                .clip(RoundedCornerShape(15.dp))
                .background(theme.background)
                .border(1.dp, theme.cardEdge, RoundedCornerShape(15.dp)),
            contentAlignment = Alignment.Center,
        ) {
            val glyphWidth = maxWidth * 0.18f
            val fontSize = with(LocalDensity.current) { (glyphWidth * 1.52f).toSp() }
            Row(horizontalArrangement = Arrangement.spacedBy(maxWidth * 0.05f)) {
                listOf(listOf(1, 0), listOf(0, 8)).forEach { digits ->
                    UnitFlipCard(digits, theme, glyphWidth, glyphWidth * 1.78f, fontSize)
                }
            }
        }
        Text(
            label,
            color = if (selected) colors.text else colors.textSoft,
            fontSize = 14.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun Panel(colors: ToolColors, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(colors.panel)
            .padding(horizontal = 18.dp),
        content = content,
    )
}

@Composable
private fun SettingRow(
    label: String,
    colors: ToolColors,
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit,
) {
    Row(
        modifier = modifier.fillMaxWidth().heightIn(min = 58.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.End),
    ) {
        Text(label, color = colors.text, fontSize = 16.sp)
        Spacer(Modifier.weight(1f))
        content()
    }
}

@Composable
private fun SwitchRow(label: String, checked: Boolean, colors: ToolColors, onChange: (Boolean) -> Unit) {
    SettingRow(label, colors, Modifier.toggleable(checked, role = Role.Switch, onValueChange = onChange)) {
        Switch(checked = checked, onCheckedChange = null)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SizeRow(label: String, value: Int, range: IntRange, colors: ToolColors, onChange: (Int) -> Unit) {
    Column(Modifier.padding(top = 16.dp, bottom = 6.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Text(label, Modifier.weight(1f), color = colors.text, fontSize = 16.sp)
            Text("$value sp", color = colors.textSoft, fontSize = 16.sp)
        }
        Slider(
            value = value.toFloat(),
            onValueChange = { next -> next.roundToInt().let { if (it != value) onChange(it) } },
            valueRange = range.first.toFloat()..range.last.toFloat(),
            thumb = { Box(Modifier.size(20.dp).background(colors.ink, CircleShape)) },
            track = { state ->
                SliderDefaults.Track(
                    sliderState = state,
                    modifier = Modifier.height(4.dp),
                    colors = SliderDefaults.colors(inactiveTrackColor = colors.line),
                    drawStopIndicator = null,
                    thumbTrackGapSize = 0.dp,
                )
            },
            modifier = Modifier.semantics { contentDescription = label },
        )
    }
}

@Composable
private fun <T> Segmented(options: List<Pair<T, String>>, selected: T, colors: ToolColors, onSelect: (T) -> Unit) {
    Row(
        modifier = Modifier
            .selectableGroup()
            .clip(CircleShape)
            .background(colors.quiet)
            .padding(3.dp),
    ) {
        options.forEach { (value, label) ->
            val active = value == selected
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(if (active) colors.ink else Color.Transparent)
                    .selectable(active, role = Role.RadioButton) { onSelect(value) }
                    .height(36.dp)
                    .padding(horizontal = 14.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    label,
                    color = if (active) colors.background else colors.textSoft,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                )
            }
        }
    }
}

@Composable
private fun RowScope.SignatureField(
    saved: String,
    placeholder: String,
    colors: ToolColors,
    onChange: (String) -> Unit,
) {
    // Saving is asynchronous; typing against the saved value would lose letters.
    var draft by remember { mutableStateOf<String?>(null) }
    val value = draft ?: saved
    BasicTextField(
        value = value,
        onValueChange = {
            if (it.length <= MAX_SIGNATURE_LEN) {
                draft = it
                onChange(it)
            }
        },
        modifier = Modifier.weight(3f),
        singleLine = true,
        textStyle = TextStyle(color = colors.text, fontSize = 16.sp, textAlign = TextAlign.End),
        cursorBrush = SolidColor(colors.mark),
        decorationBox = { field ->
            Box(Modifier.heightIn(min = 48.dp), contentAlignment = Alignment.CenterEnd) {
                if (value.isEmpty()) Text(placeholder, color = colors.textSoft, fontSize = 16.sp, maxLines = 1)
                field()
            }
        },
    )
}

/** Shows the current choice; tapping opens the whole list. */
@Composable
private fun ChoiceRow(
    label: String,
    options: List<Pair<String, String>>,
    selected: String,
    colors: ToolColors,
    onSelect: (String) -> Unit,
) {
    var open by remember { mutableStateOf(false) }
    val selectedLabel = options.firstOrNull { it.first == selected }?.second ?: selected

    SettingRow(label, colors, Modifier.clickable(role = Role.DropdownList) { open = true }) {
        Row(Modifier.weight(3f), verticalAlignment = Alignment.CenterVertically) {
            Text(
                selectedLabel,
                modifier = Modifier.weight(1f),
                color = colors.textSoft,
                fontSize = 16.sp,
                textAlign = TextAlign.End,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.width(4.dp))
            Icon(Icons.Filled.ExpandMore, contentDescription = null, tint = colors.textSoft, modifier = Modifier.size(20.dp))
        }
    }

    if (open) {
        Dialog(onDismissRequest = { open = false }) {
            LazyColumn(
                Modifier
                    .fillMaxWidth()
                    .heightIn(max = 480.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(colors.panel)
                    .padding(vertical = 8.dp),
            ) {
                items(options, key = { it.first }) { (value, text) ->
                    val active = value == selected
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .selectable(active, role = Role.RadioButton) {
                                onSelect(value)
                                open = false
                            }
                            .heightIn(min = 48.dp)
                            .padding(horizontal = 20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (active) {
                            Box(Modifier.size(width = 3.dp, height = 18.dp).background(colors.mark, CircleShape))
                            Spacer(Modifier.width(10.dp))
                        }
                        Text(
                            text,
                            color = colors.text,
                            fontSize = 16.sp,
                            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                        )
                    }
                }
            }
        }
    }
}

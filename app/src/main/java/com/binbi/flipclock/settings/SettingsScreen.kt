package com.binbi.flipclock.settings

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Bedtime
import androidx.compose.material.icons.outlined.DashboardCustomize
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.binbi.flipclock.R
import com.binbi.flipclock.clock.flip.UnitFlipCard
import com.binbi.flipclock.core.settings.AppLanguage
import com.binbi.flipclock.core.settings.defaultSignatureFor
import com.binbi.flipclock.core.settings.labelFor
import com.binbi.flipclock.core.settings.resolveAppLanguage
import com.binbi.flipclock.core.time.TimeFormat
import com.binbi.flipclock.productivity.performTick
import com.binbi.flipclock.timers.TimerTileService
import com.binbi.flipclock.ui.theme.ClockTheme
import com.binbi.flipclock.ui.theme.rememberClockLook
import com.binbi.flipclock.widget.ClockWidget
import com.binbi.flipclock.widget.CountdownWidget
import com.binbi.flipclock.widget.canPinWidgets
import com.binbi.flipclock.widget.pinWidget
import kotlin.math.roundToInt

private const val MAX_SIGNATURE_LEN = 60
private const val PROJECT_URL = "https://github.com/absswds/FlipClock"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val language = resolveAppLanguage(settings.language)
    val context = LocalContext.current
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior(rememberTopAppBarState())
    val insets = WindowInsets.systemBars.union(WindowInsets.displayCutout)

    Scaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        contentWindowInsets = insets,
        topBar = {
            val title = @Composable { Text(labelFor(language, "settings")) }
            val back = @Composable {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = labelFor(language, "back"))
                }
            }
            val project: @Composable RowScope.() -> Unit = {
                IconButton(onClick = { context.open(Intent(Intent.ACTION_VIEW, Uri.parse(PROJECT_URL))) }) {
                    Icon(painterResource(R.drawable.ic_github), contentDescription = "GitHub", modifier = Modifier.size(24.dp))
                }
            }
            // On a phone's side the large title would take a third of the screen.
            if (LocalConfiguration.current.screenHeightDp < 480) {
                TopAppBar(title, navigationIcon = back, actions = project, scrollBehavior = scrollBehavior)
            } else {
                LargeTopAppBar(title, navigationIcon = back, actions = project, scrollBehavior = scrollBehavior)
            }
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(padding),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(
                modifier = Modifier.widthIn(max = 640.dp).padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                GroupTitle(labelFor(language, "theme"))
                Row(
                    modifier = Modifier
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp)
                        .selectableGroup(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    viewModel.themeIds.forEach { id ->
                        ThemeSwatch(
                            theme = rememberClockLook(id).clock,
                            selected = id == settings.themeId,
                            label = labelFor(language, id),
                            onClick = { viewModel.setTheme(id) },
                        )
                    }
                }

                GroupTitle(labelFor(language, "display"))
                Group {
                    Item(labelFor(language, "time_format")) {
                        TimeFormatButtons(settings.timeFormat, language) { viewModel.setTimeFormat(it) }
                    }
                    SwitchItem(labelFor(language, "show_seconds"), settings.showSeconds) { viewModel.setShowSeconds(it) }
                    SizeItem(labelFor(language, "date_font_size"), settings.dateFontSize, 14..40) { viewModel.setDateFontSize(it) }
                }

                GroupTitle(labelFor(language, "signature"))
                Group {
                    SwitchItem(labelFor(language, "show_signature"), settings.showSignature) { viewModel.setShowSignature(it) }
                    SignatureItem(settings.signature, language) { viewModel.setSignature(it) }
                    SizeItem(labelFor(language, "signature_font_size"), settings.signatureFontSize, 10..28) {
                        viewModel.setSignatureFontSize(it)
                    }
                }

                GroupTitle(labelFor(language, "outside_app"))
                Group {
                    if (remember { canPinWidgets(context) }) {
                        LinkItem(Icons.Outlined.Schedule, labelFor(language, "clock_widget")) {
                            pinWidget(context, ClockWidget::class.java)
                        }
                        LinkItem(Icons.Outlined.Event, labelFor(language, "countdown_widget")) {
                            pinWidget(context, CountdownWidget::class.java)
                        }
                    }
                    if (TimerTileService.canAsk) {
                        LinkItem(Icons.Outlined.DashboardCustomize, labelFor(language, "quick_tile")) {
                            TimerTileService.askToAdd(context, labelFor(language, "timer"))
                        }
                    }
                    LinkItem(Icons.Outlined.Bedtime, labelFor(language, "screensaver")) {
                        context.open(Intent(Settings.ACTION_DREAM_SETTINGS))
                    }
                }

                GroupTitle(labelFor(language, "general"))
                Group {
                    ChoiceItem(
                        label = labelFor(language, "language"),
                        options = viewModel.languages.map {
                            it.id to if (it == AppLanguage.AUTO) labelFor(language, "auto") else it.nativeLabel
                        },
                        selected = settings.language,
                        cancelLabel = labelFor(language, "cancel"),
                        onSelect = { viewModel.setLanguage(it) },
                    )
                    val autoZone = "${labelFor(language, "auto")} (${viewModel.detectedTimezone})"
                    ChoiceItem(
                        label = labelFor(language, "timezone"),
                        options = viewModel.timezones.map { it to if (it == "auto") autoZone else it },
                        selected = settings.timezone,
                        cancelLabel = labelFor(language, "cancel"),
                        onSelect = { viewModel.setTimezone(it) },
                    )
                }
            }
        }
    }
}

/** Not every device has every settings page, or a browser. */
internal fun Context.open(intent: Intent) {
    try {
        startActivity(intent)
    } catch (_: ActivityNotFoundException) {
    }
}

@Composable
private fun GroupTitle(text: String) {
    Text(
        text,
        modifier = Modifier.padding(start = 32.dp, top = 16.dp, end = 32.dp),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        style = MaterialTheme.typography.titleSmall,
    )
}

@Composable
private fun Group(content: @Composable ColumnScope.() -> Unit) {
    Surface(
        modifier = Modifier.padding(horizontal = 16.dp),
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
    ) {
        Column(Modifier.padding(vertical = 8.dp), content = content)
    }
}

@Composable
private fun Item(
    label: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    supporting: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    ListItem(
        headlineContent = { Text(label) },
        modifier = modifier,
        supportingContent = supporting,
        leadingContent = icon?.let { { Icon(it, contentDescription = null) } },
        trailingContent = trailing,
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
    )
}

@Composable
private fun LinkItem(icon: ImageVector, label: String, onClick: () -> Unit) =
    Item(label, Modifier.clickable(role = Role.Button, onClick = onClick), icon = icon)

@Composable
private fun SwitchItem(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Item(label, Modifier.toggleable(checked, role = Role.Switch, onValueChange = onChange)) {
        Switch(
            checked = checked,
            onCheckedChange = null,
            thumbContent = if (checked) {
                { Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(SwitchDefaults.IconSize)) }
            } else {
                null
            },
        )
    }
}

@Composable
private fun SizeItem(label: String, value: Int, range: IntRange, onChange: (Int) -> Unit) {
    val view = LocalView.current
    Item(
        label = label,
        supporting = {
            Slider(
                value = value.toFloat(),
                onValueChange = { next ->
                    next.roundToInt().let {
                        if (it != value) {
                            view.performTick()
                            onChange(it)
                        }
                    }
                },
                valueRange = range.first.toFloat()..range.last.toFloat(),
                modifier = Modifier.semantics { contentDescription = label },
            )
        },
        trailing = { Text("$value sp", style = MaterialTheme.typography.labelLarge) },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TimeFormatButtons(selected: TimeFormat, language: AppLanguage, onSelect: (TimeFormat) -> Unit) {
    val options = listOf(TimeFormat.H24 to "h24", TimeFormat.H12 to "h12")
    // Grows with the text, which is 14 sp, or large text would be cut off.
    val width = with(LocalDensity.current) { 14.sp.toDp() * 11 }
    SingleChoiceSegmentedButtonRow(Modifier.widthIn(min = width)) {
        options.forEachIndexed { index, (format, key) ->
            SegmentedButton(
                selected = format == selected,
                onClick = { onSelect(format) },
                shape = SegmentedButtonDefaults.itemShape(index, options.size),
                icon = {},
            ) { Text(labelFor(language, key), softWrap = false) }
        }
    }
}

@Composable
private fun SignatureItem(saved: String, language: AppLanguage, onSave: (String) -> Unit) {
    var isOpen by rememberSaveable { mutableStateOf(false) }
    val label = labelFor(language, "signature")
    val default = defaultSignatureFor(language)
    Item(label, Modifier.clickable(role = Role.Button) { isOpen = true }, supporting = { Text(saved.ifBlank { default }) })

    if (isOpen) {
        var draft by rememberSaveable { mutableStateOf(saved) }
        AlertDialog(
            onDismissRequest = { isOpen = false },
            title = { Text(label) },
            text = {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it.take(MAX_SIGNATURE_LEN) },
                    placeholder = { Text(default) },
                    singleLine = true,
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    onSave(draft)
                    isOpen = false
                }) { Text(labelFor(language, "save")) }
            },
            dismissButton = {
                TextButton(onClick = { isOpen = false }) { Text(labelFor(language, "cancel")) }
            },
        )
    }
}

/** Shows the current choice; tapping opens the whole list. */
@Composable
private fun ChoiceItem(
    label: String,
    options: List<Pair<String, String>>,
    selected: String,
    cancelLabel: String,
    onSelect: (String) -> Unit,
) {
    var isOpen by rememberSaveable { mutableStateOf(false) }
    val selectedIndex = options.indexOfFirst { it.first == selected }
    Item(
        label = label,
        modifier = Modifier.clickable(role = Role.DropdownList) { isOpen = true },
        supporting = { Text(options.getOrNull(selectedIndex)?.second ?: selected) },
    )

    if (isOpen) {
        AlertDialog(
            onDismissRequest = { isOpen = false },
            title = { Text(label) },
            text = {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().heightIn(max = 480.dp).selectableGroup(),
                    state = rememberLazyListState(initialFirstVisibleItemIndex = (selectedIndex - 2).coerceAtLeast(0)),
                ) {
                    items(options, key = { it.first }) { (value, text) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(MaterialTheme.shapes.medium)
                                .selectable(value == selected, role = Role.RadioButton) {
                                    onSelect(value)
                                    isOpen = false
                                }
                                .heightIn(min = 52.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                        ) {
                            RadioButton(selected = value == selected, onClick = null)
                            Text(text, color = MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { isOpen = false }) { Text(cancelLabel) }
            },
        )
    }
}

/** A tiny flip clock in the theme's own colours. */
@Composable
private fun ThemeSwatch(theme: ClockTheme, selected: Boolean, label: String, onClick: () -> Unit) {
    val outline by animateColorAsState(
        if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
        label = "outline",
    )
    val corner by animateDpAsState(
        if (selected) 28.dp else 16.dp,
        spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessMediumLow),
        label = "corner",
    )
    Column(
        modifier = Modifier.width(120.dp).selectable(
            selected = selected,
            interactionSource = null,
            indication = null,
            role = Role.RadioButton,
            onClick = onClick,
        ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .border(3.dp, outline, RoundedCornerShape(corner + 6.dp))
                .padding(6.dp)
                .fillMaxWidth()
                .aspectRatio(1.3f)
                .clip(RoundedCornerShape(corner))
                .background(theme.background)
                .border(1.dp, theme.outline, RoundedCornerShape(corner)),
            contentAlignment = Alignment.Center,
        ) {
            val cardHeight = maxWidth * 0.37f
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Row(horizontalArrangement = Arrangement.spacedBy(maxWidth * 0.05f)) {
                    listOf(listOf(1, 0), listOf(0, 8)).forEach { digits ->
                        UnitFlipCard(digits, theme, cardHeight)
                    }
                }
            }
        }
        Text(
            label,
            color = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.labelLarge,
            textAlign = TextAlign.Center,
        )
    }
}

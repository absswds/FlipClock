package com.binbi.flipclock

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.os.Build
import android.view.accessibility.AccessibilityManager
import androidx.activity.compose.PredictiveBackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.binbi.flipclock.clock.ClockScreen
import com.binbi.flipclock.clock.ClockViewModel
import com.binbi.flipclock.core.settings.AppLanguage
import com.binbi.flipclock.core.settings.isRightToLeft
import com.binbi.flipclock.core.settings.labelFor
import com.binbi.flipclock.core.settings.resolveAppLanguage
import com.binbi.flipclock.core.time.ClockTimeProvider
import com.binbi.flipclock.productivity.CountdownScreen
import com.binbi.flipclock.productivity.CountdownViewModel
import com.binbi.flipclock.productivity.PomodoroMode
import com.binbi.flipclock.productivity.PomodoroScreen
import com.binbi.flipclock.productivity.PomodoroViewModel
import com.binbi.flipclock.productivity.StopwatchScreen
import com.binbi.flipclock.productivity.StopwatchViewModel
import com.binbi.flipclock.productivity.TimerScreen
import com.binbi.flipclock.productivity.TimerViewModel
import com.binbi.flipclock.settings.SettingsScreen
import com.binbi.flipclock.settings.SettingsViewModel
import com.binbi.flipclock.timers.TimerKind
import com.binbi.flipclock.ui.OneLineText
import com.binbi.flipclock.ui.theme.ClockMaterialTheme
import com.binbi.flipclock.ui.theme.rememberClockLook
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** How long the controls stay over the clock. */
private const val CONTROLS_MILLIS = 4_000L

private val BarSize = 80.dp

/** [requested] is a page to open, asked for from outside: a notification, shortcut or widget. */
@Composable
fun FlipClockApp(requested: AppDestination? = null, onRequestHandled: () -> Unit = {}) {
    val app = FlipClockApplication.from(LocalContext.current)

    val clockViewModel: ClockViewModel = viewModel(
        factory = viewModelFactory { initializer { ClockViewModel(ClockTimeProvider(), app.settings) } },
    )
    val settingsViewModel: SettingsViewModel = viewModel(
        factory = viewModelFactory { initializer { SettingsViewModel(app.settings) } },
    )
    val timerViewModel: TimerViewModel = viewModel(
        factory = viewModelFactory { initializer { TimerViewModel(app.timers, app.productivity) } },
    )
    val stopwatchViewModel: StopwatchViewModel = viewModel(
        factory = viewModelFactory { initializer { StopwatchViewModel(app.timers) } },
    )
    val countdownViewModel: CountdownViewModel = viewModel(
        factory = viewModelFactory { initializer { CountdownViewModel(app.productivity) } },
    )
    val pomodoroViewModel: PomodoroViewModel = viewModel(
        factory = viewModelFactory { initializer { PomodoroViewModel(app.timers, app.productivity, app.doNotDisturb) } },
    )

    val lifecycleOwner = LocalLifecycleOwner.current
    LaunchedEffect(lifecycleOwner) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) { app.timers.run() }
    }

    var destination by rememberSaveable { mutableStateOf(AppDestination.Clock) }
    var settingsOpenedFrom by rememberSaveable { mutableStateOf(AppDestination.Clock) }
    fun open(next: AppDestination) {
        if (next == AppDestination.Settings && destination != next) settingsOpenedFrom = destination
        destination = next
    }
    LaunchedEffect(requested) {
        if (requested != null) {
            open(requested)
            onRequestHandled()
        }
    }

    // Nothing to show until the theme is known; guessing would flash the wrong one.
    val clock = clockViewModel.uiState.collectAsStateWithLifecycle().value ?: return
    val settings by settingsViewModel.settings.collectAsStateWithLifecycle()
    val language = resolveAppLanguage(settings.language)
    val look = rememberClockLook(settings.themeId)

    val isClock = destination == AppDestination.Clock
    var showControls by remember { mutableStateOf(true) }
    val accessibility = LocalContext.current.getSystemService(AccessibilityManager::class.java)
    LaunchedEffect(isClock, showControls) {
        if (!isClock) {
            showControls = true
        } else if (showControls && !accessibility.isTouchExplorationEnabled) {
            delay(CONTROLS_MILLIS)
            showControls = false
        }
    }

    SystemBars(visible = !isClock, isLight = look.isLight)
    val askForNotifications = rememberNotificationRequest()

    val snackbar = remember { SnackbarHostState() }
    val currentLanguage by rememberUpdatedState(language)
    LaunchedEffect(Unit) {
        app.notifier.finishedInApp.collect { kind ->
            val page = if (kind == TimerKind.TIMER) AppDestination.Timer else AppDestination.Pomodoro
            // The page itself says so already.
            if (destination == page) return@collect
            val isFocusNext = app.timers.state.value.pomodoro.mode == PomodoroMode.FOCUS
            val message = if (kind == TimerKind.TIMER) "time_up" else if (isFocusNext) "break_done" else "focus_done"
            val result = snackbar.showSnackbar(
                message = labelFor(currentLanguage, message),
                actionLabel = labelFor(currentLanguage, page.key),
                withDismissAction = true,
            )
            if (result == SnackbarResult.ActionPerformed) open(page)
        }
    }

    // The page shrinks a little under the finger before it goes.
    val backProgress = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    PredictiveBackHandler(enabled = !isClock) { events ->
        try {
            events.collect { backProgress.snapTo(it.progress) }
            open(if (destination == AppDestination.Settings) settingsOpenedFrom else AppDestination.Clock)
        } catch (_: CancellationException) {
            // The finger went back.
        } finally {
            scope.launch { backProgress.animateTo(0f) }
        }
    }

    val direction = if (language.isRightToLeft) LayoutDirection.Rtl else LayoutDirection.Ltr
    // The rail comes in from the side it is on.
    val railSide = if (language.isRightToLeft) 1 else -1
    ClockMaterialTheme(look) {
        CompositionLocalProvider(LocalLayoutDirection provides direction) {
            BoxWithConstraints(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
                val usesRail = maxWidth >= 600.dp
                AnimatedContent(
                    targetState = destination,
                    modifier = Modifier.graphicsLayer {
                        val scale = 1f - 0.1f * backProgress.value
                        scaleX = scale
                        scaleY = scale
                        shape = RoundedCornerShape(32.dp * backProgress.value)
                        clip = backProgress.value > 0f
                    },
                    transitionSpec = { pageTransition(initialState, targetState) },
                    label = "page",
                ) { page ->
                    when (page) {
                        AppDestination.Clock -> ClockScreen(
                            state = clock.copy(theme = look.clock),
                            onSettingsClick = { open(AppDestination.Settings) },
                            onTap = { showControls = !showControls },
                        )

                        AppDestination.Settings -> SettingsScreen(
                            viewModel = settingsViewModel,
                            onBack = { open(settingsOpenedFrom) },
                        )

                        else -> ToolPage(page, usesRail, language, onSettingsClick = { open(AppDestination.Settings) }) {
                            when (page) {
                                AppDestination.Timer -> TimerScreen(timerViewModel, look.clock, language, askForNotifications)
                                AppDestination.Stopwatch -> StopwatchScreen(stopwatchViewModel, look.clock, language)
                                AppDestination.Countdown -> CountdownScreen(countdownViewModel, look.clock, language)
                                else -> PomodoroScreen(pomodoroViewModel, look.clock, language, askForNotifications)
                            }
                        }
                    }
                }

                val showBars = destination != AppDestination.Settings && (!isClock || showControls)
                AnimatedVisibility(
                    visible = showBars && isClock,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .windowInsetsPadding(WindowInsets.displayCutout),
                    enter = fadeIn(),
                    exit = fadeOut(),
                ) {
                    SettingsButton(language) { open(AppDestination.Settings) }
                }
                if (usesRail) {
                    AnimatedVisibility(
                        visible = showBars,
                        modifier = Modifier.align(Alignment.CenterStart),
                        enter = slideInHorizontally(tween(300, easing = LinearOutSlowInEasing)) { railSide * it },
                        exit = slideOutHorizontally(tween(200, easing = FastOutLinearInEasing)) { railSide * it },
                    ) { AppRail(destination, language, ::open) }
                } else {
                    AnimatedVisibility(
                        visible = showBars,
                        modifier = Modifier.align(Alignment.BottomCenter),
                        enter = slideInVertically(tween(300, easing = LinearOutSlowInEasing)) { it },
                        exit = slideOutVertically(tween(200, easing = FastOutLinearInEasing)) { it },
                    ) { AppBar(destination, language, ::open) }
                }

                SnackbarHost(
                    hostState = snackbar,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .windowInsetsPadding(WindowInsets.navigationBars)
                        .padding(bottom = if (showBars && !usesRail) BarSize else 0.dp),
                )
            }
        }
    }
}

/** Material's shared axis between the tabs, and a zoom into and out of settings and the clock. */
private fun pageTransition(from: AppDestination, to: AppDestination): ContentTransform {
    val isTabs = from in AppDestination.tabs && to in AppDestination.tabs &&
        from != AppDestination.Clock && to != AppDestination.Clock
    val enter = fadeIn(tween(210, delayMillis = 90, easing = LinearOutSlowInEasing))
    val exit = fadeOut(tween(90, easing = FastOutLinearInEasing))
    return if (isTabs) {
        val direction = if (to > from) 1 else -1
        (enter + slideInHorizontally(tween(300)) { direction * it / 10 }) togetherWith
            (exit + slideOutHorizontally(tween(300)) { -direction * it / 10 })
    } else {
        val opens = to == AppDestination.Settings || from == AppDestination.Clock
        (enter + scaleIn(tween(300), initialScale = if (opens) 0.9f else 1.06f)) togetherWith
            (exit + scaleOut(tween(300), targetScale = if (opens) 1.06f else 0.9f))
    }
}

/** The room between the bars, with a title where there is no rail to show the page. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ToolPage(
    page: AppDestination,
    usesRail: Boolean,
    language: AppLanguage,
    onSettingsClick: () -> Unit,
    content: @Composable () -> Unit,
) {
    val insets = WindowInsets.systemBars.union(WindowInsets.displayCutout)
    if (usesRail) {
        Box(Modifier.fillMaxSize().windowInsetsPadding(insets).padding(start = BarSize)) {
            // Clear of the settings button.
            Box(Modifier.padding(end = 32.dp)) { content() }
            Box(Modifier.align(Alignment.TopEnd)) { SettingsButton(language, onSettingsClick) }
        }
    } else {
        Column(Modifier.fillMaxSize()) {
            CenterAlignedTopAppBar(
                title = { Text(labelFor(language, page.key)) },
                actions = { SettingsButton(language, onSettingsClick) },
                windowInsets = insets.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal),
            )
            Box(Modifier.weight(1f)) { content() }
            Spacer(Modifier.windowInsetsPadding(insets.only(WindowInsetsSides.Bottom)).padding(top = BarSize))
        }
    }
}

@Composable
private fun SettingsButton(language: AppLanguage, onClick: () -> Unit) {
    IconButton(onClick = onClick) {
        Icon(
            Icons.Outlined.Settings,
            contentDescription = labelFor(language, "settings"),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun AppBar(selected: AppDestination, language: AppLanguage, onSelect: (AppDestination) -> Unit) {
    NavigationBar {
        AppDestination.tabs.forEach { page ->
            NavigationBarItem(
                selected = page == selected,
                onClick = { onSelect(page) },
                icon = { PageIcon(page, page == selected) },
                label = { OneLineText(labelFor(language, page.key), LocalTextStyle.current) },
            )
        }
    }
}

@Composable
private fun AppRail(selected: AppDestination, language: AppLanguage, onSelect: (AppDestination) -> Unit) {
    NavigationRail(
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        windowInsets = WindowInsets.systemBars.union(WindowInsets.displayCutout)
            .only(WindowInsetsSides.Vertical + WindowInsetsSides.Start),
    ) {
        Spacer(Modifier.weight(1f))
        AppDestination.tabs.forEach { page ->
            NavigationRailItem(
                selected = page == selected,
                onClick = { onSelect(page) },
                icon = { PageIcon(page, page == selected) },
                label = { OneLineText(labelFor(language, page.key), LocalTextStyle.current) },
            )
        }
        Spacer(Modifier.weight(1f))
    }
}

@Composable
private fun PageIcon(page: AppDestination, selected: Boolean) {
    // The label next to it says the same.
    Icon(if (selected) page.selectedIcon else page.icon, contentDescription = null)
}

/** The clock has the whole screen to itself; the other pages keep the status bar. */
@Composable
private fun SystemBars(visible: Boolean, isLight: Boolean) {
    val view = LocalView.current
    val isFocused = LocalWindowInfo.current.isWindowFocused
    // Dialogs and other windows can bring the bars back, so look again when they are gone.
    LaunchedEffect(visible, isLight, isFocused) {
        val window = (view.context as? Activity)?.window ?: return@LaunchedEffect
        WindowInsetsControllerCompat(window, view).apply {
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            isAppearanceLightStatusBars = isLight
            isAppearanceLightNavigationBars = isLight
            if (visible) show(WindowInsetsCompat.Type.systemBars()) else hide(WindowInsetsCompat.Type.systemBars())
        }
    }
}

/** Asks for the permission to notify, the first time something runs that can end out of sight. */
@Composable
private fun rememberNotificationRequest(): () -> Unit {
    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {}
    return {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
}

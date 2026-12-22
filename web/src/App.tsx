import { useEffect, useMemo, useRef, useCallback, type CSSProperties } from 'react';
import { useTime } from './hooks/useTime';
import { useSettings } from './hooks/useSettings';
import { useTimer } from './hooks/useTimer';
import { useStopwatch } from './hooks/useStopwatch';
import { useCountdown } from './hooks/useCountdown';
import { usePomodoro } from './hooks/usePomodoro';
import { buildState } from './logic/buildState';
import { isRightToLeft, resolveLang, t } from './logic/i18n';
import { toolColors } from './logic/themes';
import ClockScreen from './components/ClockScreen';
import SettingsScreen from './components/SettingsScreen';
import TimerScreen from './components/TimerScreen';
import StopwatchScreen from './components/StopwatchScreen';
import CountdownScreen from './components/CountdownScreen';
import PomodoroScreen from './components/PomodoroScreen';
import NavBar from './components/NavBar';
import type { Page } from './logic/page';

const pageOrder: Page[] = ['clock', 'timer', 'stopwatch', 'countdown', 'focus', 'settings'];

interface AppProps {
  page: Page;
  onNavigate: (page: Page) => void;
}

export default function App({ page, onNavigate }: AppProps) {
  const now = useTime();
  const {
    settings,
    setTimeFormat,
    setShowSeconds,
    setShowSignature,
    setSignature,
    setThemeId,
    setLanguage,
    setTimezone,
    setDateFontSize,
    setSignatureFontSize,
  } =
    useSettings();
  const timer = useTimer();
  const stopwatch = useStopwatch();
  const countdown = useCountdown();
  const pomodoro = usePomodoro();

  const clockState = useMemo(() => buildState(now, settings), [now, settings]);
  const theme = clockState.theme;
  const colors = toolColors(theme);
  const lang = resolveLang(settings.language);
  const isRtl = isRightToLeft(lang);

  useEffect(() => {
    document.documentElement.lang = lang;
    document.documentElement.dir = isRtl ? 'rtl' : 'ltr';
    document.title = t(lang, 'defaultSignature');
  }, [lang, isRtl]);

  const renderPage = () => {
    switch (page) {
      case 'settings':
        return (
          <SettingsScreen
            settings={settings}
            onClose={() => onNavigate('clock')}
            onSetTimeFormat={setTimeFormat}
            onSetShowSeconds={setShowSeconds}
            onSetShowSignature={setShowSignature}
            onSetSignature={setSignature}
            onSetThemeId={setThemeId}
            onSetLanguage={setLanguage}
            onSetTimezone={setTimezone}
            onSetDateFontSize={setDateFontSize}
            onSetSignatureFontSize={setSignatureFontSize}
          />
        );
      case 'timer':
        return (
          <TimerScreen
            theme={theme}
            state={timer.state}
            onStart={timer.start}
            onPause={timer.pause}
            onReset={timer.reset}
            lang={lang}
          />
        );
      case 'stopwatch':
        return (
          <StopwatchScreen
            theme={theme}
            state={stopwatch.state}
            onStart={stopwatch.start}
            onPause={stopwatch.pause}
            onReset={stopwatch.reset}
            onLap={stopwatch.lap}
            lang={lang}
          />
        );
      case 'countdown':
        return (
          <CountdownScreen
            theme={theme}
            target={countdown.target}
            remaining={countdown.remaining}
            now={countdown.now}
            targets={countdown.targets}
            onSetTarget={countdown.setTarget}
            onDeleteTarget={countdown.deleteTarget}
            onRestorePresets={countdown.restorePresets}
            lang={lang}
          />
        );
      case 'focus':
        return (
          <PomodoroScreen
            theme={theme}
            state={pomodoro.state}
            onStart={pomodoro.start}
            onPause={pomodoro.pause}
            onReset={pomodoro.reset}
            onSkip={pomodoro.skip}
            onDismissAlert={pomodoro.dismissAlert}
            onUpdateSettings={pomodoro.updateSettings}
            lang={lang}
          />
        );
      case 'clock':
      default:
        return (
          <ClockScreen
            state={clockState}
            onLongPress={() => onNavigate('settings')}
          />
        );
    }
  };

  // Swipe navigation for mobile/tablet — only fires on deliberate horizontal swipes
  const pointerRef = useRef<{ x: number; y: number } | null>(null);

  const onPointerDown = useCallback((e: React.PointerEvent) => {
    // Dragging a slider, selecting text or scrolling the nav bar is not a page swipe.
    const ignored = e.target instanceof Element && e.target.closest('input, select, .nav-bar');
    pointerRef.current = ignored ? null : { x: e.clientX, y: e.clientY };
  }, []);

  const onPointerUp = useCallback(
    (e: React.PointerEvent) => {
      if (!pointerRef.current) return;
      // The pages follow each other in reading direction.
      const dx = (e.clientX - pointerRef.current.x) * (isRtl ? -1 : 1);
      const dy = e.clientY - pointerRef.current.y;
      const threshold = 120;
      if (Math.abs(dx) > threshold && Math.abs(dx) > Math.abs(dy) * 2) {
        const idx = pageOrder.indexOf(page);
        if (dx < 0 && idx < pageOrder.length - 1) {
          onNavigate(pageOrder[idx + 1]);
        } else if (dx > 0 && idx > 0) {
          onNavigate(pageOrder[idx - 1]);
        }
      }
    },
    [page, onNavigate, isRtl],
  );

  return (
    <div
      onPointerDown={onPointerDown}
      onPointerUp={onPointerUp}
      style={{
        '--accent': theme.accent,
        '--digit': theme.digit,
        '--panel': colors.panel,
        '--border': colors.border,
        '--text': colors.textPrimary,
        '--text-soft': colors.textSecondary,
        '--background': theme.background,
        '--mark': colors.mark,
        '--nav-background': colors.navBackground,
        colorScheme: colors.isLight ? 'light' : 'dark',
        width: '100vw',
        height: '100dvh',
        background: theme.background,
        position: 'relative',
        overflow: 'clip',
        transition: 'background 0.4s',
        display: 'flex',
        flexDirection: 'column',
      } as CSSProperties}
    >
      <div key={page} className="page-surface" style={{ flex: 1, overflow: 'hidden', position: 'relative' }}>
        {renderPage()}
      </div>

      <NavBar
        current={page}
        onNavigate={onNavigate}
        accent={theme.accent}
        autoHide={page === 'clock'}
        lang={lang}
      />
    </div>
  );
}

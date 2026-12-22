import { useEffect, useRef } from 'react';
import type { ClockTheme } from '../logic/themes';
import type { PomodoroState, PomodoroSettings } from '../logic/productivityModels';
import type { Lang } from '../logic/i18n';
import { formatMinutes, t } from '../logic/i18n';
import { formatDuration } from '../logic/formatDuration';
import { alertComplete, stopChime } from '../logic/notify';
import FlipDurationDisplay from './FlipDurationDisplay';
import { Chip, IconButton, PrimaryButton, ToolPage } from './ToolKit';

interface PomodoroScreenProps {
  theme: ClockTheme;
  state: PomodoroState;
  onStart: () => void;
  onPause: () => void;
  onReset: () => void;
  onSkip: () => void;
  onDismissAlert: () => void;
  onUpdateSettings: (s: PomodoroSettings) => void;
  lang: Lang;
}

const FOCUS_MINUTES = [15, 25, 30, 45, 60];
const SESSIONS_PER_ROUND = 4;

export default function PomodoroScreen({
  theme, state, onStart, onPause, onReset, onSkip, onDismissAlert, onUpdateSettings, lang,
}: PomodoroScreenProps) {
  const { mode, timer, completedFocusSessions, showCompletionAlert } = state;
  const isFocus = mode === 'FOCUS';
  // `mode` has already moved on to the next phase when the alert shows:
  // now in FOCUS means a break just ended, now in a break means focus just ended.
  const alertText = t(lang, isFocus ? 'breakDone' : 'focusDone');

  const wasAlert = useRef(false);
  useEffect(() => {
    if (showCompletionAlert && !wasAlert.current) alertComplete(alertText, '');
    wasAlert.current = showCompletionAlert;
  }, [showCompletionAlert, alertText]);

  const isPaused = !timer.isRunning && timer.remainingMillis < timer.durationMillis;
  // A long break fills the round; the dots start over with the next focus session.
  const doneInRound = mode === 'LONG_BREAK' ? SESSIONS_PER_ROUND : completedFocusSessions % SESSIONS_PER_ROUND;

  return (
    <ToolPage>
      <header className="tool-header">
        <h1>{t(lang, isFocus ? 'focusMode' : mode === 'SHORT_BREAK' ? 'shortBreak' : 'longBreak')}</h1>
        {showCompletionAlert ? (
          <button type="button" className="tool-banner" onClick={onDismissAlert}>{alertText}</button>
        ) : (
          <div className="tool-sessions" role="img" aria-label={`${completedFocusSessions} ${t(lang, 'completed')}`}>
            {Array.from({ length: SESSIONS_PER_ROUND }, (_, i) => (
              <span key={i} className={i < doneInRound ? 'done' : isFocus && i === doneInRound ? 'current' : undefined} />
            ))}
          </div>
        )}
      </header>

      <div className="tool-stage">
        <FlipDurationDisplay text={formatDuration(timer.remainingMillis, false)} theme={theme} />
      </div>

      <div className="tool-controls">
        {timer.isRunning
          ? <PrimaryButton icon="pause" onClick={onPause}>{t(lang, 'pause')}</PrimaryButton>
          : <PrimaryButton icon="play" onClick={() => { stopChime(); onStart(); }}>{t(lang, isPaused ? 'resume' : 'start')}</PrimaryButton>}
        <IconButton icon="skip" label={t(lang, 'skip')} onClick={() => { stopChime(); onSkip(); }} />
        <IconButton icon="reset" label={t(lang, 'reset')} onClick={() => { stopChime(); onReset(); }} />
      </div>

      {/* Always takes up its row so the cards don't jump when it hides. */}
      <div className="tool-chips" style={{ visibility: isFocus && !timer.isRunning ? 'visible' : 'hidden' }}>
        {FOCUS_MINUTES.map((m) => (
          <Chip
            key={m}
            selected={timer.durationMillis === m * 60_000}
            onClick={() => {
              onUpdateSettings({ focusMinutes: m, shortBreakMinutes: 5, longBreakMinutes: 15 });
              onReset();
            }}
          >
            {formatMinutes(lang, m)}
          </Chip>
        ))}
      </div>
    </ToolPage>
  );
}

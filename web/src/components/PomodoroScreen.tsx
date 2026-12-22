import { useEffect, useRef } from 'react';
import type { ClockTheme } from '../logic/themes';
import type { PomodoroState, PomodoroSettings } from '../logic/productivityModels';
import type { Lang } from '../logic/i18n';
import { formatMinutes, t } from '../logic/i18n';
import { formatDuration } from '../logic/formatDuration';
import { alertComplete, stopChime } from '../logic/notify';
import { Controls, FlipStage, TickRuler, ToolPage } from './ToolKit';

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

const FOCUS_LABELS = [5, 15, 25, 30, 45, 60].map((m) => ({ at: m / 60, text: String(m) }));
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

  const { isRunning, remainingMillis, durationMillis } = timer;
  const isPaused = !isRunning && remainingMillis < durationMillis;
  const isEditing = isFocus && !isRunning && !isPaused;
  const minutes = Math.round(durationMillis / 60_000);
  // A long break fills the round; the marks start over with the next focus session.
  const doneInRound = mode === 'LONG_BREAK' ? SESSIONS_PER_ROUND : completedFocusSessions % SESSIONS_PER_ROUND;

  return (
    <ToolPage>
      <header className="tool-header">
        {showCompletionAlert
          ? <button type="button" className="tool-alert" onClick={onDismissAlert}>{alertText}</button>
          : <h1>{t(lang, isFocus ? 'focusMode' : mode === 'SHORT_BREAK' ? 'shortBreak' : 'longBreak')}</h1>}
        <div className="tool-sessions" role="img" aria-label={`${completedFocusSessions} ${t(lang, 'completed')}`}>
          {Array.from({ length: SESSIONS_PER_ROUND }, (_, i) => (
            <span key={i} className={i < doneInRound ? 'done' : isFocus && i === doneInRound ? 'current' : undefined} />
          ))}
        </div>
      </header>

      <FlipStage text={formatDuration(remainingMillis, false)} theme={theme}>
        {isEditing ? (
          <TickRuler
            value={minutes / 60}
            labels={FOCUS_LABELS}
            input={{
              label: t(lang, 'focusMode'),
              value: minutes,
              valueText: formatMinutes(lang, minutes),
              step: 5,
              min: 5,
              onChange: (focusMinutes) => onUpdateSettings({ focusMinutes, shortBreakMinutes: 5, longBreakMinutes: 15 }),
            }}
          />
        ) : (
          <TickRuler
            value={remainingMillis / durationMillis}
            labels={[{ at: 0, text: '0' }, { at: 1, text: String(minutes) }]}
          />
        )}
      </FlipStage>

      <Controls
        icon={isRunning ? 'pause' : 'play'}
        label={t(lang, isRunning ? 'pause' : isPaused ? 'resume' : 'start')}
        onClick={isRunning ? onPause : () => { stopChime(); onStart(); }}
        left={{ label: t(lang, 'reset'), onClick: () => { stopChime(); onReset(); } }}
        right={{ label: t(lang, 'skip'), onClick: () => { stopChime(); onSkip(); } }}
      />
    </ToolPage>
  );
}

import { useState, useCallback, useRef, useEffect, type ReactNode } from 'react';
import type { ClockTheme } from '../logic/themes';
import type { TimerState } from '../logic/productivityModels';
import type { Lang } from '../logic/i18n';
import { formatMinutes, t } from '../logic/i18n';
import { formatDuration } from '../logic/formatDuration';
import { alertComplete, stopChime } from '../logic/notify';
import { Controls, FlipStage, TickRuler, ToolPage } from './ToolKit';

interface TimerScreenProps {
  theme: ClockTheme;
  state: TimerState;
  /** With a duration: start fresh. Without: resume the paused timer. */
  onStart: (durationMs?: number) => void;
  onPause: () => void;
  onReset: () => void;
  lang: Lang;
}

const MINUTE_LABELS = [1, 5, 10, 15, 20, 30, 45, 60].map((m) => ({ at: m / 60, text: String(m) }));

/** Seconds per step and wrap-around for the hour, minute and second cards. */
const SEGMENTS = [
  { step: 3600, wrap: 100 },
  { step: 60, wrap: 60 },
  { step: 1, wrap: 60 },
];

const GUIDE_KEY = 'flipclock_timer_guide_seen';

export default function TimerScreen({ theme, state, onStart, onPause, onReset, lang }: TimerScreenProps) {
  const { durationMillis, remainingMillis, isRunning, isComplete } = state;
  const [editorSeconds, setEditorSeconds] = useState(durationMillis / 1000);
  const [showGuide, setShowGuide] = useState(false);

  // Same rule as showEditor in ProductivityScreens.kt: a paused timer is not an idle one.
  const isEditing = !isRunning && !isComplete && remainingMillis === durationMillis;

  // Alert on completion
  const wasComplete = useRef(isComplete);
  useEffect(() => {
    if (isComplete && !wasComplete.current) {
      alertComplete(t(lang, 'timeUp'), '');
    }
    wasComplete.current = isComplete;
  }, [isComplete, lang]);

  // Show guide on first visit to timer page (when idle)
  useEffect(() => {
    if (isEditing && !localStorage.getItem(GUIDE_KEY)) {
      setShowGuide(true);
    }
  }, [isEditing]);

  const dismissGuide = useCallback(() => {
    setShowGuide(false);
    localStorage.setItem(GUIDE_KEY, '1');
  }, []);

  const adjust = (segment: number, delta: number) => {
    const { step, wrap } = SEGMENTS[segment];
    setEditorSeconds((total) => {
      const value = Math.floor(total / step) % wrap;
      return total + ((value + delta + wrap) % wrap - value) * step;
    });
  };

  const reset = () => {
    stopChime();
    setEditorSeconds(durationMillis / 1000);
    onReset();
  };

  const restart = () => {
    stopChime();
    onStart(durationMillis);
  };

  const main = isEditing
    ? { icon: 'play' as const, label: 'start' as const, onClick: () => { stopChime(); onStart(editorSeconds * 1000); } }
    : isComplete
      ? { icon: 'reset' as const, label: 'restart' as const, onClick: restart }
      : isRunning
        ? { icon: 'pause' as const, label: 'pause' as const, onClick: onPause }
        : { icon: 'play' as const, label: 'resume' as const, onClick: () => onStart() };

  return (
    <ToolPage>
      <header className="tool-header">
        {isComplete && <h1 className="tool-alert" role="status">{t(lang, 'timeUp')}</h1>}
      </header>

      <FlipStage
        text={formatDuration(isEditing ? editorSeconds * 1000 : remainingMillis)}
        theme={theme}
        renderGroup={isEditing
          ? (card, i) => <AdjustableCard onAdjust={(delta) => adjust(i, delta)}>{card}</AdjustableCard>
          : undefined}
      >
        {isEditing ? (
          <TickRuler
            value={editorSeconds / 3600}
            labels={MINUTE_LABELS}
            input={{
              label: t(lang, 'timer'),
              value: Math.min(60, Math.round(editorSeconds / 60)),
              valueText: formatMinutes(lang, Math.round(editorSeconds / 60)),
              step: 1,
              min: 1,
              onChange: (minutes) => setEditorSeconds(minutes * 60),
            }}
          />
        ) : (
          <TickRuler
            value={remainingMillis / durationMillis}
            labels={[{ at: 0, text: '0' }, { at: 1, text: formatDuration(durationMillis, false) }]}
          />
        )}
      </FlipStage>

      <Controls
        icon={main.icon}
        label={t(lang, main.label)}
        onClick={main.onClick}
        disabled={isEditing && editorSeconds === 0}
        right={isEditing ? undefined : { label: t(lang, 'reset'), onClick: reset }}
      />

      {showGuide && <TimerGuide lang={lang} onDismiss={dismissGuide} />}
    </ToolPage>
  );
}

/** Top half +1, bottom half −1; wheel, swipe and arrow keys work too. */
function AdjustableCard({ onAdjust, children }: { onAdjust: (delta: 1 | -1) => void; children: ReactNode }) {
  // A ref, because App re-renders every second and may do so in the middle of a swipe.
  const touchY = useRef(0);

  return (
    <div
      className="tool-adjustable"
      tabIndex={0}
      role="group"
      onClick={(e) => {
        const rect = e.currentTarget.getBoundingClientRect();
        onAdjust(e.clientY - rect.top < rect.height / 2 ? 1 : -1);
      }}
      onKeyDown={(e) => {
        if (e.key === 'ArrowUp') onAdjust(1);
        else if (e.key === 'ArrowDown') onAdjust(-1);
      }}
      onWheel={(e) => onAdjust(e.deltaY < 0 ? 1 : -1)}
      onTouchStart={(e) => { touchY.current = e.touches[0].clientY; }}
      onTouchEnd={(e) => {
        const dy = e.changedTouches[0].clientY - touchY.current;
        if (Math.abs(dy) > 20) onAdjust(dy < 0 ? 1 : -1);
      }}
    >
      {children}
    </div>
  );
}

function TimerGuide({ lang, onDismiss }: { lang: Lang; onDismiss: () => void }) {
  return (
    <div
      onClick={onDismiss}
      style={{
        position: 'fixed', inset: 0, zIndex: 200,
        background: 'rgba(0,0,0,0.72)',
        display: 'flex', alignItems: 'center', justifyContent: 'center',
        cursor: 'pointer',
        padding: '24px',
      }}
    >
      <div
        style={{
          width: 'min(92vw, 420px)',
          maxWidth: 'min(92vw, 420px)',
          background: 'rgba(19, 19, 22, 0.92)',
          border: '1px solid rgba(255,255,255,0.12)',
          borderRadius: 18,
          boxShadow: '0 24px 80px rgba(0,0,0,0.42)',
          padding: '24px 24px 22px',
          textAlign: 'center',
          backdropFilter: 'blur(10px)',
        }}
      >
        <div style={{ color: 'rgb(255, 250, 242)', fontSize: 'clamp(22px, 3vw, 32px)', fontWeight: 800, lineHeight: 1.15, marginBottom: 14 }}>
          {t(lang, 'timerGuide')}
        </div>
        <div style={{ color: 'rgba(255, 248, 235, 0.92)', fontSize: 'clamp(15px, 2vw, 20px)', fontWeight: 600, lineHeight: 1.45, marginBottom: 8 }}>
          &#9650; {t(lang, 'timerGuideTop')}
        </div>
        <div style={{ color: 'rgba(255, 248, 235, 0.92)', fontSize: 'clamp(15px, 2vw, 20px)', fontWeight: 600, lineHeight: 1.45, marginBottom: 12 }}>
          &#9660; {t(lang, 'timerGuideBot')}
        </div>
        <div style={{ color: 'rgba(255, 248, 235, 0.78)', fontSize: 'clamp(13px, 1.6vw, 16px)', lineHeight: 1.5 }}>
          {t(lang, 'scrollUp')} / {t(lang, 'scrollDown')}
        </div>
        <div style={{ color: 'rgba(255, 248, 235, 0.62)', fontSize: 'clamp(12px, 1.4vw, 14px)', marginTop: 16, lineHeight: 1.4 }}>
          {t(lang, 'tapHint')}
        </div>
      </div>
    </div>
  );
}

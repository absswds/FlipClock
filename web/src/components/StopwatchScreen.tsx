import type { ClockTheme } from '../logic/themes';
import type { StopwatchState } from '../logic/productivityModels';
import type { Lang } from '../logic/i18n';
import { t } from '../logic/i18n';
import { formatDuration } from '../logic/formatDuration';
import { Controls, FlipStage, TickRuler, ToolPage } from './ToolKit';

interface StopwatchScreenProps {
  theme: ClockTheme;
  state: StopwatchState;
  onStart: () => void;
  onPause: () => void;
  onReset: () => void;
  onLap: () => void;
  lang: Lang;
}

const MINUTE = 60_000;
const LABELS = [0, 10, 20, 30, 40, 50, 60].map((s) => ({ at: s / 60, text: String(s) }));

export default function StopwatchScreen({ theme, state, onStart, onPause, onReset, onLap, lang }: StopwatchScreenProps) {
  const { elapsedMillis, isRunning, lapsMillis } = state;
  const format = (ms: number) => formatDuration(ms, ms >= 3600_000);
  const minute = Math.floor(elapsedMillis / MINUTE);

  return (
    <ToolPage>
      <FlipStage text={format(elapsedMillis)} theme={theme}>
        {/* The hand sweeps once a minute; laps taken during this minute leave a notch. */}
        <TickRuler
          value={(elapsedMillis % MINUTE) / MINUTE}
          labels={LABELS}
          notches={lapsMillis.filter((lap) => Math.floor(lap / MINUTE) === minute).map((lap) => (lap % MINUTE) / MINUTE)}
        />
      </FlipStage>

      <Controls
        icon={isRunning ? 'pause' : 'play'}
        label={t(lang, isRunning ? 'pause' : elapsedMillis > 0 ? 'resume' : 'start')}
        onClick={isRunning ? onPause : onStart}
        left={{ label: t(lang, 'lap'), onClick: onLap, disabled: !isRunning }}
        right={{ label: t(lang, 'reset'), onClick: onReset, disabled: elapsedMillis === 0 }}
      />

      {lapsMillis.length > 0 && (
        <ol className="tool-laps" reversed>
          {lapsMillis.map((lap, i) => (
            <li key={i}>
              <span>{t(lang, 'lap')} {i + 1}</span>
              <span>+{format(lap - (lapsMillis[i - 1] ?? 0))}</span>
              <span>{format(lap)}</span>
            </li>
          )).reverse()}
        </ol>
      )}
    </ToolPage>
  );
}

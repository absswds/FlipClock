import type { ClockTheme } from '../logic/themes';
import type { StopwatchState } from '../logic/productivityModels';
import type { Lang } from '../logic/i18n';
import { t } from '../logic/i18n';
import { formatDuration } from '../logic/formatDuration';
import FlipDurationDisplay from './FlipDurationDisplay';
import { IconButton, PrimaryButton, ToolPage } from './ToolKit';

interface StopwatchScreenProps {
  theme: ClockTheme;
  state: StopwatchState;
  onStart: () => void;
  onPause: () => void;
  onReset: () => void;
  onLap: () => void;
  lang: Lang;
}

export default function StopwatchScreen({ theme, state, onStart, onPause, onReset, onLap, lang }: StopwatchScreenProps) {
  const { elapsedMillis, isRunning, lapsMillis } = state;
  const format = (ms: number) => formatDuration(ms, ms >= 3600_000);

  return (
    <ToolPage>
      {/* Empty, so the cards sit where they do on the other pages. */}
      <div className="tool-header" />
      <div className="tool-stage">
        <FlipDurationDisplay text={format(elapsedMillis)} theme={theme} />
      </div>

      <div className="tool-controls">
        {isRunning
          ? <PrimaryButton icon="pause" onClick={onPause}>{t(lang, 'pause')}</PrimaryButton>
          : <PrimaryButton icon="play" onClick={onStart}>{t(lang, elapsedMillis > 0 ? 'resume' : 'start')}</PrimaryButton>}
        <IconButton icon="flag" label={t(lang, 'lap')} onClick={onLap} disabled={!isRunning} />
        <IconButton icon="reset" label={t(lang, 'reset')} onClick={onReset} disabled={elapsedMillis === 0} />
      </div>

      {lapsMillis.length > 0 && (
        <ol className="tool-panel tool-laps" reversed>
          {lapsMillis.map((lap, i) => (
            <li key={i}>
              <span>{t(lang, 'lap')} {i + 1}</span>
              <span className="tool-lap-split">+{format(lap - (lapsMillis[i - 1] ?? 0))}</span>
              <span>{format(lap)}</span>
            </li>
          )).reverse()}
        </ol>
      )}
    </ToolPage>
  );
}

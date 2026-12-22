import type { ClockUiState } from '../logic/buildState';
import { cardShape } from '../logic/formatDuration';
import UnitFlipCard from './UnitFlipCard';

/** One flip card each for the hour, the minute and maybe the second. */
export default function FlipClock({ state, cardHeight }: { state: ClockUiState; cardHeight: number }) {
  const { theme, showSeconds, hourDigits, minuteDigits, secondDigits } = state;
  return (
    <div dir="ltr" style={{ display: 'flex', gap: cardHeight * cardShape.gap }}>
      <UnitFlipCard digits={hourDigits} theme={theme} height={cardHeight} />
      <UnitFlipCard digits={minuteDigits} theme={theme} height={cardHeight} />
      {showSeconds && <UnitFlipCard digits={secondDigits} theme={theme} height={cardHeight} />}
    </div>
  );
}

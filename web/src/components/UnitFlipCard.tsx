import type { ClockTheme } from '../logic/themes';
import { cardShape, cardSlots } from '../logic/formatDuration';
import FlipGlyph from './FlipGlyph';

interface UnitFlipCardProps {
  digits: number[];
  theme: ClockTheme;
  /** About this high: rounded so that both halves are whole pixels. */
  height: number;
}

/** One time unit on a single card. Its digits flip on their own; one seam runs across them all. */
export default function UnitFlipCard({ digits, theme, height: wantedHeight }: UnitFlipCardProps) {
  const height = 2 * Math.floor(wantedHeight / 2);
  const slotWidth = (height * cardShape.slot * cardSlots(digits.length)) / digits.length;

  return (
    <div className="flip-card" style={{ borderRadius: height * cardShape.corner }}>
      {digits.map((d, i) => (
        <FlipGlyph
          key={`pos${i}`}
          digit={d}
          theme={theme}
          width={slotWidth}
          height={height}
          fontSize={height * cardShape.fontSize}
          shift={height * cardShape.digitShift * ((digits.length - 1) / 2 - i)}
        />
      ))}
      <div className="flip-seam" style={{ height: height * cardShape.seam, background: theme.background }} />
    </div>
  );
}

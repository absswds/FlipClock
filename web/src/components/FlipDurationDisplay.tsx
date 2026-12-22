import { Fragment, useRef, useState, useEffect, useMemo, type ReactNode } from 'react';
import type { ClockTheme } from '../logic/themes';
import { splitFlipText, calculateFlipDurationLayout } from '../logic/formatDuration';
import UnitFlipCard from './UnitFlipCard';

interface FlipDurationDisplayProps {
  text: string;
  theme: ClockTheme;
  /** Wrap a digit group, e.g. to make it adjustable. Index counts digit groups only. */
  renderGroup?: (card: ReactNode, groupIndex: number) => ReactNode;
}

/**
 * Renders a formatted duration string (e.g. "00:05:30") with flip cards for digit groups
 * and a colon between them. Fills its parent container — no fixed height.
 * Port of FlipDurationDisplay.kt.
 */
export default function FlipDurationDisplay({ text, theme, renderGroup }: FlipDurationDisplayProps) {
  const containerRef = useRef<HTMLDivElement>(null);
  const [dims, setDims] = useState({ w: 0, h: 0 });

  useEffect(() => {
    const el = containerRef.current;
    if (!el) return;
    const ro = new ResizeObserver(([entry]) => {
      setDims({ w: entry.contentRect.width, h: entry.contentRect.height });
    });
    ro.observe(el);
    return () => ro.disconnect();
  }, []);

  const parts = useMemo(() => splitFlipText(text), [text]);

  const layout =
    dims.w > 0 && dims.h > 0
      ? calculateFlipDurationLayout(text, dims.w, dims.h)
      : null;

  const dot = layout && (
    <span style={{ width: layout.dotSize, height: layout.dotSize, borderRadius: '50%', background: theme.digit }} />
  );

  return (
    <div ref={containerRef} className="flip-duration" dir="ltr">
      {layout && parts.map((part, i) => {
        if (part.type === 'separator') {
          return (
            <span
              key={i}
              className="flip-colon"
              style={{ width: layout.separatorWidth, gap: layout.cardHeight * 0.13 }}
              aria-hidden="true"
            >
              {dot}
              {dot}
            </span>
          );
        }
        const card = (
          <UnitFlipCard
            digits={part.digits}
            theme={theme}
            height={layout.cardHeight}
          />
        );
        return <Fragment key={i}>{renderGroup ? renderGroup(card, i / 2) : card}</Fragment>;
      })}
    </div>
  );
}

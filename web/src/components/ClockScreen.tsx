import { useRef, useState, useCallback, useEffect, useLayoutEffect } from 'react';
import type { ClockUiState } from '../logic/buildState';
import { flipClockAspectRatio } from '../logic/formatDuration';
import FlipClock from './FlipClock';

interface ClockScreenProps {
  state: ClockUiState;
  onLongPress: () => void;
}

export default function ClockScreen({ state, onLongPress }: ClockScreenProps) {
  const [pressing, setPressing] = useState(false);
  const timerRef = useRef<ReturnType<typeof setTimeout> | null>(null);

  const onPointerDown = useCallback(() => {
    setPressing(true);
    timerRef.current = setTimeout(() => {
      onLongPress();
      setPressing(false);
    }, 500);
  }, [onLongPress]);

  const onPointerUp = useCallback(() => {
    setPressing(false);
    if (timerRef.current) {
      clearTimeout(timerRef.current);
      timerRef.current = null;
    }
  }, []);

  const screenRef = useRef<HTMLDivElement>(null);
  const [size, setSize] = useState({ w: 0, h: 0 });
  useEffect(() => {
    const el = screenRef.current;
    if (!el) return;
    const ro = new ResizeObserver(([entry]) => {
      setSize({ w: entry.contentRect.width, h: entry.contentRect.height });
    });
    ro.observe(el);
    return () => ro.disconnect();
  }, []);

  const { theme, dateText, amPm, signature, showSignature, showSeconds, dateFontSize, signatureFontSize } = state;
  const aspectRatio = flipClockAspectRatio(showSeconds);
  const cardHeight = Math.min((size.w * 0.94) / aspectRatio, size.h * 0.6);

  return (
    <div
      ref={screenRef}
      className="clock-screen"
      onPointerDown={onPointerDown}
      onPointerUp={onPointerUp}
      onPointerLeave={onPointerUp}
      style={{ background: theme.background }}
    >
      <div className="clock-block" data-pressing={pressing} style={{ width: cardHeight * aspectRatio }}>
        {/* In line with the straight part of the cards' edges. */}
        <div
          className="clock-date"
          style={{ color: theme.date, padding: `0 ${cardHeight * 0.1}px`, marginBottom: Math.max(cardHeight * 0.05, 10) }}
        >
          <OneLineText text={dateText} fontSize={dateFontSize} />
          {amPm && <span style={{ color: theme.accent, fontSize: Math.min(dateFontSize, cardHeight * 0.16), fontWeight: 600 }}>{amPm}</span>}
        </div>

        {cardHeight > 0 && <FlipClock state={state} cardHeight={cardHeight} />}

        {showSignature && signature && (
          <div
            className="clock-signature"
            style={{ color: theme.signature, fontSize: signatureFontSize, marginTop: Math.max(cardHeight * 0.1, 18) }}
          >
            {signature}
          </div>
        )}
      </div>
    </div>
  );
}

/** Text that gets smaller rather than wrapping when there is no room for it. */
function OneLineText({ text, fontSize }: { text: string; fontSize: number }) {
  const ref = useRef<HTMLSpanElement>(null);
  useLayoutEffect(() => {
    const el = ref.current;
    if (!el) return;
    const fit = () => {
      el.style.fontSize = `${fontSize}px`;
      if (el.clientWidth > 0 && el.scrollWidth > el.clientWidth) {
        el.style.fontSize = `${(fontSize * el.clientWidth) / (el.scrollWidth + 1)}px`;
      }
    };
    fit();
    // Its width depends on the window, not on its own font size.
    const ro = new ResizeObserver(fit);
    ro.observe(el);
    return () => ro.disconnect();
  }, [text, fontSize]);
  return <span ref={ref} className="one-line" style={{ fontSize }}>{text}</span>;
}

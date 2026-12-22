import { useState, useEffect } from 'react';
import type { ClockTheme } from '../logic/themes';

interface FlipGlyphProps {
  digit: number;
  theme: ClockTheme;
  width: number;
  height: number;
  fontSize: number;
  /** Moves the digit sideways from the middle of its slot. */
  shift: number;
}

/**
 * One flipping digit. Uses pure CSS @keyframes for 60fps GPU-accelerated 3D animation.
 * On digit change: renders split panels with CSS animations → setTimeout → returns to resting.
 */
export default function FlipGlyph({
  digit,
  theme,
  width,
  height,
  fontSize,
  shift,
}: FlipGlyphProps) {
  const [shown, setShown] = useState(digit);
  const [previous, setPrevious] = useState(digit);
  const [flipId, setFlipId] = useState(0);
  const [animating, setAnimating] = useState(false);

  const halfH = Math.floor(height / 2);

  useEffect(() => {
    if (digit === shown) return;
    setPrevious(shown);
    setShown(digit);
    setAnimating(true);
    setFlipId((k) => k + 1);
  }, [digit, shown]);

  // Back to one plain digit after the flip. A timer is more reliable than onAnimationEnd.
  useEffect(() => {
    if (flipId === 0) return;
    const timer = setTimeout(() => setAnimating(false), 650);
    return () => clearTimeout(timer);
  }, [flipId]);

  const oldDigit = previous;
  const newDigit = shown;

  return (
    <div
      style={{
        width,
        height,
        position: 'relative',
        perspective: '800px',
        perspectiveOrigin: 'center center',
        overflow: 'hidden',
      }}
    >
      {!animating ? (
        <DigitFace digit={newDigit} theme={theme} width={width} height={height} fontSize={fontSize} shift={shift} />
      ) : (
        <div key={flipId}>
          {/* Static top: new digit */}
          <div style={{ width, height: halfH, overflow: 'hidden', position: 'absolute', top: 0, left: 0 }}>
            <DigitFace digit={newDigit} theme={theme} width={width} height={height} fontSize={fontSize} shift={shift} />
          </div>

          {/* Static bottom: old digit */}
          <div style={{ width, height: halfH, overflow: 'hidden', position: 'absolute', top: halfH, left: 0 }}>
            <div style={{ marginTop: -halfH }}>
              <DigitFace digit={oldDigit} theme={theme} width={width} height={height} fontSize={fontSize} shift={shift} />
            </div>
          </div>

          {/* Top flap: old digit falling 0→-90° */}
          <div
            style={{
              width, height: halfH, overflow: 'hidden',
              position: 'absolute', top: 0, left: 0,
              transformOrigin: '50% 100%',
              transformStyle: 'preserve-3d',
              backfaceVisibility: 'hidden',
              zIndex: 2,
              animation: 'flip-top 620ms forwards',
            }}
          >
            <DigitFace digit={oldDigit} theme={theme} width={width} height={height} fontSize={fontSize} shift={shift} />
            <div style={{
              position: 'absolute', inset: 0, background: 'white', pointerEvents: 'none',
              animation: 'flip-top-highlight 620ms forwards',
            }} />
            <div style={{
              position: 'absolute', inset: 0, background: 'black', pointerEvents: 'none',
              animation: 'flip-top-shadow 620ms forwards',
            }} />
          </div>

          {/* Bottom flap: new digit dropping -90→0° */}
          <div
            style={{
              width, height: halfH, overflow: 'hidden',
              position: 'absolute', top: halfH, left: 0,
              transformOrigin: '50% 0%',
              transformStyle: 'preserve-3d',
              backfaceVisibility: 'hidden',
              zIndex: 2,
              animation: 'flip-bottom 620ms forwards',
            }}
          >
            <div style={{ marginTop: -halfH }}>
              <DigitFace digit={newDigit} theme={theme} width={width} height={height} fontSize={fontSize} shift={shift} />
            </div>
            <div style={{
              position: 'absolute', inset: 0, background: 'black', pointerEvents: 'none',
              animation: 'flip-bottom-shadow 620ms forwards',
            }} />
          </div>
        </div>
      )}
    </div>
  );
}

function DigitFace({
  digit, theme, width, height, fontSize, shift,
}: {
  digit: number; theme: ClockTheme; width: number; height: number; fontSize: number; shift: number;
}) {
  return (
    <div className="flip-face" style={{ width, height, fontSize, background: theme.card, color: theme.digit }}>
      <span style={{ transform: `translate(${shift}px, -0.05em)` }}>{digit}</span>
    </div>
  );
}

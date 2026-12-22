// Port of ProductivityFormat.kt

import type { PomodoroMode } from './productivityModels';

export function formatDuration(millis: number, showHours = true): string {
  const totalSeconds = Math.max(0, Math.floor(millis / 1000));
  const hours = Math.floor(totalSeconds / 3600);
  const minutes = Math.floor((totalSeconds % 3600) / 60);
  const seconds = totalSeconds % 60;

  if (showHours || hours > 0) {
    return `${pad2(hours)}:${pad2(minutes)}:${pad2(seconds)}`;
  }
  return `${pad2(minutes)}:${pad2(seconds)}`;
}

function pad2(n: number): string {
  return n.toString().padStart(2, '0');
}

// Port of splitFlipText from FlipDurationDisplay.kt
export type FlipTextPart =
  | { type: 'digits'; digits: number[] }
  | { type: 'separator'; text: string };

export function splitFlipText(text: string): FlipTextPart[] {
  if (!text) return [];

  const parts: FlipTextPart[] = [];
  let i = 0;
  while (i < text.length) {
    const start = i;
    const digitRun = /\d/.test(text[i]);
    while (i < text.length && /\d/.test(text[i]) === digitRun) {
      i++;
    }
    const chunk = text.slice(start, i);
    if (digitRun) {
      parts.push({ type: 'digits', digits: chunk.split('').map(Number) });
    } else {
      parts.push({ type: 'separator', text: chunk });
    }
  }
  return parts;
}

const SEPARATOR_WEIGHT = 0.38;

/** Card height for a digit width of 1. Paper Desk uses the slightly squarer card of the clock page. */
const cardAspect = (isPaperDesk: boolean) => (isPaperDesk ? 1.58 : 1.78);

/** Width / height of a whole row of cards, so its box can be sized to fit without gaps. */
export function flipAspectRatio(text: string, isPaperDesk: boolean): number {
  const glyphs = splitFlipText(text)
    .reduce((sum, part) => sum + (part.type === 'digits' ? part.digits.length : SEPARATOR_WEIGHT), 0);
  return glyphs / cardAspect(isPaperDesk);
}

export interface FlipDurationLayout {
  glyphWidth: number;
  cardHeight: number;
  fontSize: number;
  separatorWidth: number;
  dotSize: number;
}

/**
 * Sizes the cards to fit the box. Separators get enough room for the colon plus a gap on both
 * sides, so it never slides under a card (same idea as FlipDurationDisplay.kt).
 */
export function calculateFlipDurationLayout(
  digitCount: number,
  separatorCount: number,
  maxWidth: number,
  maxHeight: number,
  isPaperDesk = false,
): FlipDurationLayout {
  const aspectRatio = cardAspect(isPaperDesk);
  const weightedGlyphs = Math.max(1, digitCount) + separatorCount * SEPARATOR_WEIGHT;
  const glyphWidth = Math.min(maxWidth / weightedGlyphs, maxHeight / aspectRatio);

  return {
    glyphWidth,
    cardHeight: glyphWidth * aspectRatio,
    fontSize: glyphWidth * (isPaperDesk ? 1.42 : 1.52),
    separatorWidth: glyphWidth * SEPARATOR_WEIGHT,
    dotSize: glyphWidth * 0.13,
  };
}

// Port of TimerCalculator: compute remaining from wall-clock
export function computeTimerRemaining(
  durationMillis: number,
  startedAtMillis: number | null,
  isRunning: boolean,
  nowMillis: number,
): number {
  if (!isRunning || startedAtMillis === null) return durationMillis;
  const elapsed = nowMillis - startedAtMillis;
  return Math.max(0, durationMillis - elapsed);
}

// Port of StopwatchCalculator: compute elapsed from wall-clock
export function computeStopwatchElapsed(
  currentElapsed: number,
  startedAtMillis: number | null,
  isRunning: boolean,
  nowMillis: number,
): number {
  if (!isRunning || startedAtMillis === null) return currentElapsed;
  return currentElapsed + (nowMillis - startedAtMillis);
}

// Port of CountdownCalculator: compute remaining time from target date
export function computeCountdownRemaining(targetDateStr: string, nowMillis: number): {
  days: number;
  hours: number;
  minutes: number;
  seconds: number;
  isFuture: boolean;
} {
  const target = new Date(targetDateStr + 'T00:00:00').getTime();
  const diff = target - nowMillis;
  if (diff <= 0) {
    return { days: 0, hours: 0, minutes: 0, seconds: 0, isFuture: false };
  }
  const totalSeconds = Math.floor(diff / 1000);
  const days = Math.floor(totalSeconds / 86400);
  const hours = Math.floor((totalSeconds % 86400) / 3600);
  const minutes = Math.floor((totalSeconds % 3600) / 60);
  const seconds = totalSeconds % 60;
  return { days, hours, minutes, seconds, isFuture: true };
}

// Pomodoro engine: determine next mode after timer completes
export function nextPomodoroMode(
  currentMode: PomodoroMode,
  completedSessions: number,
): { mode: PomodoroMode; completedSessions: number } {
  if (currentMode === 'FOCUS') {
    const newCount = completedSessions + 1;
    if (newCount % 4 === 0) {
      return { mode: 'LONG_BREAK', completedSessions: newCount };
    }
    return { mode: 'SHORT_BREAK', completedSessions: newCount };
  }
  // After any break, go back to focus
  return { mode: 'FOCUS', completedSessions };
}


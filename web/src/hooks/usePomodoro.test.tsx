import { StrictMode } from 'react';
import { act, renderHook } from '@testing-library/react';
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest';
import { usePomodoro } from './usePomodoro';

describe('usePomodoro', () => {
  beforeEach(() => { vi.useFakeTimers(); });
  afterEach(() => { vi.useRealTimers(); });

  it('counts a finished focus session once and moves on to the break', () => {
    const { result } = renderHook(() => usePomodoro(), { wrapper: StrictMode });

    act(() => result.current.start());
    act(() => { vi.advanceTimersByTime(25 * 60_000 + 100); });

    expect(result.current.state).toMatchObject({
      mode: 'SHORT_BREAK',
      completedFocusSessions: 1,
      showCompletionAlert: true,
      timer: { isRunning: false, remainingMillis: 5 * 60_000 },
    });
  });

  it('skips to the next phase without an alert', () => {
    const { result } = renderHook(() => usePomodoro());

    act(() => result.current.skip());

    expect(result.current.state).toMatchObject({ mode: 'SHORT_BREAK', showCompletionAlert: false });
  });

  it('applies a new focus length when reset in the same event', () => {
    const { result } = renderHook(() => usePomodoro());

    act(() => {
      result.current.updateSettings({ focusMinutes: 45, shortBreakMinutes: 5, longBreakMinutes: 15 });
      result.current.reset();
    });

    expect(result.current.state.timer.remainingMillis).toBe(45 * 60_000);
  });
});

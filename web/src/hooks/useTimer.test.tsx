import { act, renderHook } from '@testing-library/react';
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest';
import { useTimer } from './useTimer';

describe('useTimer', () => {
  beforeEach(() => { vi.useFakeTimers(); });
  afterEach(() => { vi.useRealTimers(); });

  it('resumes from the paused time instead of starting over', () => {
    const { result } = renderHook(() => useTimer());

    act(() => result.current.start(60_000));
    act(() => { vi.advanceTimersByTime(20_000); });
    act(() => result.current.pause());
    act(() => { vi.advanceTimersByTime(5_000); });
    act(() => result.current.start());
    act(() => { vi.advanceTimersByTime(10_000); });

    expect(result.current.state.remainingMillis).toBeGreaterThan(29_900);
    expect(result.current.state.remainingMillis).toBeLessThan(30_100);
    expect(result.current.state.durationMillis).toBe(60_000);
  });

  it('completes and can be restarted with the same duration', () => {
    const { result } = renderHook(() => useTimer());

    act(() => result.current.start(1_000));
    act(() => { vi.advanceTimersByTime(1_100); });
    expect(result.current.state.isComplete).toBe(true);

    act(() => result.current.start(1_000));
    expect(result.current.state).toMatchObject({ isRunning: true, isComplete: false, remainingMillis: 1_000 });
  });
});

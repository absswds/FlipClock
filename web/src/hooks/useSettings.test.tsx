import { act, renderHook } from '@testing-library/react';
import { beforeEach, describe, expect, it } from 'vitest';
import { useSettings } from './useSettings';

describe('useSettings', () => {
  beforeEach(() => {
    localStorage.clear();
  });

  it('treats the old Chinese default signature as unset', () => {
    localStorage.setItem(
      'flipclock_settings',
      JSON.stringify({
        timeFormat: 'H24',
        showSeconds: true,
        signature: '翻页时钟',
        themeId: 'classic_black',
        language: 'en',
        timezone: 'auto',
      }),
    );

    const { result } = renderHook(() => useSettings());

    expect(result.current.settings.signature).toBe('');
  });

  it('uses classic black as the default theme for new users', () => {
    const { result } = renderHook(() => useSettings());

    expect(result.current.settings.themeId).toBe('classic_black');
  });

  it('moves users who never chose a theme from paper desk to classic black', () => {
    localStorage.setItem(
      'flipclock_settings',
      JSON.stringify({ showSeconds: false, themeId: 'paper_desk', themeCustomized: false }),
    );

    const { result } = renderHook(() => useSettings());

    expect(result.current.settings.themeId).toBe('classic_black');
    expect(result.current.settings.showSeconds).toBe(false);
  });

  it('keeps paper desk when the user chose it', () => {
    localStorage.setItem(
      'flipclock_settings',
      JSON.stringify({ themeId: 'paper_desk', themeCustomized: true }),
    );

    const { result } = renderHook(() => useSettings());

    expect(result.current.settings.themeId).toBe('paper_desk');
  });

  it('updates the timezone when a user chooses one', () => {
    const { result } = renderHook(() => useSettings());

    act(() => {
      result.current.setTimezone('Europe/London');
    });

    expect(result.current.settings.timezone).toBe('Europe/London');
  });
});

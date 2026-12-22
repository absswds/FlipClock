import { render, screen } from '@testing-library/react';
import { describe, expect, it, vi } from 'vitest';
import PomodoroScreen from './PomodoroScreen';
import type { PomodoroMode } from '../logic/productivityModels';
import { ClassicBlack } from '../logic/themes';

vi.mock('../logic/notify', () => ({ alertComplete: vi.fn(), stopChime: vi.fn() }));

globalThis.ResizeObserver = class { observe() {} disconnect() {} unobserve() {} } as typeof ResizeObserver;

/** `mode` is the phase that comes next, as usePomodoro reports it when a phase ends. */
function renderAlert(mode: PomodoroMode) {
  const timer = { durationMillis: 60_000, remainingMillis: 60_000, isRunning: false, startedAtMillis: null, isComplete: false };
  render(
    <PomodoroScreen
      theme={ClassicBlack}
      state={{ mode, completedFocusSessions: 1, timer, showCompletionAlert: true }}
      onStart={vi.fn()} onPause={vi.fn()} onReset={vi.fn()} onSkip={vi.fn()}
      onDismissAlert={vi.fn()} onUpdateSettings={vi.fn()} lang="zh"
    />,
  );
}

describe('PomodoroScreen completion message', () => {
  it('announces the break when focus has just ended', () => {
    renderAlert('SHORT_BREAK');
    expect(screen.queryByText('专注完成！休息一下')).not.toBeNull();
  });

  it('announces focus when a break has just ended', () => {
    renderAlert('FOCUS');
    expect(screen.queryByText('休息结束，继续专注！')).not.toBeNull();
  });
});

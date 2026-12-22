import { render, screen } from '@testing-library/react';
import { describe, expect, it, vi } from 'vitest';
import ClockScreen from './ClockScreen';
import type { ClockUiState } from '../logic/buildState';

class ResizeObserverStub {
  observe() {}
  disconnect() {}
  unobserve() {}
}

globalThis.ResizeObserver = ResizeObserverStub as typeof ResizeObserver;

function makeState(themeId: string): ClockUiState {
  return {
    hourDigits: [1, 9],
    minuteDigits: [2, 2],
    secondDigits: [4, 5],
    showSeconds: true,
    showSignature: true,
    amPm: null,
    dateText: 'Tuesday, December 28, 2021',
    signature: 'Whoever is happy will make others happy too.',
    dateFontSize: 34,
    signatureFontSize: 22,
    theme: {
      id: themeId,
      displayName: 'Theme',
      displayNameEn: 'Theme',
      displayNameJa: 'Theme',
      background: '#ffffff',
      card: '#fffdf8',
      digit: '#26231f',
      date: '#7c6f61',
      signature: '#8c7c68',
      accent: '#7b5a35',
      outline: '#d7c9b6',
    },
  };
}

describe('ClockScreen', () => {
  it('shows the date, the signature and, on a 12-hour clock, AM or PM', () => {
    render(<ClockScreen state={{ ...makeState('paper_desk'), amPm: 'PM' }} onLongPress={vi.fn()} />);

    expect(screen.getByText('Tuesday, December 28, 2021')).toBeTruthy();
    expect(screen.getByText('PM')).toBeTruthy();
    expect(screen.getByText('Whoever is happy will make others happy too.')).toBeTruthy();
  });

  it('uses custom date and signature font sizes', () => {
    render(
      <ClockScreen state={makeState('classic_black')} onLongPress={vi.fn()} />,
    );

    expect(screen.getByText('Tuesday, December 28, 2021').getAttribute('style')).toContain('font-size: 34px');
    expect(screen.getByText('Whoever is happy will make others happy too.').getAttribute('style')).toContain('font-size: 22px');
  });
});

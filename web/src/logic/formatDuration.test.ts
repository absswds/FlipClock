import { describe, expect, it } from 'vitest';
import { calculateFlipDurationLayout, flipAspectRatio } from './formatDuration';

describe('flip card layout', () => {
  it('gives one and two digits a square card', () => {
    expect(flipAspectRatio('5')).toBeCloseTo(1);
    expect(flipAspectRatio('25')).toBeCloseTo(1);
    expect(flipAspectRatio('128')).toBeCloseTo(1.5);
  });

  it('fills a box of its own shape, and never outgrows a smaller one', () => {
    const height = 400 / flipAspectRatio('01:05:30');
    const layout = calculateFlipDurationLayout('01:05:30', 400, height);
    expect(layout.cardHeight).toBeCloseTo(height);
    expect(3 * layout.cardHeight + 2 * layout.separatorWidth).toBeCloseTo(400);
    expect(calculateFlipDurationLayout('25', 300, 90).cardHeight).toBeCloseTo(90);
    expect(calculateFlipDurationLayout('25', 80, 90).cardHeight).toBeCloseTo(80);
  });
});

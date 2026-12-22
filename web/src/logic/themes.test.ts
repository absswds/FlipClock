import { describe, expect, it } from 'vitest';
import { t } from './i18n';
import { ClassicBlack, PureBlack } from './themes';

describe('theme labels', () => {
  it('names the themes in the chosen language', () => {
    expect(t('zh', ClassicBlack.id)).toBe('经典黑');
    expect(t('ja', PureBlack.id)).toBe('ピュアブラック');
    expect(t('fr', ClassicBlack.id)).toBe('Noir classique');
  });
});

/** Cards are flat; the seam across them is a gap that shows the background. */
export interface ClockTheme {
  id: string;
  displayName: string;
  displayNameEn: string;
  displayNameJa: string;
  background: string;
  card: string;
  digit: string;
  date: string;
  signature: string;
  accent: string;
  /** Around a preview of the theme, where the backdrop may be the same colour. */
  outline: string;
}

export const PaperDesk: ClockTheme = {
  id: 'paper_desk',
  displayName: 'Paper Desk',
  displayNameEn: 'Paper Desk',
  displayNameJa: 'Paper Desk',
  background: '#F4ECDF',
  card: '#FFFDF8',
  digit: '#26231F',
  date: '#6F6253',
  signature: '#4A4036',
  accent: '#7B5A35',
  outline: '#D7C9B6',
};

export const ClassicBlack: ClockTheme = {
  id: 'classic_black',
  displayName: '经典黑',
  displayNameEn: 'Classic Black',
  displayNameJa: 'クラシックブラック',
  background: '#000000',
  card: '#1B1B1B',
  digit: '#FFFFFF',
  date: '#FFFFFF',
  signature: '#FFFFFF',
  accent: '#FFFFFF',
  outline: '#3F3F3F',
};

export const PureBlack: ClockTheme = {
  id: 'pure_black',
  displayName: '纯黑夜间',
  displayNameEn: 'Pure Black',
  displayNameJa: 'ピュアブラック',
  background: '#000000',
  card: '#101012',
  digit: '#DADAE0',
  date: '#76767D',
  signature: '#8A8A92',
  accent: '#DADAE0',
  outline: '#25252A',
};

export const allThemes: ClockTheme[] = [
  ClassicBlack,
  PaperDesk,
  PureBlack,
];

export function byId(id: string): ClockTheme {
  return allThemes.find((t) => t.id === id) ?? ClassicBlack;
}

/** Colours for everything around the flip cards. `mark` is the red of a clock's second hand. */
export function toolColors(theme: ClockTheme) {
  const isLight = luminance(theme.background) > 0.5;
  return {
    isLight,
    panel: isLight ? '#F8F3EA' : '#17171A',
    border: isLight ? theme.outline : '#333338',
    textPrimary: isLight ? '#2D241B' : '#F4F4F5',
    textSecondary: theme.id === 'classic_black' ? '#C4C4CA' : theme.date,
    // Dimmer on the night theme, which is meant for a dark room.
    mark: isLight ? '#CF3A22' : theme.id === 'pure_black' ? '#C2452F' : '#FF5A3C',
    navBackground: isLight ? 'rgba(255,252,246,0.86)' : 'rgba(24,24,27,0.86)',
  };
}

function luminance(hex: string): number {
  const [r, g, b] = [1, 3, 5].map((i) => {
    const c = parseInt(hex.slice(i, i + 2), 16) / 255;
    return c <= 0.04045 ? c / 12.92 : ((c + 0.055) / 1.055) ** 2.4;
  });
  return 0.2126 * r + 0.7152 * g + 0.0722 * b;
}

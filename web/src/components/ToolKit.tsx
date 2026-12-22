import type { ReactNode } from 'react';

// Shared building blocks for the timer / stopwatch / countdown / focus pages.
// Mirrors ToolSurface, ControlRow, PrimaryControl and SecondaryIcon in ProductivityScreens.kt.
// Colours come from the CSS variables that App sets from toolColors().

export function ToolPage({ children }: { children: ReactNode }) {
  return (
    <div className="page-panel tool-page">
      <div className="tool-column">{children}</div>
    </div>
  );
}

const icons = {
  play: 'M8 5v14l11-7z',
  pause: 'M6 19h4V5H6v14zm8-14v14h4V5h-4z',
  reset: 'M17.65 6.35A7.96 7.96 0 0 0 12 4a8 8 0 1 0 7.73 10h-2.08A6 6 0 1 1 12 6c1.66 0 3.14.69 4.22 1.78L13 11h7V4l-2.35 2.35z',
  skip: 'M6 18l8.5-6L6 6v12zM16 6v12h2V6h-2z',
  flag: 'M14.4 6 14 4H5v17h2v-7h5.6l.4 2h7V6z',
  close: 'M19 6.41 17.59 5 12 10.59 6.41 5 5 6.41 10.59 12 5 17.59 6.41 19 12 13.41 17.59 19 19 17.59 13.41 12z',
  add: 'M19 13h-6v6h-2v-6H5v-2h6V5h2v6h6v2z',
  back: 'M20 11H7.83l5.59-5.59L12 4l-8 8 8 8 1.41-1.41L7.83 13H20v-2z',
} as const;

export type IconName = keyof typeof icons;

export function Icon({ name, size = 22 }: { name: IconName; size?: number }) {
  return (
    <svg width={size} height={size} viewBox="0 0 24 24" fill="currentColor" aria-hidden="true">
      <path d={icons[name]} />
    </svg>
  );
}

export function PrimaryButton({ icon, children, onClick, disabled }: {
  icon: IconName; children: ReactNode; onClick: () => void; disabled?: boolean;
}) {
  return (
    <button type="button" className="tool-primary" onClick={onClick} disabled={disabled}>
      <Icon name={icon} />
      {children}
    </button>
  );
}

export function IconButton({ icon, label, onClick, disabled }: {
  icon: IconName; label: string; onClick: () => void; disabled?: boolean;
}) {
  return (
    <button type="button" className="tool-icon-button" onClick={onClick} disabled={disabled} aria-label={label} title={label}>
      <Icon name={icon} />
    </button>
  );
}

export function Chip({ selected = false, onClick, children }: {
  selected?: boolean; onClick: () => void; children: ReactNode;
}) {
  return (
    <button type="button" className="tool-chip" aria-pressed={selected} onClick={onClick}>
      {children}
    </button>
  );
}

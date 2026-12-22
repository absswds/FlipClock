import type { CSSProperties, ReactNode } from 'react';
import type { ClockTheme } from '../logic/themes';
import { flipAspectRatio } from '../logic/formatDuration';
import FlipDurationDisplay from './FlipDurationDisplay';

// Shared building blocks for the timer / stopwatch / countdown / focus pages.
// Colours come from the CSS variables that App sets.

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

/** Flip cards in a box of exactly their shape. Children go below and share the cards' edges. */
export function FlipStage({ text, theme, renderGroup, children }: {
  text: string; theme: ClockTheme; renderGroup?: (card: ReactNode, groupIndex: number) => ReactNode; children?: ReactNode;
}) {
  const ratio = flipAspectRatio(text, theme.id === 'paper_desk');
  return (
    <div className="flip-stage" style={{ '--ratio': ratio } as CSSProperties}>
      <div className="flip-box">
        <FlipDurationDisplay text={text} theme={theme} renderGroup={renderGroup} />
      </div>
      {children}
    </div>
  );
}

const TICKS = 60;

interface TickRulerProps {
  /** Position of the red hand, 0 to 1. */
  value: number;
  labels?: { at: number; text: string }[];
  /** Extra notches, 0 to 1. */
  notches?: number[];
  /** Makes the hand draggable, over a range of 0 to 60. */
  input?: { label: string; value: number; valueText: string; step: number; min: number; onChange: (value: number) => void };
}

/** The scale of a kitchen timer, laid flat: sixty ticks and a red hand. */
export function TickRuler({ value, labels = [], notches = [], input }: TickRulerProps) {
  const at = Math.min(1, Math.max(0, value));
  return (
    <div className="ruler" dir="ltr" data-editable={input !== undefined}>
      <div className="ruler-scale" aria-hidden="true">
        {Array.from({ length: TICKS + 1 }, (_, i) => (
          <i key={i} className={i % 5 === 0 ? 'major' : undefined} data-on={i / TICKS <= at + 1e-9} />
        ))}
        {notches.map((n, i) => <u key={i} style={{ left: `${n * 100}%` }} />)}
        <b style={{ left: `${at * 100}%` }} />
      </div>
      <div className="ruler-labels" aria-hidden="true">
        {labels.map(({ at: x, text }) => <span key={x} style={{ left: `${x * 100}%` }}>{text}</span>)}
      </div>
      {input && (
        <input
          type="range"
          min={0}
          max={TICKS}
          step={input.step}
          value={input.value}
          aria-label={input.label}
          aria-valuetext={input.valueText}
          onChange={(e) => input.onChange(Math.max(input.min, Number(e.target.value)))}
        />
      )}
    </div>
  );
}

interface SideAction { label: string; onClick: () => void; disabled?: boolean }

/** One round button in the middle, quiet words on either side. */
export function Controls({ icon, label, onClick, disabled, left, right }: SideAction & {
  icon: IconName; left?: SideAction; right?: SideAction;
}) {
  const side = (action?: SideAction) => action
    ? <button type="button" className="tool-side" onClick={action.onClick} disabled={action.disabled}>{action.label}</button>
    : <span />;
  return (
    <div className="tool-controls">
      {side(left)}
      <button type="button" className="tool-main" onClick={onClick} disabled={disabled} aria-label={label} title={label}>
        <Icon name={icon} size={34} />
      </button>
      {side(right)}
    </div>
  );
}

export function PrimaryButton({ icon, children, onClick, type = 'button' }: {
  icon: IconName; children: ReactNode; onClick?: () => void; type?: 'button' | 'submit';
}) {
  return (
    <button type={type} className="tool-primary" onClick={onClick}>
      <Icon name={icon} size={18} />
      {children}
    </button>
  );
}

/** A few options in one track. */
export function Segmented<T extends string>({ label, options, value, onChange }: {
  label: string; options: { value: T; label: string }[]; value: T; onChange: (value: T) => void;
}) {
  return (
    <div className="segmented" role="group" aria-label={label}>
      {options.map((option) => (
        <button key={option.value} type="button" aria-pressed={option.value === value} onClick={() => onChange(option.value)}>
          {option.label}
        </button>
      ))}
    </div>
  );
}

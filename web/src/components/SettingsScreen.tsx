import { allThemes } from '../logic/themes';
import type { ClockTheme } from '../logic/themes';
import type { UserSettings, TimeFormat } from '../logic/buildState';
import { resolveTimezone } from '../hooks/useSettings';
import type { Lang } from '../logic/i18n';
import { t, supportedLangs, resolveLang } from '../logic/i18n';
import { Icon, Segmented } from './ToolKit';

interface SettingsScreenProps {
  settings: UserSettings;
  onClose: () => void;
  onSetTimeFormat: (f: TimeFormat) => void;
  onSetShowSeconds: (v: boolean) => void;
  onSetShowSignature: (v: boolean) => void;
  onSetSignature: (v: string) => void;
  onSetThemeId: (v: string) => void;
  onSetLanguage: (v: string) => void;
  onSetTimezone: (v: string) => void;
  onSetDateFontSize: (v: number) => void;
  onSetSignatureFontSize: (v: number) => void;
}

export default function SettingsScreen({
  settings,
  onClose,
  onSetTimeFormat,
  onSetShowSeconds,
  onSetShowSignature,
  onSetSignature,
  onSetThemeId,
  onSetLanguage,
  onSetTimezone,
  onSetDateFontSize,
  onSetSignatureFontSize,
}: SettingsScreenProps) {
  const lang: Lang = resolveLang(settings.language);
  const zones = getTimezoneOptions();
  // Keep a saved zone selectable even if this browser doesn't list it.
  const timezones = settings.timezone === 'auto' || zones.includes(settings.timezone) ? zones : [settings.timezone, ...zones];

  const themeDisplayName = (theme: ClockTheme): string => {
    if (lang === 'zh') return theme.displayName;
    if (lang === 'ja') return theme.displayNameJa;
    return theme.displayNameEn;
  };

  return (
    <div className="page-panel tool-page">
      <div className="tool-column settings-column">
        <header className="settings-header">
          <button type="button" className="settings-header-button" onClick={onClose} aria-label={t(lang, 'close')} title={t(lang, 'close')}>
            <Icon name="back" size={24} />
          </button>
          <h1>{t(lang, 'settings')}</h1>
          <a
            className="settings-header-button"
            href="https://github.com/absswds/FlipClock"
            target="_blank"
            rel="noopener noreferrer"
            aria-label="GitHub"
            title="GitHub"
          >
        <svg width="24" height="24" viewBox="0 0 19 19" fill="currentColor">
          <path fillRule="evenodd" d="M9.356 1.85C5.05 1.85 1.57 5.356 1.57 9.694a7.84 7.84 0 0 0 5.324 7.44c.387.079.528-.168.528-.376 0-.182-.013-.805-.013-1.454-2.165.467-2.616-.935-2.616-.935-.349-.91-.864-1.143-.864-1.143-.71-.48.051-.48.051-.48.787.051 1.2.805 1.2.805.695 1.194 1.817.857 2.268.649.064-.507.27-.857.49-1.052-1.728-.182-3.545-.857-3.545-3.87 0-.857.31-1.558.8-2.104-.078-.195-.349-1 .077-2.078 0 0 .657-.208 2.14.805a7.5 7.5 0 0 1 1.946-.26c.657 0 1.328.092 1.946.26 1.483-1.013 2.14-.805 2.14-.805.426 1.078.155 1.883.078 2.078.502.546.799 1.247.799 2.104 0 3.013-1.818 3.675-3.558 3.87.284.247.528.714.528 1.454 0 1.052-.012 1.896-.012 2.156 0 .208.142.455.528.377a7.84 7.84 0 0 0 5.324-7.441c.013-4.338-3.48-7.844-7.773-7.844" clipRule="evenodd" />
        </svg>
          </a>
        </header>

        <section className="settings-themes" aria-label={t(lang, 'theme')}>
          {allThemes.map((theme) => (
            <ThemeSwatch
              key={theme.id}
              theme={theme}
              selected={settings.themeId === theme.id}
              label={themeDisplayName(theme)}
              onClick={() => onSetThemeId(theme.id)}
            />
          ))}
        </section>

        <section className="settings-group">
          <div className="settings-row">
            {t(lang, 'timeFormat')}
            <Segmented
              label={t(lang, 'timeFormat')}
              value={settings.timeFormat}
              onChange={onSetTimeFormat}
              options={[{ value: 'H24', label: t(lang, 'h24') }, { value: 'H12', label: t(lang, 'h12') }]}
            />
          </div>
          <SwitchRow label={t(lang, 'showSeconds')} checked={settings.showSeconds} onChange={onSetShowSeconds} />
          <RangeField label={t(lang, 'dateFontSize')} value={settings.dateFontSize} min={14} max={40} onChange={onSetDateFontSize} />
        </section>

        <section className="settings-group">
          <SwitchRow label={t(lang, 'showSignature')} checked={settings.showSignature} onChange={onSetShowSignature} />
          <label className="settings-row">
            {t(lang, 'signature')}
            <input
              type="text"
              value={settings.signature}
              onChange={(e) => onSetSignature(e.target.value)}
              placeholder={t(lang, 'signaturePlaceholder')}
            />
          </label>
          <RangeField label={t(lang, 'signatureFontSize')} value={settings.signatureFontSize} min={10} max={28} onChange={onSetSignatureFontSize} />
        </section>

        <section className="settings-group">
          <label className="settings-row">
            {t(lang, 'language')}
            <select value={settings.language} onChange={(e) => onSetLanguage(e.target.value)}>
              <option value="auto">Auto</option>
              {supportedLangs.map((l) => <option key={l.id} value={l.id}>{l.native}</option>)}
            </select>
          </label>
          <label className="settings-row">
            {t(lang, 'timezone')}
            <select
              aria-label="Timezone"
              value={settings.timezone}
              onChange={(e) => onSetTimezone(e.target.value)}
            >
              <option value="auto">Auto ({resolveTimezone({ ...settings, timezone: 'auto' })})</option>
              {timezones.map((zone) => <option key={zone} value={zone}>{zone}</option>)}
            </select>
          </label>
        </section>
      </div>
    </div>
  );
}

function SwitchRow({ label, checked, onChange }: { label: string; checked: boolean; onChange: (v: boolean) => void }) {
  return (
    <label className="settings-row settings-switch">
      {label}
      <input type="checkbox" role="switch" checked={checked} onChange={(e) => onChange(e.target.checked)} />
    </label>
  );
}

function RangeField({ label, value, min, max, onChange }: {
  label: string; value: number; min: number; max: number; onChange: (v: number) => void;
}) {
  return (
    <label className="settings-row settings-range">
      <span>{label}</span>
      <span>{value}px</span>
      <input
        aria-label={label}
        type="range"
        min={min}
        max={max}
        value={value}
        onChange={(e) => onChange(Number(e.target.value))}
      />
    </label>
  );
}

/** A tiny flip clock in the theme's own colours. */
function ThemeSwatch({ theme, selected, label, onClick }: {
  theme: ClockTheme; selected: boolean; label: string; onClick: () => void;
}) {
  return (
    <div className="theme-swatch">
      <button
        type="button"
        aria-label={label}
        aria-pressed={selected}
        onClick={onClick}
        style={{ background: theme.background, color: theme.digit, borderColor: theme.cardEdge }}
      >
        {['10', '08'].map((digits) => (
          <span key={digits} style={{ background: `linear-gradient(180deg, ${theme.cardTop}, ${theme.cardBottom})`, borderColor: theme.cardEdge }}>
            {digits}
            <i style={{ background: theme.id === 'classic_black' ? theme.background : theme.hinge }} />
          </span>
        ))}
      </button>
      <span aria-hidden="true">{label}</span>
    </div>
  );
}

const fallbackTimezones = [
  'UTC',
  'Asia/Hong_Kong',
  'Asia/Shanghai',
  'Asia/Tokyo',
  'Asia/Seoul',
  'Asia/Singapore',
  'Europe/London',
  'Europe/Paris',
  'Europe/Berlin',
  'America/New_York',
  'America/Chicago',
  'America/Denver',
  'America/Los_Angeles',
  'America/Toronto',
  'Australia/Sydney',
];

function getTimezoneOptions(): string[] {
  const intl = Intl as typeof Intl & {
    supportedValuesOf?: (key: string) => string[];
  };
  const supported = typeof intl.supportedValuesOf === 'function'
    ? intl.supportedValuesOf('timeZone')
    : [];
  return supported.length > 0 ? supported : fallbackTimezones;
}

import { useCallback, useState, useEffect, useRef, type CSSProperties, type FormEvent } from 'react';
import type { ClockTheme } from '../logic/themes';
import type { CountdownTarget, CountdownRemaining } from '../logic/productivityModels';
import type { Lang, TextKey } from '../logic/i18n';
import { dayUnit, t } from '../logic/i18n';
import { computeCountdownRemaining, formatDuration } from '../logic/formatDuration';
import { alertComplete } from '../logic/notify';
import { FlipStage, Icon, PrimaryButton, ToolPage } from './ToolKit';

interface CountdownScreenProps {
  theme: ClockTheme;
  /** null when every target has been deleted. */
  target: CountdownTarget | null;
  remaining: CountdownRemaining | null;
  now: number;
  targets: CountdownTarget[];
  onSetTarget: (t: CountdownTarget) => void;
  onDeleteTarget: (id: string) => void;
  onRestorePresets: () => void;
  lang: Lang;
}

export default function CountdownScreen({
  theme, target, remaining, now, targets, onSetTarget, onDeleteTarget, onRestorePresets, lang,
}: CountdownScreenProps) {
  const [showCreate, setShowCreate] = useState(false);
  const [toDelete, setToDelete] = useState<CountdownTarget | null>(null);

  const titleFor = useCallback(
    (item: CountdownTarget) => item.isPreset ? t(lang, item.id as TextKey) : item.title,
    [lang],
  );

  // Alert when the countdown on screen hits zero, not when switching to one that already has.
  const isDone = remaining !== null && !remaining.isFuture;
  const last = useRef({ id: target?.id, isDone });
  useEffect(() => {
    if (target && isDone && last.current.id === target.id && !last.current.isDone) {
      alertComplete(titleFor(target), '');
    }
    last.current = { id: target?.id, isDone };
  }, [isDone, target, titleFor]);

  const time = remaining && formatDuration((remaining.hours * 3600 + remaining.minutes * 60 + remaining.seconds) * 1000);

  return (
    <ToolPage>
      {/* The column is as wide as its cards, so the list stays close to them. */}
      <div className="countdown" style={{ '--day-digits': String(remaining?.days ?? 0).length } as CSSProperties}>
        {target && remaining && time ? (
          <div className="countdown-hero">
            <header>
              <h1>{titleFor(target)}</h1>
              <time dateTime={target.date}>{formatDate(target.date, lang)}</time>
            </header>
            {/* On the last day the hours take over from the big day cards. */}
            {remaining.days > 0 && (
              <div className="countdown-days">
                <FlipStage text={String(remaining.days)} theme={theme} />
                <span>{dayUnit(lang, remaining.days)}</span>
              </div>
            )}
            <div className="countdown-time" data-last-day={remaining.days === 0}>
              <FlipStage text={time} theme={theme} />
            </div>
          </div>
        ) : (
          <div className="tool-empty">
            <h1>{t(lang, 'noTarget')}</h1>
            <PrimaryButton icon="reset" onClick={onRestorePresets}>{t(lang, 'restorePresets')}</PrimaryButton>
          </div>
        )}

        <div className="countdown-list">
          {targets.length > 0 && (
            <ul>
              {targets.map((item) => {
                const { days } = computeCountdownRemaining(item.date, now);
                return (
                  <li key={item.id} data-selected={item.id === target?.id}>
                    <button type="button" className="countdown-item" aria-pressed={item.id === target?.id} onClick={() => onSetTarget(item)}>
                      <span>{titleFor(item)}</span>
                      <span className="countdown-item-days"><strong>{days}</strong> {dayUnit(lang, days)}</span>
                    </button>
                    <button
                      type="button"
                      className="countdown-delete"
                      aria-label={`${t(lang, 'deleteWord')} ${titleFor(item)}`}
                      onClick={() => setToDelete(item)}
                    >
                      <Icon name="close" size={16} />
                    </button>
                  </li>
                );
              })}
            </ul>
          )}
          {showCreate ? (
            <CreatePanel
              lang={lang}
              onCancel={() => setShowCreate(false)}
              onAdd={(title, date) => {
                onSetTarget({ id: `custom-${Date.now()}`, title, date, isPreset: false });
                setShowCreate(false);
              }}
            />
          ) : (
            <button type="button" className="countdown-add" onClick={() => setShowCreate(true)}>
              <Icon name="add" size={20} />
              {t(lang, 'customDate')}
            </button>
          )}
        </div>
      </div>

      {toDelete && (
        <DeleteDialog
          lang={lang}
          title={titleFor(toDelete)}
          onCancel={() => setToDelete(null)}
          onConfirm={() => {
            onDeleteTarget(toDelete.id);
            setToDelete(null);
          }}
        />
      )}
    </ToolPage>
  );
}

function DeleteDialog({ lang, title, onCancel, onConfirm }: {
  lang: Lang; title: string; onCancel: () => void; onConfirm: () => void;
}) {
  const ref = useRef<HTMLDialogElement>(null);
  useEffect(() => ref.current?.showModal(), []);

  return (
    <dialog
      ref={ref}
      className="tool-dialog"
      onClose={onCancel}
      onClick={(e) => { if (e.target === e.currentTarget) onCancel(); }}
    >
      <div>
        <h2>{t(lang, 'deleteConfirm')}</h2>
        <p>{title}</p>
        <footer>
          <button type="button" className="tool-text-button" onClick={onCancel}>{t(lang, 'cancel')}</button>
          <button type="button" className="tool-text-button danger" onClick={onConfirm}>{t(lang, 'deleteWord')}</button>
        </footer>
      </div>
    </dialog>
  );
}

function CreatePanel({ lang, onAdd, onCancel }: {
  lang: Lang; onAdd: (title: string, date: string) => void; onCancel: () => void;
}) {
  const [title, setTitle] = useState('');
  const [date, setDate] = useState('');

  const submit = (e: FormEvent) => {
    e.preventDefault();
    if (title.trim() && date) onAdd(title.trim(), date);
  };

  return (
    <form className="tool-create" onSubmit={submit}>
      <label>
        {t(lang, 'titleLabel')}
        <input type="text" required autoFocus value={title} onChange={(e) => setTitle(e.target.value)} />
      </label>
      <label>
        {t(lang, 'dateLabel')}
        <input type="date" required value={date} onChange={(e) => setDate(e.target.value)} />
      </label>
      <footer>
        <button type="button" className="tool-text-button" onClick={onCancel}>{t(lang, 'cancel')}</button>
        <PrimaryButton type="submit" icon="add">{t(lang, 'add')}</PrimaryButton>
      </footer>
    </form>
  );
}

function formatDate(iso: string, lang: Lang): string {
  const date = new Date(`${iso}T00:00:00`);
  return Number.isNaN(date.getTime()) ? iso : date.toLocaleDateString(lang, { dateStyle: 'long' });
}

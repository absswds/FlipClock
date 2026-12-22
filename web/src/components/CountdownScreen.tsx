import { useCallback, useState, useEffect, useRef, type FormEvent } from 'react';
import type { ClockTheme } from '../logic/themes';
import type { CountdownTarget, CountdownRemaining } from '../logic/productivityModels';
import type { Lang, TextKey } from '../logic/i18n';
import { t } from '../logic/i18n';
import { formatDuration } from '../logic/formatDuration';
import { alertComplete } from '../logic/notify';
import FlipDurationDisplay from './FlipDurationDisplay';
import { Chip, Icon, PrimaryButton, ToolPage } from './ToolKit';

interface CountdownScreenProps {
  theme: ClockTheme;
  /** null when every target has been deleted. */
  target: CountdownTarget | null;
  remaining: CountdownRemaining | null;
  targets: CountdownTarget[];
  onSetTarget: (t: CountdownTarget) => void;
  onDeleteTarget: (id: string) => void;
  onRestorePresets: () => void;
  lang: Lang;
}

export default function CountdownScreen({
  theme, target, remaining, targets, onSetTarget, onDeleteTarget, onRestorePresets, lang,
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

  return (
    <ToolPage>
      {target && remaining ? (
        <div className="countdown-stage">
          <div className="countdown-heading">
            <header className="tool-header">
              <h1>{titleFor(target)}</h1>
              <time dateTime={target.date}>{formatDate(target.date, lang)}</time>
            </header>
            <div className="countdown-days">
              <strong style={{ color: theme.digit }}>{remaining.days}</strong>
              <span>{t(lang, 'days')}</span>
            </div>
          </div>
          <div className="tool-stage">
            <FlipDurationDisplay
              text={formatDuration((remaining.hours * 3600 + remaining.minutes * 60 + remaining.seconds) * 1000)}
              theme={theme}
            />
          </div>
        </div>
      ) : (
        <div className="tool-empty">
          <h1>{t(lang, 'noTarget')}</h1>
          <PrimaryButton icon="reset" onClick={onRestorePresets}>{t(lang, 'restorePresets')}</PrimaryButton>
        </div>
      )}

      <div className="tool-chips">
        {targets.map((item) => (
          <span key={item.id} className="tool-chip-group" data-selected={item.id === target?.id}>
            <Chip selected={item.id === target?.id} onClick={() => onSetTarget(item)}>{titleFor(item)}</Chip>
            <button
              type="button"
              className="tool-chip-delete"
              aria-label={`${t(lang, 'deleteWord')} ${titleFor(item)}`}
              onClick={() => setToDelete(item)}
            >
              <Icon name="close" size={14} />
            </button>
          </span>
        ))}
        <button
          type="button"
          className="tool-chip tool-chip-add"
          aria-expanded={showCreate}
          onClick={() => setShowCreate((v) => !v)}
        >
          <Icon name="add" size={16} />
          {t(lang, 'customDate')}
        </button>
      </div>

      {showCreate && (
        <CreatePanel
          lang={lang}
          onAdd={(title, date) => {
            onSetTarget({ id: `custom-${Date.now()}`, title, date, isPreset: false });
            setShowCreate(false);
          }}
        />
      )}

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
      className="tool-panel tool-dialog"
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

function CreatePanel({ lang, onAdd }: { lang: Lang; onAdd: (title: string, date: string) => void }) {
  const [title, setTitle] = useState('');
  const [date, setDate] = useState('');

  const submit = (e: FormEvent) => {
    e.preventDefault();
    if (title.trim() && date) onAdd(title.trim(), date);
  };

  return (
    <form className="tool-panel tool-create" onSubmit={submit}>
      <label>
        {t(lang, 'titleLabel')}
        <input type="text" required value={title} onChange={(e) => setTitle(e.target.value)} />
      </label>
      <label>
        {t(lang, 'dateLabel')}
        <input type="date" required value={date} onChange={(e) => setDate(e.target.value)} />
      </label>
      <button type="submit" className="tool-primary">
        <Icon name="add" />
        {t(lang, 'add')}
      </button>
    </form>
  );
}

function formatDate(iso: string, lang: Lang): string {
  const date = new Date(`${iso}T00:00:00`);
  return Number.isNaN(date.getTime()) ? iso : date.toLocaleDateString(lang, { dateStyle: 'long' });
}

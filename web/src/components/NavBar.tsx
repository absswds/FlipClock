import { useState, useRef, useEffect, useCallback, useMemo } from 'react';
import type { Page } from '../logic/page';
import type { Lang } from '../logic/i18n';
import { t } from '../logic/i18n';

interface NavBarProps {
  current: Page;
  onNavigate: (page: Page) => void;
  accent: string;
  autoHide?: boolean;
  lang: Lang;
}

const pageKeys = ['clock', 'timer', 'stopwatch', 'countdown', 'focus', 'settings'] as const;

export default function NavBar({
  current,
  onNavigate,
  accent,
  autoHide = false,
  lang,
}: NavBarProps) {
  const [visible, setVisible] = useState(!autoHide);

  const items = useMemo(
    () => pageKeys.map((k) => ({ page: k as Page, label: t(lang, k) })),
    [lang],
  );

  const idleRef = useRef<ReturnType<typeof setTimeout> | null>(null);
  const hoveringRef = useRef(false);
  const wasHiddenRef = useRef(!autoHide);

  // Track visibility in a ref so show() can tell if navbar was hidden
  useEffect(() => {
    wasHiddenRef.current = !visible;
  }, [visible]);

  // Reset on page switch
  useEffect(() => {
    setVisible(!autoHide);
  }, [autoHide, current]);

  const startIdle = useCallback(() => {
    if (idleRef.current) clearTimeout(idleRef.current);
    if (!autoHide) return;
    idleRef.current = setTimeout(() => {
      if (!hoveringRef.current) setVisible(false);
    }, 1000);
  }, [autoHide]);

  const show = useCallback(() => {
    if (idleRef.current) clearTimeout(idleRef.current);
    // When navbar was hidden, block buttons for 400ms so the touch
    // that triggered show() cannot click-through to a button.
    if (wasHiddenRef.current) {
      buttonsBlockedRef.current = true;
      setTimeout(() => {
        buttonsBlockedRef.current = false;
      }, 400);
    }
    setVisible(true);
  }, []);

  // Mouse-idle: any movement shows navbar, 1s stillness hides it
  useEffect(() => {
    if (!autoHide) return;

    const onMove = () => {
      show();
      startIdle();
    };

    const onTouch = () => {
      show();
      if (idleRef.current) clearTimeout(idleRef.current);
      idleRef.current = setTimeout(() => {
        if (!hoveringRef.current) setVisible(false);
      }, 2000);
    };

    document.addEventListener('mousemove', onMove, { passive: true });
    document.addEventListener('touchstart', onTouch, { passive: true });

    startIdle();

    return () => {
      document.removeEventListener('mousemove', onMove);
      document.removeEventListener('touchstart', onTouch);
      if (idleRef.current) clearTimeout(idleRef.current);
    };
  }, [autoHide, show, startIdle]);

  const onBarEnter = useCallback(() => {
    hoveringRef.current = true;
    if (idleRef.current) clearTimeout(idleRef.current);
    setVisible(true);
  }, []);

  const onBarLeave = useCallback(() => {
    hoveringRef.current = false;
    startIdle();
  }, [startIdle]);

  useEffect(() => {
    return () => {
      if (idleRef.current) clearTimeout(idleRef.current);
    };
  }, []);

  // --- Button gate: prevents the touch that REVEALS the navbar from
  //     also accidentally clicking a button that just appeared. ---
  const buttonsBlockedRef = useRef(false);

  const handleNavClick = useCallback(
    (page: Page) => {
      if (buttonsBlockedRef.current) return;
      if (idleRef.current) clearTimeout(idleRef.current);
      onNavigate(page);
    },
    [onNavigate],
  );


  const hidden = autoHide && !visible;

  // With long labels the bar scrolls sideways on phones; keep the current page in view.
  const barRef = useRef<HTMLElement>(null);
  useEffect(() => {
    barRef.current?.querySelector('[aria-current]')?.scrollIntoView?.({ inline: 'center', block: 'nearest' });
  }, [current, lang]);

  // Floating pill, same as AppModeBar in FlipClockApp.kt.
  const bar = (
    <nav
      ref={barRef}
      className="nav-bar"
      data-hidden={hidden}
      onMouseEnter={autoHide ? onBarEnter : undefined}
      onMouseLeave={autoHide ? onBarLeave : undefined}
    >
      {items.map(({ page, label }) => (
        <button
          key={page}
          type="button"
          className="nav-button"
          aria-current={current === page ? 'page' : undefined}
          tabIndex={hidden ? -1 : undefined}
          onClick={() => handleNavClick(page)}
        >
          {label}
        </button>
      ))}
    </nav>
  );

  return (
    <>
      {bar}
      {hidden && (
        <div
          onClick={show}
          style={{
            position: 'fixed',
            bottom: `max(4px, calc(env(safe-area-inset-bottom) + 2px))`,
            left: '50%',
            transform: 'translateX(-50%)',
            padding: '16px 32px',
            zIndex: 101,
            cursor: 'pointer',
          }}
        >
          <div
            style={{
              width: 72,
              height: 6,
              borderRadius: 999,
              background: `${accent}DD`,
              boxShadow: `0 0 12px ${accent}66`,
            }}
          />
        </div>
      )}
    </>
  );
}

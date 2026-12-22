export type Lang = 'zh' | 'en' | 'ja' | 'ko' | 'fr' | 'de' | 'es' | 'pt' | 'ru' | 'ar';

export const supportedLangs: { id: Lang; label: string; native: string }[] = [
  { id: 'zh', label: '中文', native: '中文' },
  { id: 'en', label: 'English', native: 'English' },
  { id: 'ja', label: '日本語', native: '日本語' },
  { id: 'ko', label: '한국어', native: '한국어' },
  { id: 'fr', label: 'Français', native: 'Français' },
  { id: 'de', label: 'Deutsch', native: 'Deutsch' },
  { id: 'es', label: 'Español', native: 'Español' },
  { id: 'pt', label: 'Português', native: 'Português' },
  { id: 'ru', label: 'Русский', native: 'Русский' },
  { id: 'ar', label: 'العربية', native: 'العربية' },
];

export function resolveLang(settingsLang: string): Lang {
  if (settingsLang !== 'auto') {
    const found = supportedLangs.find((l) => l.id === settingsLang);
    if (found) return found.id;
  }
  const nav = navigator.language.slice(0, 2).toLowerCase();
  const match = supportedLangs.find((l) => l.id === nav);
  return match?.id ?? 'en';
}

export const weekdays: Record<Lang, string[]> = {
  zh: ['星期日', '星期一', '星期二', '星期三', '星期四', '星期五', '星期六'],
  en: ['Sunday', 'Monday', 'Tuesday', 'Wednesday', 'Thursday', 'Friday', 'Saturday'],
  ja: ['日曜日', '月曜日', '火曜日', '水曜日', '木曜日', '金曜日', '土曜日'],
  ko: ['일요일', '월요일', '화요일', '수요일', '목요일', '금요일', '토요일'],
  fr: ['dimanche', 'lundi', 'mardi', 'mercredi', 'jeudi', 'vendredi', 'samedi'],
  de: ['Sonntag', 'Montag', 'Dienstag', 'Mittwoch', 'Donnerstag', 'Freitag', 'Samstag'],
  es: ['domingo', 'lunes', 'martes', 'miércoles', 'jueves', 'viernes', 'sábado'],
  pt: ['domingo', 'segunda', 'terça', 'quarta', 'quinta', 'sexta', 'sábado'],
  ru: ['воскресенье', 'понедельник', 'вторник', 'среда', 'четверг', 'пятница', 'суббота'],
  ar: ['الأحد', 'الاثنين', 'الثلاثاء', 'الأربعاء', 'الخميس', 'الجمعة', 'السبت'],
};

// UI text translations
export type ThemeId = 'classic_black' | 'paper_desk' | 'pure_black';

export type TextKey = 'clock' | 'timer' | 'stopwatch' | 'countdown' | 'focus' | 'settings'
  | 'start' | 'pause' | 'reset' | 'lap' | 'back'
  | 'theme' | ThemeId | 'timeFormat' | 'h24' | 'h12' | 'showSeconds' | 'showSignature' | 'signature'
  | 'signaturePlaceholder' | 'defaultSignature' | 'fontSize' | 'dateFontSize' | 'signatureFontSize'
  | 'language' | 'timezone' | 'auto' | 'detected' | 'close'
  | 'timerGuide' | 'timerGuideTop' | 'timerGuideBot'
  | 'timeUp' | 'restart'
  | 'focusMode' | 'shortBreak' | 'longBreak' | 'completed' | 'focusDone' | 'breakDone'
  | 'day' | 'customDate' | 'datePlaceholder'
  | 'scrollUp' | 'scrollDown' | 'tapHint'
  | 'newyear' | 'valentine' | 'christmas' | 'nye'
  | 'deleteConfirm' | 'cancel' | 'deleteWord'
  | 'resume' | 'skip' | 'days' | 'noTarget' | 'restorePresets' | 'titleLabel' | 'dateLabel' | 'add';

const ui: Record<Lang, Record<TextKey, string>> = {
  zh: {
    clock: '时钟', timer: '计时', stopwatch: '秒表', countdown: '倒数', focus: '专注', settings: '设置',
    start: '开始', pause: '暂停', reset: '重置', lap: '计圈', back: '返回',
    theme: '主题', timeFormat: '时间格式', h24: '24 小时', h12: '12 小时',
    classic_black: '经典黑', paper_desk: 'Paper Desk', pure_black: '纯黑夜间',
    showSeconds: '显示秒', showSignature: '显示签名', signature: '签名', signaturePlaceholder: '输入自定义签名...', defaultSignature: '翻页时钟',
    fontSize: '字体大小', dateFontSize: '日期字体大小', signatureFontSize: '签名字体大小',
    language: '语言', timezone: '时区', auto: '自动', detected: '检测到', close: '返回',
    timerGuide: '计时器操作指引', timerGuideTop: '点击上半区 +1', timerGuideBot: '点击下半区 −1',
    timeUp: '时间到！', restart: '重新开始',
    focusMode: '专注', shortBreak: '短休息', longBreak: '长休息', completed: '完成',
    focusDone: '专注完成！休息一下', breakDone: '休息结束，继续专注！',
    day: '天', customDate: '自定义', datePlaceholder: '选择日期...',
    scrollUp: '滚轮上滚 +1', scrollDown: '滚轮下滚 −1', tapHint: '轻触切换',
    deleteConfirm: '确认删除', cancel: '取消', deleteWord: '删除',
    newyear: '元旦', valentine: '情人节', christmas: '圣诞节', nye: '跨年夜',
    resume: '继续', skip: '跳过', days: '天', noTarget: '未选择目标', restorePresets: '恢复预设', titleLabel: '标题', dateLabel: '日期', add: '添加',
  },
  en: {
    clock: 'Clock', timer: 'Timer', stopwatch: 'Stopwatch', countdown: 'Countdown', focus: 'Focus', settings: 'Settings',
    start: 'Start', pause: 'Pause', reset: 'Reset', lap: 'Lap', back: 'Back',
    theme: 'Theme', timeFormat: 'Time Format', h24: '24-Hour', h12: '12-Hour',
    classic_black: 'Classic Black', paper_desk: 'Paper Desk', pure_black: 'Pure Black',
    showSeconds: 'Show Seconds', showSignature: 'Show Signature', signature: 'Signature', signaturePlaceholder: 'Enter signature...', defaultSignature: 'Flip Clock',
    fontSize: 'Font Size', dateFontSize: 'Date font size', signatureFontSize: 'Signature font size',
    language: 'Language', timezone: 'Timezone', auto: 'Auto', detected: 'Detected', close: 'Back',
    timerGuide: 'Timer Controls', timerGuideTop: 'Tap top half ＋1', timerGuideBot: 'Tap bottom half −1',
    timeUp: 'Time\'s up!', restart: 'Restart',
    focusMode: 'Focus', shortBreak: 'Short Break', longBreak: 'Long Break', completed: 'Done',
    focusDone: 'Focus done! Take a break', breakDone: 'Break over, back to focus!',
    day: 'd', customDate: 'Custom', datePlaceholder: 'Pick a date...',
    scrollUp: 'Scroll up ＋1', scrollDown: 'Scroll down −1', tapHint: 'Tap to toggle',
    deleteConfirm: 'Confirm Delete', cancel: 'Cancel', deleteWord: 'Delete',
    newyear: "New Year's Day", valentine: "Valentine's Day", christmas: 'Christmas', nye: "New Year's Eve",
    resume: 'Resume', skip: 'Skip', days: 'days', noTarget: 'No target', restorePresets: 'Restore presets', titleLabel: 'Title', dateLabel: 'Date', add: 'Add',
  },
  ja: {
    clock: '時計', timer: 'タイマー', stopwatch: 'ストップウォッチ', countdown: 'カウントダウン', focus: '集中', settings: '設定',
    start: '開始', pause: '一時停止', reset: 'リセット', lap: 'ラップ', back: '戻る',
    theme: 'テーマ', timeFormat: '時刻形式', h24: '24時間', h12: '12時間',
    classic_black: 'クラシックブラック', paper_desk: 'Paper Desk', pure_black: 'ピュアブラック',
    showSeconds: '秒を表示', showSignature: '署名を表示', signature: '署名', signaturePlaceholder: '署名を入力...', defaultSignature: 'フリップ時計',
    fontSize: '文字サイズ', dateFontSize: '日付の文字サイズ', signatureFontSize: '署名の文字サイズ',
    language: '言語', timezone: 'タイムゾーン', auto: '自動', detected: '検出', close: '戻る',
    timerGuide: 'タイマー操作', timerGuideTop: '上半分タップ ＋1', timerGuideBot: '下半分タップ −1',
    timeUp: '時間です！', restart: '最初から',
    focusMode: '集中', shortBreak: '小休憩', longBreak: '長休憩', completed: '完了',
    focusDone: '集中完了！休憩しましょう', breakDone: '休憩終了、集中に戻ろう！',
    day: '日', customDate: 'カスタム', datePlaceholder: '日付を選択...',
    scrollUp: '上スクロール ＋1', scrollDown: '下スクロール −1', tapHint: 'タップ切替',
    deleteConfirm: '削除の確認', cancel: 'キャンセル', deleteWord: '削除',
    newyear: '元旦', valentine: 'バレンタイン', christmas: 'クリスマス', nye: '大晦日',
    resume: '続ける', skip: 'スキップ', days: '日', noTarget: '対象なし', restorePresets: 'プリセットを復元', titleLabel: 'タイトル', dateLabel: '日付', add: '追加',
  },
  ko: {
    clock: '시계', timer: '타이머', stopwatch: '스톱워치', countdown: '카운트다운', focus: '집중', settings: '설정',
    start: '시작', pause: '일시정지', reset: '초기화', lap: '랩', back: '뒤로',
    theme: '테마', timeFormat: '시간 형식', h24: '24시간', h12: '12시간',
    classic_black: '클래식 블랙', paper_desk: 'Paper Desk', pure_black: '퓨어 블랙',
    showSeconds: '초 표시', showSignature: '서명 표시', signature: '서명', signaturePlaceholder: '서명 입력...', defaultSignature: '플립 시계',
    fontSize: '글자 크기', dateFontSize: '날짜 글자 크기', signatureFontSize: '서명 글자 크기',
    language: '언어', timezone: '시간대', auto: '자동', detected: '감지됨', close: '뒤로',
    timerGuide: '타이머 조작', timerGuideTop: '상단 탭 ＋1', timerGuideBot: '하단 탭 −1',
    timeUp: '시간 종료!', restart: '재시작',
    focusMode: '집중', shortBreak: '짧은 휴식', longBreak: '긴 휴식', completed: '완료',
    focusDone: '집중 완료! 휴식하세요', breakDone: '휴식 종료, 다시 집중!',
    day: '일', customDate: '사용자 지정', datePlaceholder: '날짜 선택...',
    scrollUp: '위로 스크롤 ＋1', scrollDown: '아래로 스크롤 −1', tapHint: '탭 전환',
    deleteConfirm: '삭제 확인', cancel: '취소', deleteWord: '삭제',
    newyear: '새해 첫날', valentine: '밸런타인데이', christmas: '크리스마스', nye: '새해 전날',
    resume: '계속', skip: '건너뛰기', days: '일', noTarget: '선택된 목표 없음', restorePresets: '프리셋 복원', titleLabel: '제목', dateLabel: '날짜', add: '추가',
  },
  fr: {
    clock: 'Horloge', timer: 'Minuteur', stopwatch: 'Chrono', countdown: 'Compte à rebours', focus: 'Focus', settings: 'Réglages',
    start: 'Démarrer', pause: 'Pause', reset: 'Réinitialiser', lap: 'Tour', back: 'Retour',
    theme: 'Thème', timeFormat: 'Format', h24: '24h', h12: '12h',
    classic_black: 'Noir classique', paper_desk: 'Paper Desk', pure_black: 'Noir pur',
    showSeconds: 'Secondes', showSignature: 'Afficher signature', signature: 'Signature', signaturePlaceholder: 'Votre signature...', defaultSignature: 'Horloge flip',
    fontSize: 'Taille du texte', dateFontSize: 'Taille date', signatureFontSize: 'Taille signature',
    language: 'Langue', timezone: 'Fuseau', auto: 'Auto', detected: 'Détecté', close: 'Retour',
    timerGuide: 'Contrôles', timerGuideTop: 'Haut ＋1', timerGuideBot: 'Bas −1',
    timeUp: 'Temps écoulé!', restart: 'Relancer',
    focusMode: 'Focus', shortBreak: 'Pause courte', longBreak: 'Pause longue', completed: 'Fini',
    focusDone: 'Focus terminé! Pause', breakDone: 'Pause finie, au travail!',
    day: 'j', customDate: 'Personnalisé', datePlaceholder: 'Choisir une date...',
    scrollUp: 'Défiler haut ＋1', scrollDown: 'Défiler bas −1', tapHint: 'Tapoter',
    deleteConfirm: 'Confirmer la suppression', cancel: 'Annuler', deleteWord: 'Supprimer',
    newyear: 'Nouvel An', valentine: 'Saint-Valentin', christmas: 'Noël', nye: 'Saint-Sylvestre',
    resume: 'Reprendre', skip: 'Passer', days: 'jours', noTarget: 'Aucune cible', restorePresets: 'Rétablir les préréglages', titleLabel: 'Titre', dateLabel: 'Date', add: 'Ajouter',
  },
  de: {
    clock: 'Uhr', timer: 'Timer', stopwatch: 'Stoppuhr', countdown: 'Countdown', focus: 'Fokus', settings: 'Einstellungen',
    start: 'Start', pause: 'Pause', reset: 'Zurücksetzen', lap: 'Runde', back: 'Zurück',
    theme: 'Design', timeFormat: 'Zeitformat', h24: '24h', h12: '12h',
    classic_black: 'Klassisch Schwarz', paper_desk: 'Paper Desk', pure_black: 'Tiefschwarz',
    showSeconds: 'Sekunden', showSignature: 'Signatur anzeigen', signature: 'Signatur', signaturePlaceholder: 'Signatur eingeben...', defaultSignature: 'Flip-Uhr',
    fontSize: 'Schriftgröße', dateFontSize: 'Datum Schriftgröße', signatureFontSize: 'Signatur Schriftgröße',
    language: 'Sprache', timezone: 'Zeitzone', auto: 'Auto', detected: 'Erkannt', close: 'Zurück',
    timerGuide: 'Steuerung', timerGuideTop: 'Oben tippen ＋1', timerGuideBot: 'Unten tippen −1',
    timeUp: 'Zeit abgelaufen!', restart: 'Neustart',
    focusMode: 'Fokus', shortBreak: 'Kurze Pause', longBreak: 'Lange Pause', completed: 'Fertig',
    focusDone: 'Fokus fertig! Pause machen', breakDone: 'Pause vorbei, weiter!',
    day: 'T', customDate: 'Benutzerdefiniert', datePlaceholder: 'Datum wählen...',
    scrollUp: 'Hochscrollen ＋1', scrollDown: 'Runterscrollen −1', tapHint: 'Tippen',
    deleteConfirm: 'Löschen bestätigen', cancel: 'Abbrechen', deleteWord: 'Löschen',
    newyear: 'Neujahr', valentine: 'Valentinstag', christmas: 'Weihnachten', nye: 'Silvester',
    resume: 'Fortsetzen', skip: 'Überspringen', days: 'Tage', noTarget: 'Kein Ziel', restorePresets: 'Vorgaben wiederherstellen', titleLabel: 'Titel', dateLabel: 'Datum', add: 'Hinzufügen',
  },
  es: {
    clock: 'Reloj', timer: 'Temporizador', stopwatch: 'Cronómetro', countdown: 'Cuenta atrás', focus: 'Enfoque', settings: 'Ajustes',
    start: 'Iniciar', pause: 'Pausa', reset: 'Reiniciar', lap: 'Vuelta', back: 'Volver',
    theme: 'Tema', timeFormat: 'Formato', h24: '24h', h12: '12h',
    classic_black: 'Negro clásico', paper_desk: 'Paper Desk', pure_black: 'Negro puro',
    showSeconds: 'Segundos', showSignature: 'Mostrar firma', signature: 'Firma', signaturePlaceholder: 'Tu firma...', defaultSignature: 'Reloj flip',
    fontSize: 'Tamaño de texto', dateFontSize: 'Tamaño de fecha', signatureFontSize: 'Tamaño de firma',
    language: 'Idioma', timezone: 'Zona horaria', auto: 'Auto', detected: 'Detectado', close: 'Volver',
    timerGuide: 'Controles', timerGuideTop: 'Arriba ＋1', timerGuideBot: 'Abajo −1',
    timeUp: '¡Tiempo!', restart: 'Empezar de nuevo',
    focusMode: 'Enfoque', shortBreak: 'Descanso corto', longBreak: 'Descanso largo', completed: 'Hecho',
    focusDone: '¡Enfoque completado! Descansa', breakDone: '¡Descanso terminado!',
    day: 'd', customDate: 'Personalizado', datePlaceholder: 'Elegir fecha...',
    scrollUp: 'Desplazar arriba ＋1', scrollDown: 'Desplazar abajo −1', tapHint: 'Tocar',
    deleteConfirm: 'Confirmar eliminación', cancel: 'Cancelar', deleteWord: 'Eliminar',
    newyear: 'Año Nuevo', valentine: 'San Valentín', christmas: 'Navidad', nye: 'Nochevieja',
    resume: 'Reanudar', skip: 'Saltar', days: 'días', noTarget: 'Sin objetivo', restorePresets: 'Restaurar predefinidos', titleLabel: 'Título', dateLabel: 'Fecha', add: 'Añadir',
  },
  pt: {
    clock: 'Relógio', timer: 'Timer', stopwatch: 'Cronômetro', countdown: 'Contagem', focus: 'Foco', settings: 'Configurações',
    start: 'Iniciar', pause: 'Pausar', reset: 'Redefinir', lap: 'Volta', back: 'Voltar',
    theme: 'Tema', timeFormat: 'Formato', h24: '24h', h12: '12h',
    classic_black: 'Preto clássico', paper_desk: 'Paper Desk', pure_black: 'Preto puro',
    showSeconds: 'Segundos', showSignature: 'Mostrar assinatura', signature: 'Assinatura', signaturePlaceholder: 'Sua assinatura...', defaultSignature: 'Relógio flip',
    fontSize: 'Tamanho do texto', dateFontSize: 'Tamanho da data', signatureFontSize: 'Tamanho da assinatura',
    language: 'Idioma', timezone: 'Fuso', auto: 'Auto', detected: 'Detectado', close: 'Voltar',
    timerGuide: 'Controles', timerGuideTop: 'Topo ＋1', timerGuideBot: 'Base −1',
    timeUp: 'Tempo esgotado!', restart: 'Recomeçar',
    focusMode: 'Foco', shortBreak: 'Pausa curta', longBreak: 'Pausa longa', completed: 'Pronto',
    focusDone: 'Foco concluído! Descanse', breakDone: 'Pausa encerrada!',
    day: 'd', customDate: 'Personalizado', datePlaceholder: 'Escolher data...',
    scrollUp: 'Rolar p/cima ＋1', scrollDown: 'Rolar p/baixo −1', tapHint: 'Tocar',
    deleteConfirm: 'Confirmar exclusão', cancel: 'Cancelar', deleteWord: 'Excluir',
    newyear: 'Ano Novo', valentine: 'Dia de São Valentim', christmas: 'Natal', nye: 'Véspera de Ano Novo',
    resume: 'Retomar', skip: 'Pular', days: 'dias', noTarget: 'Sem alvo', restorePresets: 'Restaurar predefinições', titleLabel: 'Título', dateLabel: 'Data', add: 'Adicionar',
  },
  ru: {
    clock: 'Часы', timer: 'Таймер', stopwatch: 'Секундомер', countdown: 'Обратный отсчёт', focus: 'Фокус', settings: 'Настройки',
    start: 'Старт', pause: 'Пауза', reset: 'Сброс', lap: 'Круг', back: 'Назад',
    theme: 'Тема', timeFormat: 'Формат', h24: '24ч', h12: '12ч',
    classic_black: 'Классический чёрный', paper_desk: 'Paper Desk', pure_black: 'Чистый чёрный',
    showSeconds: 'Секунды', showSignature: 'Показывать подпись', signature: 'Подпись', signaturePlaceholder: 'Ваша подпись...', defaultSignature: 'Перекидные часы',
    fontSize: 'Размер текста', dateFontSize: 'Размер даты', signatureFontSize: 'Размер подписи',
    language: 'Язык', timezone: 'Часовой пояс', auto: 'Авто', detected: 'Определён', close: 'Назад',
    timerGuide: 'Управление', timerGuideTop: 'Верх ＋1', timerGuideBot: 'Низ −1',
    timeUp: 'Время вышло!', restart: 'Заново',
    focusMode: 'Фокус', shortBreak: 'Короткий перерыв', longBreak: 'Длинный перерыв', completed: 'Готово',
    focusDone: 'Фокус завершён! Отдых', breakDone: 'Перерыв окончен!',
    day: 'д', customDate: 'Своя дата', datePlaceholder: 'Выбрать дату...',
    scrollUp: 'Прокрутка вверх ＋1', scrollDown: 'Прокрутка вниз −1', tapHint: 'Нажать',
    deleteConfirm: 'Подтвердить удаление', cancel: 'Отмена', deleteWord: 'Удалить',
    newyear: 'Новый год', valentine: 'День Валентина', christmas: 'Рождество', nye: 'Канун Нового года',
    resume: 'Продолжить', skip: 'Пропустить', days: 'дней', noTarget: 'Нет цели', restorePresets: 'Вернуть стандартные', titleLabel: 'Название', dateLabel: 'Дата', add: 'Добавить',
  },
  ar: {
    clock: 'ساعة', timer: 'مؤقت', stopwatch: 'ساعة توقيت', countdown: 'عد تنازلي', focus: 'تركيز', settings: 'إعدادات',
    start: 'بدء', pause: 'إيقاف مؤقت', reset: 'إعادة ضبط', lap: 'لفة', back: 'رجوع',
    theme: 'السمة', timeFormat: 'صيغة الوقت', h24: '24 ساعة', h12: '12 ساعة',
    classic_black: 'أسود كلاسيكي', paper_desk: 'Paper Desk', pure_black: 'أسود خالص',
    showSeconds: 'إظهار الثواني', showSignature: 'إظهار التوقيع', signature: 'توقيع', signaturePlaceholder: 'أدخل توقيعك...', defaultSignature: 'ساعة التقليب',
    fontSize: 'حجم الخط', dateFontSize: 'حجم خط التاريخ', signatureFontSize: 'حجم خط التوقيع',
    language: 'اللغة', timezone: 'المنطقة الزمنية', auto: 'تلقائي', detected: 'تم الاكتشاف', close: 'رجوع',
    timerGuide: 'عناصر التحكم', timerGuideTop: 'النصف العلوي ＋1', timerGuideBot: 'النصف السفلي −1',
    timeUp: 'انتهى الوقت!', restart: 'إعادة التشغيل',
    focusMode: 'تركيز', shortBreak: 'استراحة قصيرة', longBreak: 'استراحة طويلة', completed: 'تم',
    focusDone: 'اكتمل التركيز! استرح', breakDone: 'انتهت الاستراحة!',
    day: 'يوم', customDate: 'مخصص', datePlaceholder: 'اختر تاريخاً...',
    scrollUp: 'تمرير لأعلى ＋1', scrollDown: 'تمرير لأسفل −1', tapHint: 'انقر',
    deleteConfirm: 'تأكيد الحذف', cancel: 'إلغاء', deleteWord: 'حذف',
    newyear: 'رأس السنة', valentine: 'عيد الحب', christmas: 'عيد الميلاد', nye: 'ليلة رأس السنة',
    resume: 'متابعة', skip: 'تخطي', days: 'يوم', noTarget: 'لا يوجد هدف', restorePresets: 'استعادة الإعدادات المسبقة', titleLabel: 'العنوان', dateLabel: 'التاريخ', add: 'إضافة',
  },
};

export function t(lang: Lang, key: TextKey): string {
  return ui[lang]?.[key] ?? ui.en[key] ?? key;
}

/** Whether text and lists run from right to left. */
export const isRightToLeft = (lang: Lang) => lang === 'ar';

/** The word that goes with a number of days: "day", "days", "天". */
export function dayUnit(lang: Lang, days: number): string {
  return new Intl.NumberFormat(lang, { style: 'unit', unit: 'day', unitDisplay: 'long' })
    .formatToParts(days)
    .find((part) => part.type === 'unit')?.value ?? t(lang, 'days');
}

/** "5 min" / "5分钟" in the UI language. */
export function formatMinutes(lang: Lang, minutes: number): string {
  return new Intl.NumberFormat(lang, { style: 'unit', unit: 'minute', unitDisplay: 'short' }).format(minutes);
}

package com.binbi.flipclock.core.settings

import java.util.Locale

enum class AppLanguage(
    val id: String,
    val label: String,
    val nativeLabel: String,
    val localeTag: String,
) {
    AUTO("auto", "Auto", "Auto", ""),
    ZH("zh", "Chinese", "中文", "zh-CN"),
    EN("en", "English", "English", "en-US"),
    JA("ja", "Japanese", "日本語", "ja-JP"),
    KO("ko", "Korean", "한국어", "ko-KR"),
    FR("fr", "French", "Français", "fr-FR"),
    DE("de", "German", "Deutsch", "de-DE"),
    ES("es", "Spanish", "Español", "es-ES"),
    PT("pt", "Portuguese", "Português", "pt-BR"),
    RU("ru", "Russian", "Русский", "ru-RU"),
    AR("ar", "Arabic", "العربية", "ar-SA");

    companion object {
        val selectable: List<AppLanguage> = entries.toList()

        fun fromId(id: String?): AppLanguage = selectable.firstOrNull { it.id == id } ?: AUTO
    }
}

fun resolveAppLanguage(
    storedLanguage: String,
    systemLocale: Locale = Locale.getDefault(),
): AppLanguage {
    val explicit = AppLanguage.fromId(storedLanguage)
    if (explicit != AppLanguage.AUTO) {
        return explicit
    }
    val systemCode = systemLocale.language.lowercase(Locale.ROOT)
    return AppLanguage.selectable.firstOrNull { it.id == systemCode } ?: AppLanguage.EN
}

fun appLocale(language: AppLanguage, systemLocale: Locale = Locale.getDefault()): Locale =
    when (language) {
        AppLanguage.AUTO -> systemLocale
        else -> Locale.forLanguageTag(language.localeTag)
    }

/** Settings and lists run from right to left in Arabic, also when the phone's language is another. */
val AppLanguage.isRightToLeft: Boolean get() = this == AppLanguage.AR

fun defaultSignatureFor(language: AppLanguage): String =
    when (language) {
        AppLanguage.AUTO -> "Flip Clock"
        AppLanguage.ZH -> "翻页时钟"
        AppLanguage.EN -> "Flip Clock"
        AppLanguage.JA -> "フリップクロック"
        AppLanguage.KO -> "플립 시계"
        AppLanguage.FR -> "Horloge flip"
        AppLanguage.DE -> "Flip-Uhr"
        AppLanguage.ES -> "Reloj flip"
        AppLanguage.PT -> "Relógio flip"
        AppLanguage.RU -> "Перекидные часы"
        AppLanguage.AR -> "ساعة فليب"
    }

fun labelFor(language: AppLanguage, key: String): String {
    val index = when (language) {
        AppLanguage.ZH -> 0
        AppLanguage.EN -> 1
        AppLanguage.JA -> 2
        AppLanguage.KO -> 3
        AppLanguage.FR -> 4
        AppLanguage.DE -> 5
        AppLanguage.ES -> 6
        AppLanguage.PT -> 7
        AppLanguage.RU -> 8
        AppLanguage.AR -> 9
        AppLanguage.AUTO -> 1
    }

    return labels[key]?.get(index) ?: labels[key]?.get(1) ?: key
}

private val labels: Map<String, List<String>> = mapOf(
    "clock" to listOf("时钟", "Clock", "時計", "시계", "Horloge", "Uhr", "Reloj", "Relógio", "Часы", "ساعة"),
    "timer" to listOf("计时", "Timer", "タイマー", "타이머", "Minuteur", "Timer", "Temporizador", "Timer", "Таймер", "مؤقت"),
    "stopwatch" to listOf("秒表", "Stopwatch", "ストップウォッチ", "스톱워치", "Chrono", "Stoppuhr", "Cronómetro", "Cronômetro", "Секундомер", "ساعة توقيت"),
    "countdown" to listOf("倒数", "Countdown", "カウントダウン", "카운트다운", "Décompte", "Countdown", "Cuenta atrás", "Contagem", "Отсчёт", "عد تنازلي"),
    "focus" to listOf("专注", "Focus", "集中", "집중", "Focus", "Fokus", "Enfoque", "Foco", "Фокус", "تركيز"),
    "settings" to listOf("设置", "Settings", "設定", "설정", "Réglages", "Einstellungen", "Ajustes", "Configurações", "Настройки", "إعدادات"),
    "back" to listOf("返回", "Back", "戻る", "뒤로", "Retour", "Zurück", "Volver", "Voltar", "Назад", "رجوع"),
    "theme" to listOf("主题", "Theme", "テーマ", "테마", "Thème", "Design", "Tema", "Tema", "Тема", "السمة"),
    "time_format" to listOf("时间格式", "Time Format", "時刻形式", "시간 형식", "Format", "Zeitformat", "Formato", "Formato", "Формат", "صيغة الوقت"),
    "show_seconds" to listOf("显示秒", "Show Seconds", "秒を表示", "초 표시", "Secondes", "Sekunden", "Segundos", "Segundos", "Секунды", "إظهار الثواني"),
    "show_signature" to listOf("显示签名", "Show Signature", "署名を表示", "서명 표시", "Afficher la signature", "Signatur anzeigen", "Mostrar firma", "Mostrar assinatura", "Показывать подпись", "إظهار التوقيع"),
    "signature" to listOf("签名", "Signature", "署名", "서명", "Signature", "Signatur", "Firma", "Assinatura", "Подпись", "توقيع"),
    "date_font_size" to listOf("日期字体大小", "Date font size", "日付の文字サイズ", "날짜 글자 크기", "Taille date", "Datum Schriftgröße", "Tamaño de fecha", "Tamanho da data", "Размер даты", "حجم خط التاريخ"),
    "signature_font_size" to listOf("签名字体大小", "Signature font size", "署名の文字サイズ", "서명 글자 크기", "Taille signature", "Signatur Schriftgröße", "Tamaño de firma", "Tamanho da assinatura", "Размер подписи", "حجم خط التوقيع"),
    "language" to listOf("语言", "Language", "言語", "언어", "Langue", "Sprache", "Idioma", "Idioma", "Язык", "اللغة"),
    "timezone" to listOf("时区", "Timezone", "タイムゾーン", "시간대", "Fuseau", "Zeitzone", "Zona horaria", "Fuso", "Часовой пояс", "المنطقة الزمنية"),
    "auto" to listOf("自动", "Auto", "自動", "자동", "Auto", "Auto", "Auto", "Auto", "Авто", "تلقائي"),
    "paper_desk" to listOf("Paper Desk", "Paper Desk", "Paper Desk", "Paper Desk", "Paper Desk", "Paper Desk", "Paper Desk", "Paper Desk", "Paper Desk", "Paper Desk"),
    "classic_black" to listOf("经典黑", "Classic Black", "クラシックブラック", "클래식 블랙", "Noir classique", "Klassisch Schwarz", "Negro clásico", "Preto clássico", "Классический чёрный", "أسود كلاسيكي"),
    "pure_black" to listOf("纯黑夜间", "Pure Black", "ピュアブラック", "퓨어 블랙", "Noir pur", "Tiefschwarz", "Negro puro", "Preto puro", "Чистый чёрный", "أسود خالص"),
    "no_target" to listOf("未选择目标", "No target", "対象なし", "선택된 목표 없음", "Aucune cible", "Kein Ziel", "Sin objetivo", "Sem alvo", "Нет цели", "لا يوجد هدف"),
    "days" to listOf("天", "days", "日", "일", "jours", "Tage", "días", "dias", "дней", "يوم"),
    "title" to listOf("标题", "Title", "タイトル", "제목", "Titre", "Titel", "Título", "Título", "Название", "العنوان"),
    "date_hint" to listOf("日期", "Date", "日付", "날짜", "Date", "Datum", "Fecha", "Data", "Дата", "التاريخ"),
    "add" to listOf("添加", "Add", "追加", "추가", "Ajouter", "Hinzufügen", "Añadir", "Adicionar", "Добавить", "إضافة"),
    "start" to listOf("开始", "Start", "開始", "시작", "Démarrer", "Start", "Iniciar", "Iniciar", "Старт", "بدء"),
    "pause" to listOf("暂停", "Pause", "一時停止", "일시정지", "Pause", "Pause", "Pausa", "Pausar", "Пауза", "إيقاف مؤقت"),
    "reset" to listOf("重置", "Reset", "リセット", "재설정", "Réinitialiser", "Zurücksetzen", "Reiniciar", "Redefinir", "Сброс", "إعادة ضبط"),
    "lap" to listOf("计圈", "Lap", "ラップ", "랩", "Tour", "Runde", "Vuelta", "Volta", "Круг", "لفة"),
    "skip" to listOf("跳过", "Skip", "スキップ", "건너뛰기", "Passer", "Überspringen", "Saltar", "Pular", "Пропустить", "تخطي"),
    "resume" to listOf("继续", "Resume", "続ける", "계속", "Reprendre", "Fortsetzen", "Reanudar", "Retomar", "Продолжить", "متابعة"),
    "restart" to listOf("重新开始", "Restart", "最初から", "재시작", "Relancer", "Neustart", "Empezar de nuevo", "Recomeçar", "Заново", "إعادة التشغيل"),
    "time_up" to listOf("时间到！", "Time's up!", "時間です！", "시간 종료!", "Temps écoulé !", "Zeit abgelaufen!", "¡Tiempo!", "Tempo esgotado!", "Время вышло!", "انتهى الوقت!"),
    "focus_done" to listOf("专注完成！休息一下", "Focus done! Take a break", "集中完了！休憩しましょう", "집중 완료! 휴식하세요", "Focus terminé ! Pause", "Fokus fertig! Pause machen", "¡Enfoque completado! Descansa", "Foco concluído! Descanse", "Фокус завершён! Отдых", "اكتمل التركيز! استرح"),
    "break_done" to listOf("休息结束，继续专注！", "Break over, back to focus!", "休憩終了、集中に戻ろう！", "휴식 종료, 다시 집중!", "Pause finie, au travail !", "Pause vorbei, weiter!", "¡Descanso terminado!", "Pausa encerrada!", "Перерыв окончен!", "انتهت الاستراحة!"),
    "dnd" to listOf("勿扰", "Do Not Disturb", "サイレント モード", "방해 금지", "Ne pas déranger", "Bitte nicht stören", "No molestar", "Não perturbe", "Не беспокоить", "عدم الإزعاج"),
    "dnd_title" to listOf("专注时开启勿扰", "Do Not Disturb while you focus", "集中中はサイレント モード", "집중할 때 방해 금지", "Ne pas déranger pendant le focus", "Beim Fokus nicht stören", "No molestar durante el enfoque", "Não perturbe durante o foco", "Не беспокоить во время фокуса", "عدم الإزعاج أثناء التركيز"),
    // The name of the app as the system shows it goes in place of %s.
    "dnd_access" to listOf("先要在系统里允许它控制勿扰：在接下来的列表里找到 %s 并打开。之后开始专注就进入勿扰，暂停或休息时自动退出。", "Android has to allow this first: find %s in the next list and turn it on. Do Not Disturb then starts with your focus session and ends when you pause or take a break.", "最初に許可が必要です。次の一覧で %s をオンにしてください。集中を始めるとサイレント モードになり、一時停止や休憩で解除されます。", "먼저 허용이 필요합니다. 다음 목록에서 %s을 찾아 켜 주세요. 집중을 시작하면 방해 금지가 켜지고, 일시정지하거나 쉴 때 꺼집니다.", "Android doit d’abord l’autoriser : activez %s dans la liste suivante. Le mode démarre avec votre session et s’arrête en pause.", "Android muss das erst erlauben: Schalte %s in der nächsten Liste ein. „Bitte nicht stören“ beginnt dann mit dem Fokus und endet, wenn du pausierst.", "Primero hay que permitirlo: activa %s en la lista siguiente. No molestar empezará con tu sesión y terminará al pausar o descansar.", "Primeiro é preciso permitir: ative o %s na próxima lista. O Não perturbe começa com a sessão e termina ao pausar ou descansar.", "Сначала нужно разрешение: включите %s в следующем списке. Режим включится вместе с фокусом и выключится на паузе или перерыве.", "يلزم السماح بذلك أولاً: فعّل %s في القائمة التالية. يبدأ وضع عدم الإزعاج مع جلسة التركيز وينتهي عند الإيقاف أو الاستراحة."),
    "short_break" to listOf("短休息", "Short Break", "短い休憩", "짧은 휴식", "Pause courte", "Kurze Pause", "Descanso corto", "Pausa curta", "Короткий перерыв", "استراحة قصيرة"),
    "long_break" to listOf("长休息", "Long Break", "長い休憩", "긴 휴식", "Pause longue", "Lange Pause", "Descanso largo", "Pausa longa", "Длинный перерыв", "استراحة طويلة"),
    "custom" to listOf("自定义", "Custom", "カスタム", "사용자 지정", "Personnalisé", "Benutzerdefiniert", "Personalizado", "Personalizado", "Своя дата", "مخصص"),
    "restore_presets" to listOf("恢复预设", "Restore presets", "プリセットを復元", "프리셋 복원", "Rétablir les préréglages", "Vorgaben wiederherstellen", "Restaurar predefinidos", "Restaurar predefinições", "Вернуть стандартные", "استعادة الإعدادات المسبقة"),
    "delete_confirm" to listOf("确认删除", "Confirm Delete", "削除の確認", "삭제 확인", "Confirmer la suppression", "Löschen bestätigen", "Confirmar eliminación", "Confirmar exclusão", "Подтвердить удаление", "تأكيد الحذف"),
    "delete" to listOf("删除", "Delete", "削除", "삭제", "Supprimer", "Löschen", "Eliminar", "Excluir", "Удалить", "حذف"),
    "cancel" to listOf("取消", "Cancel", "キャンセル", "취소", "Annuler", "Abbrechen", "Cancelar", "Cancelar", "Отмена", "إلغاء"),
    "h24" to listOf("24 小时", "24-Hour", "24時間", "24시간", "24h", "24h", "24h", "24h", "24ч", "24 ساعة"),
    "h12" to listOf("12 小时", "12-Hour", "12時間", "12시간", "12h", "12h", "12h", "12h", "12ч", "12 ساعة"),
    "add_minute" to listOf("+1 分钟", "+1 min", "+1 分", "+1분", "+1 min", "+1 Min.", "+1 min", "+1 min", "+1 мин", "+1 دقيقة"),
    "channel_running" to listOf("正在计时", "Running timers", "実行中のタイマー", "실행 중인 타이머", "Minuteurs en cours", "Laufende Timer", "Temporizadores activos", "Timers em andamento", "Активные таймеры", "المؤقتات الجارية"),
    "dynamic" to listOf("跟随壁纸", "Wallpaper colors", "壁紙の色", "배경화면 색상", "Couleurs du fond d’écran", "Hintergrundfarben", "Colores del fondo", "Cores do papel de parede", "Цвета обоев", "ألوان الخلفية"),
    "save" to listOf("保存", "Save", "保存", "저장", "Enregistrer", "Speichern", "Guardar", "Salvar", "Сохранить", "حفظ"),
    "new_countdown" to listOf("新建倒数", "New countdown", "新しいカウントダウン", "새 카운트다운", "Nouveau compte à rebours", "Neuer Countdown", "Nueva cuenta atrás", "Nova contagem", "Новый отсчёт", "عد تنازلي جديد"),
    "display" to listOf("显示", "Display", "表示", "화면", "Affichage", "Anzeige", "Pantalla", "Exibição", "Экран", "العرض"),
    "general" to listOf("通用", "General", "一般", "일반", "Général", "Allgemein", "General", "Geral", "Общие", "عام"),
    "outside_app" to listOf("桌面与系统", "Home screen and system", "ホーム画面とシステム", "홈 화면 및 시스템", "Écran d’accueil et système", "Startbildschirm und System", "Pantalla de inicio y sistema", "Tela inicial e sistema", "Главный экран и система", "الشاشة الرئيسية والنظام"),
    "clock_widget" to listOf("添加时钟小组件", "Add clock widget", "時計ウィジェットを追加", "시계 위젯 추가", "Ajouter le widget horloge", "Uhr-Widget hinzufügen", "Añadir widget de reloj", "Adicionar widget de relógio", "Добавить виджет часов", "إضافة أداة الساعة"),
    "countdown_widget" to listOf("添加倒数小组件", "Add countdown widget", "カウントダウンウィジェットを追加", "카운트다운 위젯 추가", "Ajouter le widget compte à rebours", "Countdown-Widget hinzufügen", "Añadir widget de cuenta atrás", "Adicionar widget de contagem", "Добавить виджет отсчёта", "إضافة أداة العد التنازلي"),
    "screensaver" to listOf("设为屏保", "Use as screen saver", "スクリーンセーバーに設定", "화면 보호기로 사용", "Utiliser comme économiseur d’écran", "Als Bildschirmschoner verwenden", "Usar como salvapantallas", "Usar como protetor de tela", "Сделать заставкой", "استخدام كشاشة توقف"),
    "quick_tile" to listOf("添加到快捷设置", "Add to Quick Settings", "クイック設定に追加", "빠른 설정에 추가", "Ajouter aux Réglages rapides", "Zu Schnelleinstellungen hinzufügen", "Añadir a Ajustes rápidos", "Adicionar às Configurações rápidas", "Добавить в быстрые настройки", "إضافة إلى الإعدادات السريعة"),
)

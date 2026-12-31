package com.example.elitetodo

import android.content.Context
import android.net.Uri

/**
 * Реестр мелодий будильника.
 *
 * Выбранная мелодия ОДНА на все случаи: она играет и на полноэкранном
 * будильнике при заблокированном экране, и в шторке при разблокированном —
 * потому что единственный источник звука (AlarmSoundPlayer) берёт её отсюда.
 *
 * Помимо варианта «По умолчанию» в приложение пакуются пять встроенных
 * мелодий (res/raw, зацикленные WAV): их можно слушать в настройках и
 * выбирать без похода в системные настройки Android.
 *
 * Третий системный вариант — «Своя мелодия»: приложение само открывает
 * системный пикер RingtoneManager со списком ЗВУКОВ БУДИЛЬНИКА
 * (EXTRA_RINGTONE_TYPE = TYPE_ALARM) — тот же список, что в приложениях-часах.
 * Выбранный URI сохраняется в SettingsStore и играется напрямую.
 *
 * «По умолчанию» — это системный сигнал БУДИЛЬНИКА Android по умолчанию
 * (тот же, что в приложениях-часах). Каналы уведомлений и уведомительные
 * звуки в выборе мелодий больше не участвуют нигде: приложение показывает
 * только «будильниковые» списки — системный сигнал по умолчанию или выбор
 * из системного списка будильников через «Свою мелодию».
 */
object AlarmMelodies {

    /**
     * Описание мелодии: id для настроек, человекочитаемое имя,
     * ресурс из res/raw (0 — «системный» вариант: канал приложения,
     * список будильников или другой внешний источник).
     */
    data class Melody(
        val id: String,
        val title: String,
        val rawResId: Int
    )

    /**
     * «По умолчанию» — системный сигнал будильника Android (см. описание
     * класса). id сохранён прежний ("system"), чтобы не ломать выбор
     * пользователей прошлых версий.
     */
    val SYSTEM = Melody(SettingsStore.DEFAULT_ALARM_SOUND, "По умолчанию (системный будильник)", 0)

    /** id варианта «Своя мелодия» (выбор из системного списка будильников). */
    const val CUSTOM_ID = "custom"

    /**
     * «Своя мелодия» — тап по строке открывает системный пикер RingtoneManager
     * со списком звуков БУДИЛЬНИКА (TYPE_ALARM); выбранный звук хранится в
     * приложении (SettingsStore.customAlarmUri). Показанное имя подменяется в
     * настройках на сохранённое название мелодии.
     */
    val CUSTOM = Melody(CUSTOM_ID, "Своя мелодия (список будильников)", 0)

    /** Встроенные мелодии приложения. */
    val BUILT_IN = listOf(
        Melody("alarm_classic", "Классика", R.raw.alarm_classic),
        Melody("alarm_pulse", "Пульс", R.raw.alarm_pulse),
        Melody("alarm_sunrise", "Рассвет", R.raw.alarm_sunrise),
        Melody("alarm_wave", "Волна", R.raw.alarm_wave),
        Melody("alarm_chime", "Перезвон", R.raw.alarm_chime)
    )

    /** Полный список для экрана настроек: системная первой, «своя» — последней. */
    val ALL: List<Melody> = listOf(SYSTEM) + BUILT_IN + listOf(CUSTOM)

    fun byId(id: String): Melody = ALL.firstOrNull { it.id == id } ?: SYSTEM

    /**
     * URI мелодии для MediaPlayer. Для встроенных — android.resource://,
     * для «Своей мелодии» — URI, выбранный из системного списка будильников;
     * для «По умолчанию» — системный сигнал будильника по умолчанию.
     */
    fun resolveUri(context: Context, id: String): Uri? {
        val melody = byId(id)
        if (melody.rawResId != 0) {
            return Uri.parse(
                "android.resource://${context.packageName}/${melody.rawResId}"
            )
        }
        if (melody.id == CUSTOM_ID) {
            // URI из системного списка будильников, сохранённый в настройках.
            // Если файл вдруг стал недоступен (система отозвала доступ после
            // перезагрузки) — резервом играем мелодию «По умолчанию», чтобы
            // сигнал не остался беззвучным; AlarmSoundPlayer страхует это же
            // ещё раз, на случай ошибки уже во время воспроизведения.
            return SettingsStore.customAlarmUri(context)?.let { Uri.parse(it) }
                ?: AndroidAlarmManager.defaultMelodyUri(context)
        }
        // «По умолчанию»: системный сигнал будильника (читается в
        // AndroidAlarmManager — он отвечает и за каналы уведомлений).
        return AndroidAlarmManager.defaultMelodyUri(context)
    }
}

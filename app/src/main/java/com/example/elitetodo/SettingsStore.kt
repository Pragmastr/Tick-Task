package com.example.elitetodo

import android.content.Context
import android.content.SharedPreferences

/**
 * Хранилище настроек приложения на SharedPreferences.
 *
 * Тема, мелодия будильника и интервал отложки (snooze) переживают перезапуск
 * процесса и перезагрузку телефона. Мелодия читается из хранилища в момент
 * КАЖДОГО запуска сигнала — поэтому выбранная мелодия едина и для
 * полноэкранного будильника на заблокированном экране, и для
 * уведомления-шторки при разблокированном: обе точки звука спрашивают её
 * здесь.
 */
object SettingsStore {

    private const val PREFS = "app_settings"
    private const val KEY_THEME_MODE = "theme_mode"
    private const val KEY_ALARM_SOUND = "alarm_sound_id"
    private const val KEY_SNOOZE_MINUTES = "snooze_minutes"
<<<<<<< ours
=======
    private const val KEY_CUSTOM_ALARM_URI = "custom_alarm_uri"
    private const val KEY_CUSTOM_ALARM_TITLE = "custom_alarm_title"
>>>>>>> theirs

    /** Режим темы: вслед за системной настройкой Android. */
    const val THEME_SYSTEM = 0

    /** Режим темы: всегда светлая. */
    const val THEME_LIGHT = 1

    /** Режим темы: всегда тёмная. */
    const val THEME_DARK = 2

    /** Мелодия по умолчанию — звук из настроек Android для этого приложения. */
    const val DEFAULT_ALARM_SOUND = "system"

    /** Интервал отложки по умолчанию, минут. */
    const val DEFAULT_SNOOZE_MINUTES = 10

    /** Доступные интервалы кнопки «Отложить» (экран настроек). */
    val SNOOZE_OPTIONS = listOf(5, 10, 15, 30)

    private fun prefs(context: Context): SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    /** Текущий режим темы: THEME_SYSTEM / THEME_LIGHT / THEME_DARK. */
    fun themeMode(context: Context): Int =
        prefs(context).getInt(KEY_THEME_MODE, THEME_SYSTEM)

    fun setThemeMode(context: Context, mode: Int) {
        prefs(context).edit().putInt(KEY_THEME_MODE, mode).apply()
    }

    /** Id выбранной мелодии будильника (см. AlarmMelodies). */
    fun alarmSoundId(context: Context): String =
        prefs(context).getString(KEY_ALARM_SOUND, DEFAULT_ALARM_SOUND)
            ?: DEFAULT_ALARM_SOUND

    fun setAlarmSoundId(context: Context, id: String) {
        prefs(context).edit().putString(KEY_ALARM_SOUND, id).apply()
    }

<<<<<<< ours
=======
    /**
     * URI «своей мелодии», выбранной из системного СПИСКА БУДИЛЬНИКОВ
     * (RingtoneManager с TYPE_ALARM), либо null, если пользователь ещё
     * ничего не выбирал. Хранится строкой в настройках приложения, поэтому
     * переживает перезапуск процесса и перезагрузку телефона.
     */
    fun customAlarmUri(context: Context): String? =
        prefs(context).getString(KEY_CUSTOM_ALARM_URI, null)?.takeIf { it.isNotBlank() }

    /** Человекочитаемое имя «своей мелодии» (для списка в настройках). */
    fun customAlarmTitle(context: Context): String? =
        prefs(context).getString(KEY_CUSTOM_ALARM_TITLE, null)?.takeIf { it.isNotBlank() }

    /** Сохраняет (или стирает, передав null) «свою мелодию» и её название. */
    fun setCustomAlarm(context: Context, uri: String?, title: String?) {
        prefs(context).edit()
            .putString(KEY_CUSTOM_ALARM_URI, uri)
            .putString(KEY_CUSTOM_ALARM_TITLE, title)
            .apply()
    }

>>>>>>> theirs
    /** Интервал кнопки «Отложить» (snooze), минут. */
    fun snoozeMinutes(context: Context): Int =
        prefs(context).getInt(KEY_SNOOZE_MINUTES, DEFAULT_SNOOZE_MINUTES)

    fun setSnoozeMinutes(context: Context, minutes: Int) {
        prefs(context).edit().putInt(KEY_SNOOZE_MINUTES, minutes).apply()
    }
}

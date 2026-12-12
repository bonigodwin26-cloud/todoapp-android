package com.example.todoapp.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/** Formatage et manipulation des dates, en français. */
object DateUtils {

    private val locale = Locale.FRENCH
    private val dayMonthFormat = SimpleDateFormat("dd MMM", locale)
    private val fullDateFormat = SimpleDateFormat("EEEE dd MMMM yyyy", locale)
    private val timeFormat = SimpleDateFormat("HH'h'mm", locale)

    /** Exemple : "02 nov" (sans le point de l'abréviation française). */
    fun formatDayMonth(millis: Long): String =
        dayMonthFormat.format(Date(millis)).replace(".", "")

    /** Exemple : "02 nov à 09h00". */
    fun formatDue(millis: Long): String =
        "${formatDayMonth(millis)} à ${timeFormat.format(Date(millis))}"

    /** Exemple : "Mardi 02 décembre 2026". */
    fun formatFullDate(millis: Long): String =
        fullDateFormat.format(Date(millis))
            .replaceFirstChar { if (it.isLowerCase()) it.titlecase(locale) else it.toString() }

    /** Exemple : "09h00". */
    fun formatTime(millis: Long): String = timeFormat.format(Date(millis))

    /** Convertit une date locale en date UTC (minuit) attendue par le DatePicker. */
    fun toUtcDateMillis(localMillis: Long): Long {
        val local = Calendar.getInstance().apply { timeInMillis = localMillis }
        return Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            clear()
            set(
                local.get(Calendar.YEAR),
                local.get(Calendar.MONTH),
                local.get(Calendar.DAY_OF_MONTH)
            )
        }.timeInMillis
    }

    /** Remplace la date de [baseMillis] par celle renvoyée par le DatePicker (UTC). */
    fun withDate(baseMillis: Long, utcDateMillis: Long): Long {
        val utc = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            timeInMillis = utcDateMillis
        }
        return Calendar.getInstance().apply {
            timeInMillis = baseMillis
            set(Calendar.YEAR, utc.get(Calendar.YEAR))
            set(Calendar.MONTH, utc.get(Calendar.MONTH))
            set(Calendar.DAY_OF_MONTH, utc.get(Calendar.DAY_OF_MONTH))
        }.timeInMillis
    }

    /** Remplace l'heure de [baseMillis]. */
    fun withTime(baseMillis: Long, hour: Int, minute: Int): Long =
        Calendar.getInstance().apply {
            timeInMillis = baseMillis
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

    /** Aujourd'hui à l'heure indiquée. */
    fun todayAt(hour: Int, minute: Int): Long =
        withTime(System.currentTimeMillis(), hour, minute)

    /** Demain à l'heure indiquée. */
    fun tomorrowAt(hour: Int, minute: Int): Long =
        Calendar.getInstance().apply {
            timeInMillis = todayAt(hour, minute)
            add(Calendar.DAY_OF_YEAR, 1)
        }.timeInMillis

    fun isOverdue(millis: Long): Boolean = millis < System.currentTimeMillis()
}

package cd.ensemble.katumbiquiz.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/** Today's date as yyyyMMdd, e.g. 20261210. */
fun today(): Int {
    val c = Calendar.getInstance()
    return c.get(Calendar.YEAR) * 10000 + (c.get(Calendar.MONTH) + 1) * 100 + c.get(Calendar.DAY_OF_MONTH)
}

fun formatDate(ms: Long): String = SimpleDateFormat("d MMM yyyy · HH:mm", Locale.FRENCH).format(Date(ms))

fun formatDuration(ms: Long): String {
    val s = ms / 1000
    return if (s >= 60) "${s / 60} min ${s % 60} s" else "$s s"
}

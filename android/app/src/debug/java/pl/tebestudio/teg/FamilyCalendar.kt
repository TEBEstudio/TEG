package pl.tebestudio.teg

import android.database.sqlite.SQLiteDatabase
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId

data class ZoneSchedule(val zone: String, val from: LocalDate, val effectiveAt: Long)
data class FamilyCalendar(val zone: String, val day: LocalDate, val pending: ZoneSchedule?) {
    val nextMonth: LocalDate get() = YearMonth.from(day).plusMonths(1).atDay(1)
}

internal fun SQLiteDatabase.addZoneSchedule() {
    execSQL("""CREATE TABLE zone_schedule(fromDay TEXT PRIMARY KEY, zone TEXT NOT NULL, effectiveAt INTEGER NOT NULL)""")
}

// The previous family zone defines the month boundary. A westward change may
// lengthen the first accounting day, but cannot reopen the month just closed.
internal fun SQLiteDatabase.calendar(now: Instant): FamilyCalendar? {
    val base = settings() ?: return null
    var zone = base.zone
    var first = LocalDate.MIN
    var pending: ZoneSchedule? = null
    rawQuery("SELECT zone,fromDay,effectiveAt FROM zone_schedule ORDER BY fromDay", null).use { rows ->
        while (rows.moveToNext()) {
            val transition = ZoneSchedule(rows.getString(0), LocalDate.parse(rows.getString(1)), rows.getLong(2))
            if (transition.effectiveAt > now.toEpochMilli()) {
                pending = transition
                break
            }
            zone = transition.zone
            first = transition.from
        }
    }
    return FamilyCalendar(zone, maxOf(first, now.atZone(ZoneId.of(zone)).toLocalDate()), pending)
}

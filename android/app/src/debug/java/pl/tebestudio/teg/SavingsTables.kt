package pl.tebestudio.teg

import android.database.sqlite.SQLiteDatabase
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId

internal fun SQLiteDatabase.addSavings() {
    execSQL("ALTER TABLE events ADD COLUMN effective TEXT")
    execSQL("ALTER TABLE events ADD COLUMN recorded INTEGER")
    execSQL("ALTER TABLE family ADD COLUMN latestDay TEXT")
    execSQL("ALTER TABLE children ADD COLUMN opened TEXT")
    execSQL("CREATE INDEX dated_events ON events(child,effective)")
    execSQL("""CREATE TABLE savings_rates(id INTEGER PRIMARY KEY, owner INTEGER NOT NULL,
        effective TEXT NOT NULL, bps INTEGER CHECK(bps BETWEEN 0 AND 10000), recorded INTEGER NOT NULL)""")
    execSQL("""CREATE TABLE periods(child INTEGER NOT NULL, month TEXT NOT NULL, credited INTEGER NOT NULL,
        closing INTEGER NOT NULL, recorded INTEGER NOT NULL, PRIMARY KEY(child,month))""")
}

internal fun SQLiteDatabase.businessDay(now: Instant): LocalDate? {
    val settings = settings() ?: return null
    return now.atZone(ZoneId.of(settings.zone)).toLocalDate()
}

internal fun SQLiteDatabase.savings(child: Long, day: LocalDate): Savings {
    val changes = mutableListOf<RateChange>()
    rawQuery("""SELECT owner,effective,bps FROM savings_rates
        WHERE owner IN (0,?) ORDER BY effective,id""", arrayOf(child.toString())).use { rows ->
        while (rows.moveToNext()) changes += RateChange(LocalDate.parse(rows.getString(1)),
            rows.getLong(0) == child, if (rows.isNull(2)) null else rows.getInt(2))
    }
    val periods = mutableListOf<ClosedMonth>()
    rawQuery("SELECT month,credited,closing,recorded FROM periods WHERE child=? ORDER BY month",
        arrayOf(child.toString())).use { rows ->
        while (rows.moveToNext()) periods += ClosedMonth(YearMonth.parse(rows.getString(0)),
            rows.getLong(1), rows.getLong(2), rows.getLong(3))
    }
    val latest = rawQuery("SELECT latestDay FROM family", null).use { it.moveToFirst(); it.getString(0) }
    val blocked = if (latest != null && day < LocalDate.parse(latest)) InterestBlock.CLOCK else null
    return Savings(day, changes, periods, blocked)
}

// Runs under the caller's SQLite write lock. Opening balances include undated legacy rows
// without attributing them to an invented historical day.
internal fun SQLiteDatabase.closeMonths(child: Long, now: Instant): InterestBlock? {
    val day = businessDay(now) ?: return null
    val plan = savings(child, day)
    if (plan.blocked != null) return plan.blocked
    execSQL("UPDATE family SET latestDay=? WHERE latestDay IS NULL OR latestDay<?", arrayOf(day.toString(), day.toString()))
    execSQL("UPDATE children SET opened=? WHERE id=? AND opened IS NULL", arrayOf(day.toString(), child))
    val last = plan.periods.lastOrNull()
    val key = child.toString()
    var month = last?.month?.plusMonths(1) ?: rawQuery("SELECT opened FROM children WHERE id=?", arrayOf(key)).use {
        it.moveToFirst()
        YearMonth.from(LocalDate.parse(it.getString(0)))
    }
    val current = YearMonth.from(day)
    if (month >= current) return null
    var balance = last?.closing ?: rawQuery("SELECT COALESCE(SUM(minor),0) FROM events WHERE child=? AND effective IS NULL",
        arrayOf(key)).use { it.moveToFirst(); it.getLong(0) }
    val movements = mutableMapOf<LocalDate, Long>()
    rawQuery("""SELECT effective,SUM(minor) FROM events WHERE child=? AND effective>=? AND effective<?
        AND minor<>0 GROUP BY effective""", arrayOf(key, month.atDay(1).toString(), current.atDay(1).toString())).use { rows ->
        while (rows.moveToNext()) movements[LocalDate.parse(rows.getString(0))] = rows.getLong(1)
    }
    while (month < current) {
        val result = plan.calculate(month, balance, movements)
        if (result.status == PeriodMath.Status.BLOCKED) return InterestBlock.LIMIT
        for (dayOfMonth in 1..month.lengthOfMonth()) {
            balance = Math.addExact(balance, movements[month.atDay(dayOfMonth)] ?: 0L)
        }
        execSQL("INSERT INTO periods VALUES(?,?,?,?,?)", arrayOf(child, month.toString(), result.minor, balance, now.toEpochMilli()))
        if (result.status == PeriodMath.Status.READY) {
            execSQL("""INSERT INTO events(child,source,points,minor,effective,recorded)
                VALUES(?,?,0,?,?,?)""", arrayOf(child, "interest/post#$child:$month",
                result.minor, result.effective.toString(), now.toEpochMilli()))
            // Credit belongs to the first day of the next month, just like a previously posted entry.
            movements[result.effective] = Math.addExact(movements[result.effective] ?: 0L, result.minor)
        }
        month = month.plusMonths(1)
    }
    return null
}

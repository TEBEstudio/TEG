package pl.tebestudio.teg

import android.database.sqlite.SQLiteDatabase
import java.time.ZoneId

interface FamilyRepository {
    fun family(): FamilySettings?
    fun createFamily(actor: DemoProfile, settings: FamilySettings): Boolean
    fun calendar(): FamilyCalendar?
    fun scheduleZone(actor: DemoProfile, expected: FamilyCalendar, zone: String): Boolean
}

val supportedCurrencies = listOf("PLN", "EUR", "USD", "GBP")

data class FamilySettings(val name: String, val owner: String, val currency: String, val zone: String) {
    val valid get() = validText(name, 100) && validText(owner, 100) &&
        currency in supportedCurrencies && zone in ZoneId.getAvailableZoneIds()
}

internal fun SQLiteDatabase.addFamily() {
    execSQL("""CREATE TABLE family(id INTEGER PRIMARY KEY CHECK(id=1), name TEXT NOT NULL,
        owner TEXT NOT NULL, currency TEXT NOT NULL, zone TEXT NOT NULL, created INTEGER NOT NULL)""")
}

internal fun SQLiteDatabase.settings(): FamilySettings? =
    rawQuery("SELECT name,owner,currency,zone FROM family", null).use {
        if (it.moveToFirst()) FamilySettings(it.getString(0), it.getString(1), it.getString(2), it.getString(3))
        else null
    }

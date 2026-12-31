package pl.tebestudio.teg

import android.database.sqlite.SQLiteDatabase

// A local database identifier distinguishes equal child numbers in independent families.
// It is not a credential. Never expose the recipient's accounts to the sender.
data class Recipient(val id: Long, val name: String, val family: String)

internal fun SQLiteDatabase.addTransfers() {
    execSQL("ALTER TABLE children ADD COLUMN canSend INTEGER NOT NULL DEFAULT 0")
    execSQL("CREATE TABLE transfer_scope (scope TEXT NOT NULL)")
    execSQL("INSERT INTO transfer_scope VALUES (hex(randomblob(16)))")
    execSQL("ALTER TABLE requests ADD COLUMN recipient INTEGER")
    execSQL("CREATE INDEX incoming_requests ON requests(recipient,stage)")
}

internal fun SQLiteDatabase.recipients(sender: Long) = buildList {
    rawQuery("""SELECT id,name,scope FROM children CROSS JOIN transfer_scope
        WHERE active=1 AND id<>? ORDER BY id""", arrayOf(sender.toString())).use {
        while (it.moveToNext()) add(Recipient(it.getLong(0), it.getString(1), it.getString(2)))
    }
}

fun DemoAccounts.canTransfer(actor: DemoProfile, to: Recipient, amount: Long, note: String) =
    transfersEnabled && accepts(actor) && actor.childId == child.id && to.id != child.id &&
        to in recipients && amount in 1..MAX_OPERATION && amount <= available &&
        (note.isBlank() || validText(note, 1000))

package pl.tebestudio.teg

import android.content.Context
import java.time.Clock

// Legacy one-child scenarios are seeded only by the instrumentation APK.
internal fun fixtureStore(context: Context, database: String, clock: Clock = Clock.systemUTC()) =
    DemoStore(context, database, clock).also { store ->
        if (store.children().isEmpty()) store.writableDatabase.execSQL(
            "INSERT INTO children(id,name,active) VALUES(1,'',1)")
    }

package cz.skola.meteodenik.data.local

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

// 12. staré záznamy zůstávají a nový sloupec dostane výchozí hodnotu
val MIGRACE_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE zaznamy ADD COLUMN zdroj TEXT NOT NULL DEFAULT 'Open-Meteo'")
    }
}

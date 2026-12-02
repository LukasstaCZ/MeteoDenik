package cz.skola.meteodenik.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

// 12. migrace rozšiřuje databázi bez ztráty starých záznamů
@Database(
    entities = [MestoEntity::class, ZaznamEntity::class, OvzdusiEntity::class],
    version = 2,
    exportSchema = true
)
@TypeConverters(Prevodniky::class)
abstract class MeteoDatabaze : RoomDatabase() {
    abstract fun mestoDao(): MestoDao
    abstract fun zaznamDao(): ZaznamDao
    abstract fun ovzdusiDao(): OvzdusiDao
}

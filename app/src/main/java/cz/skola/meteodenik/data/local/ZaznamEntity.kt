package cz.skola.meteodenik.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.time.LocalDateTime

// 12. každé úspěšné měření zůstane v historii
@Entity(
    tableName = "zaznamy",
    foreignKeys = [ForeignKey(
        entity = MestoEntity::class,
        parentColumns = ["id"],
        childColumns = ["mestoId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index(value = ["mestoId"])]
)
data class ZaznamEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val mestoId: Int,
    val cas: LocalDateTime,
    val teplotaC: Double,
    val vlhkostProcent: Int,
    val rychlostVetruKmH: Double,
    val tlakHpa: Double?,
    val stav: String,
    @ColumnInfo(defaultValue = "'Open-Meteo'") val zdroj: String = "Open-Meteo"
)

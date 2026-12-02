package cz.skola.meteodenik.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

// 12. uložíme i poslední známou kvalitu ovzduší
@Entity(
    tableName = "ovzdusi",
    foreignKeys = [ForeignKey(
        entity = MestoEntity::class,
        parentColumns = ["id"],
        childColumns = ["mestoId"],
        onDelete = ForeignKey.CASCADE
    )]
)
data class OvzdusiEntity(
    @PrimaryKey val mestoId: Int,
    val indexAqi: Int?,
    val pm25: Double?,
    val pm10: Double?
)

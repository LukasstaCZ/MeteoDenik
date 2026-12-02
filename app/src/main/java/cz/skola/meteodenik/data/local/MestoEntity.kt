package cz.skola.meteodenik.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

// 12. město je trvale uloženo v databázi
@Entity(tableName = "mesta", indices = [Index(value = ["nazev"], unique = true)])
data class MestoEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    @ColumnInfo(name = "nazev") val nazev: String,
    val teplotaC: Double? = null,
    val poznamka: String? = null,
    val sirka: Double? = null,
    val delka: Double? = null
)

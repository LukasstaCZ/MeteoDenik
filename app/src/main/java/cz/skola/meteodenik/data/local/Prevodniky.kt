package cz.skola.meteodenik.data.local

import androidx.room.TypeConverter
import java.time.LocalDateTime

class Prevodniky {
    @TypeConverter
    fun datumNaText(datum: LocalDateTime?): String? = datum?.toString()

    @TypeConverter
    fun textNaDatum(text: String?): LocalDateTime? = text?.let(LocalDateTime::parse)
}

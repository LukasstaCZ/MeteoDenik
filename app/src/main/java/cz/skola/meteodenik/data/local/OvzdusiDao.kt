package cz.skola.meteodenik.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface OvzdusiDao {
    @Query("SELECT * FROM ovzdusi WHERE mestoId = :id LIMIT 1")
    fun sledujOvzdusi(id: Int): Flow<OvzdusiEntity?>

    @Upsert
    suspend fun uloz(ovzdusi: OvzdusiEntity)
}

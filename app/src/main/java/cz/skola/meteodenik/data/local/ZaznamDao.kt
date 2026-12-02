package cz.skola.meteodenik.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ZaznamDao {
    // 12. ze všech měření zobrazíme poslední pro každé město
    @Query("SELECT * FROM zaznamy WHERE id IN (SELECT MAX(id) FROM zaznamy GROUP BY mestoId)")
    fun sledujPosledni(): Flow<List<ZaznamEntity>>

    @Insert
    suspend fun vlozZaznam(zaznam: ZaznamEntity)
}

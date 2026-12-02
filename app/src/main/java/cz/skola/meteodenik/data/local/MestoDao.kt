package cz.skola.meteodenik.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface MestoDao {
    // 12. flow automaticky oznámí změnu seznamu
    @Query("SELECT * FROM mesta ORDER BY nazev")
    fun sledujMesta(): Flow<List<MestoEntity>>

    @Query("SELECT * FROM mesta WHERE id = :id LIMIT 1")
    suspend fun podleId(id: Int): MestoEntity?

    @Query("SELECT EXISTS(SELECT 1 FROM mesta WHERE nazev = :nazev COLLATE NOCASE)")
    suspend fun existuje(nazev: String): Boolean

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun vlozMesto(mesto: MestoEntity): Long

    @Query("UPDATE mesta SET sirka = :sirka, delka = :delka WHERE id = :id")
    suspend fun nastavSouradnice(id: Int, sirka: Double, delka: Double)

    @Query("DELETE FROM mesta WHERE id = :id")
    suspend fun smazMesto(id: Int)
}

package cz.skola.meteodenik.data

import cz.skola.meteodenik.model.KvalitaVzduchu
import cz.skola.meteodenik.model.MeteoZaznam
import cz.skola.meteodenik.model.Mesto
import cz.skola.meteodenik.model.NalezeneMesto
import kotlinx.coroutines.flow.Flow

interface MeteoRepository {
    // 12. obrazovka čte vždy jen uložená data
    fun sledujMesta(): Flow<List<Mesto>>
    fun sledujPocasi(): Flow<Map<Int, MeteoZaznam>>
    fun sledujOvzdusi(id: Int): Flow<KvalitaVzduchu?>

    suspend fun pridejMesto(
        nazev: String,
        teplotaC: Double? = null,
        poznamka: String? = null,
        sirka: Double? = null,
        delka: Double? = null
    ): Boolean
    suspend fun smazMesto(id: Int)

    // 12. obnova zapisuje do db a vrací pouze případnou chybu
    suspend fun obnovPocasi(): DuvodSelhani?
    suspend fun obnovPocasiMesta(id: Int): DuvodSelhani?
    suspend fun obnovOvzdusiMesta(id: Int): DuvodSelhani?
    suspend fun najdiMesta(dotaz: String): VysledekSite<List<NalezeneMesto>>
}

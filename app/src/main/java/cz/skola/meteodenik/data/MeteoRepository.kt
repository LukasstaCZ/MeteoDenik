package cz.skola.meteodenik.data

import cz.skola.meteodenik.model.KvalitaVzduchu
import cz.skola.meteodenik.model.MeteoZaznam
import cz.skola.meteodenik.model.Mesto
import cz.skola.meteodenik.model.NalezeneMesto

interface MeteoRepository {
    suspend fun aktualniPocasi(mesto: Mesto, vynutitObnovu: Boolean = false): VysledekSite<MeteoZaznam>
    suspend fun najdiMesta(dotaz: String): VysledekSite<List<NalezeneMesto>>
    suspend fun kvalitaVzduchu(mesto: Mesto, vynutitObnovu: Boolean = false): VysledekSite<KvalitaVzduchu>
}

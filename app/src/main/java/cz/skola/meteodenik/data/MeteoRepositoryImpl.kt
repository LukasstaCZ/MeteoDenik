package cz.skola.meteodenik.data

import cz.skola.meteodenik.data.remote.GeoApi
import cz.skola.meteodenik.data.remote.MeteoApi
import cz.skola.meteodenik.data.remote.OvzdusiApi
import cz.skola.meteodenik.data.remote.Sit
import cz.skola.meteodenik.data.remote.toDomain
import cz.skola.meteodenik.model.KvalitaVzduchu
import cz.skola.meteodenik.model.MeteoZaznam
import cz.skola.meteodenik.model.Mesto
import cz.skola.meteodenik.model.NalezeneMesto
import java.util.concurrent.ConcurrentHashMap

class MeteoRepositoryImpl(
    private val meteoApi: MeteoApi = Sit.meteoApi,
    private val geoApi: GeoApi = Sit.geoApi,
    private val ovzdusiApi: OvzdusiApi = Sit.ovzdusiApi
) : MeteoRepository {
    private data class CacheZaznam<T>(val data: T, val cas: Long)
    private val pocasiCache = ConcurrentHashMap<String, CacheZaznam<MeteoZaznam>>()
    private val ovzdusiCache = ConcurrentHashMap<String, CacheZaznam<KvalitaVzduchu>>()

    private fun klic(mesto: Mesto): String = "${mesto.sirka},${mesto.delka}"
    private fun <T> aktualni(polozka: CacheZaznam<T>?): T? =
        polozka?.takeIf { System.currentTimeMillis() - it.cas < 10 * 60_000L }?.data

    override suspend fun aktualniPocasi(mesto: Mesto, vynutitObnovu: Boolean): VysledekSite<MeteoZaznam> {
        val sirka = mesto.sirka ?: return VysledekSite.Selhani(DuvodSelhani.CHYBA_POZADAVKU)
        val delka = mesto.delka ?: return VysledekSite.Selhani(DuvodSelhani.CHYBA_POZADAVKU)
        val klic = klic(mesto)
        if (!vynutitObnovu) aktualni(pocasiCache[klic])?.let { return VysledekSite.Uspech(it) }
        val vysledek = bezpecneVolani { meteoApi.aktualniPocasi(sirka, delka).toDomain() }
        if (vysledek is VysledekSite.Uspech) {
            pocasiCache[klic] = CacheZaznam(vysledek.data, System.currentTimeMillis())
        }
        return vysledek
    }

    override suspend fun najdiMesta(dotaz: String): VysledekSite<List<NalezeneMesto>> =
        bezpecneVolani { geoApi.najdiMesta(dotaz).results.map { it.toDomain() } }

    override suspend fun kvalitaVzduchu(mesto: Mesto, vynutitObnovu: Boolean): VysledekSite<KvalitaVzduchu> {
        val sirka = mesto.sirka ?: return VysledekSite.Selhani(DuvodSelhani.CHYBA_POZADAVKU)
        val delka = mesto.delka ?: return VysledekSite.Selhani(DuvodSelhani.CHYBA_POZADAVKU)
        val klic = klic(mesto)
        if (!vynutitObnovu) aktualni(ovzdusiCache[klic])?.let { return VysledekSite.Uspech(it) }
        val vysledek = bezpecneVolani { ovzdusiApi.aktualniStav(sirka, delka).toDomain() }
        if (vysledek is VysledekSite.Uspech) {
            ovzdusiCache[klic] = CacheZaznam(vysledek.data, System.currentTimeMillis())
        }
        return vysledek
    }
}

object Repozitare {
    val meteo: MeteoRepository by lazy { MeteoRepositoryImpl() }
}

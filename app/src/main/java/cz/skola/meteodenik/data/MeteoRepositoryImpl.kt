package cz.skola.meteodenik.data

import android.util.Log
import cz.skola.meteodenik.data.local.MestoDao
import cz.skola.meteodenik.data.local.MestoEntity
import cz.skola.meteodenik.data.local.OvzdusiDao
import cz.skola.meteodenik.data.local.ZaznamDao
import cz.skola.meteodenik.data.local.doDomeny
import cz.skola.meteodenik.data.local.doEntity
import cz.skola.meteodenik.data.remote.GeoApi
import cz.skola.meteodenik.data.remote.MeteoApi
import cz.skola.meteodenik.data.remote.OvzdusiApi
import cz.skola.meteodenik.data.remote.toDomain
import cz.skola.meteodenik.model.MeteoZaznam
import cz.skola.meteodenik.model.Mesto
import cz.skola.meteodenik.model.NalezeneMesto
import java.time.LocalDateTime
import javax.inject.Inject
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.first

class MeteoRepositoryImpl @Inject constructor(
    private val mesta: MestoDao,
    private val zaznamy: ZaznamDao,
    private val ovzdusi: OvzdusiDao,
    private val meteoApi: MeteoApi,
    private val geoApi: GeoApi,
    private val ovzdusiApi: OvzdusiApi
) : MeteoRepository {
    override fun sledujMesta(): Flow<List<Mesto>> =
        mesta.sledujMesta().map { seznam -> seznam.map { it.doDomeny() } }

    override fun sledujPocasi(): Flow<Map<Int, MeteoZaznam>> =
        zaznamy.sledujPosledni().map { seznam -> seznam.associate { it.mestoId to it.doDomeny() } }

    override fun sledujOvzdusi(id: Int) =
        ovzdusi.sledujOvzdusi(id).map { it?.doDomeny() }

    override suspend fun pridejMesto(
        nazev: String, teplotaC: Double?, poznamka: String?, sirka: Double?, delka: Double?
    ): Boolean {
        val ocisteny = nazev.trim()
        if (ocisteny.isEmpty() || mesta.existuje(ocisteny)) return false
        val id = mesta.vlozMesto(MestoEntity(
            nazev = ocisteny, teplotaC = teplotaC, poznamka = poznamka,
            sirka = sirka, delka = delka
        ))
        if (id == -1L) return false
        if (teplotaC != null) {
            zaznamy.vlozZaznam(MeteoZaznam(
                cas = LocalDateTime.now(), teplotaC = teplotaC, vlhkostProcent = 0,
                rychlostVetruKmH = 0.0, tlakHpa = null,
                stav = cz.skola.meteodenik.model.StavPocasi.NEZNAMY
            ).doEntity(id.toInt(), "Ruční záznam"))
        }
        return true
    }

    override suspend fun smazMesto(id: Int) { mesta.smazMesto(id) }

    // 12. geokódování přidaného města doplní souřadnice do databáze
    private suspend fun souradnice(mesto: MestoEntity): VysledekSite<Pair<Double, Double>> {
        if (mesto.sirka != null && mesto.delka != null) {
            return VysledekSite.Uspech(mesto.sirka to mesto.delka)
        }
        return when (val odpoved = bezpecneVolani {
            geoApi.najdiMesta(mesto.nazev).results.map { it.toDomain() }
        }) {
            is VysledekSite.Selhani -> odpoved
            is VysledekSite.Uspech -> {
                val nalezene = odpoved.data.firstOrNull {
                    it.nazev.equals(mesto.nazev, ignoreCase = true)
                } ?: odpoved.data.firstOrNull()
                if (nalezene == null) {
                    VysledekSite.Selhani(DuvodSelhani.CHYBA_POZADAVKU)
                } else {
                    mesta.nastavSouradnice(mesto.id, nalezene.sirka, nalezene.delka)
                    VysledekSite.Uspech(nalezene.sirka to nalezene.delka)
                }
            }
        }
    }

    private suspend fun nactiMesto(mesto: MestoEntity): DuvodSelhani? {
        val poloha = when (val odpoved = souradnice(mesto)) {
            is VysledekSite.Uspech -> odpoved.data
            is VysledekSite.Selhani -> return odpoved.duvod
        }
        return when (val vysledek = bezpecneVolani {
            meteoApi.aktualniPocasi(poloha.first, poloha.second).toDomain()
        }) {
            is VysledekSite.Uspech -> {
                zaznamy.vlozZaznam(vysledek.data.doEntity(mesto.id))
                null
            }
            is VysledekSite.Selhani -> {
                Log.w("Sit", "Počasí pro město ${mesto.id}: ${vysledek.duvod}")
                vysledek.duvod
            }
        }
    }

    override suspend fun obnovPocasi(): DuvodSelhani? = coroutineScope {
        // 12. každé město obnovujeme nezávisle, chyby nemažou poslední měření
        val id = mesta.sledujMesta().first().map { it.id }
        id.map { cislo -> async { mesta.podleId(cislo)?.let { nactiMesto(it) } } }
            .awaitAll().firstOrNull { it != null }
    }

    override suspend fun obnovPocasiMesta(id: Int): DuvodSelhani? =
        mesta.podleId(id)?.let { nactiMesto(it) }

    override suspend fun obnovOvzdusiMesta(id: Int): DuvodSelhani? {
        val mesto = mesta.podleId(id) ?: return DuvodSelhani.CHYBA_POZADAVKU
        val poloha = when (val odpoved = souradnice(mesto)) {
            is VysledekSite.Uspech -> odpoved.data
            is VysledekSite.Selhani -> return odpoved.duvod
        }
        return when (val odpoved = bezpecneVolani {
            ovzdusiApi.aktualniStav(poloha.first, poloha.second).toDomain()
        }) {
            is VysledekSite.Uspech -> {
                ovzdusi.uloz(odpoved.data.doEntity(id))
                null
            }
            is VysledekSite.Selhani -> odpoved.duvod
        }
    }

    override suspend fun najdiMesta(dotaz: String): VysledekSite<List<NalezeneMesto>> =
        bezpecneVolani { geoApi.najdiMesta(dotaz).results.map { it.toDomain() } }
}

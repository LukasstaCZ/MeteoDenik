package cz.skola.meteodenik.data.local

import cz.skola.meteodenik.model.KvalitaVzduchu
import cz.skola.meteodenik.model.MeteoZaznam
import cz.skola.meteodenik.model.Mesto
import cz.skola.meteodenik.model.StavPocasi

fun MestoEntity.doDomeny(): Mesto = Mesto(id, nazev, teplotaC, poznamka, sirka, delka)

fun MeteoZaznam.doEntity(mestoId: Int, zdroj: String = "Open-Meteo"): ZaznamEntity = ZaznamEntity(
    mestoId = mestoId,
    cas = cas,
    teplotaC = teplotaC,
    vlhkostProcent = vlhkostProcent,
    rychlostVetruKmH = rychlostVetruKmH,
    tlakHpa = tlakHpa,
    stav = stav.name,
    zdroj = zdroj
)

fun ZaznamEntity.doDomeny(): MeteoZaznam = MeteoZaznam(
    cas = cas,
    teplotaC = teplotaC,
    vlhkostProcent = vlhkostProcent,
    rychlostVetruKmH = rychlostVetruKmH,
    tlakHpa = tlakHpa,
    stav = StavPocasi.entries.firstOrNull { it.name == stav } ?: StavPocasi.NEZNAMY
)

fun KvalitaVzduchu.doEntity(mestoId: Int): OvzdusiEntity =
    OvzdusiEntity(mestoId, indexAqi, pm25, pm10)

fun OvzdusiEntity.doDomeny(): KvalitaVzduchu = KvalitaVzduchu(indexAqi, pm25, pm10)

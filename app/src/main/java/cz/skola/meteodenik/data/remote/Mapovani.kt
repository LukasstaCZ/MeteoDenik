package cz.skola.meteodenik.data.remote

import cz.skola.meteodenik.data.remote.dto.GeoMistoDto
import cz.skola.meteodenik.data.remote.dto.OvzdusiOdpovedDto
import cz.skola.meteodenik.data.remote.dto.PredpovedDto
import cz.skola.meteodenik.model.KvalitaVzduchu
import cz.skola.meteodenik.model.MeteoZaznam
import cz.skola.meteodenik.model.NalezeneMesto
import cz.skola.meteodenik.model.StavPocasi
import java.time.LocalDateTime

fun PredpovedDto.toDomain(): MeteoZaznam = MeteoZaznam(
    cas = LocalDateTime.parse(current.time),
    teplotaC = current.teplotaC,
    vlhkostProcent = current.vlhkostProcent,
    rychlostVetruKmH = current.rychlostVetruKmH,
    tlakHpa = current.tlakHpa,
    stav = when (current.kodPocasi) {
        0 -> StavPocasi.JASNO
        1, 2 -> StavPocasi.POLOJASNO
        3 -> StavPocasi.ZATAZENO
        45, 48 -> StavPocasi.MLHA
        51, 53, 55, 56, 57 -> StavPocasi.MRHOLENI
        61, 63, 65, 66, 67 -> StavPocasi.DEST
        71, 73, 75, 77 -> StavPocasi.SNEZENI
        80, 81, 82, 85, 86 -> StavPocasi.PREHANKY
        95, 96, 99 -> StavPocasi.BOURKA
        else -> StavPocasi.NEZNAMY
    }
)

fun GeoMistoDto.toDomain(): NalezeneMesto = NalezeneMesto(
    id = id, nazev = name, zeme = country, kraj = admin1,
    sirka = latitude, delka = longitude
)

fun OvzdusiOdpovedDto.toDomain(): KvalitaVzduchu = KvalitaVzduchu(
    indexAqi = current.usAqi, pm25 = current.pm25, pm10 = current.pm10
)

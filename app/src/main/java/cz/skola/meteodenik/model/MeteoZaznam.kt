package cz.skola.meteodenik.model

import java.time.LocalDateTime

data class MeteoZaznam(
    val cas: LocalDateTime,
    val teplotaC: Double,
    val vlhkostProcent: Int,
    val rychlostVetruKmH: Double,
    val tlakHpa: Double?,
    val stav: StavPocasi
) {
    val jePodNulou get() = teplotaC < 0.0
    val jeVetrno get() = rychlostVetruKmH >= 35.0
}

enum class StavPocasi {
    JASNO, POLOJASNO, ZATAZENO, MLHA, MRHOLENI,
    DEST, SNEZENI, PREHANKY, BOURKA, NEZNAMY
}

data class NalezeneMesto(
    val id: Long,
    val nazev: String,
    val zeme: String?,
    val kraj: String?,
    val sirka: Double,
    val delka: Double
)

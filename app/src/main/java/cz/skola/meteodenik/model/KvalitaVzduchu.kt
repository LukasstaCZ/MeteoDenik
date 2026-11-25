package cz.skola.meteodenik.model

// 11. stupeň kvality se odvozuje z naměřeného indexu
enum class StavOvzdusi { DOBRA, MIRNA, ZHORSENA, SPATNA, NEZNAMA }

data class KvalitaVzduchu(
    val indexAqi: Int?,
    val pm25: Double?,
    val pm10: Double?
) {
    val stav: StavOvzdusi get() = when (indexAqi) {
        null -> StavOvzdusi.NEZNAMA
        in 0..50 -> StavOvzdusi.DOBRA
        in 51..100 -> StavOvzdusi.MIRNA
        in 101..150 -> StavOvzdusi.ZHORSENA
        else -> StavOvzdusi.SPATNA
    }
    val jeZhorsena: Boolean get() = indexAqi != null && indexAqi > 100
}

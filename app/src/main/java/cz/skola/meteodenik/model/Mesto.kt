package cz.skola.meteodenik.model

// 11. město má i souřadnice pro předpověď
data class Mesto(
    val id: Int,
    val nazev: String,
    val teplotaC: Double? = null,
    val poznamka: String? = null,
    val sirka: Double? = null,
    val delka: Double? = null
)

package cz.skola.meteodenik.model

// 8. údaje jednoho města
data class Mesto(
    val id: Int,
    val nazev: String,
    val teplotaC: Double?,
    val poznamka: String? = null
)

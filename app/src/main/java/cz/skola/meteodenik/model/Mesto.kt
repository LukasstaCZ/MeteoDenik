package cz.skola.meteodenik.model

// 7. každé město má své id
data class Mesto(
    val id: Int,
    val nazev: String,
    val teplotaC: Double?
)

package cz.skola.meteodenik.ui.mesta

import cz.skola.meteodenik.data.DuvodSelhani
import cz.skola.meteodenik.data.Jednotka
import cz.skola.meteodenik.model.MeteoZaznam
import cz.skola.meteodenik.model.Mesto

// 11. úspěšná data se nemažou při síťové chybě
data class MestaUiState(
    val mesta: List<Mesto> = emptyList(),
    val pocasi: Map<Int, MeteoZaznam> = emptyMap(),
    val vybraneMestoId: Int? = null,
    val nacitaSe: Boolean = false,
    val chyba: DuvodSelhani? = null,
    val jednotka: Jednotka = Jednotka.CELSIUS
)

// 8. samostatné náhledy všech stavů obrazovky
sealed interface MestaUiStav {
    data object Nacitam : MestaUiStav
    data class Hotovo(val mesta: List<Mesto>) : MestaUiStav
    data class Chyba(val hlaska: Int) : MestaUiStav
}

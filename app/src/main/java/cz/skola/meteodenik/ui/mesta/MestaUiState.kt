package cz.skola.meteodenik.ui.mesta

import cz.skola.meteodenik.data.Jednotka
import cz.skola.meteodenik.model.Mesto

// 8. neměnný stav seznamu
data class MestaUiState(
    val mesta: List<Mesto> = emptyList(),
    val vybraneMestoId: Int? = null,
    val nacitaSe: Boolean = false,
    val chyba: Int? = null,
    val jednotka: Jednotka = Jednotka.CELSIUS
)

sealed interface MestaUiStav {
    data object Nacitam : MestaUiStav
    data class Hotovo(val mesta: List<Mesto>) : MestaUiStav
    data class Chyba(val hlaska: Int) : MestaUiStav
}

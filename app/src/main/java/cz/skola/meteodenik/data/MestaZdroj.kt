package cz.skola.meteodenik.data

import cz.skola.meteodenik.model.Mesto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class Jednotka { CELSIUS, FAHRENHEIT }

object MestaZdroj {
    // 11. teploty už nepochází z ukázkových hodnot
    private val _mesta = MutableStateFlow(
        listOf(
            Mesto(id = 1, nazev = "Praha", sirka = 50.0755, delka = 14.4378),
            Mesto(id = 2, nazev = "Zlín", sirka = 49.2265, delka = 17.6683),
            Mesto(id = 3, nazev = "Brno", sirka = 49.1951, delka = 16.6068)
        )
    )
    val mesta: StateFlow<List<Mesto>> = _mesta.asStateFlow()

    private val _jednotka = MutableStateFlow(Jednotka.CELSIUS)
    val jednotka: StateFlow<Jednotka> = _jednotka.asStateFlow()

    fun podleId(id: Int): Mesto? = _mesta.value.firstOrNull { it.id == id }

    fun existuje(nazev: String): Boolean = _mesta.value.any {
        it.nazev.trim().equals(nazev.trim(), ignoreCase = true)
    }

    fun pridej(
        nazev: String,
        teplotaC: Double? = null,
        poznamka: String? = null,
        sirka: Double? = null,
        delka: Double? = null
    ): Boolean {
        val ocisteny = nazev.trim()
        if (ocisteny.isEmpty() || existuje(ocisteny)) return false
        _mesta.update { seznam ->
            val noveId = (seznam.maxOfOrNull { it.id } ?: 0) + 1
            seznam + Mesto(noveId, ocisteny, teplotaC, poznamka, sirka, delka)
        }
        return true
    }

    fun nastavSouradnice(id: Int, sirka: Double, delka: Double) {
        _mesta.update { seznam ->
            seznam.map { if (it.id == id) it.copy(sirka = sirka, delka = delka) else it }
        }
    }

    fun smaz(id: Int) {
        _mesta.update { seznam -> seznam.filterNot { it.id == id } }
    }

    fun nastavJednotku(nova: Jednotka) {
        _jednotka.value = nova
    }
}

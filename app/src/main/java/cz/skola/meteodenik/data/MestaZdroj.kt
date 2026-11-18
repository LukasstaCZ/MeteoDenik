package cz.skola.meteodenik.data

import cz.skola.meteodenik.model.Mesto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class Jednotka { CELSIUS, FAHRENHEIT }

// 8. společný zdroj měst a jednotek
object MestaZdroj {
    private val _mesta = MutableStateFlow(
        listOf(
            Mesto(id = 1, nazev = "Praha", teplotaC = 21.5),
            Mesto(id = 2, nazev = "Zlín", teplotaC = 21.4),
            Mesto(id = 3, nazev = "Brno", teplotaC = 19.2)
        )
    )
    val mesta: StateFlow<List<Mesto>> = _mesta.asStateFlow()

    private val _jednotka = MutableStateFlow(Jednotka.CELSIUS)
    val jednotka: StateFlow<Jednotka> = _jednotka.asStateFlow()

    fun podleId(id: Int): Mesto? = _mesta.value.firstOrNull { it.id == id }

    fun existuje(nazev: String): Boolean = _mesta.value.any {
        it.nazev.trim().equals(nazev.trim(), ignoreCase = true)
    }

    fun pridej(nazev: String, teplotaC: Double? = null, poznamka: String? = null): Boolean {
        val ocisteny = nazev.trim()
        if (ocisteny.isEmpty() || existuje(ocisteny)) return false
        _mesta.update { seznam ->
            val noveId = (seznam.maxOfOrNull { it.id } ?: 0) + 1
            seznam + Mesto(noveId, ocisteny, teplotaC, poznamka)
        }
        return true
    }

    fun smaz(id: Int) {
        _mesta.update { seznam -> seznam.filterNot { it.id == id } }
    }

    fun nastavJednotku(nova: Jednotka) {
        _jednotka.value = nova
    }
}

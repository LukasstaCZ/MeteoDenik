package cz.skola.meteodenik.ui.hledani

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cz.skola.meteodenik.data.DuvodSelhani
import cz.skola.meteodenik.data.Repozitare
import cz.skola.meteodenik.data.VysledekSite
import cz.skola.meteodenik.model.NalezeneMesto
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.stateIn

data class HledaniUiState(
    val dotaz: String = "",
    val nacitaSe: Boolean = false,
    val nalezena: List<NalezeneMesto> = emptyList(),
    val chyba: DuvodSelhani? = null
)

class HledaniViewModel : ViewModel() {
    private val dotaz = MutableStateFlow("")
    private val nacitaSe = MutableStateFlow(false)

    // 11. během psaní se starý požadavek ruší
    @OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<HledaniUiState> = dotaz
        .debounce(400)
        .map { it.trim() }
        .distinctUntilChanged()
        .mapLatest { hledany ->
            if (hledany.length < 2) {
                HledaniUiState(dotaz = hledany)
            } else {
                nacitaSe.value = true
                try {
                    when (val vysledek = Repozitare.meteo.najdiMesta(hledany)) {
                        is VysledekSite.Uspech -> HledaniUiState(dotaz = hledany, nalezena = vysledek.data)
                        is VysledekSite.Selhani -> HledaniUiState(dotaz = hledany, chyba = vysledek.duvod)
                    }
                } finally {
                    nacitaSe.value = false
                }
            }
        }
        .combine(nacitaSe) { stav, nacita -> stav.copy(nacitaSe = nacita) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HledaniUiState())

    val aktualniDotaz: StateFlow<String> = dotaz

    fun nastavDotaz(novy: String) { dotaz.value = novy }
}

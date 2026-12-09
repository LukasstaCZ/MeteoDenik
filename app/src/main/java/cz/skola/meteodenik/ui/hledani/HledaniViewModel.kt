package cz.skola.meteodenik.ui.hledani

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cz.skola.meteodenik.data.DuvodSelhani
import cz.skola.meteodenik.data.MeteoRepository
import cz.skola.meteodenik.data.VysledekSite
import cz.skola.meteodenik.model.NalezeneMesto
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class HledaniUiState(
    val dotaz: String = "",
    val hledaSe: Boolean = false,
    val navrhy: List<NalezeneMesto> = emptyList(),
    val chyba: DuvodSelhani? = null
)

@HiltViewModel
class HledaniViewModel @Inject constructor(private val repository: MeteoRepository) : ViewModel() {
    // 9. dotaz zůstává ve viewmodelu, protože řídí hledání i po návratu na obrazovku
    private val dotaz = MutableStateFlow("")
    val aktualniDotaz: StateFlow<String> = dotaz

    @OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<HledaniUiState> = dotaz
        .debounce(400)
        .map { it.trim() }
        .distinctUntilChanged()
        .flatMapLatest { hledany ->
            flow {
                if (hledany.length < 2) {
                    emit(HledaniUiState(dotaz = hledany))
                } else {
                    emit(HledaniUiState(dotaz = hledany, hledaSe = true))
                    Log.i("Hledani", "Skutečný dotaz: $hledany")
                    try {
                        val stav = when (val vysledek = repository.najdiMesta(hledany)) {
                            is VysledekSite.Uspech -> HledaniUiState(dotaz = hledany, navrhy = vysledek.data)
                            is VysledekSite.Selhani -> HledaniUiState(dotaz = hledany, chyba = vysledek.duvod)
                        }
                        emit(stav)
                    } catch (e: CancellationException) {
                        Log.i("Hledani", "Zrušen dotaz: $hledany")
                        throw e
                    }
                }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HledaniUiState())

    fun nastavDotaz(novy: String) { dotaz.value = novy }

    fun pridejMesto(mesto: NalezeneMesto, onPridano: () -> Unit) {
        viewModelScope.launch {
            val uspech = repository.pridejMesto(
                nazev = mesto.nazev, sirka = mesto.sirka, delka = mesto.delka
            )
            if (uspech) onPridano()
        }
    }
}

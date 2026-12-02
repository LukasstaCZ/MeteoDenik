package cz.skola.meteodenik.ui.mesta

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cz.skola.meteodenik.data.DuvodSelhani
import cz.skola.meteodenik.data.MeteoRepository
import cz.skola.meteodenik.data.Nastaveni
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val KLIC_VYBRANE_MESTO = "vybraneMestoId"

private data class StavObnovy(val nacitaSe: Boolean = true, val chyba: DuvodSelhani? = null)

@HiltViewModel
class MestaViewModel @Inject constructor(
    private val repository: MeteoRepository,
    private val nastaveni: Nastaveni,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {
    private val vybraneId = savedStateHandle.getStateFlow<Int?>(KLIC_VYBRANE_MESTO, null)
    private val obnovaStav = MutableStateFlow(StavObnovy())
    private var obnova: Job? = null

    // 12. data tečou pouze z room a nastavení z datastore
    val uiState: StateFlow<MestaUiState> = combine(
        repository.sledujMesta(), repository.sledujPocasi(), nastaveni.jednotka, vybraneId
    ) { mesta, pocasi, jednotka, id ->
        MestaUiState(mesta = mesta, pocasi = pocasi, jednotka = jednotka, vybraneMestoId = id)
    }.combine(obnovaStav) { stav, akce ->
        stav.copy(nacitaSe = akce.nacitaSe, chyba = akce.chyba)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), MestaUiState(nacitaSe = true))

    init {
        zkusitZnovu()
        viewModelScope.launch {
            var predchoziId: Set<Int>? = null
            repository.sledujMesta().collect { seznam ->
                val aktualniId = seznam.map { it.id }.toSet()
                if (predchoziId != null && (aktualniId - predchoziId!!).isNotEmpty()) {
                    zkusitZnovu()
                }
                predchoziId = aktualniId
            }
        }
    }

    fun zkusitZnovu() {
        obnova?.cancel()
        obnova = viewModelScope.launch {
            obnovaStav.value = StavObnovy(nacitaSe = true)
            try {
                val chyba = repository.obnovPocasi()
                obnovaStav.value = StavObnovy(nacitaSe = false, chyba = chyba)
            } finally {
                if (obnovaStav.value.nacitaSe) obnovaStav.value = obnovaStav.value.copy(nacitaSe = false)
            }
        }
    }

    fun simulovatChybu() {
        obnovaStav.value = StavObnovy(false, DuvodSelhani.JINA_CHYBA_SITE)
    }

    fun vyberMesto(id: Int) { savedStateHandle[KLIC_VYBRANE_MESTO] = id }

    fun pridejMesto(nazev: String, onVysledek: (Boolean) -> Unit) {
        viewModelScope.launch {
            val uspech = repository.pridejMesto(nazev)
            onVysledek(uspech)
        }
    }

    fun smazMesto(id: Int) { viewModelScope.launch { repository.smazMesto(id) } }

    override fun onCleared() {
        Log.d("Stav", "MestaViewModel onCleared")
        super.onCleared()
    }
}

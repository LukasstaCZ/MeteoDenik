package cz.skola.meteodenik.ui.mesta

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cz.skola.meteodenik.R
import cz.skola.meteodenik.data.MestaZdroj
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val KLIC_VYBRANE_MESTO = "vybraneMestoId"

class MestaViewModel(private val savedStateHandle: SavedStateHandle) : ViewModel() {
    private val vybraneId = savedStateHandle.getStateFlow<Int?>(KLIC_VYBRANE_MESTO, null)

    // 8. stav teče jen z viewmodelu do ui
    private val _uiState = MutableStateFlow(
        MestaUiState(
            mesta = MestaZdroj.mesta.value,
            jednotka = MestaZdroj.jednotka.value
        )
    )
    val uiState: StateFlow<MestaUiState> = _uiState.asStateFlow()

    private val rezim = MutableStateFlow<MestaUiStav>(MestaUiStav.Nacitam)
    val obrazovkaStav: StateFlow<MestaUiStav> = combine(
        rezim,
        MestaZdroj.mesta
    ) { aktualni, mesta ->
        when (aktualni) {
            MestaUiStav.Nacitam -> MestaUiStav.Nacitam
            is MestaUiStav.Hotovo -> MestaUiStav.Hotovo(mesta)
            is MestaUiStav.Chyba -> aktualni
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), MestaUiStav.Nacitam)

    private var nacitaciUloha: Job? = null

    init {
        viewModelScope.launch {
            combine(MestaZdroj.mesta, vybraneId, MestaZdroj.jednotka) { mesta, id, jednotka ->
                MestaUiState(mesta = mesta, vybraneMestoId = id, jednotka = jednotka)
            }.collect { aktualni -> _uiState.value = aktualni }
        }
        zkusitZnovu()
    }

    fun zkusitZnovu() {
        nacitaciUloha?.cancel()
        nacitaciUloha = viewModelScope.launch {
            rezim.value = MestaUiStav.Nacitam
            delay(1_500)
            rezim.value = MestaUiStav.Hotovo(MestaZdroj.mesta.value)
        }
    }

    fun simulovatChybu() {
        nacitaciUloha?.cancel()
        // 8. hlášku překládá ui podle jazyka aplikace
        rezim.value = MestaUiStav.Chyba(R.string.mesta_chyba_simulovana)
    }

    fun vyberMesto(id: Int) {
        savedStateHandle[KLIC_VYBRANE_MESTO] = id
    }

    fun pridejMesto(nazev: String): Boolean = MestaZdroj.pridej(nazev)

    fun smazMesto(id: Int) = MestaZdroj.smaz(id)

    override fun onCleared() {
        Log.d("Stav", "onCleared")
        super.onCleared()
    }
}

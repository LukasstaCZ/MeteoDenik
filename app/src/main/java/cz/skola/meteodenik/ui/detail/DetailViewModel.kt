package cz.skola.meteodenik.ui.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import cz.skola.meteodenik.data.DuvodSelhani
import cz.skola.meteodenik.data.Jednotka
import cz.skola.meteodenik.data.MeteoRepository
import cz.skola.meteodenik.data.Nastaveni
import cz.skola.meteodenik.model.KvalitaVzduchu
import cz.skola.meteodenik.model.MeteoZaznam
import cz.skola.meteodenik.model.Mesto
import cz.skola.meteodenik.navigace.Detail
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class DetailUiState(
    val mesto: Mesto? = null,
    val pocasi: MeteoZaznam? = null,
    val ovzdusi: KvalitaVzduchu? = null,
    val jednotka: Jednotka = Jednotka.CELSIUS,
    val nacitaSe: Boolean = false,
    val chyba: DuvodSelhani? = null
)

private data class ObnovaDetailu(val nacitaSe: Boolean = false, val chyba: DuvodSelhani? = null)

@HiltViewModel
class DetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: MeteoRepository,
    private val nastaveni: Nastaveni
) : ViewModel() {
    private val argumenty: Detail = savedStateHandle.toRoute()
    private val stavObnovy = MutableStateFlow(ObnovaDetailu())
    private var obnova: Job? = null

    val uiState: StateFlow<DetailUiState> = combine(
        repository.sledujMesta().map { mesta -> mesta.firstOrNull { it.id == argumenty.mestoId } },
        repository.sledujPocasi().map { it[argumenty.mestoId] },
        repository.sledujOvzdusi(argumenty.mestoId),
        nastaveni.jednotka
    ) { mesto, pocasi, ovzdusi, jednotka ->
        DetailUiState(mesto = mesto, pocasi = pocasi, ovzdusi = ovzdusi, jednotka = jednotka)
    }.combine(stavObnovy) { stav, obnova ->
        stav.copy(nacitaSe = obnova.nacitaSe, chyba = obnova.chyba)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DetailUiState())

    init { zkusitZnovu() }

    fun zkusitZnovu() {
        obnova?.cancel()
        obnova = viewModelScope.launch {
            stavObnovy.value = ObnovaDetailu(nacitaSe = true)
            try {
                val chybaPocasi = repository.obnovPocasiMesta(argumenty.mestoId)
                val chybaOvzdusi = repository.obnovOvzdusiMesta(argumenty.mestoId)
                stavObnovy.value = ObnovaDetailu(chyba = chybaPocasi ?: chybaOvzdusi)
            } finally {
                if (stavObnovy.value.nacitaSe) stavObnovy.value = stavObnovy.value.copy(nacitaSe = false)
            }
        }
    }
}

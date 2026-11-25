package cz.skola.meteodenik.ui.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import cz.skola.meteodenik.data.DuvodSelhani
import cz.skola.meteodenik.data.MestaZdroj
import cz.skola.meteodenik.data.Repozitare
import cz.skola.meteodenik.data.VysledekSite
import cz.skola.meteodenik.model.KvalitaVzduchu
import cz.skola.meteodenik.model.MeteoZaznam
import cz.skola.meteodenik.model.Mesto
import cz.skola.meteodenik.navigace.Detail
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// 11. detail čte stejnou cache jako seznam
data class DetailUiState(
    val mesto: Mesto? = null,
    val pocasi: MeteoZaznam? = null,
    val ovzdusi: KvalitaVzduchu? = null,
    val nacitaSe: Boolean = false,
    val chyba: DuvodSelhani? = null
)

class DetailViewModel(savedStateHandle: SavedStateHandle) : ViewModel() {
    private val argumenty: Detail = savedStateHandle.toRoute()
    private val _pocasi = MutableStateFlow<MeteoZaznam?>(null)
    private val _ovzdusi = MutableStateFlow<KvalitaVzduchu?>(null)
    private val _nacita = MutableStateFlow(false)
    private val _chyba = MutableStateFlow<DuvodSelhani?>(null)

    private val mestoFlow = MestaZdroj.mesta.map { mesta ->
        mesta.firstOrNull { it.id == argumenty.mestoId }
    }

    val uiState: StateFlow<DetailUiState> = mestoFlow
        .combine(_pocasi) { mesto, pocasi -> DetailUiState(mesto = mesto, pocasi = pocasi) }
        .combine(_ovzdusi) { stav, ovzdusi -> stav.copy(ovzdusi = ovzdusi) }
        .combine(_nacita) { stav, nacita -> stav.copy(nacitaSe = nacita) }
        .combine(_chyba) { stav, chyba -> stav.copy(chyba = chyba) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000),
            DetailUiState(mesto = MestaZdroj.podleId(argumenty.mestoId)))

    init {
        viewModelScope.launch {
            mestoFlow.collectLatest { mesto ->
                if (mesto != null) nacti(mesto, false)
            }
        }
    }

    private suspend fun nacti(mesto: Mesto, vynutit: Boolean) {
        if (mesto.sirka == null || mesto.delka == null) return
        _nacita.value = true
        _chyba.value = null
        try {
            when (val pocasi = Repozitare.meteo.aktualniPocasi(mesto, vynutit)) {
                is VysledekSite.Uspech -> _pocasi.value = pocasi.data
                is VysledekSite.Selhani -> _chyba.value = pocasi.duvod
            }
            when (val ovzdusi = Repozitare.meteo.kvalitaVzduchu(mesto, vynutit)) {
                is VysledekSite.Uspech -> _ovzdusi.value = ovzdusi.data
                is VysledekSite.Selhani -> {
                    if (_chyba.value == null) _chyba.value = ovzdusi.duvod
                }
            }
        } finally {
            _nacita.value = false
        }
    }

    fun zkusitZnovu() {
        MestaZdroj.podleId(argumenty.mestoId)?.let { mesto ->
            viewModelScope.launch { nacti(mesto, true) }
        }
    }
}

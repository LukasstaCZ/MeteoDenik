package cz.skola.meteodenik.ui.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import cz.skola.meteodenik.data.MestaZdroj
import cz.skola.meteodenik.model.Mesto
import cz.skola.meteodenik.navigace.Detail
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class DetailUiState(val mesto: Mesto? = null)

class DetailViewModel(savedStateHandle: SavedStateHandle) : ViewModel() {
    private val argumenty: Detail = savedStateHandle.toRoute()

    // 8. id se načítá z uloženého argumentu navigace
    val uiState: StateFlow<DetailUiState> = MestaZdroj.mesta
        .map { mesta -> DetailUiState(mesta.firstOrNull { it.id == argumenty.mestoId }) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = DetailUiState(MestaZdroj.podleId(argumenty.mestoId))
        )
}

package cz.skola.meteodenik.ui.mesta

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cz.skola.meteodenik.data.HistorieZdroj
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

@HiltViewModel
class HistorieViewModel @Inject constructor(
    private val zdroj: HistorieZdroj
) : ViewModel() {
    private val _stav = MutableStateFlow(HistorieUiState())
    val stav: StateFlow<HistorieUiState> = _stav.asStateFlow()

    fun nactiHistorii() {
        if (_stav.value.nacitaSe) return
        viewModelScope.launch {
            _stav.value = HistorieUiState(nacitaSe = true)
            Log.i("Vlakna", "historie viewmodel: ${Thread.currentThread().name}")
            try {
                val hodnoty = zdroj.tydenniHistorie("Zlín")
                _stav.value = HistorieUiState(hodnoty = hodnoty)
            } catch (e: CancellationException) {
                // 9. zrušení se nikdy nesmí spolknout
                _stav.value = _stav.value.copy(nacitaSe = false)
                throw e
            } catch (e: Exception) {
                _stav.value = HistorieUiState(chyba = e.message ?: "Neznámá chyba")
            }
        }
    }
}

package cz.skola.meteodenik.ui.nastaveni

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cz.skola.meteodenik.data.Jednotka
import cz.skola.meteodenik.data.Nastaveni
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class NastaveniViewModel @Inject constructor(private val nastaveni: Nastaveni) : ViewModel() {
    val jednotka: StateFlow<Jednotka> = nastaveni.jednotka.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5_000), Jednotka.CELSIUS
    )
    fun nastavJednotku(jednotka: Jednotka) {
        viewModelScope.launch { nastaveni.nastavJednotku(jednotka) }
    }
}

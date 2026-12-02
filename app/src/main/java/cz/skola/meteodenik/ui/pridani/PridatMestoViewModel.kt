package cz.skola.meteodenik.ui.pridani

import androidx.lifecycle.ViewModel
import cz.skola.meteodenik.data.MeteoRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class PridatMestoViewModel @Inject constructor(private val repository: MeteoRepository) : ViewModel() {
    suspend fun uloz(nazev: String, teplota: Double?, poznamka: String): Boolean =
        repository.pridejMesto(nazev, teplota, poznamka)
}

package cz.skola.meteodenik.ui.mesta

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cz.skola.meteodenik.data.DuvodSelhani
import cz.skola.meteodenik.data.MestaZdroj
import cz.skola.meteodenik.data.Repozitare
import cz.skola.meteodenik.data.VysledekSite
import cz.skola.meteodenik.model.MeteoZaznam
import cz.skola.meteodenik.model.Mesto
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val KLIC_VYBRANE_MESTO = "vybraneMestoId"

class MestaViewModel(private val savedStateHandle: SavedStateHandle) : ViewModel() {
    private val vybraneId = savedStateHandle.getStateFlow<Int?>(KLIC_VYBRANE_MESTO, null)
    private val _pocasi = MutableStateFlow<Map<Int, MeteoZaznam>>(emptyMap())
    private val _nacitaSe = MutableStateFlow(false)
    private val _chyba = MutableStateFlow<DuvodSelhani?>(null)
    private var obnova: Job? = null
    private val geokodovaneId = mutableSetOf<Int>()

    private val zaklad = combine(MestaZdroj.mesta, MestaZdroj.jednotka, vybraneId) { mesta, jednotka, id ->
        MestaUiState(mesta = mesta, vybraneMestoId = id, jednotka = jednotka)
    }

    val uiState: StateFlow<MestaUiState> = zaklad
        .combine(_pocasi) { stav, pocasi -> stav.copy(pocasi = pocasi) }
        .combine(_nacitaSe) { stav, nacita -> stav.copy(nacitaSe = nacita) }
        .combine(_chyba) { stav, chyba -> stav.copy(chyba = chyba) }
        .stateIn(
            viewModelScope, SharingStarted.WhileSubscribed(5_000),
            MestaUiState(mesta = MestaZdroj.mesta.value, jednotka = MestaZdroj.jednotka.value)
        )

    init {
        // 11. nově přidaná města se načtou automaticky
        viewModelScope.launch {
            MestaZdroj.mesta.collectLatest { seznam ->
                val bezSouradnic = seznam.firstOrNull {
                    (it.sirka == null || it.delka == null) && it.id !in geokodovaneId
                }
                if (bezSouradnic != null) {
                    geokodovaneId.add(bezSouradnic.id)
                    when (val vysledek = Repozitare.meteo.najdiMesta(bezSouradnic.nazev)) {
                        is VysledekSite.Uspech -> {
                            val nalezene = vysledek.data.firstOrNull {
                                it.nazev.equals(bezSouradnic.nazev, ignoreCase = true)
                            } ?: vysledek.data.firstOrNull()
                            if (nalezene != null) {
                                MestaZdroj.nastavSouradnice(bezSouradnic.id, nalezene.sirka, nalezene.delka)
                                return@collectLatest
                            }
                        }
                        is VysledekSite.Selhani -> _chyba.value = vysledek.duvod
                    }
                }
                val nenactena = seznam.filter { it.sirka != null && it.delka != null && it.id !in _pocasi.value }
                if (nenactena.isNotEmpty()) nacti(nenactena, false)
            }
        }
    }

    private suspend fun nacti(mesta: List<Mesto>, vynutit: Boolean) {
        if (mesta.isEmpty()) return
        _nacitaSe.value = true
        _chyba.value = null
        try {
            // 11. každé město vytvoří vlastní požadavek
            val odpovedi = coroutineScope {
                mesta.map { mesto ->
                    async { mesto.id to Repozitare.meteo.aktualniPocasi(mesto, vynutit) }
                }.awaitAll()
            }
            var prvniChyba: DuvodSelhani? = null
            val nove = mutableMapOf<Int, MeteoZaznam>()
            for ((id, vysledek) in odpovedi) {
                when (vysledek) {
                    is VysledekSite.Uspech -> nove[id] = vysledek.data
                    is VysledekSite.Selhani -> {
                        if (prvniChyba == null) prvniChyba = vysledek.duvod
                        Log.w("Sit", "Počasí pro město $id: ${vysledek.duvod}")
                    }
                }
            }
            _pocasi.value = _pocasi.value + nove
            _chyba.value = prvniChyba
        } finally {
            _nacitaSe.value = false
        }
    }

    fun zkusitZnovu() {
        obnova?.cancel()
        obnova = viewModelScope.launch {
            nacti(MestaZdroj.mesta.value.filter { it.sirka != null && it.delka != null }, true)
        }
    }

    fun simulovatChybu() {
        _chyba.value = DuvodSelhani.JINA_CHYBA_SITE
    }

    fun vyberMesto(id: Int) {
        savedStateHandle[KLIC_VYBRANE_MESTO] = id
    }

    fun pridejMesto(nazev: String): Boolean = MestaZdroj.pridej(nazev)

    fun smazMesto(id: Int) = MestaZdroj.smaz(id)

    override fun onCleared() {
        Log.d("Stav", "MestaViewModel onCleared")
        super.onCleared()
    }
}

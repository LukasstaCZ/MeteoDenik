package cz.skola.meteodenik.ui.mesta

import androidx.lifecycle.SavedStateHandle
import cz.skola.meteodenik.data.DuvodSelhani
import cz.skola.meteodenik.data.Jednotka
import cz.skola.meteodenik.data.MeteoRepository
import cz.skola.meteodenik.data.Nastaveni
import cz.skola.meteodenik.data.VysledekSite
import cz.skola.meteodenik.model.KvalitaVzduchu
import cz.skola.meteodenik.model.MeteoZaznam
import cz.skola.meteodenik.model.Mesto
import cz.skola.meteodenik.model.NalezeneMesto
import cz.skola.meteodenik.model.StavPocasi
import java.time.LocalDateTime
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MestaViewModelTest {
    private val dispatcher = StandardTestDispatcher()

    @Before fun nastav() { Dispatchers.setMain(dispatcher) }
    @After fun uklid() { Dispatchers.resetMain() }

    @Test fun nacitaniJePocatecniStav() = runTest(dispatcher) {
        val vm = MestaViewModel(FakeRepository(), FakeNastaveni(), SavedStateHandle())
        assertTrue(vm.uiState.value.nacitaSe)
    }

    @Test fun uspechZobraziDataZDatabazovehoFlow() = runTest(dispatcher) {
        val repo = FakeRepository()
        val vm = MestaViewModel(repo, FakeNastaveni(), SavedStateHandle())
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect() }
        advanceUntilIdle()
        assertFalse(vm.uiState.value.nacitaSe)
        assertEquals("Praha", vm.uiState.value.mesta.single().nazev)
        assertEquals(20.0, vm.uiState.value.pocasi[1]?.teplotaC ?: Double.NaN, 0.001)
        assertEquals(null, vm.uiState.value.chyba)
    }

    @Test fun chybaNeodstraniPosledniZaznam() = runTest(dispatcher) {
        val repo = FakeRepository().apply { pristiChyba = DuvodSelhani.BEZ_PRIPOJENI }
        val vm = MestaViewModel(repo, FakeNastaveni(), SavedStateHandle())
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect() }
        advanceUntilIdle()
        assertEquals(DuvodSelhani.BEZ_PRIPOJENI, vm.uiState.value.chyba)
        assertEquals(20.0, vm.uiState.value.pocasi[1]?.teplotaC ?: Double.NaN, 0.001)
        assertFalse(vm.uiState.value.nacitaSe)
    }

    @Test fun opakovanaUspesnaObnovaVymazeChybu() = runTest(dispatcher) {
        val repo = FakeRepository().apply { pristiChyba = DuvodSelhani.BEZ_PRIPOJENI }
        val vm = MestaViewModel(repo, FakeNastaveni(), SavedStateHandle())
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect() }
        advanceUntilIdle()
        assertEquals(DuvodSelhani.BEZ_PRIPOJENI, vm.uiState.value.chyba)
        repo.pristiChyba = null
        vm.zkusitZnovu()
        advanceUntilIdle()
        assertEquals(null, vm.uiState.value.chyba)
        assertEquals(2, repo.pocetObnov)
    }
}

private class FakeNastaveni : Nastaveni {
    override val jednotka = MutableStateFlow(Jednotka.CELSIUS)
    override suspend fun nastavJednotku(nova: Jednotka) { jednotka.value = nova }
}

private class FakeRepository : MeteoRepository {
    var pristiChyba: DuvodSelhani? = null
    var pocetObnov: Int = 0
    private val mesta = MutableStateFlow(listOf(Mesto(1, "Praha", sirka = 50.0755, delka = 14.4378)))
    private val pocasi = MutableStateFlow(mapOf(1 to MeteoZaznam(
        LocalDateTime.of(2026, 12, 2, 12, 0), 20.0, 60, 10.0, 1010.0, StavPocasi.JASNO
    )))
    override fun sledujMesta() = mesta
    override fun sledujPocasi() = pocasi
    override fun sledujOvzdusi(id: Int) = MutableStateFlow<KvalitaVzduchu?>(null)
    override suspend fun pridejMesto(
        nazev: String, teplotaC: Double?, poznamka: String?, sirka: Double?, delka: Double?
    ): Boolean = true
    override suspend fun smazMesto(id: Int) { mesta.value = mesta.value.filterNot { it.id == id } }
    override suspend fun obnovPocasi(): DuvodSelhani? { pocetObnov++; return pristiChyba }
    override suspend fun obnovPocasiMesta(id: Int) = pristiChyba
    override suspend fun obnovOvzdusiMesta(id: Int) = pristiChyba
    override suspend fun najdiMesta(dotaz: String): VysledekSite<List<NalezeneMesto>> =
        VysledekSite.Uspech(emptyList())
}

package cz.skola.meteodenik.rozbite

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import cz.skola.meteodenik.R
import cz.skola.meteodenik.model.Mesto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class OpravenyUiState(val mesta: List<Mesto> = emptyList())

class OpravenyViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(OpravenyUiState())
    val uiState: StateFlow<OpravenyUiState> = _uiState.asStateFlow()

    fun nacti() {
        _uiState.value = OpravenyUiState(
            listOf(Mesto(1, "Zlín", 21.4), Mesto(2, "Brno", 23.1))
        )
    }

    fun vymaz() { _uiState.value = OpravenyUiState() }
}

// 8. opravená ukázka z debugovacího cvičení
@Composable
fun RozbityGraf() {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = "seznam") {
        composable("seznam") {
            OpravenySeznam(onMestoKliknuto = { id ->
                navController.navigate("detail/$id") { launchSingleTop = true }
            })
        }
        composable("detail/{id}") { polozka ->
            val id = polozka.arguments?.getString("id")?.toIntOrNull()
            Column(modifier = Modifier.padding(16.dp)) {
                Text(stringResource(R.string.debug_detail_id, id ?: 0))
                Button(onClick = { navController.popBackStack() }) {
                    Text(stringResource(R.string.zpet))
                }
            }
        }
    }
}

@Composable
private fun OpravenySeznam(
    onMestoKliknuto: (Int) -> Unit,
    viewModel: OpravenyViewModel = viewModel()
) {
    val stav by viewModel.uiState.collectAsStateWithLifecycle()
    // 8. počítadlo přežije rotaci
    var pocetOtevreni by rememberSaveable { mutableIntStateOf(0) }
    Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(stringResource(R.string.debug_pocet_detailu, pocetOtevreni))
        Button(onClick = viewModel::nacti) { Text(stringResource(R.string.debug_nacist)) }
        Button(onClick = viewModel::vymaz) { Text(stringResource(R.string.debug_vymazat)) }
        stav.mesta.forEach { mesto ->
            Text(
                text = mesto.nazev,
                modifier = Modifier.clickable {
                    pocetOtevreni++
                    onMestoKliknuto(mesto.id)
                }.padding(vertical = 12.dp)
            )
        }
    }
}

package cz.skola.meteodenik.ui.pridani

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import cz.skola.meteodenik.R
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PridatMestoObrazovka(
    onUlozeno: () -> Unit,
    onZpet: () -> Unit,
    viewModel: PridatMestoViewModel = hiltViewModel()
) {
    val scope = rememberCoroutineScope()
    // 8. celý formulář se ukládá jako jeden objekt
    var koncept by rememberSaveable { mutableStateOf(RozepsanyZaznam()) }
    // 8. alternativa bez parcelize používá listSaver
    // var koncept by rememberSaveable(stateSaver = zaznamListSaver) { mutableStateOf(RozepsanyZaznam()) }
    var chybnyNazev by rememberSaveable { mutableStateOf(false) }
    var chybnaTeplota by rememberSaveable { mutableStateOf(false) }

    Scaffold(topBar = {
        TopAppBar(
            title = { Text(stringResource(R.string.pridani_titulek)) },
            navigationIcon = { TextButton(onClick = onZpet) { Text(stringResource(R.string.zpet)) } }
        )
    }) { insets ->
        Column(
            modifier = Modifier.fillMaxSize().padding(insets).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = koncept.nazev,
                onValueChange = {
                    koncept = koncept.copy(nazev = it)
                    chybnyNazev = false
                },
                label = { Text(stringResource(R.string.mesto_pole_label)) },
                isError = chybnyNazev,
                supportingText = if (chybnyNazev) {
                    { Text(stringResource(R.string.mesto_duplikat)) }
                } else null,
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            OutlinedTextField(
                value = koncept.poznamka,
                onValueChange = { koncept = koncept.copy(poznamka = it) },
                label = { Text(stringResource(R.string.pridani_poznamka)) },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2
            )
            OutlinedTextField(
                value = koncept.teplota,
                onValueChange = {
                    koncept = koncept.copy(teplota = it)
                    chybnaTeplota = false
                },
                label = { Text(stringResource(R.string.pridani_teplota)) },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                isError = chybnaTeplota,
                supportingText = if (chybnaTeplota) {
                    { Text(stringResource(R.string.pridani_spatna_teplota)) }
                } else null
            )
            Button(
                onClick = {
                    val textTeploty = koncept.teplota.trim().replace(',', '.')
                    val teplota = textTeploty.toDoubleOrNull()
                    chybnaTeplota = textTeploty.isNotEmpty() && teplota == null
                    if (!chybnaTeplota) {
                        scope.launch {
                            if (viewModel.uloz(koncept.nazev, teplota, koncept.poznamka)) {
                                onUlozeno()
                            } else {
                                chybnyNazev = true
                            }
                        }
                    }
                },
                enabled = koncept.nazev.isNotBlank(),
                modifier = Modifier.fillMaxWidth()
            ) { Text(stringResource(R.string.pridani_ulozit)) }
        }
    }
}

package cz.skola.meteodenik.ui.hledani

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ListItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import cz.skola.meteodenik.R
import cz.skola.meteodenik.data.MestaZdroj
import cz.skola.meteodenik.model.NalezeneMesto
import cz.skola.meteodenik.ui.textProUzivatele

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HledaniObrazovka(
    onZpet: () -> Unit,
    onMestoPridano: () -> Unit,
    viewModel: HledaniViewModel = viewModel()
) {
    val stav by viewModel.uiState.collectAsStateWithLifecycle()
    val dotaz by viewModel.aktualniDotaz.collectAsStateWithLifecycle()

    Scaffold(topBar = {
        TopAppBar(
            title = { Text(stringResource(R.string.hledani_nadpis)) },
            navigationIcon = { TextButton(onClick = onZpet) { Text(stringResource(R.string.zpet)) } }
        )
    }) { insets ->
        Column(Modifier.fillMaxSize().padding(insets).padding(horizontal = 16.dp)) {
            OutlinedTextField(
                value = dotaz,
                onValueChange = viewModel::nastavDotaz,
                label = { Text(stringResource(R.string.hledani_zadejte)) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            if (stav.nacitaSe) LinearProgressIndicator(Modifier.fillMaxWidth())
            if (stav.chyba != null) Text(stringResource(stav.chyba!!.textProUzivatele()))
            if (dotaz.trim().length >= 2 && stav.dotaz == dotaz.trim() && stav.nalezena.isEmpty() && stav.chyba == null) {
                Text(stringResource(R.string.hledani_nic))
            }
            LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                if (stav.dotaz == dotaz.trim() && dotaz.trim().length >= 2) {
                    items(stav.nalezena, key = { it.id }) { mesto ->
                        ListItem(
                            headlineContent = { Text(mesto.nazev) },
                            supportingContent = {
                                Text(listOfNotNull(mesto.kraj, mesto.zeme).joinToString(", "))
                            },
                            modifier = Modifier.fillMaxWidth().clickable {
                                if (MestaZdroj.pridej(mesto.nazev, sirka = mesto.sirka, delka = mesto.delka)) {
                                    onMestoPridano()
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

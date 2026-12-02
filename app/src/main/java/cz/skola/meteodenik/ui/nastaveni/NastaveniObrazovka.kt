package cz.skola.meteodenik.ui.nastaveni

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cz.skola.meteodenik.R
import cz.skola.meteodenik.data.Jednotka
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NastaveniObrazovka(onZpet: () -> Unit, viewModel: NastaveniViewModel = hiltViewModel()) {
    val jednotka by viewModel.jednotka.collectAsStateWithLifecycle()
    Scaffold(topBar = {
        TopAppBar(
            title = { Text(stringResource(R.string.nastaveni_titulek)) },
            navigationIcon = {
                TextButton(onClick = onZpet) { Text(stringResource(R.string.zpet)) }
            }
        )
    }) { insets ->
        Column(
            modifier = Modifier.fillMaxSize().padding(insets).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(stringResource(R.string.nastaveni_jednotky), style = MaterialTheme.typography.titleMedium)
            for (volba in Jednotka.entries) {
                androidx.compose.foundation.layout.Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .selectable(selected = jednotka == volba) { viewModel.nastavJednotku(volba) }
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    RadioButton(
                        selected = jednotka == volba,
                        onClick = { viewModel.nastavJednotku(volba) }
                    )
                    Text(
                        if (volba == Jednotka.CELSIUS) stringResource(R.string.jednotka_c)
                        else stringResource(R.string.jednotka_f)
                    )
                }
            }
        }
    }
}

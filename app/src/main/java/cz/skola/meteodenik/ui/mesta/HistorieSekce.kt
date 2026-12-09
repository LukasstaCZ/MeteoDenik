package cz.skola.meteodenik.ui.mesta

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cz.skola.meteodenik.R

@Composable
fun HistorieSekce(viewModel: HistorieViewModel = hiltViewModel()) {
    val stav by viewModel.stav.collectAsStateWithLifecycle()
    HistorieObsah(stav, viewModel::nactiHistorii)
}

@Composable
fun HistorieObsah(stav: HistorieUiState, onNacist: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Button(onClick = onNacist, enabled = !stav.nacitaSe) {
                Text(stringResource(R.string.historie_nacist))
            }
            if (stav.nacitaSe) CircularProgressIndicator()
        }
        if (stav.chyba != null) {
            Text(
                stringResource(R.string.historie_chyba, stav.chyba),
                color = MaterialTheme.colorScheme.error
            )
        }
        if (stav.hodnoty.isNotEmpty()) {
            Text(stav.hodnoty.mapIndexed { i, t -> "${i + 1}: %.1f °C".format(t) }.joinToString("  |  "))
        }
    }
}

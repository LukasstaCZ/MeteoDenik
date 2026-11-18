package cz.skola.meteodenik.ui.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import cz.skola.meteodenik.R
import cz.skola.meteodenik.data.MestaZdroj
import cz.skola.meteodenik.ui.MestoDetailObsah
import cz.skola.meteodenik.ui.SdiletTlacitko

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailObrazovka(
    onZpet: () -> Unit,
    viewModel: DetailViewModel = viewModel()
) {
    val stav by viewModel.uiState.collectAsStateWithLifecycle()
    val jednotka by MestaZdroj.jednotka.collectAsStateWithLifecycle()
    Scaffold(topBar = {
        TopAppBar(
            title = { Text(stringResource(R.string.title_activity_detail_mesta)) },
            navigationIcon = {
                TextButton(onClick = onZpet) { Text(stringResource(R.string.zpet)) }
            }
        )
    }) { insets ->
        val mesto = stav.mesto
        if (mesto == null) {
            Column(modifier = Modifier.fillMaxSize().padding(insets).padding(16.dp)) {
                Text(stringResource(R.string.detail_mesto_nenalezeno))
                TextButton(onClick = onZpet) { Text(stringResource(R.string.zpet)) }
            }
        } else {
            Column(modifier = Modifier.fillMaxSize().padding(insets)) {
                // 7. detail používá zachovanou kartu
                MestoDetailObsah(
                    mesto = mesto.nazev,
                    teplotaC = mesto.teplotaC,
                    vlhkost = null,
                    vitrKmh = null,
                    tlakHpa = null,
                    predpoved = emptyList(),
                    jednotka = jednotka,
                    modifier = Modifier.weight(1f)
                )
                if (!mesto.poznamka.isNullOrBlank()) {
                    Text(
                        text = stringResource(R.string.pridani_poznamka) + ": " + mesto.poznamka,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
                SdiletTlacitko(
                    mesto = mesto.nazev,
                    teplota = mesto.teplotaC ?: Double.NaN
                )
            }
        }
    }
}

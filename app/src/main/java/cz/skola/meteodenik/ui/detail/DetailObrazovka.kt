package cz.skola.meteodenik.ui.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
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
import cz.skola.meteodenik.ui.textProUzivatele
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailObrazovka(onZpet: () -> Unit, viewModel: DetailViewModel = viewModel()) {
    val stav by viewModel.uiState.collectAsStateWithLifecycle()
    val jednotka by MestaZdroj.jednotka.collectAsStateWithLifecycle()
    Scaffold(topBar = {
        TopAppBar(
            title = { Text(stringResource(R.string.title_activity_detail_mesta)) },
            navigationIcon = { TextButton(onClick = onZpet) { Text(stringResource(R.string.zpet)) } }
        )
    }) { insets ->
        val mesto = stav.mesto
        if (mesto == null) {
            Column(Modifier.fillMaxSize().padding(insets).padding(16.dp)) {
                Text(stringResource(R.string.detail_mesto_nenalezeno))
                TextButton(onClick = onZpet) { Text(stringResource(R.string.zpet)) }
            }
        } else {
            Column(Modifier.fillMaxSize().padding(insets)) {
                if (stav.nacitaSe) LinearProgressIndicator(Modifier.fillMaxWidth())
                if (stav.chyba != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            stringResource(stav.chyba!!.textProUzivatele()),
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = viewModel::zkusitZnovu) {
                            Text(stringResource(R.string.mesta_zkusit_znovu))
                        }
                    }
                }
                MestoDetailObsah(
                    mesto = mesto.nazev,
                    teplotaC = stav.pocasi?.teplotaC ?: mesto.teplotaC,
                    vlhkost = stav.pocasi?.vlhkostProcent,
                    vitrKmh = stav.pocasi?.rychlostVetruKmH,
                    tlakHpa = stav.pocasi?.tlakHpa?.toInt(),
                    predpoved = emptyList(),
                    jednotka = jednotka,
                    modifier = Modifier.weight(1f)
                )
                // 11. údaje ovzduší pochází z dalšího veřejného api
                val ovzdusi = stav.ovzdusi
                if (ovzdusi != null) {
                    Column(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                        Text(stringResource(R.string.ovzdusi_nadpis), style = MaterialTheme.typography.titleMedium)
                        Text(stringResource(ovzdusi.stav.textProUzivatele()))
                        Text(stringResource(R.string.ovzdusi_aqi, ovzdusi.indexAqi?.toString() ?: "–"))
                        Text(stringResource(R.string.ovzdusi_pm25, ovzdusi.pm25?.toString() ?: "–"))
                        Text(stringResource(R.string.ovzdusi_zdroj))
                    }
                }
                stav.pocasi?.let { pocasi ->
                    Text(
                        stringResource(pocasi.stav.textProUzivatele()) + " · " +
                            stringResource(R.string.pocasi_cas, pocasi.cas.format(DateTimeFormatter.ofPattern("dd.MM. HH:mm"))),
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
                if (!mesto.poznamka.isNullOrBlank()) {
                    Text(
                        text = stringResource(R.string.pridani_poznamka) + ": " + mesto.poznamka,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
                SdiletTlacitko(mesto = mesto.nazev, teplota = stav.pocasi?.teplotaC ?: mesto.teplotaC ?: Double.NaN)
            }
        }
    }
}

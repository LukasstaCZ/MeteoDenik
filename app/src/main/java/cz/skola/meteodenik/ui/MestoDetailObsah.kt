package cz.skola.meteodenik.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cz.skola.meteodenik.R
import cz.skola.meteodenik.ui.theme.MeteoDenikTheme

data class HodinovaPredpoved(val hodina: Int, val teplotaC: Double)

// 7. detail města bez vlastního stavu
@Composable
fun MestoDetailObsah(
    mesto: String,
    teplotaC: Double?,
    vlhkost: Int?,
    vitrKmh: Double?,
    tlakHpa: Int?,
    predpoved: List<HodinovaPredpoved>,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = mesto,
                style = MaterialTheme.typography.headlineLarge,
                modifier = Modifier.semantics { heading() }
            )
            Text(
                text = stringResource(R.string.detail_aktualni_teplota),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = teplotaC?.let { stringResource(R.string.mesto_teplota, it) }
                    ?: stringResource(R.string.teplota_chybi),
                style = MaterialTheme.typography.displayLarge
            )
        }

        Column(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = stringResource(R.string.detail_podrobnosti),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.semantics { heading() }
            )
            DetailHodnota(
                popis = stringResource(R.string.detail_vlhkost),
                hodnota = vlhkost?.let { stringResource(R.string.detail_procenta, it) }
                    ?: stringResource(R.string.detail_neznamo)
            )
            DetailHodnota(
                popis = stringResource(R.string.detail_vitr),
                hodnota = vitrKmh?.let { stringResource(R.string.detail_kmh, it) }
                    ?: stringResource(R.string.detail_neznamo)
            )
            DetailHodnota(
                popis = stringResource(R.string.detail_tlak),
                hodnota = tlakHpa?.let { stringResource(R.string.detail_hpa, it) }
                    ?: stringResource(R.string.detail_neznamo)
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = stringResource(R.string.detail_hodinova_predpoved),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(horizontal = 16.dp).semantics { heading() }
            )
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(predpoved, key = { it.hodina }) { zaznam ->
                    Card(modifier = Modifier.width(112.dp)) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.detail_hodina, zaznam.hodina),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = stringResource(R.string.mesto_teplota, zaznam.teplotaC),
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                    }
                }
            }
            if (predpoved.isEmpty()) {
                Text(
                    text = stringResource(R.string.detail_bez_predpovedi),
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }
    }
}

@Composable
private fun DetailHodnota(popis: String, hodnota: String) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = popis,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f)
            )
            Text(text = hodnota, style = MaterialTheme.typography.bodyLarge)
        }
    }
}

private val ukazkovaPredpoved = listOf(
    HodinovaPredpoved(9, 17.1),
    HodinovaPredpoved(12, 21.4),
    HodinovaPredpoved(15, 23.2),
    HodinovaPredpoved(18, 19.8)
)

@Preview(name = "7.5 – detail", locale = "cs", showBackground = true)
@Composable
private fun DetailMestaPreview() {
    MeteoDenikTheme(dynamicColor = false) {
        MestoDetailObsah(
            mesto = "Zlín", teplotaC = 21.4,
            vlhkost = 58, vitrKmh = 12.5, tlakHpa = 1012,
            predpoved = ukazkovaPredpoved
        )
    }
}

@Preview(name = "7.5 – velké písmo", locale = "cs", showBackground = true,
    fontScale = 2f, widthDp = 320, heightDp = 700)
@Composable
private fun DetailMestaVelkePismoPreview() {
    MeteoDenikTheme(dynamicColor = false) {
        MestoDetailObsah(
            mesto = "Uherský Ostroh nad Moravou u Uherského Hradiště",
            teplotaC = 21.4, vlhkost = 58,
            vitrKmh = 12.5, tlakHpa = 1012, predpoved = ukazkovaPredpoved
        )
    }
}

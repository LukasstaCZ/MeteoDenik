package cz.skola.meteodenik.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import cz.skola.meteodenik.R
import cz.skola.meteodenik.data.Jednotka

@Composable
fun teplotaText(teplotaC: Double?, jednotka: Jednotka): String {
    if (teplotaC == null) return stringResource(R.string.teplota_chybi)
    return when (jednotka) {
        Jednotka.CELSIUS -> stringResource(R.string.teplota_format, teplotaC)
        Jednotka.FAHRENHEIT -> stringResource(R.string.teplota_fahrenheit, teplotaC * 9 / 5 + 32)
    }
}

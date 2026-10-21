package cz.skola.meteodenik.ui

import android.content.ActivityNotFoundException
import android.content.Intent
import android.util.Log
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import cz.skola.meteodenik.R

@Composable
fun DetailObrazovka(mesto: String, teplota: Double) {
    Scaffold { insety ->
        Column(
            modifier = Modifier
                .padding(insety)
                .padding(16.dp)
        ) {
            Text(
                text = mesto,
                style = MaterialTheme.typography.headlineMedium
            )

            Text(
                text = if (teplota.isNaN()) {
                    stringResource(R.string.teplota_chybi)
                } else {
                    stringResource(R.string.teplota_format, teplota)
                }
            )

            SdiletTlacitko(
                mesto = mesto,
                teplota = teplota
            )
        }
    }
}

@Composable
fun SdiletTlacitko(mesto: String, teplota: Double) {
    val context = LocalContext.current

    val textKeSdileni = if (teplota.isNaN()) {
        "$mesto: ${stringResource(R.string.teplota_chybi)}"
    } else {
        stringResource(R.string.sdileny_text, mesto, teplota)
    }

    Button(
        onClick = {
            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, textKeSdileni)
            }

            try {
                context.startActivity(
                    Intent.createChooser(sendIntent, null)
                )
            } catch (e: ActivityNotFoundException) {
                Log.w(
                    "DetailMestaActivity",
                    "DetailMestaActivity Není dostupná aplikace pro sdílení textu",
                    e
                )
            }
        }
    ) {
        Text(text = stringResource(R.string.sdilet_zaznam))
    }
}
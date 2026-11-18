package cz.skola.meteodenik.ui

import android.content.ActivityNotFoundException
import android.content.Intent
import android.util.Log
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import cz.skola.meteodenik.R

@Composable
fun SdiletTlacitko(mesto: String, teplota: Double) {
    val context = LocalContext.current
    val textKeSdileni = if (teplota.isNaN()) {
        stringResource(R.string.sdileny_text_bez_teploty, mesto)
    } else {
        stringResource(R.string.sdileny_text, mesto, teplota)
    }

    Button(onClick = {
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, textKeSdileni)
        }
        try {
            context.startActivity(Intent.createChooser(sendIntent, null))
        } catch (e: ActivityNotFoundException) {
            Log.w("Sdileni", "Není dostupná aplikace pro sdílení textu", e)
        }
    }) {
        Text(stringResource(R.string.sdilet_zaznam))
    }
}

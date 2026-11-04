package cz.skola.meteodenik.ui

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import cz.skola.meteodenik.DetailMestaActivity
import cz.skola.meteodenik.Mesto
import cz.skola.meteodenik.R
import cz.skola.meteodenik.ZaznamUlozenReceiver

// Ukázková data pro lekci 06. Praha a Zlín jsou z původního projektu.
// Brno je třetí ukázkový záznam pro vyzkoušení českého plurálu „3 záznamy“.
private val UKAZKOVA_MESTA = listOf(
    Mesto("Praha", 21.5),
    Mesto("Zlín", 21.4),
    Mesto("Brno", 19.2)
)

@Composable
fun SeznamMestObrazovka(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val pocetZaznamu = UKAZKOVA_MESTA.size

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Cvičení 6.1: jazyková varianta titulku + správný tvar množného čísla.
        Text(
            text = stringResource(
                R.string.seznam_titulek_pocet,
                pluralStringResource(R.plurals.pocet_zaznamu, pocetZaznamu, pocetZaznamu)
            ),
            style = MaterialTheme.typography.headlineSmall
        )

        UKAZKOVA_MESTA.forEach { mesto ->
            Button(
                onClick = {
                    val intent = Intent(context, DetailMestaActivity::class.java).apply {
                        putExtra(DetailMestaActivity.EXTRA_MESTO, mesto.nazev)
                        putExtra(DetailMestaActivity.EXTRA_TEPLOTA, mesto.teplota)
                    }
                    context.startActivity(intent)
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.mesto_polozka, mesto.nazev, mesto.teplota))
            }
        }

        // Cvičení 6.2: čtyři stavy runtime oprávnění + poslední známá poloha.
        PolohaKarta(modifier = Modifier.fillMaxWidth())

        // Původní odeslání broadcastu z lekce 05.
        Button(
            onClick = {
                val intent = Intent(ZaznamUlozenReceiver.ACTION_ZAZNAM_ULOZEN).apply {
                    setPackage(context.packageName)
                    putExtra(ZaznamUlozenReceiver.EXTRA_MESTO, UKAZKOVA_MESTA.first().nazev)
                }
                context.sendBroadcast(intent)
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.poslat_zpravu))
        }
    }
}

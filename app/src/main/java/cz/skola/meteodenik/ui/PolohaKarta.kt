package cz.skola.meteodenik.ui

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.LocationManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import cz.skola.meteodenik.R

private const val OPRAVNENI_POLOHA = Manifest.permission.ACCESS_COARSE_LOCATION

enum class StavOpravneni { NEZNAMY, ODMITNUTO, ODMITNUTO_NATRVALO, UDELENO }

/**
 * Vrátí poslední známou *přibližnou* polohu, pokud ji má systém k dispozici.
 * Žádná nová závislost na Google Play services, přesně podle cvičení 6.2.
 */
private fun nactiPosledniPolohu(context: Context): Pair<Double, Double>? {
    // Kontrola před KAŽDÝM čtením LocationManager (ani při již uděleném oprávnění
    // se nespoléháme na to, že ho uživatel mezitím neodebral v Nastavení).
    if (ContextCompat.checkSelfPermission(context, OPRAVNENI_POLOHA)
        != PackageManager.PERMISSION_GRANTED
    ) return null

    return try {
        val manager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
        val poloha = manager?.getLastKnownLocation(LocationManager.GPS_PROVIDER)
        poloha?.let { it.latitude to it.longitude }
    } catch (_: SecurityException) {
        null
    } catch (_: IllegalArgumentException) {
        // Na některých zařízeních nemusí být NETWORK_PROVIDER dostupný.
        null
    }
}

@Composable
fun PolohaKarta(
    modifier: Modifier = Modifier,
    onPolohaPovolena: () -> Unit = {}
) {
    val context = LocalContext.current
    val activity = context as? Activity
    val aktualniOnPolohaPovolena by rememberUpdatedState(onPolohaPovolena)

    var stav by remember {
        mutableStateOf(
            if (ContextCompat.checkSelfPermission(context, OPRAVNENI_POLOHA)
                == PackageManager.PERMISSION_GRANTED
            ) StavOpravneni.UDELENO else StavOpravneni.NEZNAMY
        )
    }
    var zobrazitVysvetleni by remember { mutableStateOf(false) }
    var souradnice by remember { mutableStateOf<Pair<Double, Double>?>(null) }

    // Spouštěč vzniká v těle composable, nikoli v onClick (koncept 2 z lekce).
    val spoustec = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { povoleno ->
        stav = when {
            povoleno -> StavOpravneni.UDELENO
            activity != null && ActivityCompat.shouldShowRequestPermissionRationale(
                activity, OPRAVNENI_POLOHA
            ) -> StavOpravneni.ODMITNUTO
            else -> StavOpravneni.ODMITNUTO_NATRVALO
        }
        if (povoleno) aktualniOnPolohaPovolena()
        else souradnice = null
        // Trvalé odmítnutí vyhodnocujeme až ZDE po odpovědi uživatele,
        // nikoli při startu (kdy rationale také vrací false).
    }

    // Když je oprávnění uděleno, přečteme poslední známou polohu.
    // Funguje i v případě, že už bylo povoleno před spuštěním aplikace.
    LaunchedEffect(stav) {
        if (stav == StavOpravneni.UDELENO) {
            souradnice = nactiPosledniPolohu(context)
        }
    }

    // Po návratu z Nastavení může být oprávnění nově povoleno nebo odebráno.
    val lifecycle = (activity as? LifecycleOwner)?.lifecycle
    DisposableEffect(lifecycle, context) {
        val pozorovatel = LifecycleEventObserver { _, udalost ->
            if (udalost == Lifecycle.Event.ON_RESUME) {
                val udeleno = ContextCompat.checkSelfPermission(
                    context, OPRAVNENI_POLOHA
                ) == PackageManager.PERMISSION_GRANTED
                if (udeleno && stav != StavOpravneni.UDELENO) {
                    stav = StavOpravneni.UDELENO
                    aktualniOnPolohaPovolena()
                } else if (!udeleno && stav == StavOpravneni.UDELENO) {
                    stav = StavOpravneni.NEZNAMY
                    souradnice = null
                }
            }
        }
        lifecycle?.addObserver(pozorovatel)
        onDispose { lifecycle?.removeObserver(pozorovatel) }
    }

    Card(modifier = modifier) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = stringResource(R.string.poloha_titulek),
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(Modifier.height(8.dp))

            when (stav) {
                StavOpravneni.NEZNAMY, StavOpravneni.ODMITNUTO -> {
                    if (zobrazitVysvetleni) {
                        Text(stringResource(R.string.poloha_vysvetleni))
                        Spacer(Modifier.height(8.dp))
                        Button(onClick = {
                            zobrazitVysvetleni = false
                            spoustec.launch(OPRAVNENI_POLOHA)
                        }) {
                            Text(stringResource(R.string.poloha_pokracovat))
                        }
                    } else {
                        Text(
                            stringResource(
                                if (stav == StavOpravneni.ODMITNUTO)
                                    R.string.poloha_odmitnuta
                                else R.string.poloha_nevyzadana
                            )
                        )
                        Spacer(Modifier.height(8.dp))
                        Button(onClick = {
                            val potrebaVysvetlit = stav == StavOpravneni.ODMITNUTO ||
                                (activity != null && ActivityCompat.shouldShowRequestPermissionRationale(
                                    activity, OPRAVNENI_POLOHA
                                ))
                            if (potrebaVysvetlit) zobrazitVysvetleni = true
                            else spoustec.launch(OPRAVNENI_POLOHA)
                        }) {
                            Text(stringResource(R.string.poloha_zjistit))
                        }
                    }
                }

                StavOpravneni.ODMITNUTO_NATRVALO -> {
                    Text(stringResource(R.string.poloha_bez_opravneni))
                    Spacer(Modifier.height(8.dp))
                    Button(onClick = {
                        context.startActivity(
                            Intent(
                                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                Uri.fromParts("package", context.packageName, null)
                            )
                        )
                    }) {
                        Text(stringResource(R.string.otevrit_nastaveni))
                    }
                }

                StavOpravneni.UDELENO -> {
                    Text(stringResource(R.string.poloha_povolena))
                    Spacer(Modifier.height(8.dp))
                    val poloha = souradnice
                    if (poloha == null) {
                        Text(stringResource(R.string.poloha_nedostupna))
                    } else {
                        Text(
                            stringResource(
                                R.string.poloha_souradnice,
                                poloha.first,
                                poloha.second
                            )
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Button(
                        onClick = { souradnice = nactiPosledniPolohu(context) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(stringResource(R.string.poloha_obnovit))
                    }
                }
            }
        }
    }
}

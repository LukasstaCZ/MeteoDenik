package cz.skola.meteodenik.ui.mesta

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.work.WorkManager
import cz.skola.meteodenik.R
import cz.skola.meteodenik.prace.Planovac

@Composable
fun PozadiSekce() {
    val context = LocalContext.current
    val manager = remember(context) { WorkManager.getInstance(context) }
    val tok = remember(manager) { manager.getWorkInfosForUniqueWorkFlow(Planovac.JMENO_HISTORIE) }
    val historie by tok.collectAsStateWithLifecycle(initialValue = emptyList())
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            TextButton(onClick = { Planovac.naplanujDenniAktualizaci(context) }) {
                Text(stringResource(R.string.prace_naplanovat_pocasi))
            }
            TextButton(onClick = { Planovac.aktualizujHned(context) }) {
                Text(stringResource(R.string.prace_obnovit_hned))
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            TextButton(onClick = { Planovac.naplanujHistorii(context) }) {
                Text(stringResource(R.string.prace_naplanovat_historii))
            }
            TextButton(onClick = { Planovac.spustRetezec(context) }) {
                Text(stringResource(R.string.prace_retezec))
            }
        }
        Text(stringResource(R.string.prace_stav, (historie.firstOrNull { !it.state.isFinished } ?: historie.firstOrNull())?.state?.name ?: "NENAPLANOVANO"))
    }
}

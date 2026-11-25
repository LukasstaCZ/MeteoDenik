package cz.skola.meteodenik.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cz.skola.meteodenik.R
import cz.skola.meteodenik.model.Mesto
import cz.skola.meteodenik.ui.theme.MeteoDenikTheme

// 7. opravený příklad z ladění
@Composable
fun RozbityMestaSeznam(modifier: Modifier = Modifier) {
    var novyNazev by rememberSaveable { mutableStateOf("") }
    var mesta by remember {
        mutableStateOf(
            listOf(
                Mesto(1, "Zlín", null), Mesto(2, "Brno", null),
                Mesto(3, "Ostrava", null), Mesto(4, "Olomouc", null)
            )
        )
    }
    var dalsiId by remember { mutableStateOf(5) }

    RozbityMestaObsah(
        mesta = mesta,
        novyNazev = novyNazev,
        onNovyNazevChange = { novyNazev = it },
        onPridat = {
            val nazev = novyNazev.trim()
            if (nazev.isNotEmpty()) {
                mesta = mesta + Mesto(dalsiId++, nazev, null)
                novyNazev = ""
            }
        },
        onSmazat = { id -> mesta = mesta.filterNot { it.id == id } },
        modifier = modifier
    )
}

@Composable
private fun RozbityMestaObsah(
    mesta: List<Mesto>,
    novyNazev: String,
    onNovyNazevChange: (String) -> Unit,
    onPridat: () -> Unit,
    onSmazat: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
            value = novyNazev,
            onValueChange = onNovyNazevChange,
            label = { Text(stringResource(R.string.mesto_pole_label)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Button(onClick = onPridat) { Text(stringResource(R.string.mesto_pridat)) }
        Text(
            text = stringResource(R.string.debug_pocet_mest, mesta.size),
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier
                .background(MaterialTheme.colorScheme.secondaryContainer)
                .padding(horizontal = 12.dp, vertical = 4.dp)
        )
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(items = mesta, key = { it.id }) { mesto ->
                RozbitaMestoKarta(mesto, onSmazat = { onSmazat(mesto.id) })
            }
        }
    }
}

@Composable
private fun RozbitaMestoKarta(mesto: Mesto, onSmazat: () -> Unit) {
    var rozbaleno by rememberSaveable { mutableStateOf(false) }
    Card(modifier = Modifier.fillMaxWidth().clickable { rozbaleno = !rozbaleno }) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = mesto.nazev,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleMedium
                )
                TextButton(onClick = onSmazat) {
                    Text(stringResource(R.string.mesto_smazat))
                }
            }
            if (rozbaleno) {
                Text(
                    text = stringResource(R.string.debug_teplota_pozdeji),
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

@Preview(name = "7.6 – opravený seznam", locale = "cs", showBackground = true)
@Composable
private fun RozbityMestaSeznamPreview() {
    MeteoDenikTheme(dynamicColor = false) {
        RozbityMestaObsah(
            mesta = listOf(Mesto(1, "Zlín", null), Mesto(2, "Ostrava", null)),
            novyNazev = "",
            onNovyNazevChange = {}, onPridat = {}, onSmazat = {}
        )
    }
}

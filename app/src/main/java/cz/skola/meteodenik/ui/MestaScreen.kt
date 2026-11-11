package cz.skola.meteodenik.ui

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cz.skola.meteodenik.R
import cz.skola.meteodenik.model.Mesto
import cz.skola.meteodenik.ui.theme.MeteoDenikTheme

// 7. výchozí města
private val ukazkovaMesta = listOf(
    Mesto(id = 1, nazev = "Praha", teplotaC = 21.5),
    Mesto(id = 2, nazev = "Zlín", teplotaC = 21.4),
    Mesto(id = 3, nazev = "Brno", teplotaC = 19.2)
)

// 7. tady se mění seznam a vstupní pole
@Composable
fun MestaObrazovka(
    onOtevritMesto: (Mesto) -> Unit,
    onZapsatZaznam: (Mesto) -> Unit,
    modifier: Modifier = Modifier
) {
    var novyNazev by rememberSaveable { mutableStateOf("") }
    var mesta by remember { mutableStateOf(ukazkovaMesta) }
    var jeDuplikat by rememberSaveable { mutableStateOf(false) }
    var dalsiId by remember { mutableIntStateOf(4) }

    MestaObsah(
        mesta = mesta,
        novyNazev = novyNazev,
        jeChyba = jeDuplikat,
        onNovyNazevChange = {
            novyNazev = it
            jeDuplikat = false
        },
        onPridatMesto = {
            val nazev = novyNazev.trim()
            if (nazev.isNotEmpty()) {
                if (mesta.any { it.nazev.trim().equals(nazev, ignoreCase = true) }) {
                    jeDuplikat = true
                } else {
                    mesta = mesta + Mesto(id = dalsiId, nazev = nazev, teplotaC = null)
                    dalsiId++
                    novyNazev = ""
                    jeDuplikat = false
                }
            }
        },
        onOtevritMesto = onOtevritMesto,
        onSmazatMesto = { id -> mesta = mesta.filterNot { it.id == id } },
        onZapsatZaznam = { mesta.firstOrNull()?.let(onZapsatZaznam) },
        modifier = modifier,
        dalsiObsah = {
            // 6. karta polohy
            PolohaKarta(modifier = Modifier.fillMaxWidth())
            // 7. vizitka
            Text(
                text = stringResource(R.string.vizitka_sekce_titulek),
                style = MaterialTheme.typography.titleMedium
            )
            VizitkaKarta(
                jmeno = stringResource(R.string.vizitka_ukazka_jmeno),
                obor = stringResource(R.string.vizitka_ukazka_obor),
                email = stringResource(R.string.vizitka_ukazka_email),
                modifier = Modifier.fillMaxWidth()
            )
        }
    )
}

// 7. zobrazí aktuální data
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MestaObsah(
    mesta: List<Mesto>,
    novyNazev: String,
    jeChyba: Boolean,
    onNovyNazevChange: (String) -> Unit,
    onPridatMesto: () -> Unit,
    onOtevritMesto: (Mesto) -> Unit,
    onSmazatMesto: (Int) -> Unit,
    onZapsatZaznam: () -> Unit,
    modifier: Modifier = Modifier,
    dalsiObsah: @Composable () -> Unit = {}
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(title = { Text(stringResource(R.string.mesta_titulek)) })
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Spacer(Modifier.height(4.dp))
            PridatMestoRadek(
                nazev = novyNazev,
                jeChyba = jeChyba,
                onNazevChange = onNovyNazevChange,
                onPridat = onPridatMesto
            )
            Text(
                text = pluralStringResource(R.plurals.mesta_pocet, mesta.size, mesta.size),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            HorizontalDivider()
            MestaSeznam(
                mesta = mesta,
                onOtevritMesto = onOtevritMesto,
                onSmazatMesto = onSmazatMesto,
                onZapsatZaznam = onZapsatZaznam,
                modifier = Modifier.weight(1f),
                dalsiObsah = dalsiObsah
            )
        }
    }
}

// 7. pole pro nové město
@Composable
fun PridatMestoRadek(
    nazev: String,
    jeChyba: Boolean,
    onNazevChange: (String) -> Unit,
    onPridat: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        // 7. tlačítko zůstane nahoře
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        OutlinedTextField(
            value = nazev,
            onValueChange = onNazevChange,
            label = { Text(stringResource(R.string.mesto_pole_label)) },
            singleLine = true,
            isError = jeChyba,
            supportingText = if (jeChyba) {
                { Text(stringResource(R.string.mesto_duplikat)) }
            } else null,
            modifier = Modifier.weight(1f)
        )
        Button(
            onClick = onPridat,
            enabled = nazev.isNotBlank()
        ) {
            Text(stringResource(R.string.mesto_pridat))
        }
    }
}

// 7. vykreslí seznam měst
@Composable
fun MestaSeznam(
    mesta: List<Mesto>,
    onOtevritMesto: (Mesto) -> Unit,
    onSmazatMesto: (Int) -> Unit,
    onZapsatZaznam: () -> Unit,
    modifier: Modifier = Modifier,
    dalsiObsah: @Composable () -> Unit = {}
) {
    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 16.dp)
    ) {
        if (mesta.isEmpty()) {
            item(key = "prazdno") {
                Text(
                    text = stringResource(R.string.mesta_prazdno),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 20.dp)
                )
            }
        }
        items(items = mesta, key = { it.id }) { mesto ->
            MestoKarta(
                mesto = mesto,
                onOtevrit = { onOtevritMesto(mesto) },
                onSmazat = { onSmazatMesto(mesto.id) }
            )
        }
        item(key = "zaznam") {
            Button(
                onClick = onZapsatZaznam,
                enabled = mesta.isNotEmpty(),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.poslat_zpravu))
            }
        }
        item(key = "dalsi") {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                dalsiObsah()
            }
        }
    }
}

// 7. karta jednoho města
@Composable
fun MestoKarta(
    mesto: Mesto,
    onOtevrit: () -> Unit,
    onSmazat: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onOtevrit),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = mesto.nazev.take(1).uppercase(),
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    style = MaterialTheme.typography.titleMedium
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = mesto.nazev,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (mesto.teplotaC == null) {
                        stringResource(R.string.teplota_chybi)
                    } else {
                        stringResource(R.string.mesto_teplota, mesto.teplotaC)
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            val popisSmazani = stringResource(R.string.mesto_smazat_popis, mesto.nazev)
            TextButton(
                onClick = onSmazat,
                modifier = Modifier
                    .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                    .semantics { contentDescription = popisSmazani }
            ) {
                Text(stringResource(R.string.mesto_smazat))
            }
        }
    }
}

// 7. náhledy obrazovky
@Preview(name = "Město – světlé", showBackground = true, locale = "cs")
@Composable
private fun MestoKartaSvetlaPreview() {
    MeteoDenikTheme(dynamicColor = false) {
        MestoKarta(
            mesto = ukazkovaMesta[1],
            onOtevrit = {},
            onSmazat = {},
            modifier = Modifier.padding(16.dp)
        )
    }
}

@Preview(
    name = "Město – tmavé",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    locale = "cs"
)
@Composable
private fun MestoKartaTmavaPreview() {
    MeteoDenikTheme(darkTheme = true, dynamicColor = false) {
        MestoKarta(
            mesto = ukazkovaMesta[1],
            onOtevrit = {},
            onSmazat = {},
            modifier = Modifier.padding(16.dp)
        )
    }
}

@Preview(name = "Seznam – světlý", showBackground = true, locale = "cs")
@Composable
private fun MestaSvetlaPreview() {
    MeteoDenikTheme(dynamicColor = false) {
        MestaPreviewObsah(mesta = ukazkovaMesta)
    }
}

@Preview(
    name = "Seznam – tmavý",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    locale = "cs"
)
@Composable
private fun MestaTmavaPreview() {
    MeteoDenikTheme(darkTheme = true, dynamicColor = false) {
        MestaPreviewObsah(mesta = ukazkovaMesta)
    }
}

@Preview(name = "Seznam – prázdný", showBackground = true, locale = "cs")
@Composable
private fun MestaPrazdnaPreview() {
    MeteoDenikTheme(dynamicColor = false) {
        MestaPreviewObsah(mesta = emptyList())
    }
}

@Preview(name = "Seznam – duplicitní název", showBackground = true, locale = "cs")
@Composable
private fun MestaChybaPreview() {
    MeteoDenikTheme(dynamicColor = false) {
        MestaPreviewObsah(mesta = ukazkovaMesta, novyNazev = "Zlín", jeChyba = true)
    }
}

@Composable
private fun MestaPreviewObsah(
    mesta: List<Mesto>,
    novyNazev: String = "",
    jeChyba: Boolean = false
) {
    MestaObsah(
        mesta = mesta,
        novyNazev = novyNazev,
        jeChyba = jeChyba,
        onNovyNazevChange = {},
        onPridatMesto = {},
        onOtevritMesto = {},
        onSmazatMesto = {},
        onZapsatZaznam = {}
    )
}

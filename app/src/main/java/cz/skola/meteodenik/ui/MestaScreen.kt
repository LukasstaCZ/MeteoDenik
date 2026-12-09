package cz.skola.meteodenik.ui

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewFontScale
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.tooling.preview.PreviewScreenSizes
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import cz.skola.meteodenik.R
import cz.skola.meteodenik.data.Jednotka
import cz.skola.meteodenik.model.Mesto
import cz.skola.meteodenik.model.MeteoZaznam
import cz.skola.meteodenik.ui.mesta.HistorieSekce
import cz.skola.meteodenik.ui.mesta.PozadiSekce
import cz.skola.meteodenik.ui.mesta.MestaUiStav
import cz.skola.meteodenik.ui.mesta.MestaUiState
import cz.skola.meteodenik.ui.mesta.MestaViewModel
import cz.skola.meteodenik.ui.theme.MeteoDenikTheme

private val ukazkovaMesta = listOf(
    Mesto(id = 1, nazev = "Praha", teplotaC = 21.5),
    Mesto(id = 2, nazev = "Zlín", teplotaC = 21.4),
    Mesto(id = 3, nazev = "Brno", teplotaC = 19.2)
)

// 11. seznam ukazuje data i během obnovování a při chybě
@Composable
fun MestaObrazovka(
    onOtevritMesto: (Int) -> Unit,
    onZapsatZaznam: (Mesto) -> Unit,
    onNastaveni: () -> Unit,
    onPrejitNaPridani: () -> Unit,
    onHledani: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: MestaViewModel = hiltViewModel()
) {
    val stav by viewModel.uiState.collectAsStateWithLifecycle()
    var novyNazev by rememberSaveable { mutableStateOf("") }
    var jeDuplikat by rememberSaveable { mutableStateOf(false) }

    HotovoObsah(
        stav = stav,
        mesta = stav.mesta,
        novyNazev = novyNazev,
        jeChyba = jeDuplikat,
        onNovyNazevChange = {
            novyNazev = it
            jeDuplikat = false
        },
        onPridatMesto = {
            viewModel.pridejMesto(novyNazev) { uspech ->
                if (uspech) {
                    novyNazev = ""
                    jeDuplikat = false
                } else if (novyNazev.isNotBlank()) {
                    jeDuplikat = true
                }
            }
        },
        onOtevritMesto = { mesto ->
            viewModel.vyberMesto(mesto.id)
            onOtevritMesto(mesto.id)
        },
        onSmazatMesto = viewModel::smazMesto,
        onZapsatZaznam = { stav.mesta.firstOrNull()?.let(onZapsatZaznam) },
        onNastaveni = onNastaveni,
        onPrejitNaPridani = onPrejitNaPridani,
        onHledani = onHledani,
        onSimulovatChybu = viewModel::simulovatChybu,
        onZkusitZnovu = viewModel::zkusitZnovu,
        modifier = modifier,
        dalsiObsah = { UkazkyPredchozichLekci(stav.pocasi[2]?.teplotaC) },
        horniObsah = { HistorieSekce(); PozadiSekce() }
    )
}

// 8. hotový seznam má vlastní obrazovku
@Composable
private fun HotovoObsah(
    stav: MestaUiState,
    mesta: List<Mesto>,
    novyNazev: String,
    jeChyba: Boolean,
    onNovyNazevChange: (String) -> Unit,
    onPridatMesto: () -> Unit,
    onOtevritMesto: (Mesto) -> Unit,
    onSmazatMesto: (Int) -> Unit,
    onZapsatZaznam: () -> Unit,
    onNastaveni: () -> Unit,
    onPrejitNaPridani: () -> Unit,
    onHledani: () -> Unit = {},
    onZkusitZnovu: () -> Unit = {},
    onSimulovatChybu: () -> Unit,
    modifier: Modifier = Modifier,
    dalsiObsah: @Composable () -> Unit = {},
    horniObsah: @Composable () -> Unit = {}
) {
    MestaObsah(
        mesta = mesta,
        pocasi = stav.pocasi,
        nacitaSe = stav.nacitaSe,
        chybaSite = stav.chyba?.textProUzivatele(),
        onZkusitZnovu = onZkusitZnovu,
        novyNazev = novyNazev,
        jeChyba = jeChyba,
        onNovyNazevChange = onNovyNazevChange,
        onPridatMesto = onPridatMesto,
        onOtevritMesto = onOtevritMesto,
        onSmazatMesto = onSmazatMesto,
        onZapsatZaznam = onZapsatZaznam,
        modifier = modifier,
        jednotka = stav.jednotka,
        onNastaveni = onNastaveni,
        onPrejitNaPridani = onPrejitNaPridani,
        onHledani = onHledani,
        onSimulovatChybu = onSimulovatChybu,
        dalsiObsah = dalsiObsah,
        horniObsah = horniObsah
    )
}

@Composable
private fun NacitaniObsah(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}

// 8. identifikátor chyby se překládá až v ui
@Composable
private fun ChybaObsah(
    hlaska: Int,
    onZkusitZnovu: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(stringResource(hlaska), color = MaterialTheme.colorScheme.error)
        Spacer(Modifier.height(12.dp))
        Button(onClick = onZkusitZnovu) {
            Text(stringResource(R.string.mesta_zkusit_znovu))
        }
    }
}

@Composable
private fun UkazkyPredchozichLekci(teplotaZlin: Double?) {
    // 6. karta polohy
    PolohaKarta(modifier = Modifier.fillMaxWidth())
    // 7. vizitka
    Text(stringResource(R.string.vizitka_sekce_titulek), style = MaterialTheme.typography.titleMedium)
    VizitkaKarta(
        jmeno = stringResource(R.string.vizitka_ukazka_jmeno),
        obor = stringResource(R.string.vizitka_ukazka_obor),
        email = stringResource(R.string.vizitka_ukazka_email),
        modifier = Modifier.fillMaxWidth()
    )
    // 7. obrázková karta
    Text(stringResource(R.string.mesto_obrazek_sekce), style = MaterialTheme.typography.titleMedium)
    MestoObrazkovaKarta(
        mesto = Mesto(4, "Zlín", teplotaZlin),
        modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth()
    )
}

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
    jednotka: Jednotka = Jednotka.CELSIUS,
    onNastaveni: () -> Unit = {},
    onPrejitNaPridani: () -> Unit = {},
    onSimulovatChybu: () -> Unit = {},
    dalsiObsah: @Composable () -> Unit = {},
    pocasi: Map<Int, MeteoZaznam> = emptyMap(),
    nacitaSe: Boolean = false,
    chybaSite: Int? = null,
    onZkusitZnovu: () -> Unit = {},
    onHledani: () -> Unit = {},
    horniObsah: @Composable () -> Unit = {}
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.mesta_titulek)) },
                actions = {
                    TextButton(onClick = onNastaveni) {
                        Text(stringResource(R.string.nastaveni_titulek))
                    }
                }
            )
        }
    ) { insets ->
        Column(
            modifier = Modifier.fillMaxSize().padding(insets).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Spacer(Modifier.height(4.dp))
            horniObsah()
            PridatMestoRadek(
                nazev = novyNazev,
                jeChyba = jeChyba,
                onNazevChange = onNovyNazevChange,
                onPridat = onPridatMesto
            )
            if (nacitaSe) LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            if (chybaSite != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        stringResource(chybaSite),
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = onZkusitZnovu) {
                        Text(stringResource(R.string.mesta_zkusit_znovu))
                    }
                }
            }
            TextButton(onClick = onHledani) {
                Text(stringResource(R.string.hledani_nadpis))
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onPrejitNaPridani) {
                    Text(stringResource(R.string.mesta_formular))
                }
                TextButton(onClick = onSimulovatChybu) {
                    Text(stringResource(R.string.mesta_simulovat_chybu))
                }
            }
            Text(
                pluralStringResource(R.plurals.mesta_pocet, mesta.size, mesta.size),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            HorizontalDivider()
            MestaSeznam(
                mesta = mesta,
                pocasi = pocasi,
                onOtevritMesto = onOtevritMesto,
                onSmazatMesto = onSmazatMesto,
                onZapsatZaznam = onZapsatZaznam,
                jednotka = jednotka,
                modifier = Modifier.weight(1f),
                dalsiObsah = dalsiObsah
            )
        }
    }
}

@Composable
fun PridatMestoRadek(
    nazev: String,
    jeChyba: Boolean,
    onNazevChange: (String) -> Unit,
    onPridat: () -> Unit,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val sloupec = maxWidth < 440.dp || LocalDensity.current.fontScale >= 1.5f
        val pole: @Composable (Modifier) -> Unit = { poleModifier ->
            OutlinedTextField(
                value = nazev,
                onValueChange = onNazevChange,
                label = { Text(stringResource(R.string.mesto_pole_label)) },
                singleLine = true,
                isError = jeChyba,
                supportingText = if (jeChyba) {
                    { Text(stringResource(R.string.mesto_duplikat)) }
                } else null,
                modifier = poleModifier
            )
        }
        val tlacitko: @Composable (Modifier) -> Unit = { tlacitkoModifier ->
            Button(
                onClick = onPridat,
                enabled = nazev.isNotBlank(),
                modifier = tlacitkoModifier.heightIn(min = 48.dp)
            ) {
                Text(stringResource(R.string.mesto_pridat), maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        if (sloupec) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                pole(Modifier.fillMaxWidth())
                tlacitko(Modifier.fillMaxWidth())
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                pole(Modifier.weight(1f))
                tlacitko(Modifier.widthIn(min = 96.dp))
            }
        }
    }
}

@Composable
fun MestaSeznam(
    mesta: List<Mesto>,
    onOtevritMesto: (Mesto) -> Unit,
    onSmazatMesto: (Int) -> Unit,
    onZapsatZaznam: () -> Unit,
    modifier: Modifier = Modifier,
    jednotka: Jednotka = Jednotka.CELSIUS,
    dalsiObsah: @Composable () -> Unit = {},
    pocasi: Map<Int, MeteoZaznam> = emptyMap()
) {
    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 16.dp)
    ) {
        if (mesta.isEmpty()) {
            item(key = "prazdno") {
                Text(
                    stringResource(R.string.mesta_prazdno),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 20.dp)
                )
            }
        }
        items(items = mesta, key = { it.id }) { mesto ->
            MestoKarta(
                mesto = mesto,
                zaznam = pocasi[mesto.id],
                onOtevrit = { onOtevritMesto(mesto) },
                onSmazat = { onSmazatMesto(mesto.id) },
                jednotka = jednotka,
                modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth()
            )
        }
        item(key = "zaznam") {
            Button(
                onClick = onZapsatZaznam,
                enabled = mesta.isNotEmpty(),
                modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth()
            ) {
                Text(stringResource(R.string.poslat_zpravu))
            }
        }
        item(key = "dalsi") {
            Column(
                modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                dalsiObsah()
            }
        }
    }
}

@Composable
fun MestoKarta(
    mesto: Mesto,
    onOtevrit: () -> Unit,
    onSmazat: () -> Unit,
    modifier: Modifier = Modifier,
    jednotka: Jednotka = Jednotka.CELSIUS,
    zaznam: MeteoZaznam? = null
) {
    Card(
        modifier = modifier.fillMaxWidth().clickable(onClick = onOtevrit),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier.size(48.dp).clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    mesto.nazev.take(1).uppercase(),
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    style = MaterialTheme.typography.titleMedium
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    mesto.nazev,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    teplotaText(zaznam?.teplotaC ?: mesto.teplotaC, jednotka),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (zaznam != null) {
                    Text(
                        stringResource(zaznam.stav.textProUzivatele()),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            val popisSmazani = stringResource(R.string.mesto_smazat_popis, mesto.nazev)
            TextButton(
                onClick = onSmazat,
                modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                    .semantics { contentDescription = popisSmazani }
            ) {
                Text(stringResource(R.string.mesto_smazat))
            }
        }
    }
}

@Preview(name = "8.3 – načítání", showBackground = true)
@Composable
private fun NacitaniPreview() {
    MeteoDenikTheme { NacitaniObsah() }
}

@Preview(name = "8.3 – chyba", showBackground = true)
@Composable
private fun ChybaPreview() {
    MeteoDenikTheme { ChybaObsah(R.string.mesta_chyba_simulovana, {}) }
}

@Preview(name = "8.3 – hotovo", showBackground = true)
@Composable
private fun HotovoPreview() {
    MeteoDenikTheme {
        HotovoObsah(
            stav = MestaUiState(mesta = ukazkovaMesta),
            mesta = ukazkovaMesta,
            novyNazev = "",
            jeChyba = false,
            onNovyNazevChange = {},
            onPridatMesto = {},
            onOtevritMesto = {},
            onSmazatMesto = {},
            onZapsatZaznam = {},
            onNastaveni = {},
            onPrejitNaPridani = {},
            onSimulovatChybu = {}
        )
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

// 7. natvrdo zvolené barvy by v noci nešly číst, používáme barvy tématu
@PreviewLightDark
@Composable
private fun MestaSvetlaTmavaPreview() {
    MeteoDenikTheme(dynamicColor = false) {
        MestaPreviewObsah(mesta = ukazkovaMesta)
    }
}

// 7. velké písmo by tlačilo na pole, tlačítko se přesouvá pod něj
@PreviewFontScale
@Composable
private fun MestaVelkePismoPreview() {
    MeteoDenikTheme(dynamicColor = false) {
        MestaPreviewObsah(mesta = ukazkovaMesta)
    }
}

// 7. na tabletu by byly karty moc široké, omezené na 600 dp
@PreviewScreenSizes
@Composable
private fun MestaVelikostiDisplejePreview() {
    MeteoDenikTheme(dynamicColor = false) {
        MestaPreviewObsah(mesta = ukazkovaMesta)
    }
}

// 7. krátký název, dlouhý název a chybějící teplota
class MestaParametryPreview : PreviewParameterProvider<Mesto> {
    override val values: Sequence<Mesto> = sequenceOf(
        Mesto(1, "Zlín", 21.4),
        Mesto(2, "Uherský Ostroh nad Moravou u Uherského Hradiště", 18.2),
        Mesto(3, "Brno", null)
    )
}

@Preview(name = "7.4 – druhy měst", locale = "cs", showBackground = true)
@Composable
private fun MestoParametrPreview(@PreviewParameter(MestaParametryPreview::class) mesto: Mesto) {
    MeteoDenikTheme(dynamicColor = false) {
        MestoKarta(
            mesto = mesto,
            onOtevrit = {},
            onSmazat = {},
            modifier = Modifier.padding(16.dp)
        )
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

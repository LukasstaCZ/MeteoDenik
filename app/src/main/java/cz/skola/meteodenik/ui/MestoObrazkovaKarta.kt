package cz.skola.meteodenik.ui

import android.content.res.Configuration
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cz.skola.meteodenik.R
import cz.skola.meteodenik.model.Mesto
import cz.skola.meteodenik.ui.theme.MeteoDenikTheme

// 7. obrázek je dekorace, název města čte text
@Composable
fun MestoObrazkovaKarta(mesto: Mesto, modifier: Modifier = Modifier) {
    Card(modifier = modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
        ) {
            Image(
                painter = painterResource(R.drawable.mesto_pozadi),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize()
            )
            // 7. bílý text a tmavý přechod jsou nad obrázkem, ne na ploše tématu
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Transparent, Color.Black.copy(alpha = 0.8f))
                        )
                    )
            )
            Text(
                text = mesto.nazev,
                color = Color.White,
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(16.dp)
            )
            Text(
                text = mesto.teplotaC?.let { stringResource(R.string.mesto_teplota, it) }
                    ?: stringResource(R.string.teplota_chybi),
                color = Color.White,
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(16.dp)
                    .background(Color.Black.copy(alpha = 0.55f))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }
    }
}

@Preview(name = "7.3 – světlá", locale = "cs", showBackground = true)
@Composable
private fun ObrazkovaKartaSvetlaPreview() {
    MeteoDenikTheme(dynamicColor = false) {
        MestoObrazkovaKarta(
            mesto = Mesto(1, "Zlín", 21.4),
            modifier = Modifier.padding(16.dp)
        )
    }
}

@Preview(
    name = "7.3 – tmavá", locale = "cs", showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun ObrazkovaKartaTmavaPreview() {
    MeteoDenikTheme(darkTheme = true, dynamicColor = false) {
        MestoObrazkovaKarta(
            mesto = Mesto(1, "Zlín", 21.4),
            modifier = Modifier.padding(16.dp)
        )
    }
}

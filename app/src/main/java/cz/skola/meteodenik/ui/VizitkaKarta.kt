@file:Suppress("SpellCheckingInspection")

package cz.skola.meteodenik.ui

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import cz.skola.meteodenik.R
import cz.skola.meteodenik.ui.theme.MeteoDenikTheme

// 7. vizitka z předaných údajů
@Composable
fun VizitkaKarta(
    jmeno: String,
    obor: String,
    email: String,
    modifier: Modifier = Modifier
) {
    val inicialy = jmeno.trim().split(Regex("\\s+"))
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.take(1).uppercase() }
    val popisAvatara = stringResource(R.string.vizitka_avatar_popis, jmeno)

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        shape = MaterialTheme.shapes.large
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .semantics { contentDescription = popisAvatara },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = inicialy,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    // 7. čtečka přeskočí iniciály
                    modifier = Modifier.clearAndSetSemantics { }
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = jmeno,
                    style = MaterialTheme.typography.titleLarge,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = obor,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = stringResource(R.string.vizitka_email_popis, email),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Preview(name = "Vizitka – světlá", showBackground = true, locale = "cs")
@Composable
private fun VizitkaSvetlaPreview() {
    MeteoDenikTheme(dynamicColor = false) {
        VizitkaKarta(
            jmeno = stringResource(R.string.vizitka_ukazka_jmeno),
            obor = stringResource(R.string.vizitka_ukazka_obor),
            email = stringResource(R.string.vizitka_ukazka_email),
            modifier = Modifier.padding(16.dp)
        )
    }
}

@Preview(
    name = "Vizitka – tmavá",
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    showBackground = true,
    locale = "cs"
)
@Composable
private fun VizitkaTmavaPreview() {
    MeteoDenikTheme(darkTheme = true, dynamicColor = false) {
        VizitkaKarta(
            jmeno = stringResource(R.string.vizitka_ukazka_jmeno),
            obor = stringResource(R.string.vizitka_ukazka_obor),
            email = stringResource(R.string.vizitka_ukazka_email),
            modifier = Modifier.padding(16.dp)
        )
    }
}

@Preview(
    name = "Vizitka – velké písmo 150 %",
    showBackground = true,
    fontScale = 1.5f,
    locale = "cs"
)
@Composable
private fun VizitkaVelkePismoPreview() {
    MeteoDenikTheme(dynamicColor = false) {
        VizitkaKarta(
            jmeno = stringResource(R.string.vizitka_ukazka_jmeno),
            obor = stringResource(R.string.vizitka_ukazka_obor),
            email = stringResource(R.string.vizitka_ukazka_email),
            modifier = Modifier.padding(16.dp)
        )
    }
}

package cz.skola.meteodenik

import android.os.Bundle
import android.util.Log
import android.content.ActivityNotFoundException
import android.content.Intent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.Button
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import cz.skola.meteodenik.ui.theme.MeteoDenikTheme
import cz.skola.meteodenik.ui.DetailObrazovka


class DetailMestaActivity : ComponentActivity() {

    companion object {
        const val EXTRA_MESTO = "cz.skola.meteodenik.EXTRA_MESTO"
        const val EXTRA_TEPLOTA = "cz.skola.meteodenik.EXTRA_TEPLOTA"

        private const val TAG = "DetailMestaActivity"
    }

    private var mesto: String? = null
    private var teplota: Float? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(TAG, "DetailMestaActivity onCreate")

        enableEdgeToEdge()

        val mesto = intent.getStringExtra(EXTRA_MESTO)
            ?: getString(R.string.mesto_nezname)

        val teplota = if (intent.hasExtra(EXTRA_TEPLOTA)) {
            intent.getDoubleExtra(EXTRA_TEPLOTA, Double.NaN)
        } else {
            Double.NaN
        }

        setContent {
            MeteoDenikTheme {
                DetailObrazovka(
                    mesto = mesto,
                    teplota = teplota
                )
            }
        }
    }

    override fun onStart() {
        super.onStart()
        Log.d(TAG, "DetailMestaActivity onStart")
    }

    override fun onResume() {
        super.onResume()
        Log.d(TAG, "DetailMestaActivity onResume")
    }

    override fun onPause() {
        Log.d(TAG, "DetailMestaActivity onPause")
        super.onPause()
    }

    override fun onStop() {
        Log.d(TAG, "DetailMestaActivity onStop")
        super.onStop()
    }

    override fun onDestroy() {
        Log.d(TAG, "DetailMestaActivity onDestroy")
        super.onDestroy()
    }
}

@Composable
fun DetailObrazovka(
    mesto: String?,
    teplota: Float?,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            text = mesto ?: stringResource(R.string.mesto_nezname)
        )

        Text(
            text = if (teplota != null) {
                stringResource(R.string.teplota_format, teplota)
            } else {
                stringResource(R.string.teplota_chybi)
            }
        )
    }
}

@Preview(showBackground = true)
@Composable
fun DetailObrazovkaPreview() {
    MeteoDenikTheme {
        DetailObrazovka(
            mesto = "Praha",
            teplota = 21.5f
        )
    }
}
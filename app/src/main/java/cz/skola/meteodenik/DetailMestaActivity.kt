package cz.skola.meteodenik

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import cz.skola.meteodenik.ui.DetailObrazovka
import cz.skola.meteodenik.ui.theme.MeteoDenikTheme

class DetailMestaActivity : ComponentActivity() {

    companion object {
        const val EXTRA_MESTO = "cz.skola.meteodenik.EXTRA_MESTO"
        const val EXTRA_TEPLOTA = "cz.skola.meteodenik.EXTRA_TEPLOTA"
        private const val TAG = "DetailMestaActivity"
    }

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
                DetailObrazovka(mesto = mesto, teplota = teplota)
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

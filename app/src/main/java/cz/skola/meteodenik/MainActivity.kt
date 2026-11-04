package cz.skola.meteodenik

import android.content.IntentFilter
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import cz.skola.meteodenik.ui.SeznamMestObrazovka
import cz.skola.meteodenik.ui.theme.MeteoDenikTheme

private const val TAG = "Cyklus"

class MainActivity : ComponentActivity() {

    // Původní BroadcastReceiver z lekce 05 zůstává zachovaný.
    private val zaznamReceiver = ZaznamUlozenReceiver { mesto ->
        Log.d(TAG, "MainActivity dostala zprávu o uložení: $mesto")
        Toast.makeText(
            this,
            getString(R.string.zaznam_prijat, mesto),
            Toast.LENGTH_SHORT
        ).show()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(TAG, "MainActivity onCreate")
        enableEdgeToEdge()

        setContent {
            MeteoDenikTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    // Dřívější HlavniObrazovka a SeznamMestObrazovka jsou sjednocené.
                    SeznamMestObrazovka(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        Log.d(TAG, "MainActivity onStart")
        ContextCompat.registerReceiver(
            this,
            zaznamReceiver,
            IntentFilter(ZaznamUlozenReceiver.ACTION_ZAZNAM_ULOZEN),
            ContextCompat.RECEIVER_NOT_EXPORTED
        )
    }

    override fun onResume() {
        super.onResume()
        Log.d(TAG, "MainActivity onResume")
    }

    override fun onPause() {
        Log.d(TAG, "MainActivity onPause")
        super.onPause()
    }

    override fun onStop() {
        Log.d(TAG, "MainActivity onStop")
        unregisterReceiver(zaznamReceiver)
        super.onStop()
    }

    override fun onRestart() {
        super.onRestart()
        Log.d(TAG, "MainActivity onRestart")
    }

    override fun onDestroy() {
        Log.d(TAG, "MainActivity onDestroy")
        super.onDestroy()
    }
}

package cz.skola.meteodenik

import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.content.ContextCompat
import cz.skola.meteodenik.ui.MestaObrazovka
import cz.skola.meteodenik.ui.theme.MeteoDenikTheme

private const val TAG = "Cyklus"

class MainActivity : ComponentActivity() {

    // 5. zachytí uložený záznam
    private val zaznamReceiver = ZaznamUlozenReceiver { mesto ->
        Log.d(TAG, "MainActivity dostala zprávu o uložení: $mesto")
        Toast.makeText(this, getString(R.string.zaznam_prijat, mesto), Toast.LENGTH_SHORT).show()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(TAG, "MainActivity onCreate")
        enableEdgeToEdge()

        setContent {
            MeteoDenikTheme {
                MestaObrazovka(
                    // 5. otevře detail města
                    onOtevritMesto = { mesto ->
                        val zamer = Intent(this, DetailMestaActivity::class.java).apply {
                            putExtra(DetailMestaActivity.EXTRA_MESTO, mesto.nazev)
                            mesto.teplotaC?.let {
                                putExtra(DetailMestaActivity.EXTRA_TEPLOTA, it)
                            }
                        }
                        startActivity(zamer)
                    },
                    // 5. odešle zprávu o záznamu
                    onZapsatZaznam = { mesto ->
                        val zamer = Intent(ZaznamUlozenReceiver.ACTION_ZAZNAM_ULOZEN).apply {
                            setPackage(packageName)
                            putExtra(ZaznamUlozenReceiver.EXTRA_MESTO, mesto.nazev)
                        }
                        sendBroadcast(zamer)
                    }
                )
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

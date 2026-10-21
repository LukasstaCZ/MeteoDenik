package cz.skola.meteodenik

import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import cz.skola.meteodenik.ui.theme.MeteoDenikTheme

private const val TAG = "Cyklus"

class MainActivity : ComponentActivity() {

    private val zaznamReceiver = ZaznamUlozenReceiver { mesto ->
        Log.d(TAG, "MainActivity dostala zprávu o uložení: $mesto")

        Toast.makeText(
            this,
            "Záznam přijat: $mesto",
            Toast.LENGTH_SHORT
        ).show()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(TAG, "MainActivity onCreate")

        enableEdgeToEdge()

        setContent {
            MeteoDenikTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->
                    HlavniObrazovka(
                        modifier = Modifier.padding(innerPadding)
                    )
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
            IntentFilter(
                ZaznamUlozenReceiver.ACTION_ZAZNAM_ULOZEN
            ),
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

@Composable
fun HlavniObrazovka(modifier: Modifier = Modifier) {
    val context = LocalContext.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(text = "MeteoDeník")

        Button(
            onClick = {
                val intent = Intent(
                    context,
                    DetailMestaActivity::class.java
                ).apply {
                    putExtra(
                        DetailMestaActivity.EXTRA_MESTO,
                        "Praha"
                    )
                    putExtra(
                        DetailMestaActivity.EXTRA_TEPLOTA,
                        21.5
                    )
                }

                context.startActivity(intent)
            }
        ) {
            Text(stringResource(R.string.otevri_detail))
        }

        Button(
            onClick = {
                val intent = Intent(
                    ZaznamUlozenReceiver.ACTION_ZAZNAM_ULOZEN
                ).apply {
                    setPackage(context.packageName)
                    putExtra(
                        ZaznamUlozenReceiver.EXTRA_MESTO,
                        "Praha"
                    )
                }

                context.sendBroadcast(intent)
            }
        ) {
            Text(stringResource(R.string.poslat_zpravu))
        }
    }
}
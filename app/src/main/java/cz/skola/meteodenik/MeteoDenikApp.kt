package cz.skola.meteodenik

import android.app.Application
import cz.skola.meteodenik.data.remote.Sit

class MeteoDenikApp : Application() {
    override fun onCreate() {
        super.onCreate()
        // 11. disková cache potřebuje adresář aplikace
        Sit.inicializuj(cacheDir)
    }
}

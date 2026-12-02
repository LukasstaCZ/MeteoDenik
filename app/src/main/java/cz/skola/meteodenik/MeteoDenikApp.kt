package cz.skola.meteodenik

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

// 12. hilt vytváří závislosti pro celou aplikaci
@HiltAndroidApp
class MeteoDenikApp : Application()

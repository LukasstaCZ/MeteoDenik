package cz.skola.meteodenik.data

import android.util.Log
import javax.inject.Inject
import javax.inject.Named
import kotlin.random.Random
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext

class HistorieZdroj @Inject constructor(
    @Named("io") private val ioDispatcher: CoroutineDispatcher
) {
    // 9. blokující knihovna běží na io dispatcheru
    suspend fun tydenniHistorie(nazevMesta: String): List<Double> = withContext(ioDispatcher) {
        Log.i("Vlakna", "historie před: ${Thread.currentThread().name}, $nazevMesta")
        Thread.sleep(2_000)
        ensureActive()
        if (Random.nextInt(4) == 0) error("Historie není k dispozici")
        val historie = List(7) { Random.nextDouble(-5.0, 28.0) }
        Log.i("Vlakna", "historie po: ${Thread.currentThread().name}, $nazevMesta")
        historie
    }
}

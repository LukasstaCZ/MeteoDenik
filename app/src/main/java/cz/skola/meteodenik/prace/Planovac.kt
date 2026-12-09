package cz.skola.meteodenik.prace

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import java.util.concurrent.TimeUnit

object Planovac {
    const val JMENO_DENNI_AKTUALIZACE = "denni-aktualizace"
    const val JMENO_HISTORIE = "historie-aktualizace"
    const val JMENO_RETEZCE = "historie-retezec"

    private fun podminky() = Constraints.Builder()
        .setRequiredNetworkType(NetworkType.CONNECTED)
        .setRequiresBatteryNotLow(true)
        .build()

    fun naplanujDenniAktualizaci(context: Context) {
        val pozadavek = PeriodicWorkRequestBuilder<AktualizaceWorker>(15, TimeUnit.MINUTES)
            .setConstraints(podminky())
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS)
            .addTag("meteo")
            .build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            JMENO_DENNI_AKTUALIZACE, ExistingPeriodicWorkPolicy.UPDATE, pozadavek
        )
    }

    fun aktualizujHned(context: Context) {
        val pozadavek = OneTimeWorkRequestBuilder<AktualizaceWorker>()
            .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
            .addTag("meteo")
            .build()
        WorkManager.getInstance(context).enqueue(pozadavek)
    }

    fun naplanujHistorii(context: Context, mesto: String = "Zlín") {
        val pozadavek = PeriodicWorkRequestBuilder<HistorieWorker>(15, TimeUnit.MINUTES)
            .setInputData(workDataOf(HistorieWorker.KLIC_MESTO to mesto))
            .setConstraints(podminky())
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS)
            .addTag("meteo")
            .build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            JMENO_HISTORIE, ExistingPeriodicWorkPolicy.UPDATE, pozadavek
        )
    }

    fun spustRetezec(context: Context, mesto: String = "Zlín") {
        val stahni = OneTimeWorkRequestBuilder<StahniWorker>()
            .setInputData(workDataOf(HistorieWorker.KLIC_MESTO to mesto))
            .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
            .addTag("meteo")
            .build()
        val uloz = OneTimeWorkRequestBuilder<UlozWorker>()
            .addTag("meteo")
            .build()
        // 9. výstup prvního workeru je vstupem druhého
        WorkManager.getInstance(context)
            .beginUniqueWork(JMENO_RETEZCE, ExistingWorkPolicy.REPLACE, stahni)
            .then(uloz)
            .enqueue()
    }
}

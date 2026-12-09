package cz.skola.meteodenik.prace

import android.content.Context
import android.util.Log
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import cz.skola.meteodenik.data.HistorieZdroj
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.CancellationException

@HiltWorker
class StahniWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted parametry: WorkerParameters,
    private val zdroj: HistorieZdroj
) : CoroutineWorker(context, parametry) {
    override suspend fun doWork(): Result = try {
        val mesto = inputData.getString(HistorieWorker.KLIC_MESTO) ?: "Zlín"
        val hodnoty = zdroj.tydenniHistorie(mesto)
        Log.i("StahniWorker", "mám ${hodnoty.size} hodnot")
        Result.success(workDataOf(KLIC_POCET to hodnoty.size, KLIC_HODNOTY to hodnoty.toDoubleArray()))
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.e("StahniWorker", "Nepodařilo se načíst historii", e)
        Result.failure()
    }

    companion object {
        const val KLIC_POCET = "pocet"
        const val KLIC_HODNOTY = "hodnoty"
    }
}

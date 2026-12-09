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
class HistorieWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted parametry: WorkerParameters,
    private val zdroj: HistorieZdroj
) : CoroutineWorker(context, parametry) {
    override suspend fun doWork(): Result = try {
        val mesto = inputData.getString(KLIC_MESTO) ?: "Zlín"
        val hodnoty = zdroj.tydenniHistorie(mesto)
        Log.i("HistorieWorker", "Načteno ${hodnoty.size} dnů: $mesto")
        Result.success(workDataOf(KLIC_POCET to hodnoty.size))
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.w("HistorieWorker", "Pokus ${runAttemptCount + 1} selhal", e)
        if (runAttemptCount < 3) Result.retry() else Result.failure()
    }

    companion object {
        const val KLIC_MESTO = "mesto"
        const val KLIC_POCET = "pocetDnu"
    }
}

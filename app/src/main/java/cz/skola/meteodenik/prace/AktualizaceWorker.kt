package cz.skola.meteodenik.prace

import android.content.Context
import android.util.Log
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import cz.skola.meteodenik.data.DuvodSelhani
import cz.skola.meteodenik.data.MeteoRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.CancellationException

@HiltWorker
class AktualizaceWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted parametry: WorkerParameters,
    private val repository: MeteoRepository
) : CoroutineWorker(appContext, parametry) {
    override suspend fun doWork(): Result = try {
        // 9. výsledek síťové obnovy se uloží přes repository do room
        when (val chyba = repository.obnovPocasi()) {
            null -> {
                Log.i(TAG, "Počasí obnoveno, pokus ${runAttemptCount + 1}")
                Result.success(workDataOf(KLIC_OBNOVENO_V to System.currentTimeMillis()))
            }
            DuvodSelhani.CHYBA_POZADAVKU, DuvodSelhani.NEPLATNA_ODPOVED ->
                Result.failure(workDataOf(KLIC_DUVOD to chyba.name))
            else -> if (runAttemptCount < 3) Result.retry()
                    else Result.failure(workDataOf(KLIC_DUVOD to chyba.name))
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.w(TAG, "Obnova selhala", e)
        if (runAttemptCount < 3) Result.retry() else Result.failure()
    }

    companion object {
        const val TAG = "AktualizaceWorker"
        const val KLIC_OBNOVENO_V = "obnovenoV"
        const val KLIC_DUVOD = "duvod"
    }
}

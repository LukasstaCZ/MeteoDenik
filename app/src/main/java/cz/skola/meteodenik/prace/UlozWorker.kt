package cz.skola.meteodenik.prace

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters

class UlozWorker(context: Context, parametry: WorkerParameters) : CoroutineWorker(context, parametry) {
    override suspend fun doWork(): Result {
        val hodnoty = inputData.getDoubleArray(StahniWorker.KLIC_HODNOTY)
            ?: return Result.failure()
        val pocet = inputData.getInt(StahniWorker.KLIC_POCET, -1)
        if (pocet != hodnoty.size) return Result.failure()
        // 9. tento pracovní krok pouze vypíše předaná data
        Log.i("UlozWorker", "ukládám $pocet hodnot")
        return Result.success()
    }
}

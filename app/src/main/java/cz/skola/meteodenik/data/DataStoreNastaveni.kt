package cz.skola.meteodenik.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

// 12. jediný datastore pro jednotky v celé aplikaci
private val Context.nastaveniDataStore by preferencesDataStore(name = "nastaveni")

@Singleton
class DataStoreNastaveni @Inject constructor(
    @ApplicationContext private val context: Context
) : Nastaveni {
    private val klicJednotky = stringPreferencesKey("jednotka")

    override val jednotka: Flow<Jednotka> = context.nastaveniDataStore.data
        .catch { chyba ->
            if (chyba is IOException) emit(emptyPreferences()) else throw chyba
        }
        .map { hodnoty ->
            when (hodnoty[klicJednotky]) {
                Jednotka.FAHRENHEIT.name -> Jednotka.FAHRENHEIT
                else -> Jednotka.CELSIUS
            }
        }
        .distinctUntilChanged()

    override suspend fun nastavJednotku(nova: Jednotka) {
        context.nastaveniDataStore.edit { hodnoty ->
            hodnoty[klicJednotky] = nova.name
        }
    }
}

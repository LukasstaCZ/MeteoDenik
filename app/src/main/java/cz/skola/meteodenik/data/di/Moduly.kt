package cz.skola.meteodenik.data.di

import android.content.Context
import android.util.Log
import androidx.room.Room
import androidx.room.RoomDatabase
import cz.skola.meteodenik.data.local.MIGRACE_1_2
import androidx.sqlite.db.SupportSQLiteDatabase
import cz.skola.meteodenik.BuildConfig
import cz.skola.meteodenik.data.MeteoRepository
import cz.skola.meteodenik.data.MeteoRepositoryImpl
import cz.skola.meteodenik.data.Nastaveni
import cz.skola.meteodenik.data.DataStoreNastaveni
import cz.skola.meteodenik.data.local.MestoDao
import cz.skola.meteodenik.data.local.MeteoDatabaze
import cz.skola.meteodenik.data.local.OvzdusiDao
import cz.skola.meteodenik.data.local.ZaznamDao
import cz.skola.meteodenik.data.remote.GeoApi
import cz.skola.meteodenik.data.remote.MeteoApi
import cz.skola.meteodenik.data.remote.OvzdusiApi
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import java.io.File
import java.util.concurrent.TimeUnit
import javax.inject.Singleton
import kotlinx.serialization.json.Json
import okhttp3.Cache
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

@Module
@InstallIn(SingletonComponent::class)
abstract class VazbyModul {
    @Binds @Singleton abstract fun repo(implementace: MeteoRepositoryImpl): MeteoRepository
    @Binds abstract fun nastaveni(implementace: DataStoreNastaveni): Nastaveni
}

@Module
@InstallIn(SingletonComponent::class)
object DatabazeModul {
    @Provides @Singleton
    fun poskytniDatabazi(@ApplicationContext context: Context): MeteoDatabaze {
        Log.d("Room", "poskytniDatabazi")
        return Room.databaseBuilder(context, MeteoDatabaze::class.java, "meteo.db")
            .addMigrations(MIGRACE_1_2)
            .addCallback(object : RoomDatabase.Callback() {
                override fun onCreate(db: SupportSQLiteDatabase) {
                    super.onCreate(db)
                    // 12. výchozí města vkládáme pouze při prvním vytvoření db
                    db.execSQL("INSERT INTO mesta (id, nazev, sirka, delka) VALUES (1, 'Praha', 50.0755, 14.4378)")
                    db.execSQL("INSERT INTO mesta (id, nazev, sirka, delka) VALUES (2, 'Zlín', 49.2265, 17.6683)")
                    db.execSQL("INSERT INTO mesta (id, nazev, sirka, delka) VALUES (3, 'Brno', 49.1951, 16.6068)")
                }
            })
            .build()
    }

    @Provides fun mestoDao(db: MeteoDatabaze): MestoDao = db.mestoDao()
    @Provides fun zaznamDao(db: MeteoDatabaze): ZaznamDao = db.zaznamDao()
    @Provides fun ovzdusiDao(db: MeteoDatabaze): OvzdusiDao = db.ovzdusiDao()
}

@Module
@InstallIn(SingletonComponent::class)
object SitovyModul {
    @Provides @Singleton fun json(): Json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
    }

    @Provides @Singleton
    fun klient(@ApplicationContext context: Context): OkHttpClient = OkHttpClient.Builder()
        .cache(Cache(File(context.cacheDir, "http"), 5L * 1024 * 1024))
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .apply {
            if (BuildConfig.DEBUG) addInterceptor(HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BASIC
            })
        }
        .build()

    private fun retrofit(url: String, klient: OkHttpClient, json: Json) = Retrofit.Builder()
        .baseUrl(url)
        .client(klient)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()

    @Provides @Singleton
    fun meteoApi(klient: OkHttpClient, json: Json): MeteoApi =
        retrofit("https://api.open-meteo.com/", klient, json).create(MeteoApi::class.java)

    @Provides @Singleton
    fun geoApi(klient: OkHttpClient, json: Json): GeoApi =
        retrofit("https://geocoding-api.open-meteo.com/", klient, json).create(GeoApi::class.java)

    @Provides @Singleton
    fun ovzdusiApi(klient: OkHttpClient, json: Json): OvzdusiApi =
        retrofit("https://air-quality-api.open-meteo.com/", klient, json).create(OvzdusiApi::class.java)
}

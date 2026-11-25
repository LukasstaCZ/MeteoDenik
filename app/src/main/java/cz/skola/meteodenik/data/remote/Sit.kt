package cz.skola.meteodenik.data.remote

import cz.skola.meteodenik.BuildConfig
import java.io.File
import java.util.concurrent.TimeUnit
import kotlinx.serialization.json.Json
import okhttp3.Cache
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

// 11. jeden klient pro počasí, vyhledávání i ovzduší
object Sit {
    private var slozkaCache: File? = null

    fun inicializuj(cacheDir: File) {
        slozkaCache = cacheDir
    }

    private val json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
    }

    private val klient: OkHttpClient by lazy {
        val cache = requireNotNull(slozkaCache) { "Sit musí být inicializovaná v Application" }
        OkHttpClient.Builder()
            .cache(Cache(File(cache, "http"), 5L * 1024 * 1024))
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .apply {
                if (BuildConfig.DEBUG) {
                    addInterceptor(HttpLoggingInterceptor().apply {
                        level = HttpLoggingInterceptor.Level.BASIC
                    })
                }
            }
            .build()
    }

    private fun retrofit(url: String) = Retrofit.Builder()
        .baseUrl(url)
        .client(klient)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()

    val meteoApi: MeteoApi by lazy {
        retrofit("https://api.open-meteo.com/").create(MeteoApi::class.java)
    }
    val geoApi: GeoApi by lazy {
        retrofit("https://geocoding-api.open-meteo.com/").create(GeoApi::class.java)
    }
    val ovzdusiApi: OvzdusiApi by lazy {
        retrofit("https://air-quality-api.open-meteo.com/").create(OvzdusiApi::class.java)
    }
}

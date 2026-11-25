package cz.skola.meteodenik.data.remote

import cz.skola.meteodenik.data.remote.dto.GeoOdpovedDto
import cz.skola.meteodenik.data.remote.dto.OvzdusiOdpovedDto
import cz.skola.meteodenik.data.remote.dto.PredpovedDto
import retrofit2.http.GET
import retrofit2.http.Query

interface MeteoApi {
    @GET("v1/forecast")
    suspend fun aktualniPocasi(
        @Query("latitude") sirka: Double,
        @Query("longitude") delka: Double,
        @Query("current") promenne: String = "temperature_2m,relative_humidity_2m,weather_code,wind_speed_10m,pressure_msl",
        @Query("timezone") casovaZona: String = "auto"
    ): PredpovedDto
}

interface GeoApi {
    @GET("v1/search")
    suspend fun najdiMesta(
        @Query("name") nazev: String,
        @Query("count") pocet: Int = 5,
        @Query("language") jazyk: String = "cs",
        @Query("format") format: String = "json"
    ): GeoOdpovedDto
}

interface OvzdusiApi {
    @GET("v1/air-quality")
    suspend fun aktualniStav(
        @Query("latitude") sirka: Double,
        @Query("longitude") delka: Double,
        @Query("current") promenne: String = "us_aqi,pm2_5,pm10",
        @Query("timezone") zona: String = "auto"
    ): OvzdusiOdpovedDto
}

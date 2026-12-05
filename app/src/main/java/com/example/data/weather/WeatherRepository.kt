package com.example.data.weather

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class OpenMeteoResponse(
    val current: CurrentWeatherDto? = null,
)

@JsonClass(generateAdapter = true)
data class CurrentWeatherDto(
    @Json(name = "temperature_2m") val temperature2m: Double? = null,
    @Json(name = "weather_code") val weatherCode: Int? = null,
    @Json(name = "wind_speed_10m") val windSpeed10m: Double? = null,
    @Json(name = "relative_humidity_2m") val relativeHumidity2m: Int? = null,
)

@JsonClass(generateAdapter = true)
data class GeocodingResponse(
    val results: List<CityResultDto>? = null,
)

@JsonClass(generateAdapter = true)
data class CityResultDto(
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val country: String? = null,
)

interface OpenMeteoForecastApi {
    @GET("v1/forecast")
    suspend fun getCurrentWeather(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("current") current: String = "temperature_2m,relative_humidity_2m,weather_code,wind_speed_10m",
        @Query("timezone") timezone: String = "auto",
    ): OpenMeteoResponse
}

interface OpenMeteoGeocodingApi {
    @GET("v1/search")
    suspend fun searchCity(
        @Query("name") query: String,
        @Query("count") count: Int = 5,
        @Query("language") language: String = "tr",
    ): GeocodingResponse
}

data class WeatherState(
    val cityName: String,
    val temperatureCelsius: Int? = null,
    val conditionLabel: String = "Bağlantı bekleniyor",
    val windKmh: Int? = null,
    val humidityPercent: Int? = null,
    val isLive: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
)

class WeatherRepository {
    private val client = OkHttpClient.Builder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(8, TimeUnit.SECONDS)
        .build()

    private val forecastApi: OpenMeteoForecastApi = Retrofit.Builder()
        .baseUrl("https://api.open-meteo.com/")
        .client(client)
        .addConverterFactory(MoshiConverterFactory.create())
        .build()
        .create(OpenMeteoForecastApi::class.java)

    private val geocodingApi: OpenMeteoGeocodingApi = Retrofit.Builder()
        .baseUrl("https://geocoding-api.open-meteo.com/")
        .client(client)
        .addConverterFactory(MoshiConverterFactory.create())
        .build()
        .create(OpenMeteoGeocodingApi::class.java)

    suspend fun fetchWeather(cityName: String, lat: Double, lon: Double): WeatherState {
        return try {
            val response = forecastApi.getCurrentWeather(latitude = lat, longitude = lon)
            val current = response.current
            if (current?.temperature2m != null) {
                WeatherState(
                    cityName = cityName,
                    temperatureCelsius = current.temperature2m.toInt(),
                    conditionLabel = mapWmoCodeToTurkish(current.weatherCode ?: 0),
                    windKmh = current.windSpeed10m?.toInt(),
                    humidityPercent = current.relativeHumidity2m,
                    isLive = true,
                    isLoading = false,
                )
            } else {
                WeatherState(
                    cityName = cityName,
                    conditionLabel = "Veri alınamadı",
                    isLive = false,
                )
            }
        } catch (e: Exception) {
            WeatherState(
                cityName = cityName,
                conditionLabel = "Çevrimdışı",
                isLive = false,
                errorMessage = e.localizedMessage,
            )
        }
    }

    suspend fun searchCities(query: String): List<CityResultDto> {
        if (query.trim().length < 2) return emptyList()
        return try {
            geocodingApi.searchCity(query = query.trim()).results.orEmpty()
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun mapWmoCodeToTurkish(code: Int): String = when (code) {
        0 -> "Açık Güneşli"
        1, 2 -> "Az Bulutlu"
        3 -> "Çok Bulutlu"
        45, 48 -> "Sisli"
        51, 53, 55, 56, 57 -> "Çiseleyen Yağmur"
        61, 63, 65, 66, 67 -> "Yağmurlu"
        71, 73, 75, 77 -> "Kar Yağışlı"
        80, 81, 82 -> "Sağanak Yağışlı"
        85, 86 -> "Kar Sağanağı"
        95, 96, 99 -> "Fırtınalı"
        else -> "Parçalı Bulutlu"
    }
}

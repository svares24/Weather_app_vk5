package com.example.weather_app.repository
import android.net.http.HttpException
import android.os.Build
import androidx.annotation.RequiresExtension
import com.example.weather_app.BuildConfig
import com.example.weather_app.data.model.WeatherResponse
import com.example.weather_app.data.remote.RetrofitClient
import java.io.IOException
import com.example.weather_app.util.Result
class WeatherRepository {

    // Käytetään RetrofitClientin singleton-instanssia
    private val apiService = RetrofitClient.weatherApiService

    // API-avain BuildConfigista (turvallinen tapa, ks. Vaihe 0)
    // Avain luetaan local.properties → build.gradle.kts → BuildConfig
    private val apiKey = BuildConfig.OPENWEATHER_API_KEY

    // suspend = tämä funktio voi "pysähtyä" odottamaan vastausta
    // ilman säikeen blokkausta (Kotlin Coroutines)
    @RequiresExtension(extension = Build.VERSION_CODES.S, version = 7)
    suspend fun getWeather(city: String): Result<WeatherResponse> {
        return try {
            // Kutsutaan API:a - Retrofit hoitaa HTTP-pyynnön
            val response = apiService.getWeather(city, apiKey)
            Result.Success(response)     // Palautetaan onnistunut tulos
        } catch (e: IOException) {
            // Verkkovirhe (ei nettiyhteyttä, timeout)
            Result.Error(Exception("Verkkovirhe: ${e.message}"))
        } catch (e: HttpException) {
            // HTTP-virhe (404 Not Found, 500 Server Error)
            Result.Error(Exception("Palvelinvirhe: ${e.message}"))
        } catch (e: Exception) {
            // Muu virhe
            Result.Error(Exception("Tuntematon virhe: ${e.message}"))
        }
    }
}
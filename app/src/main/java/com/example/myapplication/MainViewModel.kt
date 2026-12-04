package com.example.myapplication

import android.service.controls.templates.TemperatureControlTemplate
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.Transformations
import com.google.gson.Gson
import com.google.gson.annotations.SerializedName

class MainViewModel : ViewModel() {

    private val _cityId = MutableLiveData(-1)
    val cityId: LiveData<Int> = _cityId

    // ---- Новые состояния ----
    private val _isFahrenheit = MutableLiveData(false)      // false = C, true = F
    val isFahrenheit: LiveData<Boolean> = _isFahrenheit

    private val _showWindDirection = MutableLiveData(true)  // по умолчанию показываем
    val showWindDirection: LiveData<Boolean> = _showWindDirection

    fun setTemperatureScale(fahrenheit: Boolean) {
        _isFahrenheit.value = fahrenheit
    }

    fun setShowWindDirection(show: Boolean) {
        _showWindDirection.value = show
    }

    val cityCoordinates: Array<Double>
        get() = when (_cityId.value) {
            0 -> arrayOf(55.7558, 37.6173)
            1 -> arrayOf(59.9343, 30.3351)
            2 -> arrayOf(56.8389, 60.6057)
            else -> arrayOf(55.7558, 37.6173)
        }

    private val _weather = MutableLiveData<ApiResponse?>(null)
    val weather: LiveData<ApiResponse?> = _weather

    fun submitCityId(id: Int) {
        _cityId.value = id
    }

    fun submitWeather(data: ApiResponse) {
        _weather.value = data
    }

    // ---- Форматирование температуры с учётом шкалы ----
    private fun formatTemp(celsius: Double?): String {
        if (celsius == null) return "—"
        val value = if (_isFahrenheit.value == true) celsius * 9.0 / 5.0 + 32.0 else celsius
        val unit = if (_isFahrenheit.value == true) "°F" else "°C"
        return "%.1f %s".format(value, unit)
    }

    val temperatureText: LiveData<String> =
        Transformations.map(weather) { formatTemp(it?.main?.temperature) }

    val feelsLikeText: LiveData<String> =
        Transformations.map(weather) { formatTemp(it?.main?.feels_like) }

    val pressureText: LiveData<String> = Transformations.map(weather) { it?.main?.pressure?.let { p -> "$p гПа" } ?: "—" }
    val humidityText: LiveData<String> = Transformations.map(weather) { it?.main?.humidity?.let { h -> "$h %" } ?: "—" }
    val descriptionText: LiveData<String> = Transformations.map(weather) { it?.weather?.weatherInfo?.description ?: "—" }

    val cloudinessRes: LiveData<Int> = Transformations.map(weather) { data ->
        val desc = data?.weather?.weatherInfo?.description?.lowercase().orEmpty()
        when {
            desc.contains("ясно") || desc.contains("clear") -> R.drawable.ic_cloud_clear
            desc.contains("облачно") || desc.contains("cloud") -> R.drawable.ic_cloud_cloudy
            desc.contains("дождь") || desc.contains("rain") -> R.drawable.ic_cloud_rain
            desc.contains("снег") || desc.contains("snow") -> R.drawable.ic_cloud_snow
            desc.contains("гроза") || desc.contains("thunder") -> R.drawable.ic_cloud_storm
            else -> R.drawable.ic_cloud_unknown
        }
    }

    val windDirectionRes: LiveData<Int> = Transformations.map(weather) { data ->
        val deg = data?.wind?.deg ?: 0
        when (((deg % 360) + 360) % 360) {
            in 0..22, in 338..360 -> R.drawable.ic_wind_n
            in 23..67 -> R.drawable.ic_wind_ne
            in 68..112 -> R.drawable.ic_wind_e
            in 113..157 -> R.drawable.ic_wind_se
            in 158..202 -> R.drawable.ic_wind_s
            in 203..247 -> R.drawable.ic_wind_sw
            in 248..292 -> R.drawable.ic_wind_w
            else -> R.drawable.ic_wind_nw
        }
    }
    //Парсинг данных
    fun dataParse(data: String): ApiResponse{
        val result: ApiResponse = Gson().fromJson(data, ApiResponse::class.java)
        return result
    }
}

private fun String?.lowercase(): String {
    return this?.lowercase() ?: ""
}

data class ApiResponse(
    val coords: CrdsData,
    val weather: Weather,
    val main: MainInfo,
    val wind: WindInfo
)
data class CrdsData(
    val lon: Double,
    val lat: Double
)
data class Weather(
    @SerializedName("0") val weatherInfo: WeatherDesc
)
data class WeatherDesc(
    val description: String
)
data class MainInfo(
    @SerializedName("temp") val temperature: Double,
    val feels_like: Double,
    val pressure: Int,
    val humidity: Int
)
data class WindInfo(
    val speed: Int,
    val deg: Int
)
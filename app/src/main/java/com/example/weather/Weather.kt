package com.example.weather

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.Locale
import kotlin.math.roundToInt

// LAB 10: the weather, from the OpenWeather server.
// No Compose here: plain Kotlin functions, so the tests can call them directly.

private const val BASE = "https://api.openweathermap.org/data/2.5"

// What we take from the answer. The server sends °C (units=metric) and m/s:
// we keep °C and km/h, and convert only when we show them (formatTemp, WeatherCard).
// data class: a class that only holds values. Kotlin writes equals and toString for it.
data class Weather(
    val name: String,        // the city, as the server writes it ("London")
    val condition: String,   // "Rain", "Clear", "Clouds"... it chooses the icon
    val description: String, // "Light rain", in the phone's language
    val temp: Int,           // °C
    val humidity: Int,       // %
    val windKmh: Int,        // km/h
)

// One day of the forecast strip
data class DayForecast(
    val time: Long,        // midday of that day, in milliseconds: it gives the name of the day
    val condition: String, // the condition at midday
    val max: Int,          // °C
    val min: Int,          // °C
)

// A failure we can explain to the user. text: the sentence, in strings.xml (R.string.error_offline...)
class AppError(val text: Int) : Exception()

// The answer is a text in JSON. JSONObject reads it, and we take the fields we use.
// It looks like this (only the parts we read):
// { "name": "London",
//   "weather": [ { "main": "Rain", "description": "light rain" } ],
//   "main": { "temp": 16.2, "humidity": 80 },
//   "wind": { "speed": 4.1 } }
fun weatherFromJson(text: String): Weather {
    val json = JSONObject(text)
    val weather = json.getJSONArray("weather").getJSONObject(0) // weather is a list: we take the first
    return Weather(
        name = json.getString("name"),
        condition = weather.getString("main"),
        description = weather.getString("description").replaceFirstChar { it.uppercase() }, // "light rain" -> "Light rain"
        temp = json.getJSONObject("main").getDouble("temp").roundToInt(),
        humidity = json.getJSONObject("main").getInt("humidity"),
        windKmh = (json.getJSONObject("wind").getDouble("speed") * 3.6).roundToInt(), // m/s × 3.6 = km/h
    )
}

// The forecast answer is a list of 40 items, one every 3 hours for 5 days. We group them by day.
// Each item: { "dt": 1794830400, "dt_txt": "2026-11-14 12:00:00",
//              "main": { "temp_min": 9.8, "temp_max": 12.3 }, "weather": [ { "main": "Rain" } ] }
fun forecastFromJson(text: String): List<DayForecast> {
    val list = JSONObject(text).getJSONArray("list")
    // 1. the items as a Kotlin list: a JSONArray has no groupBy, maxOf...
    val items = (0 until list.length()).map { list.getJSONObject(it) }
    // 2. group them by date: "2026-11-14" -> [item, item, ...]
    val byDate = items.groupBy { it.getString("dt_txt").take(10) }
    // 3. one DayForecast per date, at most 5
    return byDate.values.take(5).map { day ->
        val midday = day.find { it.getString("dt_txt").endsWith("12:00:00") } ?: day.first()
        DayForecast(
            time = midday.getLong("dt") * 1000, // the server counts seconds, Android milliseconds
            condition = midday.getJSONArray("weather").getJSONObject(0).getString("main"),
            max = day.maxOf { it.getJSONObject("main").getDouble("temp_max") }.roundToInt(),
            min = day.minOf { it.getJSONObject("main").getDouble("temp_min") }.roundToInt(),
        )
    }
}

// The request all the functions share: the text of the answer, or an AppError.
// suspend: a function that can wait (here, for the server) without blocking the app.
// withContext(Dispatchers.IO): the waiting happens on a thread made for the network and the disk,
// not on the main thread, the one that draws the screen.
private suspend fun get(path: String): String = withContext(Dispatchers.IO) {
    if (BuildConfig.OPENWEATHER_KEY.isEmpty()) throw AppError(R.string.error_no_key)
    // lang: the description comes back in the phone's language ("pioggia leggera")
    val url = URL("$BASE$path&units=metric&lang=${Locale.getDefault().language}&appid=${BuildConfig.OPENWEATHER_KEY}")
    val connection = url.openConnection() as HttpURLConnection
    try {
        // responseCode sends the request and waits for the answer. 200 = OK
        when (connection.responseCode) {
            200 -> connection.inputStream.bufferedReader().readText() // the body, as text
            401 -> throw AppError(R.string.error_key)
            404 -> throw AppError(R.string.error_not_found)
            else -> throw AppError(R.string.error_server)
        }
    } catch (e: IOException) {
        // no answer at all: no internet, server unreachable
        throw AppError(R.string.error_offline)
    } finally {
        connection.disconnect() // finally: runs in every case, answer or error
    }
}

// GET /weather?q={city}. URLEncoder: "New York" -> "New+York", safe in a URL
suspend fun fetchCurrent(city: String): Weather =
    weatherFromJson(get("/weather?q=${URLEncoder.encode(city, "UTF-8")}"))

// GET /weather?lat=..&lon=.. : the same answer for a position. "name" says which city it is
suspend fun fetchCurrentAt(lat: Double, lon: Double): Weather =
    weatherFromJson(get("/weather?lat=$lat&lon=$lon"))

// GET /forecast?q={city}: the next 5 days
suspend fun fetchForecast(city: String): List<DayForecast> =
    forecastFromJson(get("/forecast?q=${URLEncoder.encode(city, "UTF-8")}"))

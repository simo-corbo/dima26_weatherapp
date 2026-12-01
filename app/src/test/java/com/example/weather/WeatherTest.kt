package com.example.weather

import org.junit.Assert.assertEquals
import org.junit.Test

// LAB 10: unit tests. They run on the computer, in a second, without a phone:
// ./gradlew test, or the green arrow next to a test in Android Studio.
// Each @Test is a function: it prepares an input, calls our code, and checks the result with assertEquals.
// They test the plain functions of Weather.kt and Components.kt: no network, no screen.
class WeatherTest {

    // an answer of /weather, as the server writes it (only the fields we read, and one we don't)
    private val london = """
        { "name": "London",
          "weather": [ { "main": "Rain", "description": "light rain" } ],
          "main": { "temp": 16.6, "humidity": 80, "pressure": 1012 },
          "wind": { "speed": 4.1 } }
    """

    @Test
    fun readsTheCurrentWeather() {
        val weather = weatherFromJson(london)
        assertEquals("London", weather.name)
        assertEquals("Rain", weather.condition)
        assertEquals("Light rain", weather.description) // the first letter in upper case
        assertEquals(17, weather.temp)                  // 16.6 rounded
        assertEquals(15, weather.windKmh)               // 4.1 m/s × 3.6 = 14.76 km/h
    }

    // one item of /forecast: a time of a day, and its temperatures
    private fun item(date: String, hour: String, min: Double, max: Double, main: String) =
        """{ "dt": 0, "dt_txt": "$date $hour:00:00", "main": { "temp_min": $min, "temp_max": $max }, "weather": [ { "main": "$main" } ] }"""

    @Test
    fun groupsTheForecastByDay() {
        // 6 different days: we keep 5. The first day has three items
        val items = listOf(
            item("2026-12-01", "09", 4.0, 6.0, "Clouds"),
            item("2026-12-01", "12", 5.0, 9.4, "Rain"),
            item("2026-12-01", "15", 3.2, 7.0, "Clouds"),
            item("2026-12-02", "12", 1.0, 2.0, "Snow"),
            item("2026-12-03", "12", 1.0, 2.0, "Clear"),
            item("2026-12-04", "12", 1.0, 2.0, "Clear"),
            item("2026-12-05", "12", 1.0, 2.0, "Clear"),
            item("2026-12-06", "12", 1.0, 2.0, "Clear"),
        )
        val days = forecastFromJson("""{ "list": [ ${items.joinToString(",")} ] }""")
        assertEquals(5, days.size)
        assertEquals("Rain", days[0].condition) // the condition at midday
        assertEquals(9, days[0].max)            // the highest max of the day: 9.4
        assertEquals(3, days[0].min)            // the lowest min of the day: 3.2
        assertEquals("Snow", days[1].condition)
    }

    @Test
    fun convertsToFahrenheitOnlyToShow() {
        assertEquals("12°", formatTemp(12, celsius = true))
        assertEquals("54°", formatTemp(12, celsius = false)) // 12 × 9 / 5 + 32 = 53.6
    }
}

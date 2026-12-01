package com.example.weather

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

// LAB 10: a UI test. It runs ON a phone or an emulator: Compose really draws the card, and the test
// looks for texts and taps like a user would. ./gradlew connectedAndroidTest, or the green arrow.
// Flutter: testWidgets with find.text and tester.tap.
class WeatherCardTest {

    // the rule gives the test an empty screen to draw on
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun showsFahrenheitAndTellsTheParentAboutTheHeart() {
        var tapped = false
        compose.setContent {
            WeatherCard(
                city = "London", condition = "Rain", temp = 12, description = "Light rain",
                humidity = 80, windKmh = 15, saved = false, onToggleSave = { tapped = true },
                celsius = false, kmh = true,
            )
        }
        compose.onNodeWithText("54°").assertExists()       // 12 °C, shown in °F
        compose.onNodeWithText("15 km/h").assertExists()
        compose.onNodeWithContentDescription("Save").performClick() // the empty heart (on an English phone)
        assertTrue(tapped) // the card doesn't change saved: it calls its parent
    }
}

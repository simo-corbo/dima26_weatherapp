package com.example.weather

import android.app.Application
import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

// LAB 10: the memory of the app, on the phone's disk. The ViewModel lives in RAM: when the system
// closes the app, it's gone. What we write in the DataStore is still there at the next start.
// A DataStore of preferences: a small dictionary saved in a file, key -> value. The library chooses
// the file and writes it away from the main thread. One for the whole app: "by" creates it the first time.
private val Context.dataStore by preferencesDataStore(name = "weather_app")

// the keys: a name and the type of the value
private val SAVED = stringSetPreferencesKey("saved")
private val CELSIUS = booleanPreferencesKey("celsius")
private val KMH = booleanPreferencesKey("kmh")
private val REMINDER = booleanPreferencesKey("reminder")
private val MY_LOCATION = booleanPreferencesKey("my_location")
private val THEME = stringPreferencesKey("theme")

// The state that several SCREENS read: the chosen city, the saved cities, the units.
// Home, the picker, the city screen and Settings are separate screens: none of them is the parent
// of the others. So the state lives above all of them, in one ViewModel that WeatherApp creates
// (MainActivity.kt) and hands to every screen.
// A ViewModel also survives a rotation: Android rebuilds the activity, the ViewModel stays.
// Flutter: the providers of Riverpod.
// LAB 10: AndroidViewModel: a ViewModel that gets the Application, the context it needs for the disk.
// (A @Preview can't create one: that's why Home's preview is gone.)
class WeatherViewModel(application: Application) : AndroidViewModel(application) {
    // mutableStateOf: a value Compose watches. When it changes, every composable that read it
    // is drawn again. "by" lets us write city instead of city.value.
    var city by mutableStateOf<String?>(null)     // the city shown on Home. LAB 10: null = not chosen yet
    var saved by mutableStateOf(listOf<String>()) // the cities with the heart
        private set                                // only this class changes it: the screens call toggleSaved
    var celsius by mutableStateOf(true)            // true = °C, false = °F
    var kmh by mutableStateOf(true)                // true = km/h, false = mph
    var reminder by mutableStateOf(false)          // LAB 10: a notification every morning at 8:00
    var myLocation by mutableStateOf(false)        // LAB 10: no city chosen: Home shows the weather where the phone is
    var theme by mutableStateOf("system")          // LAB 10: "system" (follow the phone), "light" or "dark"

    // LAB 10: when the ViewModel is created (init), start a coroutine that lives as long as the ViewModel.
    init {
        val store = application.dataStore
        viewModelScope.launch {
            // 1. read what we saved last time. data is a stream of values: first() waits for the current one.
            // ?: : a value never saved gets its default
            val stored = store.data.first()
            saved = stored[SAVED]?.toList() ?: listOf()
            celsius = stored[CELSIUS] ?: true
            kmh = stored[KMH] ?: true
            reminder = stored[REMINDER] ?: false
            myLocation = stored[MY_LOCATION] ?: false
            theme = stored[THEME] ?: "system"
            // 2. from now on, watch the values: every time one of them changes, write them all.
            // Only AFTER reading: otherwise we would overwrite the saved values with the defaults.
            snapshotFlow { listOf(saved, celsius, kmh, reminder, myLocation, theme) }.collect {
                store.edit { disk ->
                    disk[SAVED] = saved.toSet()
                    disk[CELSIUS] = celsius
                    disk[KMH] = kmh
                    disk[REMINDER] = reminder
                    disk[MY_LOCATION] = myLocation
                    disk[THEME] = theme
                }
            }
        }
    }

    // the heart: if the city was saved, remove it; if not, add it.
    // A Kotlin List can't be changed: minus and plus give back a NEW list, and Compose sees the change.
    fun toggleSaved(c: String) {
        saved = if (c in saved) saved - c else saved + c
    }
}

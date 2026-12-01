package com.example.weather

import android.Manifest
import android.app.LocaleManager
import android.os.Build
import android.os.LocaleList
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp

// Settings. The units are shared (Home and the city screen show them): they live in the ViewModel.
// Flutter: SettingsScreen with SwitchListTile rows inside a GlassCard.
// LAB 10: four more rows. The theme and the language: three choices each. The daily reminder
// and my location: each one needs a permission.
@Composable
fun SettingsScreen(weather: WeatherViewModel, onBack: () -> Unit) {
    val context = LocalContext.current

    // LAB 10: the reminder is more than a value: the phone must schedule the work, and the user may say no.
    fun reminderOn() {
        turnOnReminder(context)
        weather.reminder = true
    }

    // LAB 10: a launcher that shows the system's pop-up "Allow Weather to...?". The answer arrives LATER,
    // in the lambda: granted is true if the user said yes. The system asks only until the user decides.
    val askNotifications = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) {
            reminderOn()
        } else {
            Toast.makeText(context, R.string.notifications_denied, Toast.LENGTH_LONG).show() // the switch stays off
        }
    }
    val askLocation = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        weather.myLocation = granted
        if (!granted) Toast.makeText(context, R.string.location_denied, Toast.LENGTH_LONG).show()
    }

    SubScreen(title = stringResource(R.string.settings), onBack = onBack) {
        // on a wide screen the rows stay at most 600 wide, in the middle: the label stays close to its switch
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
            GlassCard(
                modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth(),
                padding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
            ) {
                Column {
                    // the switch shows the value in the ViewModel, and writes the new one there
                    SwitchRow(stringResource(R.string.temperature_celsius), checked = weather.celsius, onCheckedChange = { weather.celsius = it })
                    SwitchRow(stringResource(R.string.wind_kmh), checked = weather.kmh, onCheckedChange = { weather.kmh = it })
                    // LAB 10: the theme: a value in the ViewModel, saved with the others. WeatherApp turns it into dark
                    ChoiceRow(
                        stringResource(R.string.theme),
                        selected = weather.theme,
                        options = listOf("system" to stringResource(R.string.system), "light" to stringResource(R.string.light), "dark" to stringResource(R.string.dark)),
                        onSelect = { weather.theme = it },
                    )
                    // LAB 10: the language. Since Android 13 (API 33) the phone keeps a language for each app
                    // (the list comes from locales_config.xml). We write there: the system saves the choice and
                    // rebuilds the activity in the new language, as after a rotation. On older phones: no row.
                    // [0]?.language: the first language, without the country ("en-US" -> "en"); none: "" = follow the phone.
                    // The names of the languages stay in their own language.
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        val locales = context.getSystemService(LocaleManager::class.java)
                        ChoiceRow(
                            stringResource(R.string.language),
                            selected = locales.applicationLocales[0]?.language ?: "",
                            options = listOf("" to stringResource(R.string.system), "en" to "English", "it" to "Italiano"),
                            onSelect = { locales.applicationLocales = LocaleList.forLanguageTags(it) },
                        )
                    }
                    // LAB 10: on: ask for the permission first. Android 13 (API 33) introduced it:
                    // older phones have no pop-up, the notifications are allowed
                    SwitchRow(stringResource(R.string.daily_reminder), checked = weather.reminder, onCheckedChange = { on ->
                        if (!on) {
                            turnOffReminder(context)
                            weather.reminder = false
                        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            askNotifications.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            reminderOn()
                        }
                    })
                    // LAB 10: on: ask for the location. The position itself is read on Home (Location.kt)
                    SwitchRow(stringResource(R.string.use_my_location), checked = weather.myLocation, onCheckedChange = { on ->
                        if (on) askLocation.launch(Manifest.permission.ACCESS_COARSE_LOCATION) else weather.myLocation = false
                    })
                }
            }
        }
    }
}

// one row: the label on the left, the switch on the right. Flutter: SwitchListTile
@Composable
private fun SwitchRow(title: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(title, style = AppText.CityName)
        // Switch: Material's toggle. checked shows it, onCheckedChange asks to change it
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedTrackColor = AppColors.White80,
                checkedThumbColor = AppColors.SkyMid,
                uncheckedTrackColor = AppColors.ChipFill,
                uncheckedThumbColor = AppColors.Ink,
                uncheckedBorderColor = AppColors.GlassStroke,
            ),
        )
    }
}

// LAB 10: one row with a few choices: the label, then one pill per option. The chosen one is filled.
// options: pairs (value, label): the value is what we keep, the label is what the user reads.
@Composable
private fun ChoiceRow(title: String, selected: String, options: List<Pair<String, String>>, onSelect: (String) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(title, style = AppText.CityName)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            for ((value, label) in options) {
                val on = value == selected
                GlassCard(
                    radius = 14.dp,
                    fill = if (on) AppColors.White80 else AppColors.ChipFill,
                    padding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    onClick = { onSelect(value) },
                ) {
                    Text(label, style = AppText.ChipValue, color = if (on) AppColors.SkyBottom else AppColors.Ink)
                }
            }
        }
    }
}

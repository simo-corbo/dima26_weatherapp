# Labs 9 and 10 — the weather app in Kotlin (Android, Jetpack Compose)

This is the `kotlin` branch of the course repository. The Flutter app (Labs 1–5) is on `main`, the
React Native app (Labs 6–8) on `react-native`; this branch holds only the native Android version,
with its own history.

Lab 9 rebuilds, in Kotlin with Jetpack Compose, everything the app does without the outside world:
the Home screen (city, big icon, temperature, two chips), the tabs, the hearts, the city picker
(a list, or type a city), Settings (°C/°F, km/h/mph), a screen for each saved city, two panes
on a wide screen, a night sky when the phone is in dark mode, and English or Italian texts.

Lab 10 brings in the outside world: the real weather and a 5-day forecast from OpenWeather, the hearts
and the settings saved on the disk (DataStore), a theme and a language chosen in Settings (or left to the
phone), the weather where the phone is, a daily reminder at 8:00 (a notification), and tests.

## What you need

- **Android Studio** (https://developer.android.com/studio). It brings everything else: the Android
  SDK, Gradle, a Java runtime and the emulator.
- An **emulator** (Android Studio → Device Manager → a Pixel phone) or your own **Android phone**
  with *USB debugging* on (Settings → About phone → tap *Build number* 7 times → Developer options).
- The app runs only on Android: there is no iOS version of this branch.

## Run it

```bash
git clone -b kotlin --single-branch https://github.com/simo-corbo/dima26_weatherapp.git weather_kotlin
```

1. Android Studio → **Open** → choose the `weather_kotlin` folder (the one with `settings.gradle.kts`).
2. Wait for the **Gradle sync** at the bottom: the first time it downloads Gradle and the libraries
   (a few minutes). If Android Studio asks to install a missing SDK platform (Android 37), accept.
3. **The OpenWeather key** (Lab 10): open `local.properties` (in the project folder, next to
   `settings.gradle.kts`) and add one line, with your free key from https://openweathermap.org/api:
   ```
   openweather.key=your_key_here
   ```
   `local.properties` is never committed, so the key never reaches GitHub. Without it the app shows
   "No API key". After changing it, Run again: the key is copied into the app when it is built.
4. Pick a device in the toolbar and press **Run ▶** (Ctrl+R / ⌃R). Android Studio builds the APK,
   installs it on the device and starts it.

From a terminal the same build is `./gradlew assembleDebug` (the APK lands in
`app/build/outputs/apk/debug/`), and `./gradlew installDebug` installs it on the running device.

**The tests** (Lab 10): `./gradlew test` runs the unit tests on the computer (`app/src/test`);
`./gradlew connectedAndroidTest` runs the UI test on the running emulator (`app/src/androidTest`).
In Android Studio: the green arrow next to a test.

**Edit and see it change:** with *Live Edit* (Settings → Editor → Live Edit), changes to a composable
reach the running app without Run. Bigger changes (a new parameter, a new file) need Run again. Each `@Preview` function
is also drawn in the editor: open a file and choose **Split** in the top right corner.

## The files

| File | What it holds | In Flutter | In React Native |
|---|---|---|---|
| `app/src/main/AndroidManifest.xml` | the app's name, icon, and its activity (the one the icon opens) | `AndroidManifest.xml` | `app.json` |
| `app/build.gradle.kts` | how to build the app: SDK versions, libraries | `pubspec.yaml` | `package.json` |
| `gradle/libs.versions.toml` | the versions of every library, in one place | `pubspec.yaml` | `package.json` |
| `MainActivity.kt` | the activity, and `WeatherApp`: the shared state and the routes | `main()` + `MaterialApp` | `_layout.tsx` |
| `WeatherViewModel.kt` | the state shared by the screens: city, saved cities, units | Riverpod providers | `state.tsx` |
| `HomeScreen.kt` | the first screen: tabs, card, saved list, two panes when wide | `HomeScreen` | `index.tsx` |
| `PickerScreen.kt`, `SettingsScreen.kt`, `CityScreen.kt` | the three screens pushed on top | the pushed screens | `picker.tsx`, `settings.tsx`, `city/[name].tsx` |
| `Components.kt` | the pieces: GlassCard, InfoChip, WeatherCard, lists, bars | the widgets | `components.tsx` |
| `DesignTokens.kt` | colours, gradient, text styles of the design contract | `design_tokens.dart` | `designTokens.ts` |
| `Weather.kt` (Lab 10) | the requests to OpenWeather, and reading their JSON | `weather_api.dart` | `weather.ts` |
| `Location.kt` (Lab 10) | where the phone is | `location.dart` | `location.ts` |
| `Notifications.kt` (Lab 10) | the daily reminder: the work at 8:00 and the notification | `notifications.dart` | `notifications.ts` |

The Kotlin files are in `app/src/main/java/com/example/weather/` (the folder follows the package name).
`res/` holds what isn't code: every text (`values/strings.xml`, in Italian `values-it/strings.xml`),
the icon (`mipmap-*`), the window theme and its night colour (`values-night/`).

**Try the other language and dark mode:** in the app, Settings → Theme and Language (the language row
needs Android 13+). With *System*, the app follows the phone: set the phone to Italian, or turn on dark
mode in the phone's display settings.

**Try the outside world on the emulator:**
- *Location:* the emulator's ⋯ (Extended controls) → Location → choose a place → **Set location**. Then
  Settings → Use my location. Home shows the weather there until you pick a city (restart the app to go back).
- *Offline:* turn off Wi-Fi and mobile data in the quick settings, then pick a city.
- *The reminder:* turning it on shows a confirmation at once; the daily one arrives at about 8:00
  (Android may move it by a few minutes to save battery).

## If it doesn't work

- **"SDK location not found":** open the project from Android Studio once: it writes `local.properties`
  with the path of your SDK (that file is personal and is not committed).
- **"Minimum supported Gradle version" / plugin errors after updating Android Studio:** let Android
  Studio's *AGP Upgrade Assistant* update the project, or ask before changing versions: the libraries
  are pinned to work with Android 37.
- **"The phone can’t find where it is":** the emulator has no position yet. Set one in Extended controls →
  Location (see above), then open the app again.
- **The emulator is slow or black:** Device Manager → the device's menu → *Cold Boot Now*.

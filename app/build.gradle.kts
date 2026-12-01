// The build file of the app module: how to build the APK, and which libraries it uses.
import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose) // turns @Composable functions into UI code
}

android {
    namespace = "com.example.weather"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.weather" // the app's unique name on the phone and on the Play Store
        minSdk = 24                           // the oldest Android it runs on (7.0)
        targetSdk = 37                        // the Android it was tested on
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        // Lab 10: the OpenWeather key is NOT in the code: it is in local.properties, a file that is never
        // committed (see .gitignore). Here Gradle reads it and writes it into BuildConfig.OPENWEATHER_KEY,
        // a constant the code can read.
        val local = Properties()
        val localFile = rootProject.file("local.properties")
        if (localFile.exists()) local.load(localFile.inputStream())
        buildConfigField("String", "OPENWEATHER_KEY", "\"${local.getProperty("openweather.key", "")}\"")
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
        buildConfig = true // Lab 10: generate the BuildConfig class, with the key
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    // the BOM (bill of materials) picks one version for all the Compose libraries below
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    // Lab 9: the Material icons (settings, search, water drop...), the same set as Flutter's Icons
    implementation(libs.androidx.compose.material.icons.extended)
    // Lab 9: moving between screens
    implementation(libs.androidx.navigation.compose)
    // Lab 9: viewModel(), to create the state shared by the screens
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    // Lab 10: saving small values on the disk
    implementation(libs.androidx.datastore.preferences)
    // Lab 10: work the phone runs later, even with the app closed: the daily reminder
    implementation(libs.androidx.work.runtime.ktx)
    // Lab 10: where the phone is (Google Play services), and await() to wait for it in a coroutine
    implementation(libs.play.services.location)
    implementation(libs.kotlinx.coroutines.play.services)
    debugImplementation(libs.androidx.compose.ui.tooling)

    // Lab 10: the tests. testImplementation: tests that run on the computer (src/test)
    testImplementation(libs.junit)
    testImplementation(libs.json) // on the computer Android's org.json is missing: the same library, from Maven
    // androidTestImplementation: tests that run on a phone or an emulator (src/androidTest)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core) // a recent one: the Compose tests' own is too old for Android 16+
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}

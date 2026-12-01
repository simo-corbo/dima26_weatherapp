package com.example.weather

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import androidx.core.content.ContextCompat
import androidx.core.location.LocationManagerCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.tasks.await

// LAB 10: where the phone is, roughly (about 1 km: enough for the weather).
// Three things must be true:
// 1. location is on in the phone's settings;
// 2. the user allowed OUR app to use it (asked in Settings, when "Use my location" is turned on);
// 3. the phone finds the position.
// Each can fail, and each failure gets a sentence the user understands.
// context: the app's door to the system (its services, its permissions). A composable gets it from LocalContext.
suspend fun currentPosition(context: Context): Location {
    val manager = context.getSystemService(LocationManager::class.java)
    if (!LocationManagerCompat.isLocationEnabled(manager)) throw AppError(R.string.location_off)
    // the user may have taken the permission back in the phone's settings
    if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION)
        != PackageManager.PERMISSION_GRANTED
    ) {
        throw AppError(R.string.location_denied)
    }
    // the fused location provider (Google Play services) mixes Wi-Fi, cell towers and GPS.
    // getCurrentLocation answers later (a Task): await() waits for it inside our coroutine
    val client = LocationServices.getFusedLocationProviderClient(context)
    return client.getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, null).await()
        ?: throw AppError(R.string.no_position) // null: the phone couldn't find where it is
}

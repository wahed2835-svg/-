package com.example.util

import android.annotation.SuppressLint
import android.content.Context
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import android.os.Build
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.util.Locale
import java.util.TimeZone
import kotlin.coroutines.resume

data class ResolvedLocation(
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val timezoneOffsetHours: Double
)

object LocationHelper {

    @SuppressLint("MissingPermission")
    suspend fun fetchBestLocation(context: Context): ResolvedLocation? = withContext(Dispatchers.IO) {
        val manager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        val providers = listOf(
            LocationManager.GPS_PROVIDER,
            LocationManager.NETWORK_PROVIDER,
            LocationManager.PASSIVE_PROVIDER
        )

        var best: Location? = null
        for (provider in providers) {
            try {
                if (!manager.isProviderEnabled(provider)) continue
                val loc = manager.getLastKnownLocation(provider) ?: continue
                if (best == null || loc.accuracy < best.accuracy) {
                    best = loc
                }
            } catch (_: SecurityException) {
                return@withContext null
            } catch (_: Exception) {
                // Skip unavailable provider
            }
        }

        val location = best ?: return@withContext null
        val tzOffsetHours = TimeZone.getDefault().getOffset(System.currentTimeMillis()) / 3_600_000.0
        val cityName = resolveCityName(context, location.latitude, location.longitude)
            ?: String.format(Locale.US, "موقعي (%.2f, %.2f)", location.latitude, location.longitude)

        ResolvedLocation(
            name = cityName,
            latitude = location.latitude,
            longitude = location.longitude,
            timezoneOffsetHours = tzOffsetHours
        )
    }

    private suspend fun resolveCityName(context: Context, lat: Double, lon: Double): String? {
        if (!Geocoder.isPresent()) return null
        val geocoder = Geocoder(context, Locale("ar"))
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                suspendCancellableCoroutine { cont ->
                    geocoder.getFromLocation(lat, lon, 1) { addresses ->
                        val first = addresses.firstOrNull()
                        val name = first?.locality ?: first?.subAdminArea ?: first?.adminArea
                        cont.resume(name)
                    }
                }
            } else {
                @Suppress("DEPRECATION")
                val addresses = geocoder.getFromLocation(lat, lon, 1)
                val first = addresses?.firstOrNull()
                first?.locality ?: first?.subAdminArea ?: first?.adminArea
            }
        } catch (_: Exception) {
            null
        }
    }
}

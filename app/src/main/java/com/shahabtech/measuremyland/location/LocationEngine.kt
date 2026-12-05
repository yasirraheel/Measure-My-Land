package com.shahabtech.measuremyland.location

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.GnssStatus
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Looper
import androidx.core.content.ContextCompat
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** One live GPS fix as the UI needs it. */
data class GpsFix(
    val lat: Double,
    val lng: Double,
    val accuracyMeters: Float,
    val timeMs: Long
)

/** The result of one waypoint capture: several seconds of fixes averaged into one point. */
data class AveragedFix(
    val lat: Double,
    val lng: Double,
    val accuracyMeters: Float,
    val satellites: Int,
    val samplesUsed: Int
)

/**
 * Wraps LocationManager (GPS provider) and GnssStatus.
 * Exposes the live fix and the satellites-in-use count as StateFlows so the
 * Home strip and the Measure screen read the same values. Fully offline:
 * no fused provider, no Play Services location, no network.
 */
class LocationEngine(private val context: Context) {

    private val locationManager: LocationManager? =
        context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager

    private val _fix = MutableStateFlow<GpsFix?>(null)
    val fix: StateFlow<GpsFix?> = _fix.asStateFlow()

    private val _satellitesInUse = MutableStateFlow(0)
    val satellitesInUse: StateFlow<Int> = _satellitesInUse.asStateFlow()

    private val _running = MutableStateFlow(false)
    val running: StateFlow<Boolean> = _running.asStateFlow()

    /** Raw samples collected during an active capture window. */
    private val captureSamples = mutableListOf<GpsFix>()

    private val listener = LocationListener { location ->
        val f = GpsFix(
            lat = location.latitude,
            lng = location.longitude,
            accuracyMeters = if (location.hasAccuracy()) location.accuracy else Float.MAX_VALUE,
            timeMs = location.time
        )
        _fix.value = f
        synchronized(captureSamples) { captureSamples.add(f) }
    }

    private val gnssCallback = object : GnssStatus.Callback() {
        override fun onSatelliteStatusChanged(status: GnssStatus) {
            var used = 0
            for (i in 0 until status.satelliteCount) {
                if (status.usedInFix(i)) used++
            }
            _satellitesInUse.value = used
        }
    }

    fun hasPermission(): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED

    fun isGpsEnabled(): Boolean =
        locationManager?.isProviderEnabled(LocationManager.GPS_PROVIDER) == true

    @SuppressLint("MissingPermission")
    fun start() {
        val lm = locationManager ?: return
        if (!hasPermission() || _running.value) return
        runCatching {
            lm.requestLocationUpdates(
                LocationManager.GPS_PROVIDER,
                500L,
                0f,
                listener,
                Looper.getMainLooper()
            )
            lm.registerGnssStatusCallback(gnssCallback, null)
            lm.getLastKnownLocation(LocationManager.GPS_PROVIDER)?.let { last ->
                _fix.value = GpsFix(
                    lat = last.latitude,
                    lng = last.longitude,
                    accuracyMeters = if (last.hasAccuracy()) last.accuracy else Float.MAX_VALUE,
                    timeMs = last.time
                )
            }
            _running.value = true
        }
    }

    fun stop() {
        val lm = locationManager ?: return
        runCatching {
            lm.removeUpdates(listener)
            lm.unregisterGnssStatusCallback(gnssCallback)
        }
        _running.value = false
    }

    /** Begin collecting samples for a waypoint capture. Call [finishCapture] after the window. */
    fun beginCapture() {
        synchronized(captureSamples) { captureSamples.clear() }
    }

    /**
     * Average the samples collected since [beginCapture].
     * Outlier filter: samples whose accuracy is worse than twice the best
     * sample's accuracy are dropped, then the rest are averaged with
     * 1/accuracy^2 weights, so clean fixes count more than noisy ones.
     * Falls back to the current live fix when no samples arrived.
     */
    fun finishCapture(): AveragedFix? {
        val samples = synchronized(captureSamples) { captureSamples.toList() }
        val usable = samples.filter { it.accuracyMeters in 0.1f..1000f }
        if (usable.isEmpty()) {
            val live = _fix.value ?: return null
            if (live.accuracyMeters == Float.MAX_VALUE) return null
            return AveragedFix(live.lat, live.lng, live.accuracyMeters, _satellitesInUse.value, 1)
        }
        val best = usable.minOf { it.accuracyMeters }
        val kept = usable.filter { it.accuracyMeters <= best * 2f }
        var wSum = 0.0
        var latSum = 0.0
        var lngSum = 0.0
        var accSum = 0.0
        for (s in kept) {
            val w = 1.0 / (s.accuracyMeters.toDouble() * s.accuracyMeters.toDouble())
            wSum += w
            latSum += s.lat * w
            lngSum += s.lng * w
            accSum += s.accuracyMeters
        }
        if (wSum == 0.0) return null
        return AveragedFix(
            lat = latSum / wSum,
            lng = lngSum / wSum,
            accuracyMeters = (accSum / kept.size).toFloat(),
            satellites = _satellitesInUse.value,
            samplesUsed = kept.size
        )
    }

    /** Spread of the current capture samples in meters, for a "hold still" quality hint. */
    fun captureSpreadMeters(): Double {
        val samples = synchronized(captureSamples) { captureSamples.toList() }
        if (samples.size < 2) return 0.0
        val meanLat = samples.map { it.lat }.average()
        val meanLng = samples.map { it.lng }.average()
        var maxD = 0.0
        val results = FloatArray(1)
        for (s in samples) {
            Location.distanceBetween(meanLat, meanLng, s.lat, s.lng, results)
            if (results[0] > maxD) maxD = results[0].toDouble()
        }
        return maxD
    }
}

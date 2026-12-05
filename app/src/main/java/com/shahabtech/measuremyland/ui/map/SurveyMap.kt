package com.shahabtech.measuremyland.ui.map

import android.content.Context
import android.content.pm.PackageManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.shahabtech.measuremyland.data.PointEntity

/** App-owned coordinate, so the Measure screen never depends on a map SDK type. */
data class MapPoint(val lat: Double, val lng: Double)

private const val MAPS_KEY_METADATA = "com.google.android.geo.API_KEY"
private const val MAPS_KEY_PLACEHOLDER = "YOUR_GOOGLE_MAPS_API_KEY"

/**
 * True when a real Google Maps API key was pasted into the manifest.
 *
 * The key is OPTIONAL. With one, the Measure screen uses Google satellite
 * imagery; without one it falls back to the built-in keyless satellite map
 * (osmdroid with Esri World Imagery tiles, no key needed). Everything else
 * in the app works identically either way.
 */
fun hasGoogleMapsKey(context: Context): Boolean {
    val value = runCatching {
        val info = context.packageManager.getApplicationInfo(
            context.packageName,
            PackageManager.GET_META_DATA
        )
        info.metaData?.getString(MAPS_KEY_METADATA)
    }.getOrNull()
    return !value.isNullOrBlank() && value != MAPS_KEY_PLACEHOLDER
}

/**
 * The one map composable the Measure screen uses. Both implementations feed
 * the same callbacks, so the point data flow (Room writes through the view
 * model) is identical no matter which map is active:
 *
 * - [points] are drawn as numbered, draggable markers joined by a polyline,
 *   with a translucent polygon once there are 3 or more.
 * - Dragging a marker ends in [onPointMoved] with the corrected coordinate.
 * - A long-press anywhere calls [onLongPress] (manual point).
 * - [currentFix] is shown as the live position, and the camera moves to the
 *   first fix.
 */
@Composable
fun SurveyMap(
    points: List<PointEntity>,
    currentFix: MapPoint?,
    hasLocationPermission: Boolean,
    onPointMoved: (point: PointEntity, lat: Double, lng: Double) -> Unit,
    onLongPress: (lat: Double, lng: Double) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val useGoogle = remember(context) { hasGoogleMapsKey(context) }
    if (useGoogle) {
        GoogleSurveyMap(
            points = points,
            currentFix = currentFix,
            hasLocationPermission = hasLocationPermission,
            onPointMoved = onPointMoved,
            onLongPress = onLongPress,
            modifier = modifier
        )
    } else {
        OsmSurveyMap(
            points = points,
            currentFix = currentFix,
            onPointMoved = onPointMoved,
            onLongPress = onLongPress,
            modifier = modifier
        )
    }
}

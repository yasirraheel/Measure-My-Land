package com.shahabtech.measuremyland.ui.map

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.DragState
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapType
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.Polygon
import com.google.maps.android.compose.Polyline
import com.google.maps.android.compose.rememberCameraPositionState
import com.google.maps.android.compose.rememberMarkerState
import com.shahabtech.measuremyland.data.PointEntity
import com.shahabtech.measuremyland.theme.AppTheme
import kotlinx.coroutines.flow.filter

/**
 * Google Maps satellite implementation of [SurveyMap], used when a real
 * Google Maps API key is present in the manifest.
 */
@Composable
internal fun GoogleSurveyMap(
    points: List<PointEntity>,
    currentFix: MapPoint?,
    hasLocationPermission: Boolean,
    onPointMoved: (point: PointEntity, lat: Double, lng: Double) -> Unit,
    onLongPress: (lat: Double, lng: Double) -> Unit,
    modifier: Modifier = Modifier
) {
    val c = AppTheme.colors
    val cameraState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(LatLng(29.3956, 71.6836), 6f) // Bahawalpur, until the first fix
    }
    var centeredOnFix by remember { mutableStateOf(false) }
    LaunchedEffect(currentFix) {
        val f = currentFix
        if (f != null && !centeredOnFix) {
            centeredOnFix = true
            cameraState.animate(CameraUpdateFactory.newLatLngZoom(LatLng(f.lat, f.lng), 19f))
        }
    }

    GoogleMap(
        modifier = modifier,
        cameraPositionState = cameraState,
        properties = MapProperties(
            mapType = MapType.SATELLITE,
            isMyLocationEnabled = hasLocationPermission
        ),
        uiSettings = MapUiSettings(
            zoomControlsEnabled = false,
            myLocationButtonEnabled = false,
            compassEnabled = true
        ),
        onMapLongClick = { latLng -> onLongPress(latLng.latitude, latLng.longitude) }
    ) {
        val latLngs = points.map { LatLng(it.lat, it.lng) }
        if (latLngs.size >= 2) {
            Polyline(points = latLngs, color = c.gold, width = 6f)
        }
        if (latLngs.size >= 3) {
            Polygon(
                points = latLngs,
                fillColor = c.green.copy(alpha = 0.25f),
                strokeColor = c.green,
                strokeWidth = 4f
            )
        }
        points.forEach { point ->
            GooglePointMarker(point, onPointMoved)
        }
    }
}

/**
 * One recorded corner on the map. Draggable: after the drag ends, the stored
 * coordinate is updated through [onPointMoved], so a point can be nudged onto
 * the exact wall corner visible in the satellite imagery when GPS is a meter
 * or two off.
 */
@Composable
private fun GooglePointMarker(
    point: PointEntity,
    onPointMoved: (point: PointEntity, lat: Double, lng: Double) -> Unit
) {
    val markerState = rememberMarkerState(key = "point-${point.id}", position = LatLng(point.lat, point.lng))
    LaunchedEffect(markerState) {
        snapshotFlow { markerState.dragState }
            .filter { it == DragState.END }
            .collect {
                val pos = markerState.position
                if (pos.latitude != point.lat || pos.longitude != point.lng) {
                    onPointMoved(point, pos.latitude, pos.longitude)
                }
            }
    }
    Marker(
        state = markerState,
        title = "Point ${point.seq}",
        snippet = if (point.source == "MANUAL") "Manual point" else "±%.1f m".format(point.accuracyMeters ?: 0f),
        draggable = true
    )
}

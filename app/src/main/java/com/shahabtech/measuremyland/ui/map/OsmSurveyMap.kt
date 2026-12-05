package com.shahabtech.measuremyland.ui.map

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.drawable.BitmapDrawable
import android.preference.PreferenceManager
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color as ComposeColor
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.shahabtech.measuremyland.data.PointEntity
import com.shahabtech.measuremyland.theme.AppTheme
import org.osmdroid.config.Configuration
import org.osmdroid.events.MapEventsReceiver
import org.osmdroid.tileprovider.tilesource.OnlineTileSourceBase
import org.osmdroid.util.GeoPoint
import org.osmdroid.util.MapTileIndex
import org.osmdroid.views.CustomZoomButtonsController
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.MapEventsOverlay
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polygon
import org.osmdroid.views.overlay.Polyline
import java.io.File

/**
 * Esri World Imagery: free satellite tiles, no API key. Tile URL layout is
 * {base}{zoom}/{y}/{x}. Attribution ("Imagery © Esri, Maxar, Earthstar
 * Geographics") is drawn on the map below, as Esri's terms require.
 */
private val ESRI_WORLD_IMAGERY = object : OnlineTileSourceBase(
    "Esri World Imagery", 0, 19, 256, ".jpg",
    arrayOf("https://server.arcgisonline.com/ArcGIS/rest/services/World_Imagery/MapServer/tile/")
) {
    override fun getTileURLString(pMapTileIndex: Long): String =
        baseUrl + MapTileIndex.getZoom(pMapTileIndex) + "/" +
            MapTileIndex.getY(pMapTileIndex) + "/" + MapTileIndex.getX(pMapTileIndex)
}

private const val ESRI_ATTRIBUTION = "Imagery © Esri, Maxar, Earthstar Geographics"

/**
 * Keyless satellite implementation of [SurveyMap] (osmdroid), used when no
 * Google Maps API key is set. Same interactions as the Google version:
 * numbered draggable point markers, long-press manual points, polyline and
 * translucent polygon, and a live position marker the camera moves to on the
 * first fix.
 */
@Composable
internal fun OsmSurveyMap(
    points: List<PointEntity>,
    currentFix: MapPoint?,
    onPointMoved: (point: PointEntity, lat: Double, lng: Double) -> Unit,
    onLongPress: (lat: Double, lng: Double) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val c = AppTheme.colors
    val greenArgb = c.green.toArgb()
    val goldArgb = c.gold.toArgb()
    val blueArgb = c.blue.toArgb()

    val latestPoints by rememberUpdatedState(points)
    val latestOnPointMoved by rememberUpdatedState(onPointMoved)
    val latestOnLongPress by rememberUpdatedState(onLongPress)

    val polyline = remember {
        Polyline().apply {
            outlinePaint.color = goldArgb
            outlinePaint.strokeWidth = 6f
        }
    }
    val polygon = remember {
        Polygon().apply {
            fillPaint.color = Color.argb(
                64,
                Color.red(greenArgb), Color.green(greenArgb), Color.blue(greenArgb)
            )
            outlinePaint.color = greenArgb
            outlinePaint.strokeWidth = 4f
        }
    }
    val pointMarkers = remember { mutableMapOf<Long, Marker>() }
    var positionMarker by remember { mutableStateOf<Marker?>(null) }
    var centeredOnFix by remember { mutableStateOf(false) }

    val mapView = remember {
        Configuration.getInstance().apply {
            load(context, PreferenceManager.getDefaultSharedPreferences(context))
            userAgentValue = context.packageName
            osmdroidBasePath = File(context.cacheDir, "osmdroid")
            osmdroidTileCache = File(osmdroidBasePath, "tiles")
        }
        MapView(context).apply {
            setTileSource(ESRI_WORLD_IMAGERY)
            setMultiTouchControls(true)
            zoomController.setVisibility(CustomZoomButtonsController.Visibility.NEVER)
            minZoomLevel = 3.0
            maxZoomLevel = 19.0
            isTilesScaledToDpi = true
            controller.setZoom(6.0)
            controller.setCenter(GeoPoint(29.3956, 71.6836)) // Bahawalpur, until the first fix
            // Index 0: long-press receiver, so markers and shapes get touches first.
            overlays.add(MapEventsOverlay(object : MapEventsReceiver {
                override fun singleTapConfirmedHelper(p: GeoPoint?): Boolean = false
                override fun longPressHelper(p: GeoPoint?): Boolean {
                    if (p != null) latestOnLongPress(p.latitude, p.longitude)
                    return true
                }
            }))
            overlays.add(polygon)
            overlays.add(polyline)
        }
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(mapView, lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> mapView.onResume()
                Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            mapView.onDetach()
        }
    }

    // Mirror the recorded points: one numbered draggable marker each, plus the
    // connecting line and the shaded polygon at 3+ points.
    LaunchedEffect(points) {
        val wantedIds = points.map { it.id }.toSet()
        val iterator = pointMarkers.entries.iterator()
        while (iterator.hasNext()) {
            val entry = iterator.next()
            if (entry.key !in wantedIds) {
                mapView.overlays.remove(entry.value)
                iterator.remove()
            }
        }
        for (point in points) {
            val existing = pointMarkers[point.id]
            if (existing == null) {
                val marker = Marker(mapView).apply {
                    position = GeoPoint(point.lat, point.lng)
                    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                    isDraggable = true
                    title = "Point ${point.seq}"
                    snippet = pointSnippet(point)
                    icon = numberedBadgeIcon(context, point.seq, greenArgb)
                    setOnMarkerDragListener(object : Marker.OnMarkerDragListener {
                        override fun onMarkerDrag(marker: Marker) = Unit
                        override fun onMarkerDragStart(marker: Marker) = Unit
                        override fun onMarkerDragEnd(marker: Marker) {
                            val pos = marker.position
                            val current = latestPoints.firstOrNull { it.id == point.id } ?: point
                            if (pos.latitude != current.lat || pos.longitude != current.lng) {
                                latestOnPointMoved(current, pos.latitude, pos.longitude)
                            }
                        }
                    })
                }
                pointMarkers[point.id] = marker
                mapView.overlays.add(marker)
            } else {
                existing.position = GeoPoint(point.lat, point.lng)
                existing.title = "Point ${point.seq}"
                existing.snippet = pointSnippet(point)
                existing.icon = numberedBadgeIcon(context, point.seq, greenArgb)
            }
        }
        val geoPoints = points.map { GeoPoint(it.lat, it.lng) }
        polyline.setPoints(if (geoPoints.size >= 2) geoPoints else emptyList())
        polygon.setPoints(if (geoPoints.size >= 3) geoPoints else emptyList())
        mapView.invalidate()
    }

    // Live position dot; the camera moves to the first fix, like the Google map.
    LaunchedEffect(currentFix) {
        val f = currentFix ?: return@LaunchedEffect
        val pos = GeoPoint(f.lat, f.lng)
        val marker = positionMarker ?: Marker(mapView).apply {
            setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
            isDraggable = false
            title = "You are here"
            icon = positionDotIcon(context, blueArgb)
            mapView.overlays.add(this)
        }.also { positionMarker = it }
        marker.position = pos
        if (!centeredOnFix) {
            centeredOnFix = true
            mapView.controller.animateTo(pos, 18.0, 800L)
        }
        mapView.invalidate()
    }

    Box(modifier) {
        AndroidView(factory = { mapView }, modifier = Modifier.fillMaxSize())
        Text(
            ESRI_ATTRIBUTION,
            fontSize = 10.sp,
            color = ComposeColor.White,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .background(ComposeColor.Black.copy(alpha = 0.45f))
                .padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}

private fun pointSnippet(point: PointEntity): String =
    if (point.source == "MANUAL") "Manual point" else "±%.1f m".format(point.accuracyMeters ?: 0f)

/** A filled circle badge with the point number, drawn once per point/seq. */
private fun numberedBadgeIcon(context: Context, number: Int, fillColor: Int): BitmapDrawable {
    val density = context.resources.displayMetrics.density
    val size = (34 * density).toInt().coerceAtLeast(2)
    val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val center = size / 2f
    val radius = center - density
    canvas.drawCircle(
        center, center, radius,
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = fillColor
            style = Paint.Style.FILL
        }
    )
    canvas.drawCircle(
        center, center, radius - density,
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            style = Paint.Style.STROKE
            strokeWidth = 2f * density
        }
    )
    val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textSize = 15f * density
        textAlign = Paint.Align.CENTER
        typeface = Typeface.DEFAULT_BOLD
    }
    val textY = center - (textPaint.descent() + textPaint.ascent()) / 2f
    canvas.drawText(number.toString(), center, textY, textPaint)
    return BitmapDrawable(context.resources, bitmap)
}

/** A small filled dot for the live GPS position. */
private fun positionDotIcon(context: Context, fillColor: Int): BitmapDrawable {
    val density = context.resources.displayMetrics.density
    val size = (20 * density).toInt().coerceAtLeast(2)
    val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val center = size / 2f
    canvas.drawCircle(
        center, center, center - density,
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            style = Paint.Style.FILL
        }
    )
    canvas.drawCircle(
        center, center, center - 3f * density,
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = fillColor
            style = Paint.Style.FILL
        }
    )
    return BitmapDrawable(context.resources, bitmap)
}

package com.shahabtech.measuremyland.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.shahabtech.measuremyland.data.AppViewModel
import com.shahabtech.measuremyland.theme.AppTheme
import com.shahabtech.measuremyland.ui.components.AppButton
import com.shahabtech.measuremyland.ui.components.AppOutlineButton
import com.shahabtech.measuremyland.ui.components.BtnKind
import com.shahabtech.measuremyland.ui.map.MapPoint
import com.shahabtech.measuremyland.ui.map.SurveyMap
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val CAPTURE_SECONDS = 10

@Composable
fun MeasureScreen(
    vm: AppViewModel,
    surveyId: Long,
    onOpenPoints: () -> Unit,
    onFinish: () -> Unit
) {
    val c = AppTheme.colors
    val context = LocalContext.current
    val points by vm.points(surveyId).collectAsState(initial = emptyList())
    val settings by vm.settings.collectAsState()
    val fix by vm.location.fix.collectAsState()
    val satellites by vm.location.satellitesInUse.collectAsState()
    val scope = rememberCoroutineScope()

    var hasPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasPermission = granted
        if (granted) vm.location.start() else vm.showToast("Location permission is needed to record points.", ok = false)
    }

    LaunchedEffect(Unit) {
        if (hasPermission) vm.location.start()
        else permissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
    }

    var capturing by remember { mutableStateOf(false) }
    var captureLeft by remember { mutableStateOf(CAPTURE_SECONDS) }

    fun startCapture() {
        if (fix == null) {
            vm.showToast("Waiting for a GPS fix. Move to open sky.", ok = false)
            return
        }
        capturing = true
        captureLeft = CAPTURE_SECONDS
        vm.location.beginCapture()
        scope.launch {
            while (captureLeft > 0) {
                delay(1000)
                captureLeft--
            }
            val avg = vm.location.finishCapture()
            capturing = false
            if (avg != null) {
                vm.addGpsPoint(surveyId, avg.lat, avg.lng, avg.accuracyMeters, avg.satellites)
                vm.showToast("Point saved (±%.1f m, %d satellites)".format(avg.accuracyMeters, avg.satellites))
            } else {
                vm.showToast("No GPS samples collected. Try again.", ok = false)
            }
        }
    }

    Column(Modifier.fillMaxSize()) {
        Box(Modifier.fillMaxWidth().weight(1f)) {
            // One map abstraction: Google satellite when a Maps API key is
            // set, the built-in keyless satellite map when it is not. Both
            // feed the same view-model writes.
            SurveyMap(
                points = points,
                currentFix = fix?.let { MapPoint(it.lat, it.lng) },
                hasLocationPermission = hasPermission,
                onPointMoved = { point, lat, lng -> vm.movePoint(point, lat, lng) },
                onLongPress = { lat, lng ->
                    vm.addManualPoint(surveyId, lat, lng)
                    vm.showToast("Manual point added. Drag it to adjust.")
                },
                modifier = Modifier.fillMaxSize()
            )

            // Live accuracy overlay, top of the map.
            Column(
                Modifier.fillMaxWidth().padding(10.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(c.surface.copy(alpha = 0.94f))
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(
                        if (fix != null) "Accuracy ± %.1f m".format(fix!!.accuracyMeters) else "Accuracy: waiting for fix…",
                        fontSize = 14.5.sp, fontWeight = FontWeight.Bold, color = c.ink
                    )
                    Text("Satellites: $satellites", fontSize = 13.sp, color = c.inkSoft)
                }
                val f = fix
                if (f != null && f.accuracyMeters > settings.accuracyThresholdM) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Weaker than your ±%.0f m setting. You can still record, or wait in open sky for a better fix.".format(settings.accuracyThresholdM),
                        fontSize = 12.sp, color = c.magentaDark
                    )
                }
                if (!vm.location.isGpsEnabled()) {
                    Spacer(Modifier.height(4.dp))
                    Text("Phone GPS is off. Turn on Location to record points.", fontSize = 12.sp, color = c.magentaDark)
                }
            }
        }

        Column(Modifier.fillMaxWidth().padding(14.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(
                    "%d point%s recorded".format(points.size, if (points.size == 1) "" else "s"),
                    fontSize = 13.5.sp, color = c.inkSoft, fontWeight = FontWeight.Medium
                )
                Text("Long-press map = manual point", fontSize = 12.sp, color = c.inkSoft)
            }
            Spacer(Modifier.height(8.dp))
            AppButton(
                text = if (capturing) "Recording… hold still (%ds)".format(captureLeft) else "Add Waypoint",
                onClick = { startCapture() },
                modifier = Modifier.fillMaxWidth(),
                kind = BtnKind.Confirm,
                enabled = !capturing && hasPermission,
                loading = capturing
            )
            Spacer(Modifier.height(10.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                AppOutlineButton("Points", onOpenPoints, Modifier.weight(1f))
                AppButton(
                    "Finish",
                    onClick = onFinish,
                    modifier = Modifier.weight(1f),
                    kind = BtnKind.Primary,
                    enabled = points.size >= 3
                )
            }
            if (points.size in 1..2) {
                Spacer(Modifier.height(6.dp))
                Text("Record at least 3 points to close the plot.", fontSize = 12.sp, color = c.inkSoft)
            }
        }
    }
}

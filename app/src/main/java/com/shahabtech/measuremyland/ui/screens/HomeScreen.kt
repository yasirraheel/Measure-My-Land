package com.shahabtech.measuremyland.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.shahabtech.measuremyland.data.AppViewModel
import com.shahabtech.measuremyland.data.SurveyEntity
import com.shahabtech.measuremyland.geo.GeoMath
import com.shahabtech.measuremyland.geo.GeoPoint
import com.shahabtech.measuremyland.theme.AppTheme
import com.shahabtech.measuremyland.ui.components.AppButton
import com.shahabtech.measuremyland.ui.components.AppCard
import com.shahabtech.measuremyland.ui.components.AppConfirmDialog
import com.shahabtech.measuremyland.ui.components.AppEmptyState
import com.shahabtech.measuremyland.ui.components.AppOutlineButton
import com.shahabtech.measuremyland.ui.components.BtnKind
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HomeScreen(
    vm: AppViewModel,
    onNewSurvey: (Long) -> Unit,
    onOpenSurvey: (Long, Boolean) -> Unit // (surveyId, hasEnoughPointsForResult)
) {
    val c = AppTheme.colors
    val context = LocalContext.current
    val surveys by vm.surveys.collectAsState()
    val settings by vm.settings.collectAsState()
    val fix by vm.location.fix.collectAsState()
    val satellites by vm.location.satellitesInUse.collectAsState()
    var toDelete by remember { mutableStateOf<SurveyEntity?>(null) }

    LaunchedEffect(Unit) {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED
        ) {
            vm.location.start()
        }
    }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("Measure My Land", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = c.ink)
        Text("Walk the corners of your plot, record each point, get the area.", color = c.inkSoft, fontSize = 13.sp)
        Spacer(Modifier.height(12.dp))

        // Live GPS status strip.
        AppCard {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text("GPS ACCURACY", fontSize = 10.5.sp, color = c.inkSoft, fontWeight = FontWeight.SemiBold)
                    Text(
                        if (fix != null) "± %.1f m".format(fix!!.accuracyMeters) else "Waiting for fix…",
                        fontSize = 16.sp, fontWeight = FontWeight.Bold, color = c.ink
                    )
                }
                Column(horizontalAlignment = androidx.compose.ui.Alignment.End) {
                    Text("SATELLITES IN USE", fontSize = 10.5.sp, color = c.inkSoft, fontWeight = FontWeight.SemiBold)
                    Text(satellites.toString(), fontSize = 16.sp, fontWeight = FontWeight.Bold, color = c.ink)
                }
            }
        }
        Spacer(Modifier.height(12.dp))

        AppButton(
            "New Survey",
            onClick = { vm.createSurvey { id -> onNewSurvey(id) } },
            modifier = Modifier.fillMaxWidth(),
            kind = BtnKind.Confirm
        )
        Spacer(Modifier.height(16.dp))

        Text("Saved Surveys", fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = c.ink)
        Spacer(Modifier.height(8.dp))

        if (surveys.isEmpty()) {
            AppEmptyState(
                Icons.Filled.Place,
                "No surveys yet",
                "Start a new survey and walk the corners of your plot."
            )
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(surveys, key = { it.id }) { survey ->
                    SurveyCard(
                        vm = vm,
                        survey = survey,
                        marlaSqFt = settings.marlaSqFt,
                        onOpen = { enough -> onOpenSurvey(survey.id, enough) },
                        onDelete = { toDelete = survey }
                    )
                }
            }
        }
    }

    AppConfirmDialog(
        show = toDelete != null,
        title = "Delete survey?",
        body = "\"${toDelete?.name ?: ""}\" and all its points will be deleted and cannot be brought back.",
        confirmText = "Delete",
        onConfirm = {
            toDelete?.let { vm.deleteSurvey(it) }
            toDelete = null
        },
        onDismiss = { toDelete = null }
    )
}

@Composable
private fun SurveyCard(
    vm: AppViewModel,
    survey: SurveyEntity,
    marlaSqFt: Double,
    onOpen: (Boolean) -> Unit,
    onDelete: () -> Unit
) {
    val c = AppTheme.colors
    val points by vm.points(survey.id).collectAsState(initial = emptyList())
    val areaSqM = remember(points) {
        GeoMath.polygonAreaSqMeters(points.map { GeoPoint(it.lat, it.lng) })
    }
    val units = remember(areaSqM, marlaSqFt) { GeoMath.areaUnits(areaSqM, marlaSqFt) }
    val dateText = remember(survey.createdAt) {
        SimpleDateFormat("d MMM yyyy, h:mm a", Locale.getDefault()).format(Date(survey.createdAt))
    }
    AppCard(Modifier.clickable { onOpen(points.size >= 3) }) {
        Text(survey.name, fontSize = 15.5.sp, fontWeight = FontWeight.Bold, color = c.ink, maxLines = 1)
        Spacer(Modifier.height(3.dp))
        Text(dateText, fontSize = 12.sp, color = c.inkSoft)
        Spacer(Modifier.height(6.dp))
        Text(
            if (points.size >= 3) "%.2f Marla • %d points".format(units.marla, points.size)
            else "%d points • not finished".format(points.size),
            fontSize = 13.sp, color = c.ink, fontWeight = FontWeight.Medium
        )
        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            AppOutlineButton("Delete", onDelete, kind = BtnKind.Danger)
        }
    }
}

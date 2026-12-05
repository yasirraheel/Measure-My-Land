package com.shahabtech.measuremyland.ui.screens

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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shahabtech.measuremyland.data.AppViewModel
import com.shahabtech.measuremyland.data.PointEntity
import com.shahabtech.measuremyland.theme.AppTheme
import com.shahabtech.measuremyland.ui.components.AppCard
import com.shahabtech.measuremyland.ui.components.AppConfirmDialog
import com.shahabtech.measuremyland.ui.components.AppEmptyState
import com.shahabtech.measuremyland.ui.components.AppOutlineButton
import com.shahabtech.measuremyland.ui.components.BtnKind

@Composable
fun PointsScreen(
    vm: AppViewModel,
    surveyId: Long,
    onReRecord: () -> Unit
) {
    val c = AppTheme.colors
    val points by vm.points(surveyId).collectAsState(initial = emptyList())
    var toDelete by remember { mutableStateOf<PointEntity?>(null) }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("Points", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = c.ink)
        Text(
            "Drag any marker on the Measure map to adjust it on the satellite picture.",
            color = c.inkSoft, fontSize = 13.sp
        )
        Spacer(Modifier.height(12.dp))

        if (points.isEmpty()) {
            AppEmptyState(
                Icons.Filled.Place,
                "No points yet",
                "Record the corners of your plot on the Measure screen."
            )
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(points, key = { it.id }) { point ->
                    PointCard(point = point, onDelete = { toDelete = point })
                }
                item {
                    AppOutlineButton("Re-record on Map", onReRecord, Modifier.fillMaxWidth())
                }
            }
        }
    }

    AppConfirmDialog(
        show = toDelete != null,
        title = "Delete point?",
        body = "Point ${toDelete?.seq ?: ""} will be deleted and cannot be brought back.",
        confirmText = "Delete",
        onConfirm = {
            toDelete?.let { vm.deletePoint(it) }
            toDelete = null
        },
        onDismiss = { toDelete = null }
    )
}

@Composable
private fun PointCard(point: PointEntity, onDelete: () -> Unit) {
    val c = AppTheme.colors
    AppCard {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Point ${point.seq}", fontSize = 15.5.sp, fontWeight = FontWeight.Bold, color = c.ink)
            Text(
                if (point.source == "MANUAL") "Manual" else "GPS",
                fontSize = 12.sp, fontWeight = FontWeight.Bold,
                color = if (point.source == "MANUAL") c.gold else c.greenDark
            )
        }
        Spacer(Modifier.height(4.dp))
        Text("%.6f, %.6f".format(point.lat, point.lng), fontSize = 13.sp, color = c.ink)
        Spacer(Modifier.height(2.dp))
        Text(
            if (point.source == "MANUAL") "Placed by hand on the map"
            else "Accuracy ±%.1f m • %d satellites".format(point.accuracyMeters ?: 0f, point.satellites),
            fontSize = 12.5.sp, color = c.inkSoft
        )
        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            AppOutlineButton("Delete", onDelete, kind = BtnKind.Danger)
        }
    }
}

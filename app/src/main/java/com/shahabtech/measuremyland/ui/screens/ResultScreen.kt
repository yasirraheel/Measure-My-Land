package com.shahabtech.measuremyland.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import com.shahabtech.measuremyland.geo.GeoMath
import com.shahabtech.measuremyland.geo.GeoPoint
import com.shahabtech.measuremyland.theme.AppTheme
import com.shahabtech.measuremyland.ui.components.AppButton
import com.shahabtech.measuremyland.ui.components.AppCard
import com.shahabtech.measuremyland.ui.components.AppEmptyState
import com.shahabtech.measuremyland.ui.components.AppOutlineButton
import com.shahabtech.measuremyland.ui.components.AppTextField
import com.shahabtech.measuremyland.ui.components.BtnKind
import com.shahabtech.measuremyland.ui.components.KpiCard

@Composable
fun ResultScreen(
    vm: AppViewModel,
    surveyId: Long,
    onOpenMeasure: () -> Unit,
    onOpenPoints: () -> Unit
) {
    val c = AppTheme.colors
    val survey by vm.survey(surveyId).collectAsState(initial = null)
    val points by vm.points(surveyId).collectAsState(initial = emptyList())
    val settings by vm.settings.collectAsState()

    Column(
        Modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState())
    ) {
        Text("Result", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = c.ink)
        Spacer(Modifier.height(12.dp))

        if (points.size < 3) {
            AppEmptyState(
                Icons.Filled.Place,
                "Not enough points",
                "A plot needs at least 3 corners. This survey has ${points.size}."
            )
            AppButton("Continue Measuring", onOpenMeasure, Modifier.fillMaxWidth(), kind = BtnKind.Confirm)
            return@Column
        }

        val geoPoints = remember(points) { points.map { GeoPoint(it.lat, it.lng) } }
        val areaSqM = remember(geoPoints) { GeoMath.polygonAreaSqMeters(geoPoints) }
        val perimeterM = remember(geoPoints) { GeoMath.polygonPerimeterMeters(geoPoints) }
        val units = remember(areaSqM, settings.marlaSqFt) { GeoMath.areaUnits(areaSqM, settings.marlaSqFt) }
        val kanalWhole = units.kanal.toInt()
        val marlaRemainder = (units.kanal - kanalWhole) * 20.0

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            KpiCard("Total Area", "%.2f Marla".format(units.marla), Modifier.weight(1f), accent = c.green)
            KpiCard("Kanal + Marla", "%d K, %.1f M".format(kanalWhole, marlaRemainder), Modifier.weight(1f), accent = c.blue)
        }
        Spacer(Modifier.height(12.dp))

        AppCard {
            UnitRow("Marla", "%.2f".format(units.marla))
            UnitRow("Kanal", "%.3f".format(units.kanal))
            UnitRow("Acre", "%.4f".format(units.acre))
            UnitRow("Square Feet", "%,.0f".format(units.sqFt))
            UnitRow("Square Yards (Ghaz)", "%,.1f".format(units.sqYards))
            UnitRow("Hectare", "%.4f".format(units.hectare))
            UnitRow("Square Meters", "%,.1f".format(units.sqMeters))
        }
        Spacer(Modifier.height(12.dp))

        AppCard {
            UnitRow("Perimeter", "%,.1f m".format(perimeterM))
            UnitRow("Perimeter", "%,.0f ft".format(GeoMath.metersToFeet(perimeterM)))
            UnitRow("Points", points.size.toString())
        }
        Spacer(Modifier.height(16.dp))

        val current = survey
        if (current != null) {
            var name by remember(current.id, current.name) { mutableStateOf(current.name) }
            AppTextField(value = name, onChange = { name = it }, label = "Survey name")
            Spacer(Modifier.height(10.dp))
            AppButton(
                "Save",
                onClick = {
                    vm.renameSurvey(current, name)
                    vm.showToast("Survey saved.")
                },
                modifier = Modifier.fillMaxWidth(),
                kind = BtnKind.Confirm
            )
            Spacer(Modifier.height(10.dp))
        }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            AppOutlineButton("Edit Points", onOpenPoints, Modifier.weight(1f))
            AppOutlineButton("Open in Measure", onOpenMeasure, Modifier.weight(1f))
        }
    }
}

@Composable
private fun UnitRow(label: String, value: String) {
    val c = AppTheme.colors
    Row(
        Modifier.fillMaxWidth().padding(vertical = 5.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, fontSize = 13.5.sp, color = c.inkSoft)
        Text(value, fontSize = 14.5.sp, fontWeight = FontWeight.SemiBold, color = c.ink)
    }
}

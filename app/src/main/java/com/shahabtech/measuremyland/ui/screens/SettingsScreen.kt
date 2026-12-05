package com.shahabtech.measuremyland.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shahabtech.measuremyland.R
import com.shahabtech.measuremyland.data.AppViewModel
import com.shahabtech.measuremyland.theme.AppTheme
import com.shahabtech.measuremyland.ui.components.AppCard
import com.shahabtech.measuremyland.ui.components.AppDropdown

@Composable
fun SettingsScreen(vm: AppViewModel) {
    val c = AppTheme.colors
    val settings by vm.settings.collectAsState()

    val marlaOptions = listOf("272.25 sq ft per Marla", "225 sq ft per Marla")
    val marlaValues = listOf(272.25, 225.0)
    val marlaIdx = marlaValues.indexOfFirst { it == settings.marlaSqFt }.coerceAtLeast(0)

    val thresholdOptions = listOf("1 meter", "2 meters", "3 meters", "5 meters")
    val thresholdValues = listOf(1.0, 2.0, 3.0, 5.0)
    val thresholdIdx = thresholdValues.indexOfFirst { it == settings.accuracyThresholdM }.coerceAtLeast(0)

    val themeOptions = listOf(
        stringResource(R.string.theme_system),
        stringResource(R.string.theme_light),
        stringResource(R.string.theme_dark)
    )
    val themeValues = listOf("system", "light", "dark")
    val themeIdx = themeValues.indexOfFirst { it == settings.themeMode }.coerceAtLeast(0)

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("Settings", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = c.ink)
        Spacer(Modifier.height(12.dp))

        AppCard {
            Text("Measurement", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = c.ink)
            Spacer(Modifier.height(10.dp))
            AppDropdown(
                label = "Marla standard",
                value = marlaOptions[marlaIdx],
                options = marlaOptions,
                onSelect = { vm.setMarlaSqFt(marlaValues[it]) }
            )
            Spacer(Modifier.height(6.dp))
            Text(
                "Both standards are used in Pakistan. Results everywhere follow this choice.",
                fontSize = 12.sp, color = c.inkSoft
            )
            Spacer(Modifier.height(14.dp))
            AppDropdown(
                label = "Accuracy warning (Measure screen)",
                value = thresholdOptions[thresholdIdx],
                options = thresholdOptions,
                onSelect = { vm.setAccuracyThresholdM(thresholdValues[it]) }
            )
            Spacer(Modifier.height(6.dp))
            Text(
                "When live GPS accuracy is weaker than this, the Measure screen warns you. Recording is still allowed.",
                fontSize = 12.sp, color = c.inkSoft
            )
        }
        Spacer(Modifier.height(12.dp))

        AppCard {
            Text("Appearance", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = c.ink)
            Spacer(Modifier.height(10.dp))
            AppDropdown(
                label = "Theme",
                value = themeOptions[themeIdx],
                options = themeOptions,
                onSelect = { vm.setThemeMode(themeValues[it]) }
            )
        }
        Spacer(Modifier.height(12.dp))

        AppCard {
            Text("About", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = c.ink)
            Spacer(Modifier.height(6.dp))
            Text("Measure My Land, version 1.0.0", fontSize = 13.sp, color = c.ink)
            Spacer(Modifier.height(4.dp))
            Text(
                "Fully offline. Surveys and points stay on this phone only. Satellite imagery needs a Google Maps API key (see the project README).",
                fontSize = 12.5.sp, color = c.inkSoft
            )
        }
    }
}

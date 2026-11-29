package com.tunepacer.run

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSliderState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.tunepacer.sensors.Gps
import com.tunepacer.sensors.Pedometer
import kotlin.math.roundToInt

private const val MIN_PACE_SECONDS_PER_MILE = 240
private const val MAX_PACE_SECONDS_PER_MILE = 900
private const val PACE_INCREMENT_SECONDS = 5

@Composable
fun DeveloperSettingsPanel() {
    val developerMode by DeveloperMode.enabled.collectAsState()
    if (!developerMode) return

    val cadenceOverrideEnabled by DeveloperMode.cadenceOverrideEnabled.collectAsState()
    val cadenceOverride by DeveloperMode.cadenceOverride.collectAsState()
    val paceOverrideEnabled by DeveloperMode.paceOverrideEnabled.collectAsState()
    val paceOverrideSecondsPerMile by DeveloperMode.paceOverrideSecondsPerMile.collectAsState()

    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        contentColor = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Developer settings", style = MaterialTheme.typography.titleMedium)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
                    .toggleable(
                        value = cadenceOverrideEnabled,
                        role = Role.Checkbox,
                        onValueChange = {
                            DeveloperMode.setCadenceOverrideEnabled(it)
                            Pedometer.setCadenceOverride(if (it) cadenceOverride else 0)
                        }
                    ),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = cadenceOverrideEnabled,
                    onCheckedChange = null
                )
                Text("Override cadence", modifier = Modifier.padding(start = 4.dp))
            }
            if (cadenceOverrideEnabled) {
                val cadenceSliderState = rememberSliderState(
                    value = cadenceOverride.toFloat(),
                    steps = 119,
                    trackRange = 100f..220f
                )
                Text("$cadenceOverride spm")
                Slider(
                    state = cadenceSliderState,
                    onValueChange = {
                        val cadence = it.roundToInt()
                        cadenceSliderState.value = cadence.toFloat()
                        DeveloperMode.setCadenceOverride(cadence)
                        Pedometer.setCadenceOverride(cadence)
                    }
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
                    .toggleable(
                        value = paceOverrideEnabled,
                        role = Role.Checkbox,
                        onValueChange = {
                            DeveloperMode.setPaceOverrideEnabled(it)
                            if (it) Gps.setPaceOverride(paceOverrideSecondsPerMile)
                        }
                    ),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = paceOverrideEnabled,
                    onCheckedChange = null
                )
                Text("Override pace", modifier = Modifier.padding(start = 4.dp))
            }
            if (paceOverrideEnabled) {
                val paceSliderState = rememberSliderState(
                    value = paceOverrideSecondsPerMile.toFloat(),
                    steps = (MAX_PACE_SECONDS_PER_MILE - MIN_PACE_SECONDS_PER_MILE) / PACE_INCREMENT_SECONDS - 1,
                    trackRange = MIN_PACE_SECONDS_PER_MILE.toFloat()..MAX_PACE_SECONDS_PER_MILE.toFloat()
                )
                Text(
                    "%d:%02d /mi".format(
                        paceOverrideSecondsPerMile / 60,
                        paceOverrideSecondsPerMile % 60
                    )
                )
                Slider(
                    state = paceSliderState,
                    onValueChange = {
                        val pace = it.roundToInt() / PACE_INCREMENT_SECONDS * PACE_INCREMENT_SECONDS
                        paceSliderState.value = pace.toFloat()
                        DeveloperMode.setPaceOverrideSecondsPerMile(pace)
                        Gps.setPaceOverride(pace)
                    }
                )
            }
        }
    }
}

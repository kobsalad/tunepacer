package com.tunepacer.run.workout

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.tunepacer.MAX_PLAYBACK_MULTIPLIER
import com.tunepacer.MAX_TARGET_CADENCE
import com.tunepacer.MAX_WORKOUT_NAME_LENGTH
import com.tunepacer.MAX_WORKOUT_SEGMENTS
import com.tunepacer.MAX_WORKOUT_SEGMENT_DISTANCE_METERS
import com.tunepacer.MIN_PLAYBACK_MULTIPLIER
import com.tunepacer.MIN_TARGET_CADENCE
import com.tunepacer.MIN_WORKOUT_SEGMENT_DISTANCE_METERS
import com.tunepacer.db.WorkoutEntity
import com.tunepacer.db.isValidForStorage
import com.tunepacer.ui.components.NumericInput
import com.tunepacer.ui.util.clearFocusOnTap

@Composable
fun WorkoutItem(
    workoutData: WorkoutEntity,
    onStartWorkout: (Workout, syncWithCadence: Boolean) -> Unit = { _, _ -> },
    onUpdateWorkout: (WorkoutEntity) -> Unit = {},
    onDeleteWorkout: () -> Unit = {}
) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    var workoutName by remember(workoutData.id) { mutableStateOf(workoutData.workoutName) }
    // Name before the current edit, restored if the user leaves the name blank
    var nameBeforeEdit by remember(workoutData.id) { mutableStateOf(workoutData.workoutName) }
    var isNameFocused by remember { mutableStateOf(false) }
    var segments by remember(workoutData.id) { mutableStateOf(workoutData.segments) }
    var segmentToDelete by remember(workoutData.id) { mutableStateOf<Int?>(null) }
    var showDeleteWorkoutConfirmation by remember(workoutData.id) { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current
    val context = LocalContext.current

    fun updateWorkout(
        name: String = workoutName,
        updatedSegments: List<WorkoutSegment> = segments
    ) {
        onUpdateWorkout(workoutData.copy(workoutName = name, segments = updatedSegments))
    }

    fun startWorkout(syncWithCadence: Boolean) {
        if (workoutName.isBlank()) {
            Toast.makeText(
                context,
                "Workout name cannot be blank",
                Toast.LENGTH_SHORT
            ).show()
            return
        }
        val workout = workoutData.copy(workoutName = workoutName, segments = segments)
        if (workout.isValidForStorage()) {
            onStartWorkout(Workout(workout.workoutName, workout.segments), syncWithCadence)
        }
    }

    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        Column {
            Surface(
                onClick = { expanded = !expanded },
                color =
                    if (expanded) MaterialTheme.colorScheme.surfaceContainerHigh
                    else MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    if (expanded) {
                        OutlinedTextField(
                            value = workoutName,
                            onValueChange = {
                                workoutName = it.take(MAX_WORKOUT_NAME_LENGTH)
                                // Keep the previous name stored while the field is blank
                                updateWorkout(
                                    name = if (workoutName.isBlank()) nameBeforeEdit else workoutName
                                )
                            },
                            isError = workoutName.isBlank(),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Text,
                                imeAction = ImeAction.Done
                            ),
                            keyboardActions = KeyboardActions(
                                onDone = { focusManager.clearFocus() }
                            ),
                            modifier = Modifier
                                .width(160.dp)
                                .onFocusChanged { focusState ->
                                    val wasFocused = isNameFocused
                                    isNameFocused = focusState.isFocused
                                    if (!wasFocused && focusState.isFocused) {
                                        nameBeforeEdit = workoutName
                                    }
                                    if (wasFocused && !focusState.isFocused) {
                                        if (workoutName.isBlank()) {
                                            workoutName = nameBeforeEdit
                                            updateWorkout(name = workoutName)
                                            Toast.makeText(
                                                context,
                                                "Workout name cannot be blank",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        } else {
                                            workoutName = workoutName.trim()
                                            updateWorkout(name = workoutName)
                                        }
                                    }
                                }
                        )
                    } else {
                        Text(workoutName.ifBlank { nameBeforeEdit })
                    }
                    Text(if (expanded) "▼" else "◀")
                }
            }
            if (expanded) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier
                        .padding(16.dp)
                        .clearFocusOnTap(focusManager)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Surface(
                            onClick = {
                                startWorkout(syncWithCadence = false)
                            },
                            modifier = Modifier.weight(1f),
                            color = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ) {
                            Text(
                                "Start Workout\n(Pace Mode)",
                                style = MaterialTheme.typography.labelLarge,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                        Surface(
                            onClick = {
                                startWorkout(syncWithCadence = true)
                            },
                            modifier = Modifier.weight(1f),
                            color = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ) {
                            Text(
                                "Start Workout\n(Cadence Mode)",
                                style = MaterialTheme.typography.labelLarge,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Spacer(modifier = Modifier.weight(0.5f))
                        Text(
                            "Distance [m]",
                            style = MaterialTheme.typography.labelLarge,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            "Multiplier",
                            style = MaterialTheme.typography.labelLarge,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            "Cadence",
                            style = MaterialTheme.typography.labelLarge,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    segments.forEachIndexed { index, segment ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            if (segments.size > 1) {
                                Surface(
                                    onClick = {
                                        segmentToDelete = index
                                    },
                                    modifier = Modifier
                                        .height(48.dp)
                                        .weight(0.5f),
                                    color = MaterialTheme.colorScheme.secondary,
                                    contentColor = MaterialTheme.colorScheme.onSecondary
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.fillMaxSize()
                                    ) {
                                        Text("x", style = MaterialTheme.typography.labelLarge)
                                    }
                                }
                            } else {
                                Spacer(modifier = Modifier.weight(0.5f))
                            }
                            NumericInput(
                                label = null,
                                value = segment.distance.toString(),
                                defaultValue = "400",
                                isDecimal = true,
                                quantityLabel = "Distance",
                                minValue = MIN_WORKOUT_SEGMENT_DISTANCE_METERS,
                                maxValue = MAX_WORKOUT_SEGMENT_DISTANCE_METERS,
                                modifier = Modifier.weight(1f),
                                onValueChange = { value ->
                                    val updatedSegments = segments.toMutableList().also {
                                        it[index] = segment.copy(distance = value.toFloat())
                                    }
                                    segments = updatedSegments
                                    updateWorkout(updatedSegments = updatedSegments)
                                }
                            )
                            NumericInput(
                                label = null,
                                value = segment.multiplier.toString(),
                                defaultValue = "1.5",
                                isDecimal = true,
                                quantityLabel = "Multiplier",
                                minValue = MIN_PLAYBACK_MULTIPLIER,
                                maxValue = MAX_PLAYBACK_MULTIPLIER,
                                modifier = Modifier.weight(1f),
                                onValueChange = { value ->
                                    val updatedSegments = segments.toMutableList().also {
                                        it[index] = segment.copy(multiplier = value.toFloat())
                                    }
                                    segments = updatedSegments
                                    updateWorkout(updatedSegments = updatedSegments)
                                }
                            )
                            NumericInput(
                                label = null,
                                value = segment.cadence.toString(),
                                defaultValue = "180",
                                quantityLabel = "Cadence",
                                minIntegerValue = MIN_TARGET_CADENCE,
                                maxIntegerValue = MAX_TARGET_CADENCE,
                                modifier = Modifier.weight(1f),
                                onValueChange = { value ->
                                    val updatedSegments = segments.toMutableList().also {
                                        it[index] = segment.copy(cadence = value.toInt())
                                    }
                                    segments = updatedSegments
                                    updateWorkout(updatedSegments = updatedSegments)
                                }
                            )
                        }
                    }
                    if (segments.size < MAX_WORKOUT_SEGMENTS) {
                        Row(modifier = Modifier.fillMaxWidth()) {
                            Surface(
                                onClick = {
                                    val updatedSegments = segments + WorkoutSegment(400f, 1.5f, 180)
                                    segments = updatedSegments
                                    updateWorkout(updatedSegments = updatedSegments)
                                },
                                modifier = Modifier.height(48.dp),
                                color = MaterialTheme.colorScheme.tertiary,
                                contentColor = MaterialTheme.colorScheme.onTertiary
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.fillMaxSize()
                                ) {
                                    Text(
                                        "New segment",
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(
                        horizontalArrangement = Arrangement.SpaceAround,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Surface(
                            onClick = { showDeleteWorkoutConfirmation = true },
                            modifier = Modifier.height(48.dp),
                            color = MaterialTheme.colorScheme.secondary,
                            contentColor = MaterialTheme.colorScheme.onSecondary
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .padding(16.dp, 0.dp)
                            ) {
                                Text(
                                    "Delete workout",
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }

                        segmentToDelete?.let { index ->
                            AlertDialog(
                                onDismissRequest = { segmentToDelete = null },
                                title = { Text("Delete segment?") },
                                text = { Text("This segment will be permanently removed from the workout.") },
                                confirmButton = {
                                    Button(
                                        onClick = {
                                            if (index in segments.indices) {
                                                val updatedSegments = segments.toMutableList()
                                                    .also { it.removeAt(index) }
                                                segments = updatedSegments
                                                updateWorkout(updatedSegments = updatedSegments)
                                            }
                                            segmentToDelete = null
                                        }
                                    ) {
                                        Text("Delete")
                                    }
                                },
                                dismissButton = {
                                    TextButton(onClick = { segmentToDelete = null }) {
                                        Text("Cancel")
                                    }
                                }
                            )
                        }

                        if (showDeleteWorkoutConfirmation) {
                            AlertDialog(
                                onDismissRequest = { showDeleteWorkoutConfirmation = false },
                                title = { Text("Delete workout?") },
                                text = { Text("This workout and all its segments will be permanently deleted.") },
                                confirmButton = {
                                    Button(
                                        onClick = {
                                            showDeleteWorkoutConfirmation = false
                                            onDeleteWorkout()
                                        }
                                    ) {
                                        Text("Delete")
                                    }
                                },
                                dismissButton = {
                                    TextButton(onClick = {
                                        showDeleteWorkoutConfirmation = false
                                    }) {
                                        Text("Cancel")
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

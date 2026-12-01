package com.tunepacer.db

import com.tunepacer.MAX_PLAYBACK_MULTIPLIER
import com.tunepacer.MAX_RUN_DISTANCE_METERS
import com.tunepacer.MAX_RUN_TIME_SECONDS
import com.tunepacer.MAX_TARGET_CADENCE
import com.tunepacer.MAX_WORKOUT_NAME_LENGTH
import com.tunepacer.MAX_WORKOUT_SEGMENT_DISTANCE_METERS
import com.tunepacer.MAX_WORKOUT_SEGMENTS
import com.tunepacer.MIN_PLAYBACK_MULTIPLIER
import com.tunepacer.MIN_TARGET_CADENCE
import com.tunepacer.MIN_WORKOUT_SEGMENT_DISTANCE_METERS

fun WorkoutEntity.isValidForStorage(): Boolean =
    id >= 0 &&
        workoutName.isValidWorkoutName() &&
        segments.size in 1..MAX_WORKOUT_SEGMENTS &&
        segments.all { segment ->
            segment.distance.isFinite() &&
                segment.distance in MIN_WORKOUT_SEGMENT_DISTANCE_METERS..MAX_WORKOUT_SEGMENT_DISTANCE_METERS &&
                segment.multiplier.isFinite() &&
                segment.multiplier in MIN_PLAYBACK_MULTIPLIER..MAX_PLAYBACK_MULTIPLIER &&
                segment.cadence in MIN_TARGET_CADENCE..MAX_TARGET_CADENCE
        }

fun PastRunEntity.isValidForStorage(): Boolean =
    id >= 0 &&
        (workoutName == null || workoutName.isValidWorkoutName()) &&
        date > 0 &&
        distance.isFinite() &&
        distance in 0f..MAX_RUN_DISTANCE_METERS &&
        time in 0..MAX_RUN_TIME_SECONDS &&
        cadence in 0..MAX_TARGET_CADENCE

fun String.isValidWorkoutName(): Boolean =
    isNotBlank() && length <= MAX_WORKOUT_NAME_LENGTH

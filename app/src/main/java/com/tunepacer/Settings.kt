package com.tunepacer

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.core.content.edit

object Settings {
    private const val PREFS_NAME = "tunepacer_settings"
    private lateinit var prefs: SharedPreferences

    private fun isValidPlaybackRate(value: Float) =
        value.isFinite() && value in MIN_PLAYBACK_MULTIPLIER..MAX_PLAYBACK_MULTIPLIER

    private fun isValidPace(value: Int) =
        value in MIN_PACE_SECONDS_PER_MILE..MAX_PACE_SECONDS_PER_MILE

    private fun isValidCadence(value: Int) = value in MIN_TARGET_CADENCE..MAX_TARGET_CADENCE

    // Main free run settings
    private val _syncTypeAdaptive = mutableStateOf(true)
    var syncTypeAdaptive: Boolean
        get() = _syncTypeAdaptive.value
        set(value) {
            _syncTypeAdaptive.value = value
            prefs.edit { putBoolean("sync_type_adaptive", value) }
        }

    private val _syncWithCadence = mutableStateOf(true)
    var syncWithCadence: Boolean
        get() = _syncWithCadence.value
        set(value) {
            _syncWithCadence.value = value
            prefs.edit { putBoolean("sync_with_cadence", value) }
        }

    // Constant pace
    private val _constantPaceMultiplier = mutableFloatStateOf(1.5f)
    var constantPaceMultiplier: Float
        get() = _constantPaceMultiplier.floatValue
        set(value) {
            if (!isValidPlaybackRate(value)) return
            _constantPaceMultiplier.floatValue = value
            prefs.edit { putFloat("constant_pace_multiplier", value) }
        }

    // Adaptive pace
    private val _adaptivePaceBase = mutableIntStateOf(540)
    var adaptivePaceBase: Int
        get() = _adaptivePaceBase.intValue
        set(value) {
            if (!isValidPace(value)) return
            _adaptivePaceBase.intValue = value
            prefs.edit { putInt("adaptive_pace_base", value) }
        }

    private val _adaptivePaceFast = mutableIntStateOf(360)
    var adaptivePaceFast: Int
        get() = _adaptivePaceFast.intValue
        set(value) {
            if (!isValidPace(value)) return
            _adaptivePaceFast.intValue = value
            prefs.edit { putInt("adaptive_pace_fast", value) }
        }

    // Constant cadence
    private val _constantCadenceTarget = mutableIntStateOf(180)
    var constantCadenceTarget: Int
        get() = _constantCadenceTarget.intValue
        set(value) {
            if (!isValidCadence(value)) return
            _constantCadenceTarget.intValue = value
            prefs.edit { putInt("constant_cadence_target", value) }
        }

    // Adaptive cadence (none)

    // Initialize the shared preferences system using the context
    fun init(context: Context) {
        prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

        _syncTypeAdaptive.value = prefs.getBoolean("sync_type_adaptive", true)
        _syncWithCadence.value = prefs.getBoolean("sync_with_cadence", true)

        val storedMultiplier = prefs.getFloat("constant_pace_multiplier", 1.5f)
        _constantPaceMultiplier.floatValue = if (isValidPlaybackRate(storedMultiplier)) {
            storedMultiplier
        } else {
            prefs.edit { putFloat("constant_pace_multiplier", 1.5f) }
            1.5f
        }

        val storedBasePace = prefs.getInt("adaptive_pace_base", 540)
        _adaptivePaceBase.intValue = if (isValidPace(storedBasePace)) {
            storedBasePace
        } else {
            prefs.edit { putInt("adaptive_pace_base", 540) }
            540
        }

        val storedFastPace = prefs.getInt("adaptive_pace_fast", 360)
        _adaptivePaceFast.intValue = if (isValidPace(storedFastPace)) {
            storedFastPace
        } else {
            prefs.edit { putInt("adaptive_pace_fast", 360) }
            360
        }

        val storedCadence = prefs.getInt("constant_cadence_target", 180)
        _constantCadenceTarget.intValue = if (isValidCadence(storedCadence)) {
            storedCadence
        } else {
            prefs.edit { putInt("constant_cadence_target", 180) }
            180
        }
    }
}

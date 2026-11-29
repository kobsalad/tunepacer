package com.tunepacer.run

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

object DeveloperMode {
    private val _enabled = MutableStateFlow(false)
    val enabled = _enabled.asStateFlow()

    private val _cadenceOverrideEnabled = MutableStateFlow(false)
    val cadenceOverrideEnabled = _cadenceOverrideEnabled.asStateFlow()

    private val _cadenceOverride = MutableStateFlow(180)
    val cadenceOverride = _cadenceOverride.asStateFlow()

    private val _paceOverrideEnabled = MutableStateFlow(false)
    val paceOverrideEnabled = _paceOverrideEnabled.asStateFlow()

    private val _paceOverrideSecondsPerMile = MutableStateFlow(480)
    val paceOverrideSecondsPerMile = _paceOverrideSecondsPerMile.asStateFlow()

    fun enable() {
        _enabled.value = true
    }

    fun setCadenceOverrideEnabled(enabled: Boolean) {
        _cadenceOverrideEnabled.value = enabled
    }

    fun setCadenceOverride(cadence: Int) {
        _cadenceOverride.value = cadence
    }

    fun setPaceOverrideEnabled(enabled: Boolean) {
        _paceOverrideEnabled.value = enabled
    }

    fun setPaceOverrideSecondsPerMile(seconds: Int) {
        _paceOverrideSecondsPerMile.value = seconds
    }
}

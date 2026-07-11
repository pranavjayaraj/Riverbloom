package com.base.model.domain

import kotlinx.coroutines.flow.Flow

/**
 * Persisted user settings. [useOnDeviceAi] chooses how reflections are written: when true
 * (the default), Riverbloom uses the on-device model (Gemma 4 E2B) when available; when false,
 * it always uses the deterministic rule-based reflection. Either way everything stays on-device.
 */
interface SettingsRepository {
    val useOnDeviceAi: Flow<Boolean>

    suspend fun setUseOnDeviceAi(enabled: Boolean)
}

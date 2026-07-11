package com.base.repository.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import com.base.model.domain.SettingsRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.riverbloomSettings: DataStore<Preferences> by
    preferencesDataStore(name = "riverbloom_settings")

/** [SettingsRepository] backed by a Preferences DataStore. Defaults AI reflections to on. */
@Singleton
class SettingsRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
) : SettingsRepository {

    private val store = context.riverbloomSettings

    override val useOnDeviceAi: Flow<Boolean> =
        store.data.map { it[USE_ON_DEVICE_AI] ?: true }

    override suspend fun setUseOnDeviceAi(enabled: Boolean) {
        store.edit { it[USE_ON_DEVICE_AI] = enabled }
    }

    private companion object {
        val USE_ON_DEVICE_AI = booleanPreferencesKey("use_on_device_ai")
    }
}

package com.example.storage

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.ExportResolution
import com.example.model.SkinModelType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "minecraft_skin_ai_settings"
)

data class AppSettings(
    val defaultModelType: SkinModelType = SkinModelType.SLIM,
    val defaultOuterLayer: Boolean = true,
    val defaultResolution: ExportResolution = ExportResolution.RES_64,
    val autoRotate3D: Boolean = false,
    val animatePose3D: Boolean = true
)

class SettingsStorage(private val context: Context) {

    private object Keys {
        val DEFAULT_MODEL = stringPreferencesKey("default_model")
        val DEFAULT_OUTER_LAYER = booleanPreferencesKey("default_outer_layer")
        val DEFAULT_RESOLUTION = intPreferencesKey("default_resolution")
        val AUTO_ROTATE_3D = booleanPreferencesKey("auto_rotate_3d")
        val ANIMATE_POSE_3D = booleanPreferencesKey("animate_pose_3d")
    }

    val settingsFlow: Flow<AppSettings> = context.settingsDataStore.data.map { prefs ->
        AppSettings(
            defaultModelType = SkinModelType.fromId(prefs[Keys.DEFAULT_MODEL] ?: SkinModelType.SLIM.id),
            defaultOuterLayer = prefs[Keys.DEFAULT_OUTER_LAYER] ?: true,
            defaultResolution = if ((prefs[Keys.DEFAULT_RESOLUTION] ?: 64) == 128) {
                ExportResolution.RES_128
            } else {
                ExportResolution.RES_64
            },
            autoRotate3D = prefs[Keys.AUTO_ROTATE_3D] ?: false,
            animatePose3D = prefs[Keys.ANIMATE_POSE_3D] ?: true
        )
    }

    suspend fun setDefaultModel(model: SkinModelType) {
        context.settingsDataStore.edit { it[Keys.DEFAULT_MODEL] = model.id }
    }

    suspend fun setDefaultOuterLayer(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.DEFAULT_OUTER_LAYER] = enabled }
    }

    suspend fun setDefaultResolution(resolution: ExportResolution) {
        context.settingsDataStore.edit { it[Keys.DEFAULT_RESOLUTION] = resolution.size }
    }

    suspend fun setAutoRotate3D(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.AUTO_ROTATE_3D] = enabled }
    }

    suspend fun setAnimatePose3D(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.ANIMATE_POSE_3D] = enabled }
    }
}

package dev.mimo.pet.storage

import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import androidx.datastore.preferences.core.edit
import dev.mimo.pet.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "mimo_settings")

class PetSettingsStore(private val context: Context) {
    val settings: Flow<PetSettings> = context.dataStore.data.map { p ->
        PetSettings(
            themeId = p[Keys.theme] ?: "DEFAULT_SQUARE", x = p[Keys.x] ?: 40, y = p[Keys.y] ?: 180,
            sizeDp = (p[Keys.size] ?: 96).coerceIn(48, 192), opacity = (p[Keys.opacity] ?: 1f).coerceIn(.25f, 1f),
            animationSpeed = (p[Keys.speed] ?: 1f).coerceIn(.5f, 2f), movementIntensity = (p[Keys.movement] ?: .25f).coerceIn(0f, 1f),
            mode = runCatching { PetMode.valueOf(p[Keys.mode] ?: "INTERACTIVE") }.getOrDefault(PetMode.INTERACTIVE),
            touchEnabled = p[Keys.touch] ?: true, ambientEnabled = p[Keys.ambient] ?: true,
            paused = p[Keys.paused] ?: false, snapToEdge = p[Keys.snap] ?: true
        )
    }
    suspend fun update(transform: (PetSettings) -> PetSettings) {
        val current = settings.first()
        val next = transform(current)
        context.dataStore.edit { p ->
            p[Keys.theme] = next.themeId; p[Keys.x] = next.x; p[Keys.y] = next.y; p[Keys.size] = next.sizeDp
            p[Keys.opacity] = next.opacity; p[Keys.speed] = next.animationSpeed; p[Keys.movement] = next.movementIntensity
            p[Keys.mode] = next.mode.name; p[Keys.touch] = next.touchEnabled; p[Keys.ambient] = next.ambientEnabled
            p[Keys.paused] = next.paused; p[Keys.snap] = next.snapToEdge
        }
    }
    private object Keys {
        val theme = stringPreferencesKey("theme"); val x = intPreferencesKey("x"); val y = intPreferencesKey("y")
        val size = intPreferencesKey("size"); val opacity = floatPreferencesKey("opacity"); val speed = floatPreferencesKey("speed")
        val movement = floatPreferencesKey("movement"); val mode = stringPreferencesKey("mode"); val touch = booleanPreferencesKey("touch")
        val ambient = booleanPreferencesKey("ambient"); val paused = booleanPreferencesKey("paused"); val snap = booleanPreferencesKey("snap")
    }
}

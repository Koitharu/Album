package org.koitharu.album.repository

import android.content.Context
import androidx.collection.ArraySet
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.lifecycle.LifecycleCoroutineScope
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.plus
import org.koitharu.album.model.HomeBannerSource
import org.koitharu.album.model.ThemeVariant
import org.koitharu.album.model.VideosAvailability
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SettingsRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    coroutineScope: LifecycleCoroutineScope,
) {

    val gridScale: Flow<Float>
        get() = context.dataStore.data.map { prefs ->
            prefs[Keys.gridScale] ?: GRID_SCALE_DEFAULT
        }.distinctUntilChanged()

    val foldersScale: Flow<Float>
        get() = context.dataStore.data.map { prefs ->
            prefs[Keys.foldersScale] ?: FOLDERS_SCALE_DEFAULT
        }.distinctUntilChanged()

    val isRotationGestureEnabled: Flow<Boolean>
        get() = context.dataStore.data.map { prefs ->
            prefs[Keys.imageRotationGesture] ?: false
        }.distinctUntilChanged()

    val isCloseGestureEnabled: Flow<Boolean>
        get() = context.dataStore.data.map { prefs ->
            prefs[Keys.closeGesture] ?: true
        }.distinctUntilChanged()

    val isVideMutedOnStart: Flow<Boolean>
        get() = context.dataStore.data.map { prefs ->
            prefs[Keys.muteVideoOnStart] ?: false
        }.distinctUntilChanged()

    val useRecycleBin: Flow<Boolean>
        get() = context.dataStore.data.map { prefs ->
            prefs[Keys.useRecycleBin] ?: Features.isRecycleBinSupported
        }.distinctUntilChanged()

    val useExternalEditor: Flow<Boolean>
        get() = context.dataStore.data.map { prefs ->
            prefs[Keys.useExternalEditor] ?: false
        }.distinctUntilChanged()

    val editorLineThickness: Flow<Dp>
        get() = context.dataStore.data.map { prefs ->
            (prefs[Keys.editorLineThickness] ?: 2).dp
        }.distinctUntilChanged()

    val editorColor: Flow<Color>
        get() = context.dataStore.data.map { prefs ->
            prefs[Keys.editorColor]?.let { Color(it) } ?: Color.Red
        }.distinctUntilChanged()

    val appTheme: StateFlow<ThemeVariant> = context.dataStore.data.map { prefs ->
        prefs[Keys.appTheme, ThemeVariant.SYSTEM]
    }.stateIn(coroutineScope + Dispatchers.Default, SharingStarted.Eagerly, ThemeVariant.SYSTEM)

    val viewerTheme: StateFlow<ThemeVariant> = context.dataStore.data.map { prefs ->
        prefs[Keys.viewerTheme, ThemeVariant.DARK]
    }.stateIn(coroutineScope + Dispatchers.Default, SharingStarted.Eagerly, ThemeVariant.DARK)

    val homeBannerSource = context.dataStore.data.map { prefs ->
        prefs[Keys.homeBanner, HomeBannerSource.RANDOM]
    }.distinctUntilChanged()

    val showAllDCIMFolders = context.dataStore.data.map { prefs ->
        prefs[Keys.showAllDCIMFolders] ?: false
    }.distinctUntilChanged()

    val showVideos = context.dataStore.data.map { prefs ->
        prefs[Keys.showVideos, VideosAvailability.ALL]
    }.stateIn(coroutineScope + Dispatchers.Default, SharingStarted.Eagerly, VideosAvailability.ALL)

    val hiddenFolders: Flow<Set<String>>
        get() = context.dataStore.data.map { prefs ->
            prefs[Keys.hiddenFolders].orEmpty()
        }.distinctUntilChanged()

    val isScaleTipVisible: Flow<Boolean>
        get() = context.dataStore.data.map { prefs ->
            prefs[Keys.scaleTipVisible] ?: true
        }.distinctUntilChanged()

    suspend fun getVideosAvailability() = context.dataStore.data.map { prefs ->
        prefs[Keys.showVideos, VideosAvailability.ALL]
    }.first()

    suspend fun setGridScale(scale: Float) {
        context.dataStore.edit { prefs ->
            prefs[Keys.gridScale] = scale
        }
    }

    suspend fun setFoldersScale(scale: Float) {
        context.dataStore.edit { prefs ->
            prefs[Keys.foldersScale] = scale
        }
    }

    suspend fun setUseRecycleBin(value: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.useRecycleBin] = value
        }
    }

    suspend fun setCloseGestureEnabled(value: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.closeGesture] = value
        }
    }

    suspend fun setRotationGestureEnabled(value: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.imageRotationGesture] = value
        }
    }

    suspend fun setAppTheme(theme: ThemeVariant) {
        context.dataStore.edit { prefs ->
            prefs[Keys.appTheme] = theme.name
        }
    }

    suspend fun setViewerTheme(theme: ThemeVariant) {
        context.dataStore.edit { prefs ->
            prefs[Keys.viewerTheme] = theme.name
        }
    }

    suspend fun setHomeBannerSource(value: HomeBannerSource) {
        context.dataStore.edit { prefs ->
            prefs[Keys.homeBanner] = value.name
        }
    }

    suspend fun setUseExternalEditor(value: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.useExternalEditor] = value
        }
    }

    suspend fun setVideosMutedOnStart(value: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.muteVideoOnStart] = value
        }
    }

    suspend fun setShowVideos(value: VideosAvailability) {
        context.dataStore.edit { prefs ->
            prefs[Keys.showVideos] = value.name
        }
    }

    suspend fun setEditorColor(value: Color) {
        context.dataStore.edit { prefs ->
            prefs[Keys.editorColor] = value.toArgb()
        }
    }

    suspend fun setEditorLineThickness(value: Dp) {
        context.dataStore.edit { prefs ->
            prefs[Keys.editorLineThickness] = value.value.toInt()
        }
    }

    suspend fun setShowAllDCIMFolders(value: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.showAllDCIMFolders] = value
        }
    }

    suspend fun setFolderIsHidden(folderId: String, isHidden: Boolean) {
        context.dataStore.edit { prefs ->
            val data = prefs[Keys.hiddenFolders]?.toMutableSet() ?: ArraySet(1)
            if (isHidden) {
                data.add(folderId)
            } else {
                data.remove(folderId)
            }
            prefs[Keys.hiddenFolders] = data
        }
    }

    suspend fun hideScaleTip() {
        context.dataStore.edit { prefs ->
            prefs[Keys.scaleTipVisible] = false
        }
    }

    object Keys {

        val useRecycleBin = booleanPreferencesKey("recycle_bin")
        val showAllDCIMFolders = booleanPreferencesKey("show_dcim")
        val imageRotationGesture = booleanPreferencesKey("rotation_gesture")
        val closeGesture = booleanPreferencesKey("close_gesture")
        val showVideos = stringPreferencesKey("videos")
        val muteVideoOnStart = booleanPreferencesKey("video_muted")
        val gridScale = floatPreferencesKey("grid_scale")
        val foldersScale = floatPreferencesKey("folders_scale")
        val appTheme = stringPreferencesKey("app_theme")
        val viewerTheme = stringPreferencesKey("viewer_theme")
        val homeBanner = stringPreferencesKey("home_banner")
        val useExternalEditor = booleanPreferencesKey("external_editor")
        val editorColor = intPreferencesKey("editor_color")
        val editorLineThickness = intPreferencesKey("editor_line_thick")
        val hiddenFolders = stringSetPreferencesKey("hidden_folders")
        val scaleTipVisible = booleanPreferencesKey("scale_tip")
    }

    companion object {

        const val GRID_SCALE_DEFAULT = 2f
        const val FOLDERS_SCALE_DEFAULT = 2f

        private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

        private operator fun <E : Enum<E>> Preferences.get(
            key: Preferences.Key<String>,
            fallback: E,
        ): E {
            val stringValue = this[key] ?: return fallback
            val values = fallback.javaClass.enumConstants
            return values?.find { it.name == stringValue } ?: fallback
        }
    }
}
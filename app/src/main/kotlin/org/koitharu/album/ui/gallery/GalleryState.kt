package org.koitharu.album.ui.gallery

import androidx.compose.runtime.Immutable
import kotlinx.collections.immutable.PersistentSet
import kotlinx.collections.immutable.persistentSetOf
import org.koitharu.album.model.MediaQuery
import org.koitharu.album.repository.Features
import org.koitharu.album.repository.SettingsRepository.Companion.GRID_SCALE_DEFAULT

@Immutable
data class GalleryState(
    val scale: Float,
    val selectedItems: PersistentSet<Long>,
    val query: MediaQuery,
    val isRecycleBinEnabled: Boolean,
    val isFolderHidden: Boolean,
) {

    constructor(
        query: MediaQuery,
    ) : this(
        scale = GRID_SCALE_DEFAULT,
        query = query,
        selectedItems = persistentSetOf(),
        isRecycleBinEnabled = Features.isRecycleBinSupported,
        isFolderHidden = false,
    )
}

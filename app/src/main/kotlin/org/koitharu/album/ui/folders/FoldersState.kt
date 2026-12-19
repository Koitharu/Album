package org.koitharu.album.ui.folders

import androidx.compose.runtime.Immutable
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import org.koitharu.album.repository.SettingsRepository.Companion.FOLDERS_SCALE_DEFAULT

@Immutable
data class FoldersState(
    val items: ImmutableList<FolderItem>,
    val error: Throwable?,
    val scale: Float,
    val isScaleTipVisible: Boolean,
) {

    constructor() : this(
        items = persistentListOf(),
        error = null,
        scale = FOLDERS_SCALE_DEFAULT,
        isScaleTipVisible = false,
    )
}
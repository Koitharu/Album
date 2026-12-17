package org.koitharu.album.ui.folders

sealed interface FoldersIntent {

    data class SetIsHidden(
        val folderId: String,
        val isHidden: Boolean,
    ) : FoldersIntent
}
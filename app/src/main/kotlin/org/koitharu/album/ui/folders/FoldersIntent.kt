package org.koitharu.album.ui.folders

sealed interface FoldersIntent {

    data class UpdateScale(
        val factor: Float
    ) : FoldersIntent

    data object HideScaleTip: FoldersIntent
}
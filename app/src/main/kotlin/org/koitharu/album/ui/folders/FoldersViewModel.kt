package org.koitharu.album.ui.folders

import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.collections.immutable.PersistentList
import kotlinx.collections.immutable.toPersistentList
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.flow.updateAndGet
import kotlinx.coroutines.launch
import org.koitharu.album.model.MediaFolder
import org.koitharu.album.repository.Features
import org.koitharu.album.repository.HiddenMediaRepository
import org.koitharu.album.repository.SettingsRepository
import org.koitharu.album.repository.mediastore.MediaStoreRepository
import org.koitharu.album.ui.common.MviViewModel
import org.koitharu.album.ui.folders.FoldersIntent.HideScaleTip
import org.koitharu.album.ui.folders.FoldersIntent.UpdateScale
import javax.inject.Inject

@HiltViewModel
class FoldersViewModel @Inject constructor(
    private val repository: MediaStoreRepository,
    private val hiddenMediaRepository: HiddenMediaRepository,
    private val settingsRepository: SettingsRepository,
) : MviViewModel<FoldersState, FoldersIntent, Nothing>(FoldersState()) {

    init {
        viewModelScope.launch(Dispatchers.Default) {
            settingsRepository.foldersScale.collect { foldersScale ->
                state.update { it.copy(scale = foldersScale) }
            }
        }
        viewModelScope.launch(Dispatchers.Default) {
            combine(
                repository.observeFolders(),
                repository.observeFavoritesSize(),
                hiddenMediaRepository.observeHiddenCount(),
                settingsRepository.showAllDCIMFolders,
            ) { list, favoritesCount, hiddenCount, showDCIM ->
                mapFolders(
                    list = list,
                    favoritesCount = favoritesCount,
                    hiddenCount = hiddenCount,
                    showDCIMFolders = showDCIM,
                )
            }.catch { e ->
                state.update {
                    it.copy(error = e)
                }
            }.combine(
                settingsRepository.isScaleTipVisible,
                ::Pair
            ).collect { (folders, showTip) ->
                state.update {
                    it.copy(
                        items = folders,
                        error = null,
                        isScaleTipVisible = showTip,
                    )
                }
            }
        }
    }

    override fun handleIntent(intent: FoldersIntent) {
        when (intent) {
            is UpdateScale -> viewModelScope.launch(Dispatchers.Default) {
                val newScale = state.updateAndGet {
                    it.copy(scale = (it.scale * intent.factor).coerceIn(1f, 5f))
                }.scale
                settingsRepository.setFoldersScale(newScale)
            }

            HideScaleTip -> viewModelScope.launch(Dispatchers.Default) {
                settingsRepository.hideScaleTip()
            }
        }
    }

    private suspend fun mapFolders(
        list: List<MediaFolder>,
        favoritesCount: Int,
        hiddenCount: Int,
        showDCIMFolders: Boolean,
    ): PersistentList<FolderItem> =
        buildList(list.size + 2) {
            add(
                FolderItem.Favorites(
                    size = favoritesCount,
                    thumbnail = null,
                )
            )
            if (Features.isRecycleBinSupported) {
                add(
                    FolderItem.RecycleBin(
                        size = repository.getRecycleBinSize(),
                        thumbnail = null,
                    )
                )
            }
            add(
                FolderItem.Photos(
                    size = repository.getPhotosCount(),
                    thumbnail = null,
                )
            )
            add(
                FolderItem.Videos(
                    size = repository.getVideosCount(),
                    thumbnail = null,
                )
            )
            add(
                FolderItem.Hidden(
                    size = hiddenCount,
                    thumbnail = null,
                )
            )
            list.mapNotNullTo(this) {
                if (!showDCIMFolders && it.isDCIM()) {
                    null
                } else {
                    FolderItem.Bucket(
                        id = it.id,
                        name = it.name,
                        size = it.size,
                        thumbnail = it.thumbnail,
                    )
                }
            }
        }.toPersistentList()
}
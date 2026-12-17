package org.koitharu.album.ui.album.banner

import android.content.ContentResolver
import android.net.Uri
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.launch
import org.koitharu.album.repository.SettingsRepository
import org.koitharu.album.repository.mediastore.MediaStoreRepository
import org.koitharu.album.ui.common.AlbumItem
import org.koitharu.album.ui.common.MviViewModel
import org.koitharu.album.ui.info.BitmapAnalyzer
import org.koitharu.album.util.printStackTraceDebug
import org.koitharu.album.util.runCatchingCancellable
import org.koitharu.album.util.tickerFlow
import javax.inject.Inject
import kotlin.time.Duration.Companion.seconds

@HiltViewModel
class BannerViewModel @Inject constructor(
    private val contentResolver: ContentResolver,
    private val settingsRepository: SettingsRepository,
    private val mediaStoreRepository: MediaStoreRepository,
) : MviViewModel<BannerState, Nothing, Nothing>(BannerState()) {

    init {
        observeBanner()
    }

    override fun handleIntent(intent: Nothing) = Unit

    private fun observeBanner() = viewModelScope.launch(Dispatchers.Default) {
        settingsRepository.homeBannerSource.map {
            it.toMediaQuery()
        }.flatMapLatest { mediaQuery ->
            if (mediaQuery == null) {
                flowOf(null)
            } else {
                tickerFlow(10.seconds).mapNotNull {
                    runCatchingCancellable {
                        mediaStoreRepository.getRandomMedia(mediaQuery)
                    }.onFailure {
                        it.printStackTraceDebug()
                    }.getOrNull()
                }
            }
        }.mapLatest { image ->
            BannerState(
                banner = image?.let { x -> AlbumItem.Media(x) as? AlbumItem.Image },
                isBannerDark = image?.run { isBannerDark(uri) } == true
            )
        }.collect {
            state.value = it
        }
    }

    private suspend fun isBannerDark(image: Uri) = runCatchingCancellable {
        contentResolver.openInputStream(image)?.use {
            BitmapAnalyzer().isTopRegionDark(it)
        } == true
    }.onFailure { e ->
        e.printStackTraceDebug()
    }.getOrDefault(true)
}
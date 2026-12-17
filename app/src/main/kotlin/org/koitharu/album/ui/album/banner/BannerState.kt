package org.koitharu.album.ui.album.banner

import androidx.compose.runtime.Immutable
import org.koitharu.album.ui.common.AlbumItem

@Immutable
data class BannerState(
    val banner: AlbumItem.Image?,
    val isBannerDark: Boolean,
) {

    constructor() : this(
        banner = null,
        isBannerDark = false,
    )
}

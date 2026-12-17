package org.koitharu.album.ui.folders

import android.net.Uri
import androidx.annotation.DrawableRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.Stable
import androidx.compose.ui.res.stringResource
import kotlinx.collections.immutable.persistentSetOf
import kotlinx.serialization.Serializable
import org.koitharu.album.R
import org.koitharu.album.model.MediaQuery
import org.koitharu.album.model.MediaQuery.Companion.PATTERN_DCIM
import org.koitharu.album.util.serializers.UriSerializer

@Immutable
@Serializable
sealed interface FolderItem {

    val id: String
    val size: Int
    val thumbnail: Uri?

    @Stable
    @get:DrawableRes
    val iconId: Int

    @Composable
    @ReadOnlyComposable
    fun title() = when (this) {
        is Bucket -> name
        is Favorites -> stringResource(R.string.favorites)
        is RecycleBin -> stringResource(R.string.recycle_bin)
        is Photos -> stringResource(R.string.photos)
        is Videos -> stringResource(R.string.videos)
        is Hidden -> stringResource(R.string.hidden)
    }

    fun getMediaQuery(): MediaQuery

    @Serializable
    @Immutable
    data class Favorites(
        override val size: Int,
        @Serializable(with = UriSerializer::class)
        override val thumbnail: Uri?,
    ) : FolderItem {

        override val id = "_favorites"

        @Stable
        override val iconId: Int
            get() = R.drawable.ic_star_outline

        override fun getMediaQuery() = MediaQuery(
            isFavorites = true,
        )
    }

    @Serializable
    @Immutable
    data class RecycleBin(
        override val size: Int,
        @Serializable(with = UriSerializer::class)
        override val thumbnail: Uri?,
    ) : FolderItem {

        override val id = "_trash"

        @Stable
        override val iconId: Int
            get() = R.drawable.ic_delete

        override fun getMediaQuery() = MediaQuery(
            isTrashed = true,
        )
    }

    @Serializable
    @Immutable
    data class Photos(
        override val size: Int,
        @Serializable(with = UriSerializer::class)
        override val thumbnail: Uri?,
    ) : FolderItem {

        override val id = "_dcim"

        @Stable
        override val iconId: Int
            get() = R.drawable.ic_photo_camera

        override fun getMediaQuery() = MediaQuery(
            includeVideos = false,
            pathPattern = PATTERN_DCIM,
        )
    }

    @Serializable
    @Immutable
    data class Videos(
        override val size: Int,
        @Serializable(with = UriSerializer::class)
        override val thumbnail: Uri?,
    ) : FolderItem {

        override val id = "_videos"

        @Stable
        override val iconId: Int
            get() = R.drawable.ic_movie

        override fun getMediaQuery() = MediaQuery(
            includeImages = false,
        )
    }

    @Serializable
    @Immutable
    data class Hidden(
        override val size: Int,
        @Serializable(with = UriSerializer::class)
        override val thumbnail: Uri?,
    ) : FolderItem {

        override val id = "_hidden"

        @Stable
        override val iconId: Int
            get() = R.drawable.ic_hide

        override fun getMediaQuery() = MediaQuery(
            isHidden = true,
        )
    }

    @Serializable
    @Immutable
    data class Bucket(
        override val id: String,
        val name: String,
        override val size: Int,
        @Serializable(with = UriSerializer::class)
        override val thumbnail: Uri,
        val isHidden: Boolean,
    ) : FolderItem {

        @Stable
        override val iconId: Int
            get() = R.drawable.ic_folder

        override fun getMediaQuery() = MediaQuery(
            bucketIds = persistentSetOf(id),
        )
    }
}

package org.koitharu.album.ui.folders

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TooltipAnchorPosition
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import coil3.compose.AsyncImage
import org.koitharu.album.R
import org.koitharu.album.ui.folders.FoldersIntent.HideScaleTip
import org.koitharu.album.ui.folders.FoldersIntent.UpdateScale
import org.koitharu.album.ui.gallery.handleZoomGesture
import org.koitharu.album.ui.home.LocalNavBackStack
import org.koitharu.album.ui.home.NavDestination
import org.koitharu.album.util.IconButtonWithTooltip
import kotlin.math.roundToInt

@Composable
fun FoldersContent(
    innerPadding: PaddingValues,
) = BoxWithConstraints {
    val viewModel = hiltViewModel<FoldersViewModel>()
    val state by viewModel.collectState()
    val folders = state.items
    val backStack = LocalNavBackStack.current
    val columns = (maxWidth / (80.dp * state.scale)).roundToInt().coerceAtLeast(1)
    LazyVerticalGrid(
        modifier = Modifier
            .fillMaxSize()
            .handleZoomGesture { factor ->
                viewModel.handleIntent(UpdateScale(factor))
            },
        columns = GridCells.Fixed(columns),
        contentPadding = innerPadding,
    ) {
        items(
            items = folders,
            key = { it.id },
            span = { item ->
                if (item is FolderItem.Bucket) {
                    GridItemSpan(1)
                } else {
                    GridItemSpan(maxLineSpan)
                }
            },
            contentType = { item ->
                if (item is FolderItem.Bucket && columns > 1) {
                    "cell"
                } else {
                    "grid"
                }
            }
        ) {
            if (it is FolderItem.Bucket && columns > 1) {
                FolderCell(
                    modifier = Modifier
                        .animateItem(
                            placementSpec = spring(
                                dampingRatio = Spring.DampingRatioLowBouncy,
                                stiffness = Spring.StiffnessMediumLow
                            )
                        )
                        .fillMaxWidth(),
                    folder = it,
                    onClick = {
                        backStack.add(NavDestination.FolderContent(it))
                    }
                )
            } else {
                FolderRow(
                    modifier = Modifier
                        .animateItem(
                            placementSpec = spring(
                                dampingRatio = Spring.DampingRatioLowBouncy,
                                stiffness = Spring.StiffnessMediumLow
                            )
                        )
                        .fillMaxWidth(),
                    folder = it,
                    onClick = {
                        backStack.add(NavDestination.FolderContent(it))
                    }
                )
            }
        }
        state.error?.let { error ->
            item(
                key = "error",
                contentType = "error",
                span = { GridItemSpan(maxLineSpan) },
            ) {
                Text(
                    modifier = Modifier.padding(12.dp),
                    text = error.message ?: stringResource(R.string.error_message_generic),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
        if (state.isScaleTipVisible) {
            item(
                key = "scale_tip",
                contentType = "scale_tip",
                span = { GridItemSpan(maxLineSpan) },
            ) {
                ScaleTip {
                    viewModel.handleIntent(HideScaleTip)
                }
            }
        }
    }
}

@Composable
private fun FolderCell(
    modifier: Modifier,
    folder: FolderItem,
    onClick: () -> Unit,
) = Surface(
    modifier = modifier,
    shape = MaterialTheme.shapes.medium,
    onClick = onClick,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(10.dp),
    ) {
        val title = folder.title()
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(MaterialTheme.shapes.medium)
                .border(
                    1.dp,
                    MaterialTheme.colorScheme.secondaryContainer,
                    MaterialTheme.shapes.medium
                ),
        ) {
            if (folder.thumbnail != null) {
                AsyncImage(
                    modifier = Modifier.fillMaxSize(),
                    model = folder.thumbnail,
                    contentDescription = title,
                    contentScale = ContentScale.Crop,
                )
            } else {
                Icon(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(24.dp)
                        .alpha(0.6f),
                    painter = painterResource(folder.iconId),
                    contentDescription = null,
                )
            }
        }
        Row {
            Column(
                modifier = Modifier.padding(horizontal = 2.dp, vertical = 2.dp),
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                )
                Text(
                    text = pluralStringResource(R.plurals.items, folder.size, folder.size),
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun FolderRow(
    modifier: Modifier,
    folder: FolderItem,
    onClick: () -> Unit,
) = Surface(
    modifier = modifier,
    onClick = onClick,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                horizontal = 10.dp,
                vertical = 4.dp,
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val title = folder.title()
        Box(
            modifier = Modifier
                .size(84.dp)
                .clip(MaterialTheme.shapes.medium)
                .border(
                    1.dp,
                    MaterialTheme.colorScheme.secondaryContainer,
                    MaterialTheme.shapes.medium
                ),
        ) {
            if (folder.thumbnail != null) {
                AsyncImage(
                    modifier = Modifier.fillMaxSize(),
                    model = folder.thumbnail,
                    contentDescription = title,
                    contentScale = ContentScale.Crop,
                )
            } else {
                Icon(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(24.dp)
                        .alpha(0.6f),
                    painter = painterResource(folder.iconId),
                    contentDescription = null,
                )
            }
        }
        Column(
            modifier = Modifier
                .padding(horizontal = 10.dp)
                .weight(1f),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = pluralStringResource(R.plurals.items, folder.size, folder.size),
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}

@Composable
private fun ScaleTip(
    onCloseClick: () -> Unit,
) = Row(
    modifier = Modifier.padding(
        horizontal = 12.dp,
        vertical = 8.dp,
    ),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(8.dp),
) {
    Icon(
        painter = painterResource(R.drawable.ic_gesture_pinch),
        contentDescription = null,
    )
    Text(
        modifier = Modifier.weight(1f),
        text = stringResource(R.string.scale_gesture_tip),
        style = MaterialTheme.typography.bodyMedium,
    )
    IconButtonWithTooltip(
        onClick = onCloseClick,
        tooltip = stringResource(R.string.close),
        tooltipAnchorPosition = TooltipAnchorPosition.Start,
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_close),
            contentDescription = stringResource(R.string.close),
        )
    }
}
package org.koitharu.album.ui.folders

import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import org.koitharu.album.ui.common.MviIntentHandler
import org.koitharu.album.ui.home.LocalNavBackStack
import org.koitharu.album.ui.home.NavDestination
import org.koitharu.album.util.IconButtonWithTooltip

@Composable
fun FoldersContent(
    innerPadding: PaddingValues,
) {
    val viewModel = hiltViewModel<FoldersViewModel>()
    val state by viewModel.collectState()
    val folders = state.items
    val backStack = LocalNavBackStack.current
    LazyColumn(
        modifier = Modifier
            .fillMaxSize(),
        contentPadding = innerPadding,
    ) {
        items(
            items = folders,
            key = { it.id },
        ) {
            Folder(
                folder = it,
                handleIntent = viewModel,
                onClick = {
                    backStack.add(NavDestination.FolderContent(it))
                }
            )
        }
        state.error?.let { error ->
            item(
                key = "error",
            ) {
                Text(
                    modifier = Modifier.padding(12.dp),
                    text = error.message ?: stringResource(R.string.error_message_generic),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
    }
}

@Composable
fun Folder(
    folder: FolderItem,
    handleIntent: MviIntentHandler<FoldersIntent>,
    onClick: () -> Unit,
) {
    var isMenuExpanded by remember { mutableStateOf(false) }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(
                onClick = onClick,
                onLongClick = { isMenuExpanded = true },
            ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = 12.dp,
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (folder is FolderItem.Bucket && folder.isHidden) {
                        Icon(
                            modifier = Modifier
                                .padding(end = 8.dp)
                                .size(16.dp),
                            painter = painterResource(R.drawable.ic_box_off),
                            contentDescription = stringResource(R.string.hidden),
                        )
                    }
                    Text(
                        text = pluralStringResource(R.plurals.items, folder.size, folder.size),
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
            Box {
                IconButtonWithTooltip(
                    onClick = { isMenuExpanded = true },
                    tooltip = stringResource(R.string.menu),
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_menu),
                        contentDescription = stringResource(R.string.menu),
                    )
                }
                PopupMenu(
                    expanded = isMenuExpanded,
                    onDismissRequest = { isMenuExpanded = false },
                    folder = folder,
                    handleIntent = handleIntent,
                )
            }
        }
    }
}

@Composable
private fun PopupMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    folder: FolderItem,
    handleIntent: MviIntentHandler<FoldersIntent>,
) = DropdownMenu(
    expanded = expanded,
    onDismissRequest = onDismissRequest,
    content = {
        Row(
            modifier = Modifier.padding(
                horizontal = 12.dp,
                vertical = 8.dp,
            ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                painter = painterResource(folder.iconId),
                contentDescription = null,
            )
            Text(
                text = folder.title(),
                style = MaterialTheme.typography.titleSmall,
            )
        }
        when (folder) {
            is FolderItem.Bucket -> {
                DropdownMenuItem(
                    text = {
                        Column {
                            Text(
                                text = stringResource(R.string.hide_from_album),
                            )
                            Text(
                                text = stringResource(R.string.hidden_folder_description),
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    },
                    leadingIcon = {
                        Checkbox(
                            checked = folder.isHidden,
                            onCheckedChange = null,
                        )
                    },
                    onClick = {
                        onDismissRequest()
                        handleIntent(
                            FoldersIntent.SetIsHidden(
                                folderId = folder.id,
                                isHidden = !folder.isHidden,
                            )
                        )
                    }
                )
            }

            else -> Text(
                modifier = Modifier.padding(
                    horizontal = 12.dp,
                    vertical = 8.dp,
                ),
                text = stringResource(R.string.no_options_available),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    },
)
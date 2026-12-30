package com.veyraplay.videoplayer.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.veyraplay.videoplayer.data.local.entity.VideoEntity
import com.veyraplay.videoplayer.ui.theme.CoralRed
import com.veyraplay.videoplayer.ui.theme.CyanNeon
import com.veyraplay.videoplayer.ui.theme.GlassBorder
import com.veyraplay.videoplayer.ui.theme.PurpleElectric
import com.veyraplay.videoplayer.ui.theme.SurfaceContainerDark
import com.veyraplay.videoplayer.ui.theme.ThumbnailBottomScrim
import com.veyraplay.videoplayer.util.EpisodeSorter

private val SelectedCardBorderBrush = Brush.horizontalGradient(
    listOf(CyanNeon, PurpleElectric)
)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun VideoCard(
    video: VideoEntity,
    isGrid: Boolean,
    isSelected: Boolean,
    isSelectionMode: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onFavoriteToggle: () -> Unit,
    onShare: () -> Unit,
    onRename: () -> Unit,
    onDelete: () -> Unit,
    onAddToPlaylist: () -> Unit,
    onShowInfo: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showMenu by remember { mutableStateOf(false) }
    val episodeBadge = remember(video.title) { EpisodeSorter.getEpisodeBadge(video.title) }
    val context = LocalContext.current
    val density = LocalDensity.current
    val thumbWidthPx = remember(density, isGrid) {
        with(density) { (if (isGrid) 220.dp else 118.dp).roundToPx() }
    }
    val thumbHeightPx = remember(density, isGrid) {
        with(density) { (if (isGrid) 138.dp else 72.dp).roundToPx() }
    }
    val cacheKey = "video_thumb_${video.id}_${video.dateModified}"
    val imageRequest = remember(context, video.id, video.dateModified, video.thumbnailUri, video.path, thumbWidthPx, thumbHeightPx) {
        ImageRequest.Builder(context)
            .data(video.thumbnailUri ?: video.path)
            .size(thumbWidthPx, thumbHeightPx)
            .memoryCacheKey(cacheKey)
            .diskCacheKey(cacheKey)
            .crossfade(false)
            .allowHardware(true)
            .build()
    }

    if (isGrid) {
        Card(
            modifier = modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .combinedClickable(
                    onClick = onClick,
                    onLongClick = onLongClick
                )
                .testTag("video_card_${video.id}"),
            colors = CardDefaults.cardColors(
                containerColor = if (isSelected) CyanNeon.copy(alpha = 0.14f) else SurfaceContainerDark
            ),
            shape = RoundedCornerShape(20.dp),
            border = if (isSelected) {
                BorderStroke(1.8.dp, SelectedCardBorderBrush)
            } else {
                BorderStroke(1.dp, GlassBorder)
            }
        ) {
            Column {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 10f)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    AsyncImage(
                        model = imageRequest,
                        contentDescription = video.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(ThumbnailBottomScrim)
                    )

                    if (isSelectionMode) {
                        Box(
                            modifier = Modifier
                                .padding(8.dp)
                                .size(24.dp)
                                .align(Alignment.TopStart)
                                .background(
                                    if (isSelected) CyanNeon else Color(0x9905070C),
                                    CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = "Selected",
                                    tint = Color(0xFF05070C),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    } else if (episodeBadge != null) {
                        Surface(
                            modifier = Modifier
                                .padding(7.dp)
                                .align(Alignment.TopStart),
                            color = PurpleElectric.copy(alpha = 0.88f),
                            shape = CircleShape
                        ) {
                            Text(
                                text = episodeBadge,
                                color = Color.White,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }

                    if (video.resolutionLabel.isNotBlank()) {
                        Surface(
                            modifier = Modifier
                                .padding(7.dp)
                                .align(Alignment.TopEnd),
                            color = Color(0xB805070C),
                            shape = CircleShape,
                            border = BorderStroke(0.75.dp, Color.White.copy(alpha = 0.16f))
                        ) {
                            Text(
                                text = video.resolutionLabel,
                                color = CyanNeon,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Surface(
                        modifier = Modifier
                            .padding(7.dp)
                            .align(Alignment.BottomEnd),
                        color = Color(0xC205070C),
                        shape = CircleShape
                    ) {
                        Text(
                            text = video.formattedDuration,
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }

                    if (video.watchedPercentage > 0) {
                        LinearProgressIndicator(
                            progress = { video.watchedPercentage / 100f },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(3.dp)
                                .align(Alignment.BottomCenter),
                            color = CyanNeon,
                            trackColor = Color.White.copy(alpha = 0.22f)
                        )
                    }
                }

                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                    Text(
                        text = video.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${video.folder} • ${video.formattedSize}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )

                        Box {
                            IconButton(
                                onClick = { showMenu = true },
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.MoreVert,
                                    contentDescription = "Options",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp)
                                )
                            }

                            if (showMenu) {
                                VideoCardDropdownMenu(
                                    expanded = true,
                                    onDismiss = { showMenu = false },
                                    isFavorite = video.isFavorite,
                                    onFavoriteToggle = onFavoriteToggle,
                                    onShare = onShare,
                                    onRename = onRename,
                                    onDelete = onDelete,
                                    onAddToPlaylist = onAddToPlaylist,
                                    onShowInfo = onShowInfo
                                )
                            }
                        }
                    }
                }
            }
        }
    } else {
        Card(
            modifier = modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .combinedClickable(
                    onClick = onClick,
                    onLongClick = onLongClick
                )
                .testTag("video_card_list_${video.id}"),
            colors = CardDefaults.cardColors(
                containerColor = if (isSelected) CyanNeon.copy(alpha = 0.14f) else SurfaceContainerDark
            ),
            shape = RoundedCornerShape(20.dp),
            border = if (isSelected) {
                BorderStroke(1.8.dp, SelectedCardBorderBrush)
            } else {
                BorderStroke(1.dp, GlassBorder)
            }
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .width(118.dp)
                        .height(72.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    AsyncImage(
                        model = imageRequest,
                        contentDescription = video.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )

                    Surface(
                        modifier = Modifier
                            .padding(5.dp)
                            .align(Alignment.BottomEnd),
                        color = Color(0xC205070C),
                        shape = CircleShape
                    ) {
                        Text(
                            text = video.formattedDuration,
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                        )
                    }

                    if (video.watchedPercentage > 0) {
                        LinearProgressIndicator(
                            progress = { video.watchedPercentage / 100f },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(3.dp)
                                .align(Alignment.BottomCenter),
                            color = CyanNeon,
                            trackColor = Color.White.copy(alpha = 0.22f)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = video.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(5.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (episodeBadge != null) {
                            Surface(
                                color = PurpleElectric.copy(alpha = 0.85f),
                                shape = CircleShape
                            ) {
                                Text(
                                    text = episodeBadge,
                                    color = Color.White,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                )
                            }
                        }
                        if (video.resolutionLabel.isNotBlank()) {
                            Surface(
                                color = CyanNeon.copy(alpha = 0.14f),
                                shape = CircleShape
                            ) {
                                Text(
                                    text = video.resolutionLabel,
                                    color = CyanNeon,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                )
                            }
                        }
                        Text(
                            text = "${video.formattedSize} • ${video.folder}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (video.watchedPercentage > 0) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "${video.watchedPercentage}% watched",
                            color = CyanNeon,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                IconButton(
                    onClick = onFavoriteToggle,
                    modifier = Modifier.size(34.dp)
                ) {
                    Icon(
                        imageVector = if (video.isFavorite) Icons.Default.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = "Favorite",
                        tint = if (video.isFavorite) CoralRed else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(19.dp)
                    )
                }

                Box {
                    IconButton(
                        onClick = { showMenu = true },
                        modifier = Modifier.size(34.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.MoreVert,
                            contentDescription = "Options",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(19.dp)
                        )
                    }

                    if (showMenu) {
                        VideoCardDropdownMenu(
                            expanded = true,
                            onDismiss = { showMenu = false },
                            isFavorite = video.isFavorite,
                            onFavoriteToggle = onFavoriteToggle,
                            onShare = onShare,
                            onRename = onRename,
                            onDelete = onDelete,
                            onAddToPlaylist = onAddToPlaylist,
                            onShowInfo = onShowInfo
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun VideoCardDropdownMenu(
    expanded: Boolean,
    onDismiss: () -> Unit,
    isFavorite: Boolean,
    onFavoriteToggle: () -> Unit,
    onShare: () -> Unit,
    onRename: () -> Unit,
    onDelete: () -> Unit,
    onAddToPlaylist: () -> Unit,
    onShowInfo: () -> Unit
) {
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismiss
    ) {
        DropdownMenuItem(
            text = { Text(if (isFavorite) "Remove Favorite" else "Add to Favorites") },
            onClick = { onDismiss(); onFavoriteToggle() }
        )
        DropdownMenuItem(
            text = { Text("Add to Playlist") },
            onClick = { onDismiss(); onAddToPlaylist() }
        )
        DropdownMenuItem(
            text = { Text("Share Video") },
            onClick = { onDismiss(); onShare() }
        )
        DropdownMenuItem(
            text = { Text("Rename") },
            onClick = { onDismiss(); onRename() }
        )
        DropdownMenuItem(
            text = { Text("Video Info") },
            onClick = { onDismiss(); onShowInfo() }
        )
        DropdownMenuItem(
            text = { Text("Delete Video", color = MaterialTheme.colorScheme.error) },
            onClick = { onDismiss(); onDelete() }
        )
    }
}

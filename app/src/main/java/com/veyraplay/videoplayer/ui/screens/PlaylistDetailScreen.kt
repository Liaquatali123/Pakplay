package com.veyraplay.videoplayer.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.automirrored.filled.PlaylistPlay
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.veyraplay.videoplayer.data.local.entity.VideoEntity
import com.veyraplay.videoplayer.ui.components.EmptyStateView
import com.veyraplay.videoplayer.ui.components.FolderSortBottomSheet
import com.veyraplay.videoplayer.ui.components.VideoCard
import com.veyraplay.videoplayer.ui.components.RenameVideoDialog
import com.veyraplay.videoplayer.ui.components.VideoInfoDialog
import com.veyraplay.videoplayer.ui.theme.CyanNeon
import com.veyraplay.videoplayer.ui.viewmodel.MainViewModel
import com.veyraplay.videoplayer.ui.viewmodel.SortType
import com.veyraplay.videoplayer.util.EpisodeSorter

import androidx.compose.runtime.produceState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaylistDetailScreen(
    playlistId: Long,
    viewModel: MainViewModel,
    onBack: () -> Unit,
    onPlayVideo: (VideoEntity, List<VideoEntity>) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val playlistVideosFlow = remember(playlistId) { viewModel.repository.getVideosInPlaylist(playlistId) }
    val playlistVideos by playlistVideosFlow.collectAsStateWithLifecycle(emptyList())
    val isGridView by viewModel.isGridView.collectAsStateWithLifecycle()
    var selectedVideoForInfo by remember { mutableStateOf<VideoEntity?>(null) }
    var videoToRename by remember { mutableStateOf<VideoEntity?>(null) }
    val playlistTitle by produceState(initialValue = "Playlist", playlistId) {
        value = viewModel.repository.getPlaylistById(playlistId)?.name ?: "Playlist"
    }

    var playlistSort by remember { mutableStateOf(SortType.EPISODE_ASC) }
    var showSortSheet by remember { mutableStateOf(false) }

    val sortedPlaylistVideos by produceState(initialValue = playlistVideos, playlistVideos, playlistSort) {
        value = withContext(Dispatchers.Default) {
            viewModel.sortVideosList(playlistVideos, playlistSort)
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize().testTag("playlist_detail_screen"),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = playlistTitle,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "${sortedPlaylistVideos.size} videos",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = { showSortSheet = true },
                        modifier = Modifier.testTag("sort_playlist_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Sort,
                            contentDescription = "Sort Options",
                            tint = CyanNeon
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (sortedPlaylistVideos.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {
                            if (sortedPlaylistVideos.isNotEmpty()) {
                                onPlayVideo(sortedPlaylistVideos.first(), sortedPlaylistVideos)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CyanNeon, contentColor = Color(0xFF05070C)),
                        shape = androidx.compose.foundation.shape.CircleShape,
                        modifier = Modifier.weight(1f).testTag("play_all_playlist_button")
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Play All", fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = {
                            if (sortedPlaylistVideos.isNotEmpty()) {
                                val shuffled = sortedPlaylistVideos.shuffled()
                                onPlayVideo(shuffled.first(), shuffled)
                            }
                        },
                        shape = androidx.compose.foundation.shape.CircleShape,
                        modifier = Modifier.weight(1f).testTag("shuffle_playlist_button")
                    ) {
                        Icon(Icons.Default.Shuffle, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Shuffle")
                    }
                }

                // Quick Sort Indicator Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Sequence Order",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Surface(
                        onClick = { showSortSheet = true },
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.testTag("playlist_sort_chip")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.SwapVert,
                                contentDescription = null,
                                tint = CyanNeon,
                                modifier = Modifier.size(14.dp)
                            )
                            val sortLabel = when (playlistSort) {
                                SortType.EPISODE_ASC -> "Episode: 1 → 50"
                                SortType.EPISODE_DESC -> "Episode: 50 → 1"
                                SortType.NAME_ASC -> "Name: A to Z"
                                SortType.NAME_DESC -> "Name: Z to A"
                                SortType.DATE_DESC -> "Date: Newest"
                                SortType.DATE_ASC -> "Date: Oldest"
                                SortType.DURATION_DESC -> "Duration: Longest"
                                SortType.DURATION_ASC -> "Duration: Shortest"
                                SortType.SIZE_DESC -> "Size: Largest"
                                SortType.SIZE_ASC -> "Size: Smallest"
                            }
                            Text(
                                text = sortLabel,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = CyanNeon
                            )
                        }
                    }
                }
            }

            Box(modifier = Modifier.weight(1f)) {
                if (sortedPlaylistVideos.isEmpty()) {
                    EmptyStateView(
                        icon = Icons.AutoMirrored.Filled.PlaylistPlay,
                        title = "Playlist is Empty",
                        description = "Add videos to this playlist from your library or folders.",
                        actionButtonText = "Back",
                        onActionClick = onBack
                    )
                } else {
                    if (isGridView) {
                        LazyVerticalGrid(
                            columns = GridCells.Adaptive(minSize = 148.dp),
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 110.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(sortedPlaylistVideos, key = { it.id }) { video ->
                                VideoCard(
                                    video = video,
                                    isGrid = true,
                                    isSelected = false,
                                    isSelectionMode = false,
                                    onClick = { onPlayVideo(video, sortedPlaylistVideos) },
                                    onLongClick = {},
                                    onFavoriteToggle = { viewModel.toggleFavorite(video) },
                                    onShare = { viewModel.shareVideo(context, video) },
                                    onRename = { videoToRename = video },
                                    onDelete = { viewModel.removeVideoFromPlaylist(playlistId, video.id) },
                                    onAddToPlaylist = {},
                                    onShowInfo = { selectedVideoForInfo = video }
                                )
                            }
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 110.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(sortedPlaylistVideos, key = { it.id }) { video ->
                                VideoCard(
                                    video = video,
                                    isGrid = false,
                                    isSelected = false,
                                    isSelectionMode = false,
                                    onClick = { onPlayVideo(video, sortedPlaylistVideos) },
                                    onLongClick = {},
                                    onFavoriteToggle = { viewModel.toggleFavorite(video) },
                                    onShare = { viewModel.shareVideo(context, video) },
                                    onRename = { videoToRename = video },
                                    onDelete = { viewModel.removeVideoFromPlaylist(playlistId, video.id) },
                                    onAddToPlaylist = {},
                                    onShowInfo = { selectedVideoForInfo = video }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showSortSheet) {
        FolderSortBottomSheet(
            currentSort = playlistSort,
            onSortSelected = { playlistSort = it },
            onDismiss = { showSortSheet = false }
        )
    }

    selectedVideoForInfo?.let { video ->
        VideoInfoDialog(
            video = video,
            onDismiss = { selectedVideoForInfo = null },
            onPlay = { onPlayVideo(video, sortedPlaylistVideos) },
            onShare = { viewModel.shareVideo(context, video) },
            onRename = { videoToRename = video },
            onFavoriteToggle = { viewModel.toggleFavorite(video) },
            onAddToPlaylist = {},
            onDelete = { viewModel.removeVideoFromPlaylist(playlistId, video.id) }
        )
    }

    videoToRename?.let { video ->
        RenameVideoDialog(
            currentTitle = video.title,
            onDismiss = { videoToRename = null },
            onRename = { newTitle ->
                viewModel.renameVideo(video, newTitle)
                videoToRename = null
            }
        )
    }
}

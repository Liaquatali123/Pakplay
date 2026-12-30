package com.veyraplay.videoplayer.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.veyraplay.videoplayer.player.PlaybackPositionState
import com.veyraplay.videoplayer.ui.theme.CyanNeon
import com.veyraplay.videoplayer.ui.theme.GlassBorderStrong
import com.veyraplay.videoplayer.ui.theme.GlassDockFill
import com.veyraplay.videoplayer.ui.theme.PurpleAccent
import com.veyraplay.videoplayer.ui.viewmodel.PlayerViewModel
import com.veyraplay.videoplayer.util.FormatUtils
import kotlinx.coroutines.flow.StateFlow

@Composable
fun MiniPlayerBar(
    playerViewModel: PlayerViewModel,
    onExpandToFullScreen: () -> Unit,
    modifier: Modifier = Modifier
) {
    val playerUiState by playerViewModel.playerUiState.collectAsStateWithLifecycle()
    val hasActiveVideo = playerUiState.currentVideoId != 0L || playerUiState.videoUri.isNotBlank()

    AnimatedVisibility(
        visible = hasActiveVideo,
        enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
        exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
        modifier = modifier
    ) {
        val context = LocalContext.current
        val density = LocalDensity.current
        val thumbWidthPx = remember(density) { with(density) { 80.dp.roundToPx() } }
        val thumbHeightPx = remember(density) { with(density) { 48.dp.roundToPx() } }
        val thumbnailData = playerUiState.videoThumbnailUri ?: playerUiState.videoUri
        val thumbRequest = remember(context, playerUiState.currentVideoId, thumbnailData, thumbWidthPx, thumbHeightPx) {
            if (thumbnailData.isBlank()) null
            else ImageRequest.Builder(context)
                .data(thumbnailData)
                .size(thumbWidthPx, thumbHeightPx)
                .memoryCacheKey("mini_thumb_${playerUiState.currentVideoId}")
                .crossfade(false)
                .allowHardware(true)
                .build()
        }

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 6.dp)
                .clip(RoundedCornerShape(24.dp))
                .clickable { onExpandToFullScreen() }
                .testTag("mini_player_bar"),
            color = GlassDockFill,
            shadowElevation = 16.dp,
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, GlassBorderStrong)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp)
                        .padding(start = 8.dp, end = 8.dp, top = 8.dp, bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .width(78.dp)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.Black)
                            .testTag("mini_player_preview"),
                        contentAlignment = Alignment.Center
                    ) {
                        if (thumbRequest != null) {
                            AsyncImage(
                                model = thumbRequest,
                                contentDescription = playerUiState.videoTitle,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color(0x4005070C)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (playerUiState.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = playerUiState.videoTitle.ifEmpty { "Playing Video" },
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(if (playerUiState.isPlaying) CyanNeon else PurpleAccent)
                            )
                            MiniPlayerTimeText(positionStateFlow = playerViewModel.positionState)
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = CyanNeon,
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .clickable { playerViewModel.togglePlayPause() }
                                .testTag("mini_player_play_pause")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (playerUiState.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                    contentDescription = if (playerUiState.isPlaying) "Pause" else "Play",
                                    tint = Color(0xFF05070C),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        IconButton(
                            onClick = { onExpandToFullScreen() },
                            modifier = Modifier
                                .size(34.dp)
                                .testTag("mini_player_fullscreen")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Fullscreen,
                                contentDescription = "Full Screen",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        IconButton(
                            onClick = { playerViewModel.stopPlayback() },
                            modifier = Modifier
                                .size(34.dp)
                                .testTag("mini_player_close")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close and Stop Video",
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                // Sleek inset progress rail inside the floating capsule
                MiniPlayerProgressBar(
                    positionStateFlow = playerViewModel.positionState,
                    modifier = Modifier.padding(start = 18.dp, end = 18.dp, bottom = 6.dp)
                )
            }
        }
    }
}

@Composable
private fun MiniPlayerProgressBar(
    positionStateFlow: StateFlow<PlaybackPositionState>,
    modifier: Modifier = Modifier
) {
    val posState by positionStateFlow.collectAsStateWithLifecycle()
    val progress = if (posState.durationMs > 0L) {
        (posState.currentPositionMs.toFloat() / posState.durationMs.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }
    LinearProgressIndicator(
        progress = { progress },
        modifier = modifier
            .fillMaxWidth()
            .height(3.dp)
            .clip(CircleShape),
        color = CyanNeon,
        trackColor = Color.White.copy(alpha = 0.12f)
    )
}

@Composable
private fun MiniPlayerTimeText(positionStateFlow: StateFlow<PlaybackPositionState>) {
    val posState by positionStateFlow.collectAsStateWithLifecycle()
    Text(
        text = "${FormatUtils.formatTime(posState.currentPositionMs)} / ${FormatUtils.formatTime(posState.durationMs)}",
        style = MaterialTheme.typography.bodySmall,
        fontSize = 11.sp,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

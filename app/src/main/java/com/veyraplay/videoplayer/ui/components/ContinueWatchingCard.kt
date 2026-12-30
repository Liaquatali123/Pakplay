package com.veyraplay.videoplayer.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.veyraplay.videoplayer.data.local.entity.VideoEntity
import com.veyraplay.videoplayer.ui.theme.CyanNeon
import com.veyraplay.videoplayer.ui.theme.GlassBorder
import com.veyraplay.videoplayer.ui.theme.SurfaceContainerDark
import com.veyraplay.videoplayer.ui.theme.ThumbnailBottomScrim

@Composable
fun ContinueWatchingCard(
    video: VideoEntity,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val thumbWidthPx = remember(density) { with(density) { 244.dp.roundToPx() } }
    val thumbHeightPx = remember(density) { with(density) { 142.dp.roundToPx() } }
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

    Card(
        modifier = modifier
            .width(244.dp)
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .testTag("continue_watching_${video.id}"),
        colors = CardDefaults.cardColors(containerColor = SurfaceContainerDark),
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, GlassBorder)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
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

                // Frosted glowing play ring
                Surface(
                    modifier = Modifier
                        .size(44.dp)
                        .align(Alignment.Center),
                    shape = CircleShape,
                    color = Color(0x9905070C),
                    border = BorderStroke(1.5.dp, CyanNeon.copy(alpha = 0.85f))
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = "Resume",
                            tint = CyanNeon,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }

                // Glass % pill badge
                Surface(
                    modifier = Modifier
                        .padding(8.dp)
                        .align(Alignment.BottomEnd),
                    color = Color(0xB805070C),
                    shape = CircleShape,
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f))
                ) {
                    Text(
                        text = "${video.watchedPercentage}%",
                        color = CyanNeon,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }

                // Glowing slim progress rail
                LinearProgressIndicator(
                    progress = { (video.watchedPercentage / 100f).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                        .align(Alignment.BottomCenter),
                    color = CyanNeon,
                    trackColor = Color.White.copy(alpha = 0.18f)
                )
            }

            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
                Text(
                    text = video.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(3.dp))
                val remainingMs = (video.duration - video.resumePosition).coerceAtLeast(0L)
                val remSeconds = remainingMs / 1000L
                val remMins = remSeconds / 60L
                Text(
                    text = if (remMins > 0L) "$remMins min left" else "${remSeconds}s left",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 11.sp
                )
            }
        }
    }
}

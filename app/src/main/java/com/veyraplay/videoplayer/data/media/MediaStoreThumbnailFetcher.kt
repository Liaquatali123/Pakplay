package com.veyraplay.videoplayer.data.media

import android.content.ContentResolver
import android.content.Context
import android.graphics.drawable.BitmapDrawable
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.util.Size
import coil.ImageLoader
import coil.decode.ContentMetadata
import coil.decode.DataSource
import coil.decode.ImageSource
import coil.fetch.DrawableResult
import coil.fetch.FetchResult
import coil.fetch.Fetcher
import coil.fetch.SourceResult
import coil.request.Options
import coil.size.pxOrElse
import kotlinx.coroutines.CancellationException
import okio.buffer
import okio.source

/**
 * Fast thumbnail fetcher for MediaStore video URIs on Android 10 (API 29) and above.
 *
 * Uses [ContentResolver.loadThumbnail], which hits the OS thumbnail cache instead of
 * opening a heavy MediaMetadataRetriever decoder for every scrolling video card.
 * If OS thumbnail generation fails (e.g., unindexed or exotic container), falls back
 * to returning a [SourceResult] so Coil's [coil.decode.VideoFrameDecoder] handles it.
 */
class MediaStoreThumbnailFetcher(
    private val context: Context,
    private val uri: Uri,
    private val options: Options
) : Fetcher {

    @OptIn(coil.annotation.ExperimentalCoilApi::class)
    override suspend fun fetch(): FetchResult {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val width = options.size.width.pxOrElse { DEFAULT_THUMB_WIDTH }.coerceAtLeast(120)
            val height = options.size.height.pxOrElse { DEFAULT_THUMB_HEIGHT }.coerceAtLeast(90)
            try {
                val bitmap = context.contentResolver.loadThumbnail(uri, Size(width, height), null)
                return DrawableResult(
                    drawable = BitmapDrawable(context.resources, bitmap),
                    isSampled = true,
                    dataSource = DataSource.DISK
                )
            } catch (ce: CancellationException) {
                throw ce
            } catch (_: Throwable) {
                // Fall back to streaming source so VideoFrameDecoder can decode it.
            }
        }

        val contentResolver = context.contentResolver
        val inputStream = checkNotNull(contentResolver.openInputStream(uri)) {
            "Unable to open stream for URI: $uri"
        }
        return SourceResult(
            source = ImageSource(
                source = inputStream.source().buffer(),
                context = context,
                metadata = ContentMetadata(uri)
            ),
            mimeType = contentResolver.getType(uri),
            dataSource = DataSource.DISK
        )
    }

    class Factory(private val context: Context) : Fetcher.Factory<Uri> {
        override fun create(data: Uri, options: Options, imageLoader: ImageLoader): Fetcher? {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return null
            if (data.scheme != ContentResolver.SCHEME_CONTENT) return null
            if (data.authority != MediaStore.AUTHORITY) return null
            val path = data.path ?: return null
            if (!path.contains("/video/media/")) return null
            return MediaStoreThumbnailFetcher(context, data, options)
        }
    }

    companion object {
        private const val DEFAULT_THUMB_WIDTH = 480
        private const val DEFAULT_THUMB_HEIGHT = 300
    }
}

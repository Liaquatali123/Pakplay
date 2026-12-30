package com.veyraplay.videoplayer

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.memory.MemoryCache
import coil.disk.DiskCache
import coil.decode.VideoFrameDecoder
import com.veyraplay.videoplayer.data.local.AppDatabase
import com.veyraplay.videoplayer.data.media.MediaStoreThumbnailFetcher
import com.veyraplay.videoplayer.data.preferences.AppSettings
import com.veyraplay.videoplayer.data.repository.VideoRepository
import com.veyraplay.videoplayer.data.scanner.MediaScanner

class VeyraPlayApplication : Application(), ImageLoaderFactory {

    lateinit var database: AppDatabase
        private set

    lateinit var repository: VideoRepository
        private set

    lateinit var appSettings: AppSettings
        private set

    override fun newImageLoader(): ImageLoader {
        val appContext = this
        return ImageLoader.Builder(appContext)
            .memoryCache {
                MemoryCache.Builder(appContext)
                    .maxSizePercent(0.20)
                    .build()
            }
            .diskCache {
                DiskCache.Builder()
                    .directory(appContext.cacheDir.resolve("video_thumbnails"))
                    .maxSizePercent(0.02)
                    .build()
            }
            .components {
                add(MediaStoreThumbnailFetcher.Factory(appContext))
                add(VideoFrameDecoder.Factory())
            }
            .crossfade(false)
            .allowHardware(true)
            .build()
    }

    override fun onCreate() {
        super.onCreate()
        instance = this

        database = AppDatabase.getInstance(this)
        appSettings = AppSettings(this)
        val mediaScanner = MediaScanner(this, database.videoDao())
        repository = VideoRepository(
            videoDao = database.videoDao(),
            playlistDao = database.playlistDao(),
            playbackSettingsDao = database.playbackSettingsDao(),
            mediaScanner = mediaScanner
        )
    }

    companion object {
        lateinit var instance: VeyraPlayApplication
            private set
    }
}

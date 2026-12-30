package com.veyraplay.videoplayer.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.veyraplay.videoplayer.data.local.dao.PlaybackSettingsDao
import com.veyraplay.videoplayer.data.local.dao.PlaylistDao
import com.veyraplay.videoplayer.data.local.dao.VideoDao
import com.veyraplay.videoplayer.data.local.entity.PlaybackSettingsEntity
import com.veyraplay.videoplayer.data.local.entity.PlaylistEntity
import com.veyraplay.videoplayer.data.local.entity.PlaylistItemEntity
import com.veyraplay.videoplayer.data.local.entity.VideoEntity

@Database(
    entities = [
        VideoEntity::class,
        PlaylistEntity::class,
        PlaylistItemEntity::class,
        PlaybackSettingsEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun videoDao(): VideoDao
    abstract fun playlistDao(): PlaylistDao
    abstract fun playbackSettingsDao(): PlaybackSettingsDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "veyraplay_video_player.db"
                ).fallbackToDestructiveMigration(dropAllTables = true).build()
                INSTANCE = instance
                instance
            }
        }
    }
}

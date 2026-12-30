package com.veyraplay.videoplayer.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

import com.veyraplay.videoplayer.util.FormatUtils

@Entity(
    tableName = "videos",
    indices = [
        Index(value = ["path"], unique = true),
        Index(value = ["folder"]),
        Index(value = ["lastPlayed"]),
        Index(value = ["isFavorite"])
    ]
)
data class VideoEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val path: String,
    val title: String,
    val duration: Long = 0L, // in milliseconds
    val size: Long = 0L, // in bytes
    val thumbnailUri: String? = null,
    val folder: String = "",
    val dateAdded: Long = 0L,
    val dateModified: Long = 0L,
    val lastPlayed: Long = 0L,
    val resumePosition: Long = 0L, // in milliseconds
    val watchedPercentage: Int = 0,
    val isFavorite: Boolean = false,
    val width: Int = 0,
    val height: Int = 0,
    val mimeType: String = "video/*"
) {
    val resolutionLabel: String
        get() = FormatUtils.formatResolution(width, height)

    val formattedDuration: String
        get() = FormatUtils.formatTime(duration)

    val formattedSize: String
        get() = FormatUtils.formatSize(size)
}

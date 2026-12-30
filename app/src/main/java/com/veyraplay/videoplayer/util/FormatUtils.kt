package com.veyraplay.videoplayer.util

/**
 * Allocation-light formatting helpers for video cards, folder cards, and player timestamps.
 * Avoids repeated [String.format] / Locale / Formatter allocations during fast scrolling
 * and periodic playback ticks.
 */
object FormatUtils {

    fun formatTime(millis: Long): String {
        val totalSeconds = (millis / 1000L).coerceAtLeast(0L)
        val hours = totalSeconds / 3600L
        val minutes = (totalSeconds % 3600L) / 60L
        val seconds = totalSeconds % 60L
        val sb = StringBuilder(8)
        if (hours > 0L) {
            sb.append(hours).append(':')
        }
        if (minutes < 10L) sb.append('0')
        sb.append(minutes).append(':')
        if (seconds < 10L) sb.append('0')
        sb.append(seconds)
        return sb.toString()
    }

    fun formatSize(bytes: Long): String {
        val safeBytes = bytes.coerceAtLeast(0L)
        val kb = safeBytes / 1024.0
        val mb = kb / 1024.0
        val gb = mb / 1024.0
        return when {
            gb >= 1.0 -> appendFixed(gb, 2, " GB")
            mb >= 1.0 -> appendFixed(mb, 1, " MB")
            else -> appendFixed(kb, 1, " KB")
        }
    }

    fun formatResolution(width: Int, height: Int): String {
        if (width <= 0 || height <= 0) return ""
        val maxDim = maxOf(width, height)
        val minDim = minOf(width, height)
        return when {
            (maxDim >= 7680 && minDim >= 3840) || minDim >= 4320 -> "8K UHD"
            (maxDim >= 3840 && minDim >= 1600) || minDim >= 2160 -> "4K UHD"
            (maxDim >= 2560 && minDim >= 1200) || minDim >= 1440 -> "1440p QHD"
            (maxDim >= 1920 && minDim >= 900) || minDim >= 1080 -> "1080p FHD"
            (maxDim >= 1280 && minDim >= 600) || minDim >= 720 -> "720p HD"
            minDim >= 480 || (maxDim >= 700 && minDim >= 400) -> "480p"
            minDim >= 360 -> "360p"
            else -> "${width}x${height}"
        }
    }

    private fun appendFixed(value: Double, decimals: Int, suffix: String): String {
        val scale = if (decimals == 2) 100L else 10L
        val scaled = Math.round(value * scale)
        val whole = scaled / scale
        val frac = (scaled % scale).let { if (it < 0L) -it else it }
        val sb = StringBuilder(12)
        sb.append(whole).append('.')
        if (decimals == 2 && frac < 10L) {
            sb.append('0')
        }
        sb.append(frac).append(suffix)
        return sb.toString()
    }
}

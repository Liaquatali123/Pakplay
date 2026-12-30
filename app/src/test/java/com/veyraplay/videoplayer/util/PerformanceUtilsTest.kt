package com.veyraplay.videoplayer.util

import com.veyraplay.videoplayer.player.SubtitleCue
import com.veyraplay.videoplayer.player.SubtitleParser
import org.junit.Assert.assertEquals
import org.junit.Test

class PerformanceUtilsTest {

    @Test
    fun formatTimeFormatsCorrectly() {
        assertEquals("00:00", FormatUtils.formatTime(0L))
        assertEquals("00:05", FormatUtils.formatTime(5_000L))
        assertEquals("02:34", FormatUtils.formatTime(154_000L))
        assertEquals("1:05:09", FormatUtils.formatTime(3_909_000L))
        assertEquals("00:00", FormatUtils.formatTime(-1000L))
    }

    @Test
    fun formatSizeFormatsCorrectly() {
        assertEquals("1.0 KB", FormatUtils.formatSize(1024L))
        assertEquals("1.5 MB", FormatUtils.formatSize((1.5 * 1024 * 1024).toLong()))
        assertEquals("2.05 GB", FormatUtils.formatSize((2.05 * 1024 * 1024 * 1024).toLong()))
    }

    @Test
    fun formatResolutionFormatsCorrectly() {
        assertEquals("", FormatUtils.formatResolution(0, 0))
        assertEquals("720p HD", FormatUtils.formatResolution(1280, 720))
        assertEquals("1080p FHD", FormatUtils.formatResolution(1920, 1080))
        assertEquals("4K UHD", FormatUtils.formatResolution(3840, 2160))
    }

    @Test
    fun subtitleBinarySearchFindsCorrectCue() {
        val cues = listOf(
            SubtitleCue(1_000L, 3_000L, "First"),
            SubtitleCue(4_000L, 6_000L, "Second"),
            SubtitleCue(10_000L, 12_000L, "Third")
        )
        assertEquals("", SubtitleParser.findActiveCueText(cues, 500L))
        assertEquals("First", SubtitleParser.findActiveCueText(cues, 1_000L))
        assertEquals("First", SubtitleParser.findActiveCueText(cues, 2_500L))
        assertEquals("", SubtitleParser.findActiveCueText(cues, 3_500L))
        assertEquals("Second", SubtitleParser.findActiveCueText(cues, 5_000L))
        assertEquals("Third", SubtitleParser.findActiveCueText(cues, 12_000L))
        assertEquals("", SubtitleParser.findActiveCueText(cues, 15_000L))
    }

    @Test
    fun episodeSortByEpisodeMatchesCompareOrder() {
        val titles = (1..25).map { "Series - Episode $it.mp4" }.shuffled()
        val asc = EpisodeSorter.sortByEpisode(titles, descending = false) { it }
        val desc = EpisodeSorter.sortByEpisode(titles, descending = true) { it }

        assertEquals((1..25).map { "Series - Episode $it.mp4" }, asc)
        assertEquals((25 downTo 1).map { "Series - Episode $it.mp4" }, desc)
    }
}

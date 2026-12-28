package com.example.playback.controller

import com.example.domain.models.Song

internal object QueueSelection {
    fun targetId(playingId: String?, anchorId: String?, forceRestart: Boolean): String? =
        if (forceRestart) anchorId else playingId ?: anchorId

    fun currentIndex(queue: List<Song>, mediaId: String?, playerIndex: Int): Int {
        // Prefer the exact occurrence for duplicates. Magic Shuffle uses a shorter timeline.
        val item = queue.getOrNull(playerIndex)
        if (item != null && (mediaId == null || item.id == mediaId)) return playerIndex
        return if (mediaId == null) -1 else queue.indexOfFirst { it.id == mediaId }
    }
}

/** Preparing or rebuilding the lookahead must never consume a listener's request. */
internal class MagicRequests {
    private val songs = ArrayDeque<Song>()

    fun playNext(song: Song) = songs.addFirst(song)
    fun append(song: Song) = songs.addLast(song)
    fun upcoming(): Song? = songs.firstOrNull()
    fun clear() = songs.clear()

    fun onStarted(id: String) {
        if (upcoming()?.id == id) songs.removeFirst()
    }
}

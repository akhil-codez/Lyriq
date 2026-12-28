package com.example

import com.example.domain.models.Song
import com.example.playback.controller.MagicRequests
import com.example.playback.controller.QueueSelection
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class QueueSelectionTest {
    private val a = Song("a", "", "A", "", "", 1000)
    private val b = a.copy(id = "b")

    @Test fun explicitStartWinsButRefreshKeepsPlayback() {
        assertEquals("b", QueueSelection.targetId("a", "b", true))
        assertEquals("a", QueueSelection.targetId("a", "b", false))
        assertEquals("b", QueueSelection.targetId(null, "b", false))
    }

    @Test fun duplicateUsesPlayerPositionAndShortTimelineFallsBackToId() {
        val songs = listOf(a, b, a)
        assertEquals(2, QueueSelection.currentIndex(songs, "a", 2))
        assertEquals(1, QueueSelection.currentIndex(songs, "b", 0))
        assertEquals(-1, QueueSelection.currentIndex(songs, "missing", 1))
    }

    @Test fun playNextSurvivesRebuildAndIsConsumedOnlyOnce() {
        val requests = MagicRequests()
        requests.append(a)
        requests.playNext(b)
        assertEquals(b, requests.upcoming())
        requests.onStarted("unrelated")
        assertEquals(b, requests.upcoming())
        requests.onStarted("b")
        assertEquals(a, requests.upcoming())
        requests.onStarted("a")
        assertNull(requests.upcoming())
    }

    @Test fun repeatedRequestsAndReset() {
        val requests = MagicRequests()
        requests.playNext(a)
        requests.playNext(a)
        requests.onStarted("a")
        assertEquals(a, requests.upcoming())
        requests.clear()
        assertNull(requests.upcoming())
    }
}

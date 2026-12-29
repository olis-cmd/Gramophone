package org.akanework.gramophone

import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import org.akanework.gramophone.logic.MediaLibrarySearch
import org.junit.Assert.assertEquals
import org.junit.Test

class MediaLibrarySearchTest {
    private fun song(title: String, artist: String, album: String) =
        MediaItem.Builder()
            .setMediaId(title)
            .setMediaMetadata(
                MediaMetadata.Builder()
                    .setTitle(title)
                    .setArtist(artist)
                    .setAlbumTitle(album)
                    .build()
            )
            .build()

    @Test
    fun titlePrefixRanksBeforeOtherMatchesAndKeepsStableTies() {
        val artistMatch = song("A Song", "Blue Artist", "Other")
        val titleContains = song("The Blue Song", "Someone", "Other")
        val titlePrefixFirst = song("Blue Dawn", "Someone", "Other")
        val titlePrefixSecond = song("Blue Night", "Someone Else", "Other")

        val result = MediaLibrarySearch.filterAndRank(
            listOf(artistMatch, titleContains, titlePrefixFirst, titlePrefixSecond),
            " blue "
        )

        assertEquals(
            listOf(titlePrefixFirst, titlePrefixSecond, titleContains, artistMatch),
            result
        )
    }

    @Test
    fun emptyQueryReturnsOriginalList() {
        val songs = listOf(song("B", "Artist", "Album"), song("A", "Artist", "Album"))
        assertEquals(songs, MediaLibrarySearch.filterAndRank(songs, "  "))
    }

    @Test
    fun albumAndArtistMatchesAreIncluded() {
        val artistMatch = song("Song A", "Blue Artist", "Album A")
        val albumMatch = song("Song B", "Artist B", "Blue Album")

        assertEquals(
            listOf(artistMatch, albumMatch),
            MediaLibrarySearch.filterAndRank(listOf(artistMatch, albumMatch), "blue")
        )
    }

    @Test
    fun multipleWordsCanMatchAcrossTitleAndArtist() {
        val match = song("Softcore", "The Neighbourhood", "Hard to Imagine")
        val wrong = song("Softcore", "Another Band", "Other Album")

        assertEquals(
            listOf(match),
            MediaLibrarySearch.filterAndRank(listOf(wrong, match), "neighbourhood softcore")
        )
    }

    @Test
    fun matchingIgnoresAccentsAndPunctuation() {
        val match = song("Café (Live)", "The Band", "Sessions")

        assertEquals(
            listOf(match),
            MediaLibrarySearch.filterAndRank(listOf(match), "cafe live")
        )
    }

    @Test
    fun everyQueryWordMustMatch() {
        val songs = listOf(
            song("Blue Song", "Artist", "Album"),
            song("Blue Night", "Artist", "Album")
        )

        assertEquals(
            listOf(songs[0]),
            MediaLibrarySearch.filterAndRank(songs, "blue song")
        )
    }

}


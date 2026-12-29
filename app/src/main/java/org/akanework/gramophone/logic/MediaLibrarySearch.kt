/*
 *     Copyright (C) 2026 Akane Foundation
 *
 *     Gramophone is free software: you can redistribute it and/or modify
 *     it under the terms of the GNU General Public License as published by
 *     the Free Software Foundation, either version 3 of the License, or
 *     (at your option) any later version.
 *
 *     Gramophone is distributed in the hope that it will be useful,
 *     but WITHOUT ANY WARRANTY; without even the implied warranty of
 *     MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *     GNU General Public License for more details.
 */

package org.akanework.gramophone.logic

import androidx.media3.common.MediaItem
import java.util.Locale

/** Shared, stable search ranking for the app and Android media-library clients. */
internal object MediaLibrarySearch {
    /**
     * Returns matching songs with the strongest matches first.
     *
     * Every query word must match at least one metadata field, but words may match different
     * fields. For example, "neighbourhood softcore" can match artist + title. Matching ignores
     * case, accents and punctuation. Equal-scored results retain their original order.
     */
    fun filterAndRank(items: List<MediaItem>, rawQuery: String): List<MediaItem> {
        val query = normalize(rawQuery)
        val tokens = query.split(WORD_SEPARATOR).filter(String::isNotEmpty)
        if (tokens.isEmpty()) return items

        return items.mapIndexedNotNull { index, item ->
            val metadata = item.mediaMetadata
            val title = normalize(metadata.title?.toString().orEmpty())
            val artist = normalize(metadata.artist?.toString().orEmpty())
            val album = normalize(metadata.albumTitle?.toString().orEmpty())

            var totalRank = 0
            for (token in tokens) {
                val rank = listOfNotNull(
                    title.matchRank(token, 0),
                    artist.matchRank(token, 2),
                    album.matchRank(token, 4),
                ).minOrNull() ?: return@mapIndexedNotNull null
                totalRank += rank
            }

            // Prefer results where the title contributes, then use the aggregate match quality.
            val titleMatches = tokens.count { title.contains(it) }
            Triple(totalRank - titleMatches, index, item)
        }.sortedWith(
            compareBy<Triple<Int, Int, MediaItem>> { it.first }.thenBy { it.second }
        ).map { it.third }
    }

    private fun normalize(value: String): String =
        java.text.Normalizer.normalize(value.lowercase(Locale.ROOT), java.text.Normalizer.Form.NFD)
            .replace(ACCENT_MARKS, "")
            .replace(WORD_SEPARATOR, " ")
            .trim()

    private fun String.matchRank(query: String, fieldOffset: Int): Int? = when {
        startsWith(query) -> fieldOffset
        contains(query) -> fieldOffset + 1
        else -> null
    }

    private val ACCENT_MARKS = Regex("\\p{M}+")
    private val WORD_SEPARATOR = Regex("[^\\p{L}\\p{N}]+")
}

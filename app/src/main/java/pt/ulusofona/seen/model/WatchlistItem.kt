/*
 * Projeto: Seen
 * Unidade Curricular: Programação para Dispositivos Móveis
 * Autores:
 *  - José Pedro Moreira - a22406337
 *  - Ahmed Al-Majmaie - a22407520
 * Universidade Lusófona - Engenharia Informática
 */
package pt.ulusofona.seen.model

import com.google.firebase.firestore.PropertyName

data class WatchlistItem(
    val imdbId: String = "",
    val title: String = "",
    val year: String = "",
    val type: String = MediaType.MOVIE.name,
    val genre: String = "",
    val runtime: String = "",
    val imdbRating: String = "",
    val plot: String = "",
    val posterUrl: String? = null,
    val fallbackColorHex: Long = 0xFF283E5A,
    val status: String = WatchStatus.WANT_TO_WATCH.name,
    val updatedAt: Long = System.currentTimeMillis(),
    @get:PropertyName("isFavorite")
    @set:PropertyName("isFavorite")
    var isFavorite: Boolean = false,
    val userRating: Int = 0,
)

fun WatchlistItem.toMediaType(): MediaType =
    runCatching { MediaType.valueOf(type) }.getOrDefault(MediaType.MOVIE)

fun WatchlistItem.toWatchStatus(): WatchStatus =
    runCatching { WatchStatus.valueOf(status) }.getOrDefault(WatchStatus.WANT_TO_WATCH)

fun MediaDetail.toWatchlistItem(status: WatchStatus = WatchStatus.WANT_TO_WATCH): WatchlistItem =
    WatchlistItem(
        imdbId = imdbId,
        title = title,
        year = year,
        type = type.name,
        genre = genre,
        runtime = runtime,
        imdbRating = imdbRating,
        plot = plot,
        posterUrl = posterUrl,
        fallbackColorHex = fallbackColorHex,
        status = status.name,
        updatedAt = System.currentTimeMillis()
    )
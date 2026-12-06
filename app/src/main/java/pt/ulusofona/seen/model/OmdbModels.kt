/*
 * Projeto: Seen
 * Unidade Curricular: Programação para Dispositivos Móveis
 * Autores:
 * - José Pedro Moreira - a22406337
 * - Ahmed Al-Majmaie - a22407520
 * Universidade Lusófona - Engenharia Informática
 */
package pt.ulusofona.seen.model

import com.google.gson.annotations.SerializedName

/**
 * Resposta da OMDb API para o endpoint de pesquisa (?s=...).
 */
data class OmdbSearchResponse(
    @SerializedName("Search") val search: List<OmdbSearchItem>? = null,
    @SerializedName("totalResults") val totalResults: String? = null,
    @SerializedName("Response") val response: String? = null,
    @SerializedName("Error") val error: String? = null
)

/**
 * Item individual devolvido na lista de resultados da OMDb API.
 */
data class OmdbSearchItem(
    @SerializedName("imdbID") val imdbId: String? = null,
    @SerializedName("Title") val title: String? = null,
    @SerializedName("Year") val year: String? = null,
    @SerializedName("Type") val type: String? = null,
    @SerializedName("Poster") val poster: String? = null
)

/**
 * Resposta completa da OMDb API para a consulta de detalhes por IMDb ID (?i=...).
 */
data class OmdbDetailResponse(
    @SerializedName("imdbID") val imdbId: String? = null,
    @SerializedName("Title") val title: String? = null,
    @SerializedName("Year") val year: String? = null,
    @SerializedName("Runtime") val runtime: String? = null,
    @SerializedName("Genre") val genre: String? = null,
    @SerializedName("Actors") val actors: String? = null,
    @SerializedName("Plot") val plot: String? = null,
    @SerializedName("Poster") val poster: String? = null,
    @SerializedName("imdbRating") val imdbRating: String? = null,
    @SerializedName("Type") val type: String? = null,
    @SerializedName("totalSeasons") val totalSeasons: String? = null,
    @SerializedName("Response") val response: String? = null,
    @SerializedName("Error") val error: String? = null
)

/**
 * Modelo simplificado para apresentar resultados da OMDb API no ecrã de Pesquisa.
 */
data class MediaSearchItem(
    val imdbId: String,
    val title: String,
    val year: String,
    val type: MediaType,
    val posterUrl: String?,
    val fallbackColorHex: Long
)

/**
 * Modelo de domínio com os detalhes tratados para o ecrã de Detalhes.
 */
data class MediaDetail(
    val imdbId: String,
    val title: String,
    val year: String,
    val type: MediaType,
    val genre: String,
    val runtime: String,
    val plot: String,
    val actors: String,
    val imdbRating: String,
    val totalSeasons: String?,
    val posterUrl: String?,
    val fallbackColorHex: Long
)

private val fallbackPosterColors = listOf(
    0xFF5A3D28,
    0xFF283E5A,
    0xFF33493B,
    0xFF5D3423,
    0xFF1F384D,
    0xFF53284A,
    0xFF263B52,
    0xFF4F2429
)

private fun pickFallbackColor(imdbId: String): Long {
    val index = (imdbId.hashCode() and 0x7fffffff) % fallbackPosterColors.size
    return fallbackPosterColors[index]
}

/**
 * Normaliza campos da OMDb API que possam vir nulos, vazios ou com "N/A".
 */
fun cleanOmdbText(raw: String?, fallback: String = "Não disponível"): String {
    val trimmed = raw?.trim()
    return if (trimmed.isNullOrEmpty() || trimmed.equals("N/A", ignoreCase = true)) {
        fallback
    } else {
        trimmed
    }
}

/**
 * Normaliza o URL do poster da OMDb API, devolvendo null quando é "N/A" ou inválido.
 */
fun cleanOmdbPosterUrl(raw: String?): String? {
    val trimmed = raw?.trim()
    if (trimmed.isNullOrEmpty() || trimmed.equals("N/A", ignoreCase = true)) {
        return null
    }
    return if (trimmed.startsWith("http://")) {
        trimmed.replaceFirst("http://", "https://")
    } else {
        trimmed
    }
}

private fun parseOmdbMediaType(rawType: String?): MediaType =
    if (rawType.equals("series", ignoreCase = true)) MediaType.SERIES else MediaType.MOVIE

/**
 * Converte um resultado bruto da OMDb API para o modelo usado na lista de Pesquisa.
 */
fun OmdbSearchItem.toMediaSearchItem(): MediaSearchItem? {
    val id = imdbId?.trim()?.takeIf { it.isNotEmpty() } ?: return null
    return MediaSearchItem(
        imdbId = id,
        title = cleanOmdbText(title, "Título desconhecido"),
        year = cleanOmdbText(year, "—"),
        type = parseOmdbMediaType(type),
        posterUrl = cleanOmdbPosterUrl(poster),
        fallbackColorHex = pickFallbackColor(id)
    )
}

/**
 * Converte a resposta detalhada da OMDb API para o modelo usado no ecrã de Detalhes.
 */
fun OmdbDetailResponse.toMediaDetail(): MediaDetail? {
    val id = imdbId?.trim()?.takeIf { it.isNotEmpty() } ?: return null
    val mediaType = parseOmdbMediaType(type)
    val seasonsValue = if (mediaType == MediaType.SERIES) {
        totalSeasons?.trim()?.takeIf {
            it.isNotEmpty() && !it.equals("N/A", ignoreCase = true)
        }
    } else {
        null
    }

    return MediaDetail(
        imdbId = id,
        title = cleanOmdbText(title, "Título desconhecido"),
        year = cleanOmdbText(year, "Não disponível"),
        type = mediaType,
        genre = cleanOmdbText(genre),
        runtime = cleanOmdbText(runtime),
        plot = cleanOmdbText(plot, "Sinopse não disponível."),
        actors = cleanOmdbText(actors),
        imdbRating = cleanOmdbText(imdbRating, "N/D"),
        totalSeasons = seasonsValue,
        posterUrl = cleanOmdbPosterUrl(poster),
        fallbackColorHex = pickFallbackColor(id)
    )
}

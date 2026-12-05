/*
 * Projeto: Seen
 * Unidade Curricular: Programação para Dispositivos Móveis
 * Autores:
 * - José Pedro Moreira - a22406337
 * - Ahmed Al-Majmaie - a22407520
 * Universidade Lusófona - Engenharia Informática
 */
package pt.ulusofona.seen.model

/**
 * Tipo de conteúdo multimédia suportado pela aplicação.
 * Preparado para mapear diretamente o campo "Type" da OMDb API ("movie" / "series").
 */
enum class MediaType(val label: String) {
    MOVIE("Filme"),
    SERIES("Série")
}

/**
 * Estado de visualização de um título na watchlist do utilizador.
 */
enum class WatchStatus(val label: String) {
    WANT_TO_WATCH("Quero ver"),
    WATCHING("A ver"),
    WATCHED("Visto")
}

/**
 * Filtro usado no ecrã de Pesquisa.
 */
enum class SearchFilter(val label: String) {
    ALL("Todos"),
    MOVIES("Filmes"),
    SERIES("Séries")
}

/**
 * Modelo de conteúdo (filme ou série) preparado para futura integração com a OMDb API.
 * Nesta etapa utiliza exclusivamente dados de demonstração locais.
 */
data class MediaItem(
    val imdbId: String,
    val title: String,
    val year: String,
    val type: MediaType,
    val genre: String,
    val durationLabel: String,
    val imdbRating: String,
    val synopsis: String,
    val posterUrl: String? = null, // Reservado para carregamento remoto via OMDb API
    val posterColorHex: Long,
    val watchStatus: WatchStatus? = null,
    val progressLabel: String? = null,
    val progressFraction: Float? = null,
    val isRecent: Boolean = false
)

/**
 * Dados básicos do utilizador em sessão de demonstração.
 * A autenticação real com Firebase será implementada na Fase 3.
 */
data class DemoUser(
    val name: String = "Utilizador",
    val email: String = "utilizador@gmail.com"
)

/**
 * Indicadores de resumo apresentados no ecrã Início.
 */
data class DemoStats(
    val moviesWatched: Int,
    val seriesWatched: Int,
    val totalHoursLabel: String
)

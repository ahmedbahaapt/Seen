/*
 * Projeto: Seen
 * Unidade Curricular: Programação para Dispositivos Móveis
 * Autores:
 * - José Pedro Moreira - a22406337
 * - Ahmed Al-Majmaie - a22407520
 * Universidade Lusófona - Engenharia Informática
 */
package pt.ulusofona.seen.data

import pt.ulusofona.seen.model.DemoStats
import pt.ulusofona.seen.model.DemoUser
import pt.ulusofona.seen.model.MediaItem
import pt.ulusofona.seen.model.MediaType
import pt.ulusofona.seen.model.SearchFilter
import pt.ulusofona.seen.model.WatchStatus

/**
 * Fonte de dados de demonstração para a Fase 2 (sem persistência nem chamadas de rede).
 * Na etapa seguinte, os métodos de pesquisa e detalhe serão ligados à OMDb API.
 */
object DemoData {

    // DADOS DE DEMONSTRAÇÃO: Utilizador padrão
    val defaultUser = DemoUser(
        name = "Utilizador",
        email = "utilizador@gmail.com"
    )

    // DADOS DE DEMONSTRAÇÃO: Indicadores do ecrã Início (alinhados com o mockup da Fase 1)
    val homeStats = DemoStats(
        moviesWatched = 24,
        seriesWatched = 8,
        totalHoursLabel = "72h"
    )

    // DADOS DE DEMONSTRAÇÃO: Catálogo local de filmes e séries
    val demoMediaCatalog: List<MediaItem> = listOf(
        MediaItem(
            imdbId = "tt15239678",
            title = "Duna: Parte Dois",
            year = "2024",
            type = MediaType.MOVIE,
            genre = "Ficção Científica, Aventura",
            durationLabel = "2h 46m",
            imdbRating = "8.5",
            synopsis = "Paul Atreides une-se a Chani e aos Fremen enquanto procura vingança contra os conspiradores que destruíram a sua família.",
            posterColorHex = 0xFF5A3D28,
            watchStatus = WatchStatus.WATCHING,
            progressLabel = "1h22 de 2h46",
            progressFraction = 0.49f,
            isRecent = true
        ),
        MediaItem(
            imdbId = "tt1190634",
            title = "The Boys",
            year = "2019",
            type = MediaType.SERIES,
            genre = "Ação, Comédia Negra",
            durationLabel = "4 Temporadas",
            imdbRating = "8.7",
            synopsis = "Um grupo de vigilantes tenta travar super-heróis corruptos que abusam dos seus poderes.",
            posterColorHex = 0xFF283E5A,
            watchStatus = WatchStatus.WATCHING,
            progressLabel = "T4 • Ep. 5 de 8",
            progressFraction = 0.62f
        ),
        MediaItem(
            imdbId = "tt3581920",
            title = "The Last of Us",
            year = "2023",
            type = MediaType.SERIES,
            genre = "Drama, Ação",
            durationLabel = "1 Temporada",
            imdbRating = "8.7",
            synopsis = "Após uma pandemia global destruir a civilização, um sobrevivente endurecido acompanha uma jovem numa viagem pelo país.",
            posterColorHex = 0xFF33493B,
            watchStatus = WatchStatus.WATCHING,
            progressLabel = "T1 • Ep. 6 de 9",
            progressFraction = 0.67f,
            isRecent = true
        ),
        MediaItem(
            imdbId = "tt15398776",
            title = "Oppenheimer",
            year = "2023",
            type = MediaType.MOVIE,
            genre = "Biografia, Drama",
            durationLabel = "3h 00m",
            imdbRating = "8.3",
            synopsis = "A história do físico americano J. Robert Oppenheimer e do seu papel no desenvolvimento da bomba atómica.",
            posterColorHex = 0xFF5D3423,
            watchStatus = WatchStatus.WATCHED,
            progressLabel = "Concluído • 3h 00m",
            progressFraction = 1f
        ),
        MediaItem(
            imdbId = "tt0816692",
            title = "Interestelar",
            year = "2014",
            type = MediaType.MOVIE,
            genre = "Ficção Científica, Drama",
            durationLabel = "2h 49m",
            imdbRating = "8.7",
            synopsis = "Uma equipa de exploradores viaja através de um buraco de minhoca no espaço para garantir a sobrevivência da humanidade.",
            posterColorHex = 0xFF1F384D,
            watchStatus = WatchStatus.WATCHED,
            progressLabel = "Concluído • 2h 49m",
            progressFraction = 1f
        ),
        MediaItem(
            imdbId = "tt0903747",
            title = "Breaking Bad",
            year = "2008",
            type = MediaType.SERIES,
            genre = "Crime, Drama",
            durationLabel = "5 Temporadas",
            imdbRating = "9.5",
            synopsis = "Um professor de química do ensino secundário diagnostica-se com cancro e entra no mundo do crime para assegurar o futuro da família.",
            posterColorHex = 0xFF2B4A37,
            watchStatus = WatchStatus.WATCHED,
            progressLabel = "Concluído • 5 Temporadas",
            progressFraction = 1f
        ),
        MediaItem(
            imdbId = "tt9362722",
            title = "Homem-Aranha: Através do Aranhaverso",
            year = "2023",
            type = MediaType.MOVIE,
            genre = "Animação, Ação",
            durationLabel = "2h 20m",
            imdbRating = "8.6",
            synopsis = "Miles Morales é catapultado através do Multiverso, onde encontra uma equipa de Pessoas-Aranha encarregue de proteger a sua existência.",
            posterColorHex = 0xFF53284A,
            watchStatus = WatchStatus.WANT_TO_WATCH,
            isRecent = true
        ),
        MediaItem(
            imdbId = "tt14452776",
            title = "The Bear",
            year = "2022",
            type = MediaType.SERIES,
            genre = "Comédia, Drama",
            durationLabel = "3 Temporadas",
            imdbRating = "8.6",
            synopsis = "Um jovem chef de alta cozinha regressa a Chicago para gerir a pequena casa de sanduíches da família.",
            posterColorHex = 0xFF263B52,
            watchStatus = WatchStatus.WANT_TO_WATCH,
            isRecent = true
        ),
        MediaItem(
            imdbId = "tt1877830",
            title = "The Batman",
            year = "2022",
            type = MediaType.MOVIE,
            genre = "Ação, Crime",
            durationLabel = "2h 56m",
            imdbRating = "7.8",
            synopsis = "Quando um assassino em série atinge figuras de destaque em Gotham, Batman investiga a corrupção escondida da cidade.",
            posterColorHex = 0xFF4F2429,
            watchStatus = WatchStatus.WANT_TO_WATCH
        ),
        MediaItem(
            imdbId = "tt11280740",
            title = "Severance",
            year = "2022",
            type = MediaType.SERIES,
            genre = "Mistério, Ficção Científica",
            durationLabel = "2 Temporadas",
            imdbRating = "8.7",
            synopsis = "Os colaboradores da Lumon Industries submetem-se a um procedimento que separa as memórias profissionais das memórias pessoais.",
            posterColorHex = 0xFF1F424D,
            watchStatus = null
        )
    )

    /**
     * Devolve os títulos que estão atualmente a ser vistos (secção "Continua a ver").
     */
    fun getContinuingItems(): List<MediaItem> =
        demoMediaCatalog.filter { it.watchStatus == WatchStatus.WATCHING }

    /**
     * Devolve os títulos adicionados recentemente (secção "Adicionados recentemente").
     */
    fun getRecentItems(): List<MediaItem> =
        demoMediaCatalog.filter { it.isRecent }

    /**
     * Devolve os títulos filtrados por estado para o ecrã "A minha lista".
     */
    fun getWatchlistByStatus(status: WatchStatus): List<MediaItem> =
        demoMediaCatalog.filter { it.watchStatus == status }

    /**
     * Pesquisa local sobre os dados de demonstração.
     * Estrutura pensada para ser substituída por uma chamada à OMDb API (?s=query&type=...).
     */
    fun searchMedia(query: String, filter: SearchFilter): List<MediaItem> {
        val normalizedQuery = query.trim()
        return demoMediaCatalog.filter { item ->
            val matchesFilter = when (filter) {
                SearchFilter.ALL -> true
                SearchFilter.MOVIES -> item.type == MediaType.MOVIE
                SearchFilter.SERIES -> item.type == MediaType.SERIES
            }
            val matchesQuery = normalizedQuery.isEmpty() ||
                item.title.contains(normalizedQuery, ignoreCase = true) ||
                item.genre.contains(normalizedQuery, ignoreCase = true) ||
                item.year.contains(normalizedQuery)
            matchesFilter && matchesQuery
        }
    }
}

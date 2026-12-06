/*
 * Projeto: Seen
 * Unidade Curricular: Programação para Dispositivos Móveis
 * Autores:
 * - José Pedro Moreira - a22406337
 * - Ahmed Al-Majmaie - a22407520
 * Universidade Lusófona - Engenharia Informática
 */
package pt.ulusofona.seen.network

import pt.ulusofona.seen.model.OmdbDetailResponse
import pt.ulusofona.seen.model.OmdbSearchResponse
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * Definição dos endpoints da OMDb API utilizados pela aplicação Seen.
 */
interface OmdbApiService {

    /**
     * Pesquisa filmes e séries por título (?s=...).
     * O parâmetro [type] pode ser "movie", "series" ou null para todos.
     */
    @GET(".")
    suspend fun searchTitles(
        @Query("apikey") apiKey: String,
        @Query("s") query: String,
        @Query("type") type: String? = null
    ): OmdbSearchResponse

    /**
     * Obtém os detalhes completos de um título através do respetivo IMDb ID (?i=...).
     */
    @GET(".")
    suspend fun getTitleDetails(
        @Query("apikey") apiKey: String,
        @Query("i") imdbId: String,
        @Query("plot") plot: String = "full"
    ): OmdbDetailResponse
}

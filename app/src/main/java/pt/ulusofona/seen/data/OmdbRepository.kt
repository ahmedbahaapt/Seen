/*
 * Projeto: Seen
 * Unidade Curricular: Programação para Dispositivos Móveis
 * Autores:
 * - José Pedro Moreira - a22406337
 * - Ahmed Al-Majmaie - a22407520
 * Universidade Lusófona - Engenharia Informática
 */
package pt.ulusofona.seen.data

import java.io.IOException
import kotlinx.coroutines.CancellationException
import pt.ulusofona.seen.BuildConfig
import pt.ulusofona.seen.model.MediaDetail
import pt.ulusofona.seen.model.MediaSearchItem
import pt.ulusofona.seen.model.SearchFilter
import pt.ulusofona.seen.model.toMediaDetail
import pt.ulusofona.seen.model.toMediaSearchItem
import pt.ulusofona.seen.network.OmdbApiService
import pt.ulusofona.seen.network.RetrofitClient
import retrofit2.HttpException

/**
 * Repositório responsável por comunicar com a OMDb API e manter cache em memória
 * para evitar pedidos HTTP repetidos durante a sessão.
 */
class OmdbRepository(
    private val apiService: OmdbApiService = RetrofitClient.omdbApiService
) {

    // Cache em memória (sem persistência em disco nesta fase)
    private val detailsCache = mutableMapOf<String, MediaDetail>()
    private val posterCache = mutableMapOf<String, String?>()

    /**
     * Indica se existe uma chave configurada em local.properties / BuildConfig.
     */
    fun hasApiKey(): Boolean = BuildConfig.OMDB_API_KEY.isNotBlank()

    /**
     * Pesquisa títulos na OMDb API de acordo com o texto e filtro selecionado.
     */
    suspend fun searchTitles(query: String, filter: SearchFilter): Result<List<MediaSearchItem>> {
        val apiKey = BuildConfig.OMDB_API_KEY
        if (apiKey.isBlank()) {
            return Result.failure(
                IllegalStateException("Chave da OMDb API não configurada no ficheiro local.properties.")
            )
        }

        val cleanQuery = query.trim()
        if (cleanQuery.isEmpty()) {
            return Result.success(emptyList())
        }

        val apiType = when (filter) {
            SearchFilter.ALL -> null
            SearchFilter.MOVIES -> "movie"
            SearchFilter.SERIES -> "series"
        }

        return try {
            val response = apiService.searchTitles(
                apiKey = apiKey,
                query = cleanQuery,
                type = apiType
            )

            if (response.response.equals("True", ignoreCase = true)) {
                val items = response.search
                    .orEmpty()
                    .mapNotNull { it.toMediaSearchItem() }
                    .distinctBy { it.imdbId }

                // Guarda em cache os posters já obtidos na pesquisa
                items.forEach { item ->
                    if (!posterCache.containsKey(item.imdbId)) {
                        posterCache[item.imdbId] = item.posterUrl
                    }
                }
                Result.success(items)
            } else {
                val apiError = response.error.orEmpty()
                if (apiError.contains("not found", ignoreCase = true)) {
                    Result.success(emptyList())
                } else {
                    Result.failure(Exception(mapOmdbErrorMessage(apiError)))
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: IOException) {
            Result.failure(Exception("Sem ligação à internet ou falha na rede. Tenta novamente."))
        } catch (e: HttpException) {
            Result.failure(Exception("Erro de comunicação com o servidor OMDb (${e.code()})."))
        } catch (e: Exception) {
            Result.failure(Exception("Ocorreu um erro inesperado ao pesquisar títulos."))
        }
    }

    /**
     * Obtém os detalhes completos de um filme ou série pelo seu IMDb ID.
     * Utiliza cache em memória para não repetir pedidos para o mesmo título.
     */
    suspend fun getTitleDetails(imdbId: String): Result<MediaDetail> {
        detailsCache[imdbId]?.let { cached ->
            return Result.success(cached)
        }

        val apiKey = BuildConfig.OMDB_API_KEY
        if (apiKey.isBlank()) {
            return Result.failure(
                IllegalStateException("Chave da OMDb API não configurada no ficheiro local.properties.")
            )
        }

        return try {
            val response = apiService.getTitleDetails(
                apiKey = apiKey,
                imdbId = imdbId
            )

            if (response.response.equals("True", ignoreCase = true)) {
                val detail = response.toMediaDetail()
                    ?: return Result.failure(Exception("Dados do título inválidos."))
                detailsCache[imdbId] = detail
                posterCache[imdbId] = detail.posterUrl
                Result.success(detail)
            } else {
                Result.failure(Exception(mapOmdbErrorMessage(response.error.orEmpty())))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: IOException) {
            Result.failure(Exception("Sem ligação à internet. Não foi possível carregar os detalhes."))
        } catch (e: HttpException) {
            Result.failure(Exception("Erro do servidor OMDb (${e.code()}) ao obter detalhes."))
        } catch (e: Exception) {
            Result.failure(Exception("Ocorreu um erro inesperado ao obter os detalhes."))
        }
    }

    /**
     * Obtém o URL do poster de um título de demonstração a partir da cache ou da OMDb API.
     */
    suspend fun getPosterUrlForImdbId(imdbId: String): String? {
        if (posterCache.containsKey(imdbId)) {
            return posterCache[imdbId]
        }
        val detail = getTitleDetails(imdbId).getOrNull()
        posterCache[imdbId] = detail?.posterUrl
        return detail?.posterUrl
    }

    private fun mapOmdbErrorMessage(rawError: String): String {
        return when {
            rawError.contains("Too many results", ignoreCase = true) ->
                "Pesquisa demasiado abrangente. Escreve mais caracteres."
            rawError.contains("Invalid API key", ignoreCase = true) ->
                "Chave da OMDb API inválida. Verifica o ficheiro local.properties."
            rawError.contains("Request limit", ignoreCase = true) ->
                "Limite diário de pedidos da OMDb API atingido."
            rawError.contains("not found", ignoreCase = true) ||
                rawError.contains("Incorrect IMDb ID", ignoreCase = true) ->
                "Título não encontrado na OMDb."
            rawError.isNotBlank() ->
                "Erro da OMDb API: $rawError"
            else ->
                "Não foi possível obter resposta da OMDb API."
        }
    }
}

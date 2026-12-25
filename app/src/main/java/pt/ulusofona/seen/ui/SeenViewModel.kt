/*
 * Projeto: Seen
 * Unidade Curricular: Programação para Dispositivos Móveis
 * Autores:
 * - José Pedro Moreira - a22406337
 * - Ahmed Al-Majmaie - a22407520
 * Universidade Lusófona - Engenharia Informática
 */
package pt.ulusofona.seen.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import pt.ulusofona.seen.data.DemoData
import pt.ulusofona.seen.data.OmdbRepository
import pt.ulusofona.seen.data.AuthRepository
import pt.ulusofona.seen.model.MediaDetail
import pt.ulusofona.seen.model.MediaSearchItem
import pt.ulusofona.seen.model.SearchFilter

/**
 * Estado da interface do ecrã de Pesquisa.
 */
data class SearchUiState(
    val query: String = "",
    val selectedFilter: SearchFilter = SearchFilter.ALL,
    val isLoading: Boolean = false,
    val results: List<MediaSearchItem> = emptyList(),
    val errorMessage: String? = null,
    val hasSearched: Boolean = false
)

/**
 * Estado da interface do ecrã de Detalhes.
 */
data class DetailUiState(
    val isLoading: Boolean = false,
    val detail: MediaDetail? = null,
    val errorMessage: String? = null
)

/**
 * Estado da interface de Autenticação e sessão atual do utilizador.
 */
data class AuthUiState(
    val isLoading: Boolean = false,
    val isAuthenticated: Boolean = false,
    val userName: String? = null,
    val userEmail: String? = null,
    val errorMessage: String? = null
)

/**
 * ViewModel principal responsável por coordenar os pedidos à OMDb API
 * e gerir o estado de Pesquisa, Detalhes e posters dos itens de demonstração.
 */
class SeenViewModel(
    private val repository: OmdbRepository = OmdbRepository(),
    private val authRepository: AuthRepository = AuthRepository()
) : ViewModel() {

    private val _authState = MutableStateFlow(
        AuthUiState(
            isAuthenticated = authRepository.isLoggedIn(),
            userName = authRepository.currentUser?.displayName,
            userEmail = authRepository.currentUser?.email
        )
    )
    val authState: StateFlow<AuthUiState> = _authState.asStateFlow()

    private val _searchState = MutableStateFlow(SearchUiState())
    val searchState: StateFlow<SearchUiState> = _searchState.asStateFlow()

    private val _detailState = MutableStateFlow(DetailUiState())
    val detailState: StateFlow<DetailUiState> = _detailState.asStateFlow()

    private val _demoPosters = MutableStateFlow<Map<String, String?>>(emptyMap())
    val demoPosters: StateFlow<Map<String, String?>> = _demoPosters.asStateFlow()

    private var searchJob: Job? = null
    private var detailJob: Job? = null
    private var demoPostersLoaded = false

    fun clearAuthError() {
        _authState.update { it.copy(errorMessage = null) }
    }

    fun login(email: String, password: String, onSuccess: () -> Unit = {}) {
        if (email.isBlank() || password.isBlank()) {
            _authState.update { it.copy(errorMessage = "Preenche o email e a palavra-passe.") }
            return
        }

        viewModelScope.launch {
            _authState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = authRepository.login(email, password)
            result.fold(
                onSuccess = { user ->
                    _authState.value = AuthUiState(
                        isLoading = false,
                        isAuthenticated = true,
                        userName = user.displayName,
                        userEmail = user.email,
                        errorMessage = null
                    )
                    onSuccess()
                },
                onFailure = { error ->
                    _authState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.localizedMessage ?: "Erro ao iniciar sessão."
                        )
                    }
                }
            )
        }
    }

    fun register(name: String, email: String, password: String, onSuccess: () -> Unit = {}) {
        if (name.isBlank() || email.isBlank() || password.isBlank()) {
            _authState.update { it.copy(errorMessage = "Preenche todos os campos.") }
            return
        }
        if (password.length < 6) {
            _authState.update { it.copy(errorMessage = "A palavra-passe deve ter pelo menos 6 caracteres.") }
            return
        }

        viewModelScope.launch {
            _authState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = authRepository.register(name, email, password)
            result.fold(
                onSuccess = { user ->
                    _authState.value = AuthUiState(
                        isLoading = false,
                        isAuthenticated = true,
                        userName = name.trim(),
                        userEmail = user.email,
                        errorMessage = null
                    )
                    onSuccess()
                },
                onFailure = { error ->
                    _authState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.localizedMessage ?: "Erro ao criar conta."
                        )
                    }
                }
            )
        }
    }

    fun logout() {
        authRepository.logout()
        _authState.value = AuthUiState(isAuthenticated = false)
    }

    init {
        loadDemoPostersIfPossible()
    }

    /**
     * Atualiza o termo de pesquisa aplicando um pequeno atraso (debounce)
     * para evitar pedidos HTTP excessivos enquanto o utilizador escreve.
     */
    fun onSearchQueryChange(newQuery: String) {
        _searchState.update { it.copy(query = newQuery, errorMessage = null) }
        scheduleSearch(immediate = false)
    }

    /**
     * Atualiza o filtro de tipo (Todos, Filmes, Séries) e repete a pesquisa se houver texto.
     */
    fun onSearchFilterChange(newFilter: SearchFilter) {
        if (_searchState.value.selectedFilter == newFilter) return
        _searchState.update { it.copy(selectedFilter = newFilter, errorMessage = null) }
        scheduleSearch(immediate = true)
    }

    /**
     * Executa a pesquisa imediatamente (por exemplo ao premir pesquisar no teclado ou tentar novamente).
     */
    fun submitSearch() {
        scheduleSearch(immediate = true)
    }

    private fun scheduleSearch(immediate: Boolean) {
        searchJob?.cancel()

        val currentQuery = _searchState.value.query.trim()
        val currentFilter = _searchState.value.selectedFilter

        if (currentQuery.isEmpty()) {
            _searchState.update {
                it.copy(
                    isLoading = false,
                    results = emptyList(),
                    errorMessage = null,
                    hasSearched = false
                )
            }
            return
        }

        // Exige pelo menos 2 caracteres antes de enviar pedido automático para a OMDb
        if (!immediate && currentQuery.length < 2) {
            _searchState.update {
                it.copy(
                    isLoading = false,
                    results = emptyList(),
                    errorMessage = null,
                    hasSearched = false
                )
            }
            return
        }

        searchJob = viewModelScope.launch {
            if (!immediate) {
                delay(450)
            }
            _searchState.update { it.copy(isLoading = true, errorMessage = null) }

            val result = repository.searchTitles(currentQuery, currentFilter)
            result.fold(
                onSuccess = { items ->
                    _searchState.update {
                        it.copy(
                            isLoading = false,
                            results = items,
                            errorMessage = null,
                            hasSearched = true
                        )
                    }
                },
                onFailure = { error ->
                    _searchState.update {
                        it.copy(
                            isLoading = false,
                            results = emptyList(),
                            errorMessage = error.message ?: "Erro ao pesquisar na OMDb API.",
                            hasSearched = true
                        )
                    }
                }
            )
        }
    }

    /**
     * Carrega os detalhes completos de um filme ou série a partir do respetivo IMDb ID.
     */
    fun loadDetails(imdbId: String) {
        detailJob?.cancel()
        detailJob = viewModelScope.launch {
            _detailState.value = DetailUiState(isLoading = true)
            val result = repository.getTitleDetails(imdbId)
            result.fold(
                onSuccess = { detail ->
                    _detailState.value = DetailUiState(
                        isLoading = false,
                        detail = detail,
                        errorMessage = null
                    )
                },
                onFailure = { error ->
                    _detailState.value = DetailUiState(
                        isLoading = false,
                        detail = null,
                        errorMessage = error.message ?: "Erro ao carregar detalhes."
                    )
                }
            )
        }
    }

    /**
     * Carrega uma única vez os posters reais dos itens de demonstração (Início e Lista)
     * utilizando os respetivos IMDb IDs, caso exista chave configurada.
     */
    private fun loadDemoPostersIfPossible() {
        if (demoPostersLoaded || !repository.hasApiKey()) return
        demoPostersLoaded = true

        viewModelScope.launch {
            DemoData.demoMediaCatalog.forEach { demoItem ->
                val posterUrl = repository.getPosterUrlForImdbId(demoItem.imdbId)
                if (posterUrl != null) {
                    _demoPosters.update { current ->
                        current + (demoItem.imdbId to posterUrl)
                    }
                }
            }
        }
    }
}

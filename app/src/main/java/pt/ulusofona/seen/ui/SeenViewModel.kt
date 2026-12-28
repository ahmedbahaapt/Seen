/*
 * Projeto: Seen
 * Unidade Curricular: Programação para Dispositivos Móveis
 * Autores:
 *  - José Pedro Moreira - a22406337
 *  - Ahmed Al-Majmaie - a22407520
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
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import pt.ulusofona.seen.data.AuthRepository
import pt.ulusofona.seen.data.DemoData
import pt.ulusofona.seen.data.OmdbRepository
import pt.ulusofona.seen.data.WatchlistRepository
import pt.ulusofona.seen.model.MediaDetail
import pt.ulusofona.seen.model.MediaSearchItem
import pt.ulusofona.seen.model.SearchFilter
import pt.ulusofona.seen.model.WatchStatus
import pt.ulusofona.seen.model.WatchlistItem
import pt.ulusofona.seen.model.toWatchlistItem

data class SearchUiState(
    val query: String = "",
    val selectedFilter: SearchFilter = SearchFilter.ALL,
    val isLoading: Boolean = false,
    val results: List<MediaSearchItem> = emptyList(),
    val errorMessage: String? = null,
    val hasSearched: Boolean = false
)

data class DetailUiState(
    val isLoading: Boolean = false,
    val detail: MediaDetail? = null,
    val errorMessage: String? = null
)

data class AuthUiState(
    val isLoading: Boolean = false,
    val isAuthenticated: Boolean = false,
    val userName: String? = null,
    val userEmail: String? = null,
    val errorMessage: String? = null
)

/**
 * Estado da interface para a edição de perfil do utilizador.
 */
data class ProfileUiState(
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class SeenViewModel(
    private val repository: OmdbRepository = OmdbRepository(),
    private val authRepository: AuthRepository = AuthRepository(),
    private val watchlistRepository: WatchlistRepository = WatchlistRepository()
) : ViewModel() {

    private val _authState = MutableStateFlow(
        AuthUiState(
            isAuthenticated = authRepository.isLoggedIn(),
            userName = authRepository.currentUser?.displayName,
            userEmail = authRepository.currentUser?.email
        )
    )
    val authState: StateFlow<AuthUiState> = _authState.asStateFlow()

    private val _profileState = MutableStateFlow(ProfileUiState())
    val profileState: StateFlow<ProfileUiState> = _profileState.asStateFlow()

    private val _watchlist = MutableStateFlow<List<WatchlistItem>>(emptyList())
    val watchlist: StateFlow<List<WatchlistItem>> = _watchlist.asStateFlow()

    private val _searchState = MutableStateFlow(SearchUiState())
    val searchState: StateFlow<SearchUiState> = _searchState.asStateFlow()

    private val _detailState = MutableStateFlow(DetailUiState())
    val detailState: StateFlow<DetailUiState> = _detailState.asStateFlow()

    private val _demoPosters = MutableStateFlow(emptyMap<String, String?>())
    val demoPosters = _demoPosters.asStateFlow()

    private var watchlistJob: Job? = null
    private var searchJob: Job? = null
    private var detailJob: Job? = null
    private var demoPostersLoaded = false

    init {
        loadDemoPostersIfPossible()
        authRepository.currentUser?.uid?.let { uid ->
            startObservingWatchlist(uid)
            refreshUserName(uid)
        }
    }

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
                    startObservingWatchlist(user.uid)
                    refreshUserName(user.uid)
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
                    startObservingWatchlist(user.uid)
                    refreshUserName(user.uid)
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

    /**
     * Atualiza o nome do utilizador autenticado no Firebase e sincroniza o estado da UI.
     */
    fun updateProfileName(newName: String, onSuccess: () -> Unit = {}) {
        val cleanName = newName.trim()
        if (cleanName.isEmpty()) {
            _profileState.update {
                it.copy(errorMessage = "O nome não pode estar vazio.", successMessage = null)
            }
            return
        }
        if (!_authState.value.isAuthenticated) {
            _profileState.update {
                it.copy(
                    errorMessage = "Inicia sessão com uma conta para guardar alterações no perfil.",
                    successMessage = null
                )
            }
            return
        }

        viewModelScope.launch {
            _profileState.value = ProfileUiState(isSaving = true)
            val result = authRepository.updateUserName(cleanName)
            result.fold(
                onSuccess = { savedName ->
                    _authState.update { it.copy(userName = savedName) }
                    _profileState.value = ProfileUiState(
                        isSaving = false,
                        errorMessage = null,
                        successMessage = "Nome atualizado com sucesso."
                    )
                    onSuccess()
                },
                onFailure = { error ->
                    _profileState.value = ProfileUiState(
                        isSaving = false,
                        errorMessage = error.localizedMessage ?: "Erro ao atualizar o nome do utilizador.",
                        successMessage = null
                    )
                }
            )
        }
    }

    /**
     * Limpa as mensagens de erro ou sucesso associadas à edição de perfil.
     */
    fun clearProfileMessages() {
        _profileState.update { it.copy(errorMessage = null, successMessage = null) }
    }

    private fun refreshUserName(uid: String) {
        viewModelScope.launch {
            val storedName = authRepository.getUserName(uid)
            if (!storedName.isNullOrBlank()) {
                _authState.update { current ->
                    if (current.isAuthenticated) current.copy(userName = storedName) else current
                }
            }
        }
    }

    /**
     * Termina a sessão Firebase e limpa os dados do utilizador anterior em memória,
     * preservando os registos guardados no Firestore.
     */
    fun logout() {
        watchlistJob?.cancel()
        _watchlist.value = emptyList()
        _profileState.value = ProfileUiState()
        authRepository.logout()
        _authState.value = AuthUiState(isAuthenticated = false)
    }

    private fun startObservingWatchlist(uid: String) {
        watchlistJob?.cancel()
        watchlistJob = viewModelScope.launch {
            watchlistRepository.observeWatchlist(uid)
                .catch { _watchlist.value = emptyList() }
                .collect { items ->
                    _watchlist.value = items
                }
        }
    }

    fun addToWatchlist(detail: MediaDetail, status: WatchStatus = WatchStatus.WANT_TO_WATCH) {
        val uid = authRepository.currentUser?.uid ?: return
        viewModelScope.launch {
            watchlistRepository.saveItem(uid, detail.toWatchlistItem(status))
        }
    }

    fun updateWatchStatus(imdbId: String, status: WatchStatus) {
        val uid = authRepository.currentUser?.uid ?: return
        viewModelScope.launch {
            watchlistRepository.updateStatus(uid, imdbId, status)
        }
    }

    fun removeFromWatchlist(imdbId: String) {
        val uid = authRepository.currentUser?.uid ?: return
        viewModelScope.launch {
            watchlistRepository.removeItem(uid, imdbId)
        }
    }
    fun updateFavorite(imdbId: String, isFavorite: Boolean) {
        val uid = authRepository.currentUser?.uid ?: return
        viewModelScope.launch {
            watchlistRepository.updateFavorite(uid, imdbId, isFavorite)
        }
    }

    fun updateRating(imdbId: String, rating: Int) {
        val uid = authRepository.currentUser?.uid ?: return
        viewModelScope.launch {
            watchlistRepository.updateRating(uid, imdbId, rating)
        }
    }

    fun onSearchQueryChange(newQuery: String) {
        _searchState.update { it.copy(query = newQuery, errorMessage = null) }
        scheduleSearch(immediate = false)
    }

    fun onSearchFilterChange(newFilter: SearchFilter) {
        if (_searchState.value.selectedFilter == newFilter) return
        _searchState.update { it.copy(selectedFilter = newFilter, errorMessage = null) }
        scheduleSearch(immediate = true)
    }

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
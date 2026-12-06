/*
 * Projeto: Seen
 * Unidade Curricular: Programação para Dispositivos Móveis
 * Autores:
 * - José Pedro Moreira - a22406337
 * - Ahmed Al-Majmaie - a22407520
 * Universidade Lusófona - Engenharia Informática
 */
package pt.ulusofona.seen.ui

import androidx.compose.runtime.Composable
import pt.ulusofona.seen.data.DemoData
import pt.ulusofona.seen.model.DemoUser
import pt.ulusofona.seen.model.SearchFilter

/**
 * Pontos de entrada compatíveis para os quatro ecrãs principais definidos inicialmente.
 * As implementações detalhadas encontram-se separadas no pacote ui.screens.
 */
@Composable
fun HomeScreen(
    user: DemoUser = DemoData.defaultUser,
    demoPosters: Map<String, String?> = emptyMap(),
    onItemClick: (String) -> Unit = {},
    onNavigateToProfile: () -> Unit = {},
    onNavigateToList: () -> Unit = {}
) {
    pt.ulusofona.seen.ui.screens.HomeScreen(
        user = user,
        demoPosters = demoPosters,
        onItemClick = onItemClick,
        onNavigateToProfile = onNavigateToProfile,
        onNavigateToList = onNavigateToList
    )
}

@Composable
fun SearchScreen(
    searchState: SearchUiState = SearchUiState(),
    onQueryChange: (String) -> Unit = {},
    onFilterChange: (SearchFilter) -> Unit = {},
    onSearchSubmit: () -> Unit = {},
    onItemClick: (String) -> Unit = {},
    onNavigateToProfile: () -> Unit = {}
) {
    pt.ulusofona.seen.ui.screens.SearchScreen(
        searchState = searchState,
        onQueryChange = onQueryChange,
        onFilterChange = onFilterChange,
        onSearchSubmit = onSearchSubmit,
        onItemClick = onItemClick,
        onNavigateToProfile = onNavigateToProfile
    )
}

@Composable
fun WatchlistScreen(
    demoPosters: Map<String, String?> = emptyMap(),
    onItemClick: (String) -> Unit = {},
    onNavigateToProfile: () -> Unit = {}
) {
    pt.ulusofona.seen.ui.screens.WatchlistScreen(
        demoPosters = demoPosters,
        onItemClick = onItemClick,
        onNavigateToProfile = onNavigateToProfile
    )
}

@Composable
fun ProfileScreen(
    user: DemoUser = DemoData.defaultUser,
    onLogout: () -> Unit = {}
) {
    pt.ulusofona.seen.ui.screens.ProfileScreen(
        user = user,
        onLogout = onLogout
    )
}
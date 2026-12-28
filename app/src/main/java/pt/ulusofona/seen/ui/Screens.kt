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
fun ProfileScreen(
    user: DemoUser = DemoData.defaultUser,
    isAuthenticated: Boolean = false,
    profileState: ProfileUiState = ProfileUiState(),
    onUpdateName: (String, () -> Unit) -> Unit = { _, _ -> },
    onClearProfileMessages: () -> Unit = {},
    onLogout: () -> Unit = {}
) {
    pt.ulusofona.seen.ui.screens.ProfileScreen(
        user = user,
        isAuthenticated = isAuthenticated,
        profileState = profileState,
        onUpdateName = onUpdateName,
        onClearProfileMessages = onClearProfileMessages,
        onLogout = onLogout
    )
}
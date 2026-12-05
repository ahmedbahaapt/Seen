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

/**
 * Pontos de entrada compatíveis para os quatro ecrãs principais definidos inicialmente.
 * As implementações detalhadas encontram-se separadas no pacote ui.screens.
 */
@Composable
fun HomeScreen(
    user: DemoUser = DemoData.defaultUser,
    onNavigateToProfile: () -> Unit = {},
    onNavigateToList: () -> Unit = {}
) {
    pt.ulusofona.seen.ui.screens.HomeScreen(
        user = user,
        onNavigateToProfile = onNavigateToProfile,
        onNavigateToList = onNavigateToList
    )
}

@Composable
fun SearchScreen(
    onNavigateToProfile: () -> Unit = {}
) {
    pt.ulusofona.seen.ui.screens.SearchScreen(
        onNavigateToProfile = onNavigateToProfile
    )
}

@Composable
fun WatchlistScreen(
    onNavigateToProfile: () -> Unit = {}
) {
    pt.ulusofona.seen.ui.screens.WatchlistScreen(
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
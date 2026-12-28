/*
 * Projeto: Seen
 * Unidade Curricular: Programação para Dispositivos Móveis
 * Autores:
 *  - José Pedro Moreira - a22406337
 *  - Ahmed Al-Majmaie - a22407520
 * Universidade Lusófona - Engenharia Informática
 */
package pt.ulusofona.seen

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import pt.ulusofona.seen.data.DemoData
import pt.ulusofona.seen.model.DemoUser
import pt.ulusofona.seen.model.toWatchStatus
import pt.ulusofona.seen.ui.screens.HomeScreen
import pt.ulusofona.seen.ui.ProfileScreen
import pt.ulusofona.seen.ui.SearchScreen
import pt.ulusofona.seen.ui.SeenViewModel
import pt.ulusofona.seen.ui.screens.AuthScreen
import pt.ulusofona.seen.ui.screens.DetailScreen
import pt.ulusofona.seen.ui.screens.WatchlistScreen
import pt.ulusofona.seen.ui.theme.SeenBackground
import pt.ulusofona.seen.ui.theme.SeenNavBarBackground
import pt.ulusofona.seen.ui.theme.SeenPrimary
import pt.ulusofona.seen.ui.theme.SeenTextPrimary
import pt.ulusofona.seen.ui.theme.SeenTextSecondary
import pt.ulusofona.seen.ui.theme.SeenTheme


data class BottomNavItem(
    val route: String,
    val label: String,
    val icon: ImageVector
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        setContent {
            SeenTheme {
                SeenApp()
            }
        }
    }
}

@Composable
fun SeenApp(
    seenViewModel: SeenViewModel = viewModel()
) {
    val navController = rememberNavController()
    val authState by seenViewModel.authState.collectAsState()
    val profileState by seenViewModel.profileState.collectAsState()
    val watchlist by seenViewModel.watchlist.collectAsState()
    val searchState by seenViewModel.searchState.collectAsState()
    val detailState by seenViewModel.detailState.collectAsState()


    val startDestination = remember {
        if (seenViewModel.authState.value.isAuthenticated) "inicio" else "auth"
    }

    val activeUser = if (authState.isAuthenticated) {
        DemoUser(
            name = authState.userName?.takeIf { it.isNotBlank() } ?: "Utilizador",
            email = authState.userEmail.orEmpty()
        )
    } else {
        DemoData.defaultUser
    }

    val items = listOf(
        BottomNavItem("inicio", "Início", Icons.Default.Home),
        BottomNavItem("pesquisa", "Pesquisa", Icons.Default.Search),
        BottomNavItem("lista", "Lista", Icons.AutoMirrored.Filled.List),
        BottomNavItem("perfil", "Perfil", Icons.Default.Person)
    )
    val bottomRoutes = items.map { it.route }.toSet()

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    Scaffold(
        containerColor = SeenBackground,
        bottomBar = {
            if (currentRoute in bottomRoutes) {
                NavigationBar(
                    containerColor = SeenNavBarBackground
                ) {
                    items.forEach { item ->
                        NavigationBarItem(
                            selected = currentRoute == item.route,
                            onClick = { navigateToMainTab(navController, item.route) },
                            icon = { Icon(item.icon, contentDescription = item.label) },
                            label = { Text(item.label) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = SeenTextPrimary,
                                selectedTextColor = SeenTextPrimary,
                                indicatorColor = SeenPrimary,
                                unselectedIconColor = SeenTextSecondary,
                                unselectedTextColor = SeenTextSecondary
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("auth") {
                AuthScreen(
                    authState = authState,
                    onLogin = { email, password ->
                        seenViewModel.login(email, password) {
                            navController.navigate("inicio") {
                                popUpTo("auth") { inclusive = true }
                                launchSingleTop = true
                            }
                        }
                    },
                    onRegister = { name, email, password ->
                        seenViewModel.register(name, email, password) {
                            navController.navigate("inicio") {
                                popUpTo("auth") { inclusive = true }
                                launchSingleTop = true
                            }
                        }
                    },
                    onClearError = seenViewModel::clearAuthError,
                    onEnterDemo = {
                        navController.navigate("inicio") {
                            popUpTo("auth") { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                )
            }
            composable("inicio") {
                HomeScreen(
                    user = activeUser,
                    watchlist = watchlist,
                    onItemClick = { imdbId ->
                        navController.navigate("detalhes/$imdbId")
                    },
                    onNavigateToProfile = { navigateToMainTab(navController, "perfil") },
                    onNavigateToList = { navigateToMainTab(navController, "lista") }
                )
            }
            composable("pesquisa") {
                SearchScreen(
                    searchState = searchState,
                    onQueryChange = seenViewModel::onSearchQueryChange,
                    onFilterChange = seenViewModel::onSearchFilterChange,
                    onSearchSubmit = seenViewModel::submitSearch,
                    onItemClick = { imdbId ->
                        navController.navigate("detalhes/$imdbId")
                    },
                    onNavigateToProfile = { navigateToMainTab(navController, "perfil") }
                )
            }
            composable("lista") {
                WatchlistScreen(
                    watchlist = watchlist,
                    onItemClick = { imdbId ->
                        navController.navigate("detalhes/$imdbId")
                    },
                    onUpdateWatchStatus = seenViewModel::updateWatchStatus,
                    onToggleFavorite = seenViewModel::updateFavorite,
                    onRemoveFromWatchlist = seenViewModel::removeFromWatchlist,
                    onNavigateToProfile = { navigateToMainTab(navController, "perfil") }
                )
            }
            composable("perfil") {
                ProfileScreen(
                    user = activeUser,
                    isAuthenticated = authState.isAuthenticated,
                    profileState = profileState,
                    onUpdateName = seenViewModel::updateProfileName,
                    onClearProfileMessages = seenViewModel::clearProfileMessages,
                    onLogout = {
                        seenViewModel.logout()
                        navController.navigate("auth") {
                            popUpTo(0) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                )
            }

            composable(
                route = "detalhes/{imdbId}",
                arguments = listOf(navArgument("imdbId") { type = NavType.StringType })
            ) { backStackEntry ->
                val imdbId = backStackEntry.arguments?.getString("imdbId").orEmpty()
                val watchlistItem = watchlist.find { it.imdbId == imdbId }
                DetailScreen(
                    imdbId = imdbId,
                    detailState = detailState,
                    currentWatchStatus = watchlistItem?.toWatchStatus(),
                    isFavorite = watchlistItem?.isFavorite ?: false,
                    userRating = watchlistItem?.userRating ?: 0,
                    onLoadDetails = seenViewModel::loadDetails,
                    onAddToWatchlist = seenViewModel::addToWatchlist,
                    onUpdateWatchStatus = seenViewModel::updateWatchStatus,
                    onToggleFavorite = seenViewModel::updateFavorite,
                    onUpdateRating = seenViewModel::updateRating,
                    onRemoveFromWatchlist = seenViewModel::removeFromWatchlist,
                    onBackClick = { navController.popBackStack() }
                )
            }
        }
    }
}

private fun navigateToMainTab(navController: NavHostController, route: String) {
    navController.navigate(route) {
        popUpTo("inicio") {
            saveState = true
        }
        launchSingleTop = true
        restoreState = true
    }
}
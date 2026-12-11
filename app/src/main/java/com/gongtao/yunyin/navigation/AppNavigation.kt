package com.gongtao.yunyin.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.gongtao.yunyin.data.UserPreferences
import com.gongtao.yunyin.player.PlayerViewModel
import com.gongtao.yunyin.ui.screen.CommentScreen
import com.gongtao.yunyin.ui.screen.DiscoverScreen
import com.gongtao.yunyin.ui.screen.FavoritePlaylistsScreen
import com.gongtao.yunyin.ui.screen.FavoriteScreen
import com.gongtao.yunyin.ui.screen.HomeScreen
import com.gongtao.yunyin.ui.screen.LocalMusicScreen
import com.gongtao.yunyin.ui.screen.LoginScreen
import com.gongtao.yunyin.ui.screen.LyricsScreen
import com.gongtao.yunyin.ui.screen.PlayerScreen
import com.gongtao.yunyin.ui.screen.PlaylistDetailScreen
import com.gongtao.yunyin.ui.screen.PlaylistSquareScreen
import com.gongtao.yunyin.ui.screen.ProfileScreen
import com.gongtao.yunyin.ui.screen.QueueScreen
import com.gongtao.yunyin.ui.screen.RankingScreen
import com.gongtao.yunyin.ui.screen.RecentScreen
import com.gongtao.yunyin.ui.screen.SearchScreen
import com.gongtao.yunyin.ui.screen.SettingsScreen

private data class TopLevelRoute(val route: String, val label: String, val icon: androidx.compose.ui.graphics.vector.ImageVector)

private val topLevelRoutes = listOf(
    TopLevelRoute("home", "首页", Icons.Filled.Home),
    TopLevelRoute("discover", "发现", Icons.Filled.Search),
    TopLevelRoute("profile", "我的", Icons.Filled.Person)
)

/** 应用总导航图：三个主 Tab + 若干二级页面。 */
@Composable
fun AppNavigation(player: PlayerViewModel, preferences: UserPreferences) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (topLevelRoutes.any { route -> currentDestination?.hierarchy?.any { it.route == route.route } == true }) {
                NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                    topLevelRoutes.forEach { route ->
                        val selected = currentDestination?.hierarchy?.any { it.route == route.route } == true
                        NavigationBarItem(
                            icon = { Icon(route.icon, contentDescription = route.label) },
                            label = { Text(route.label) },
                            selected = selected,
                            onClick = {
                                navController.navigate(route.route) {
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        )
                    }
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = "home",
            modifier = Modifier.padding(padding)
        ) {
            composable("home") { HomeScreen(navController, player) }
            composable("discover") { DiscoverScreen(navController, player) }
            composable("profile") { ProfileScreen(navController, player, preferences) }

            composable("search") { SearchScreen(navController, player, preferences) }
            composable("playlist_square") { PlaylistSquareScreen(navController, player) }
            composable("ranking") { RankingScreen(navController, player) }
            composable("player") { PlayerScreen(navController, player) }
            composable("lyrics") { LyricsScreen(navController, player) }
            composable("queue") { QueueScreen(navController, player) }
            composable("favorites") { FavoriteScreen(navController, player) }
            composable("favorite_playlists") { FavoritePlaylistsScreen(navController, player) }
            composable("recent") { RecentScreen(navController, player) }
            composable("local") { LocalMusicScreen(navController, player) }
            composable("settings") { SettingsScreen(navController, preferences, player) }
            composable("login") { LoginScreen(navController, player, preferences) }

            composable(
                route = "playlist/{playlistId}",
                arguments = listOf(navArgument("playlistId") { type = NavType.StringType })
            ) { entry ->
                PlaylistDetailScreen(
                    navController = navController,
                    player = player,
                    playlistId = entry.arguments?.getString("playlistId") ?: "p01"
                )
            }

            composable(
                route = "comments/{songId}",
                arguments = listOf(navArgument("songId") { type = NavType.StringType })
            ) { entry ->
                CommentScreen(
                    navController = navController,
                    player = player,
                    songId = entry.arguments?.getString("songId") ?: "s01"
                )
            }
        }
    }
}

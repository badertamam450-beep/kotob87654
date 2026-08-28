package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.screens.AboutBookDialog
import com.example.ui.screens.BookmarksScreen
import com.example.ui.screens.BookReaderScreen
import com.example.ui.screens.HadithExplorerScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.RizqKeysScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.VersesExplorerScreen
import com.example.ui.theme.KitabAlRizqTheme
import com.example.viewmodel.BookViewModel

sealed class Screen(val route: String, val title: String, val icon: androidx.compose.ui.graphics.vector.ImageVector) {
    data object Home : Screen("home", "الرئيسية", Icons.Default.Home)
    data object Reader : Screen("reader", "القارئ", Icons.AutoMirrored.Filled.MenuBook)
    data object Verses : Screen("verses", "الآيات", Icons.Default.Mosque)
    data object Keys : Screen("keys", "المفاتيح والمسبحة", Icons.Default.Spa)
    data object Bookmarks : Screen("bookmarks", "المحفوظات", Icons.Default.Bookmark)
    data object Hadith : Screen("hadith", "الأحاديث", Icons.Default.MenuBook)
    data object Search : Screen("search", "البحث", Icons.Default.Search)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val bookViewModel: BookViewModel = viewModel()
            val readingTheme by bookViewModel.readingTheme.collectAsState()

            KitabAlRizqTheme(readingTheme = readingTheme) {
                MainApp(viewModel = bookViewModel)
            }
        }
    }
}

@Composable
fun MainApp(viewModel: BookViewModel) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    var showAboutDialog by remember { mutableStateOf(false) }

    val bottomNavItems = listOf(
        Screen.Home,
        Screen.Reader,
        Screen.Verses,
        Screen.Keys,
        Screen.Bookmarks
    )

    // Hide bottom bar in Search and standalone sub-screens if needed
    val showBottomBar = currentRoute in listOf(
        Screen.Home.route,
        Screen.Reader.route,
        Screen.Verses.route,
        Screen.Keys.route,
        Screen.Bookmarks.route
    )

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 8.dp
                ) {
                    bottomNavItems.forEach { screen ->
                        val isSelected = currentRoute == screen.route
                        NavigationBarItem(
                            icon = {
                                Icon(
                                    imageVector = screen.icon,
                                    contentDescription = screen.title,
                                    modifier = Modifier.size(22.dp)
                                )
                            },
                            label = {
                                Text(
                                    text = screen.title,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            selected = isSelected,
                            onClick = {
                                if (currentRoute != screen.route) {
                                    navController.navigate(screen.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            modifier = Modifier.testTag("nav_${screen.route}")
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Home.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Home.route) {
                HomeScreen(
                    viewModel = viewModel,
                    onNavigateToReader = { pageNum ->
                        viewModel.setPage(pageNum)
                        navController.navigate(Screen.Reader.route)
                    },
                    onNavigateToVerses = { navController.navigate(Screen.Verses.route) },
                    onNavigateToHadith = { navController.navigate(Screen.Hadith.route) },
                    onNavigateToKeys = { navController.navigate(Screen.Keys.route) },
                    onOpenSearch = { navController.navigate(Screen.Search.route) },
                    onOpenAbout = { showAboutDialog = true }
                )
            }

            composable(Screen.Reader.route) {
                BookReaderScreen(
                    viewModel = viewModel,
                    onNavigateBack = { navController.navigate(Screen.Home.route) },
                    onOpenSearch = { navController.navigate(Screen.Search.route) }
                )
            }

            composable(Screen.Verses.route) {
                VersesExplorerScreen(
                    viewModel = viewModel,
                    onNavigateBack = { navController.navigate(Screen.Home.route) },
                    onNavigateToPage = { pageNum ->
                        viewModel.setPage(pageNum)
                        navController.navigate(Screen.Reader.route)
                    },
                    onOpenSearch = { navController.navigate(Screen.Search.route) }
                )
            }

            composable(Screen.Hadith.route) {
                HadithExplorerScreen(
                    viewModel = viewModel,
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToPage = { pageNum ->
                        viewModel.setPage(pageNum)
                        navController.navigate(Screen.Reader.route)
                    },
                    onOpenSearch = { navController.navigate(Screen.Search.route) }
                )
            }

            composable(Screen.Keys.route) {
                RizqKeysScreen(
                    viewModel = viewModel,
                    onNavigateBack = { navController.navigate(Screen.Home.route) },
                    onNavigateToPage = { pageNum ->
                        viewModel.setPage(pageNum)
                        navController.navigate(Screen.Reader.route)
                    }
                )
            }

            composable(Screen.Bookmarks.route) {
                BookmarksScreen(
                    viewModel = viewModel,
                    onNavigateBack = { navController.navigate(Screen.Home.route) },
                    onNavigateToPage = { pageNum ->
                        viewModel.setPage(pageNum)
                        navController.navigate(Screen.Reader.route)
                    }
                )
            }

            composable(Screen.Search.route) {
                SearchScreen(
                    viewModel = viewModel,
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToPage = { pageNum ->
                        viewModel.setPage(pageNum)
                        navController.navigate(Screen.Reader.route)
                    }
                )
            }
        }
    }

    if (showAboutDialog) {
        AboutBookDialog(onDismiss = { showAboutDialog = false })
    }
}

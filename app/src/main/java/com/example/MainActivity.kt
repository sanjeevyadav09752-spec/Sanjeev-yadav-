package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LiveTv
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.local.AppDatabase
import com.example.data.local.SessionPreferences
import com.example.data.repository.StreamingRepository
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.AdminSetupScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LiveScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.VideoPlayerScreen
import com.example.ui.theme.CinemaSurface
import com.example.ui.theme.CinemaSurfaceHighlight
import com.example.ui.theme.CrimsonGlow
import com.example.ui.theme.CrimsonRed
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.SanjeevVideoTvTheme
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.MainViewModel

object Routes {
    const val HOME = "home"
    const val LIVE = "live"
    const val ADMIN = "admin"
    const val PROFILE = "profile"
    const val ADMIN_SETUP = "admin_setup"
    const val PLAYER = "player/{videoId}"
    fun player(videoId: String) = "player/$videoId"
}

private data class BottomNavTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SanjeevVideoTvTheme {
                SanjeevVideoTvApp()
            }
        }
    }
}

@Composable
fun SanjeevVideoTvApp() {
    val viewModel: MainViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val db = AppDatabase.getInstance(app)
                val prefs = SessionPreferences(app)
                val repo = StreamingRepository(app, db.streamingDao(), prefs)
                MainViewModel(repo)
            }
        }
    )

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel) {
        viewModel.uiMessage.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val adminExists by viewModel.adminExists.collectAsStateWithLifecycle()
    val channelConfig by viewModel.channelConfig.collectAsStateWithLifecycle()
    val filteredVideos by viewModel.filteredVideos.collectAsStateWithLifecycle()
    val allVideos by viewModel.allVideos.collectAsStateWithLifecycle()
    val downloadedVideos by viewModel.downloadedVideos.collectAsStateWithLifecycle()
    val likedVideos by viewModel.likedVideos.collectAsStateWithLifecycle()
    val uploadHistory by viewModel.uploadHistory.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val downloadProgress by viewModel.downloadProgress.collectAsStateWithLifecycle()
    val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()

    val tabs = remember {
        listOf(
            BottomNavTab(Routes.HOME, "होम", Icons.Filled.Home, Icons.Outlined.Home),
            BottomNavTab(Routes.LIVE, "लाइव टीवी", Icons.Filled.LiveTv, Icons.Outlined.LiveTv),
            BottomNavTab(Routes.ADMIN, "एडमिन", Icons.Filled.AdminPanelSettings, Icons.Outlined.AdminPanelSettings),
            BottomNavTab(Routes.PROFILE, "प्रोफ़ाइल", Icons.Filled.Person, Icons.Outlined.Person)
        )
    }

    val showBottomBar = currentRoute in setOf(Routes.HOME, Routes.LIVE, Routes.ADMIN, Routes.PROFILE)

    fun navigateTopTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        containerColor = ObsidianBlack,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = CinemaSurfaceHighlight,
                    contentColor = TextPrimary,
                    actionColor = CrimsonGlow
                )
            }
        },
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = CinemaSurface,
                    tonalElevation = 0.dp,
                    windowInsets = WindowInsets.navigationBars
                ) {
                    tabs.forEach { tab ->
                        val selected = currentRoute == tab.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = { navigateTopTab(tab.route) },
                            icon = {
                                Icon(
                                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                    contentDescription = tab.label
                                )
                            },
                            label = { Text(tab.label) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = CrimsonGlow,
                                selectedTextColor = CrimsonGlow,
                                unselectedIconColor = TextSecondary,
                                unselectedTextColor = TextSecondary,
                                indicatorColor = CrimsonRed.copy(alpha = 0.16f)
                            ),
                            modifier = Modifier.testTag("nav_tab_${tab.route}")
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            NavHost(
                navController = navController,
                startDestination = Routes.HOME
            ) {
                composable(Routes.HOME) {
                    HomeScreen(
                        videos = filteredVideos,
                        categories = viewModel.categories,
                        selectedCategory = selectedCategory,
                        searchQuery = searchQuery,
                        currentUser = currentUser,
                        adminExists = adminExists,
                        channelConfig = channelConfig,
                        onSearchQueryChange = viewModel::updateSearchQuery,
                        onSelectCategory = viewModel::selectCategory,
                        onVideoClick = { videoId ->
                            navController.navigate(Routes.player(videoId))
                        },
                        onOpenLive = { navigateTopTab(Routes.LIVE) },
                        onOpenAdminSetup = { navController.navigate(Routes.ADMIN_SETUP) },
                        onOpenProfile = { navigateTopTab(Routes.PROFILE) }
                    )
                }

                composable(Routes.LIVE) {
                    val liveComments by viewModel.observeComments("vid_live_special")
                        .collectAsStateWithLifecycle(initialValue = emptyList())
                    val liveVideos = remember(allVideos) {
                        allVideos.filter { it.isLive || it.category == "लाइव" }
                    }
                    LiveScreen(
                        channelConfig = channelConfig,
                        liveVideos = liveVideos,
                        liveComments = liveComments,
                        currentUser = currentUser,
                        onToggleSubscribe = viewModel::toggleSubscribe,
                        onPostLiveComment = { text, onPosted ->
                            viewModel.postComment("vid_live_special", text, onPosted)
                        },
                        onVideoClick = { videoId ->
                            navController.navigate(Routes.player(videoId))
                        },
                        onRequireLogin = { navigateTopTab(Routes.PROFILE) }
                    )
                }

                composable(Routes.ADMIN) {
                    AdminDashboardScreen(
                        currentUser = currentUser,
                        adminExists = adminExists,
                        channelConfig = channelConfig,
                        allVideos = allVideos,
                        uploadHistory = uploadHistory,
                        isBusy = isBusy,
                        onUploadVideo = viewModel::uploadVideo,
                        onToggleDownloadPermission = viewModel::toggleDownloadPermission,
                        onDeleteVideo = viewModel::deleteVideo,
                        onUpdateLiveStream = viewModel::updateLiveStream,
                        onOpenAdminSetup = { navController.navigate(Routes.ADMIN_SETUP) },
                        onOpenLogin = { navigateTopTab(Routes.PROFILE) },
                        onOpenVideo = { videoId ->
                            navController.navigate(Routes.player(videoId))
                        }
                    )
                }

                composable(Routes.PROFILE) {
                    ProfileScreen(
                        currentUser = currentUser,
                        adminExists = adminExists,
                        channelConfig = channelConfig,
                        downloadedVideos = downloadedVideos,
                        likedVideos = likedVideos,
                        isBusy = isBusy,
                        onLogin = { email, pwd ->
                            viewModel.login(email, pwd) {}
                        },
                        onRegisterViewer = { name, email, pwd ->
                            viewModel.registerViewer(name, email, pwd) {}
                        },
                        onLogout = viewModel::logout,
                        onToggleSubscribe = viewModel::toggleSubscribe,
                        onOpenAdminSetup = { navController.navigate(Routes.ADMIN_SETUP) },
                        onOpenAdminDashboard = { navigateTopTab(Routes.ADMIN) },
                        onOpenVideo = { videoId ->
                            navController.navigate(Routes.player(videoId))
                        }
                    )
                }

                composable(Routes.ADMIN_SETUP) {
                    AdminSetupScreen(
                        adminExists = adminExists,
                        isBusy = isBusy,
                        onRegisterAdmin = { name, email, channelName, password ->
                            viewModel.registerAdminOwner(name, email, channelName, password) {
                                navController.popBackStack()
                                navigateTopTab(Routes.ADMIN)
                            }
                        },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(
                    route = Routes.PLAYER,
                    arguments = listOf(navArgument("videoId") { type = NavType.StringType })
                ) { entry ->
                    val videoId = entry.arguments?.getString("videoId").orEmpty()
                    val video by viewModel.observeVideo(videoId)
                        .collectAsStateWithLifecycle(initialValue = null)
                    val comments by viewModel.observeComments(videoId)
                        .collectAsStateWithLifecycle(initialValue = emptyList())
                    val isLiked by viewModel.observeIsLiked(videoId)
                        .collectAsStateWithLifecycle(initialValue = false)

                    VideoPlayerScreen(
                        video = video,
                        relatedVideos = allVideos,
                        comments = comments,
                        isLiked = isLiked,
                        downloadProgress = downloadProgress[videoId],
                        currentUser = currentUser,
                        channelConfig = channelConfig,
                        onBack = { navController.popBackStack() },
                        onRecordView = viewModel::recordView,
                        onToggleLike = viewModel::toggleLike,
                        onToggleSubscribe = viewModel::toggleSubscribe,
                        onDownload = viewModel::downloadVideo,
                        onPostComment = viewModel::postComment,
                        onSelectVideo = { nextId ->
                            navController.navigate(Routes.player(nextId))
                        },
                        onRequireLogin = { navigateTopTab(Routes.PROFILE) },
                        onHashtagClick = { tag ->
                            viewModel.updateSearchQuery(tag)
                            navController.popBackStack(Routes.HOME, inclusive = false)
                        }
                    )
                }
            }
        }
    }
}

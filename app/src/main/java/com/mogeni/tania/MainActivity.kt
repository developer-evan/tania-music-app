package com.mogeni.tania

import android.Manifest
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.systemBars
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.mogeni.tania.service.MusicService
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberMultiplePermissionsState
import com.google.accompanist.permissions.rememberPermissionState
import com.mogeni.tania.data.repository.MediaRepository
import com.mogeni.tania.player.MusicPlayerManager
import com.mogeni.tania.ui.components.MiniPlayer
import com.mogeni.tania.ui.navigation.Screen
import com.mogeni.tania.ui.screens.HomeScreen
import com.mogeni.tania.ui.screens.MainHomeScreen
import com.mogeni.tania.ui.screens.NowPlayingScreen
import com.mogeni.tania.ui.screens.VideoPlayerScreen
import com.mogeni.tania.ui.screens.VideoScreen
import com.mogeni.tania.ui.theme.TaniaTheme
import com.mogeni.tania.viewmodel.MediaViewModel

class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalPermissionsApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TaniaTheme(darkTheme = true) {
                val permissions = mutableListOf<String>().apply {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        add(Manifest.permission.READ_MEDIA_AUDIO)
                        add(Manifest.permission.READ_MEDIA_VIDEO)
                        add(Manifest.permission.POST_NOTIFICATIONS)
                    } else {
                        add(Manifest.permission.READ_EXTERNAL_STORAGE)
                    }
                }
                val permissionsState = rememberMultiplePermissionsState(permissions = permissions)

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    if (permissionsState.allPermissionsGranted) {
                        MainContent()
                    } else {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    "Tania needs storage access to play your music and videos.",
                                    modifier = Modifier.padding(16.dp),
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                )
                                Button(onClick = { permissionsState.launchMultiplePermissionRequest() }) {
                                    Text("Grant Permissions")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    @Composable
    fun MainContent() {
        val context = LocalContext.current
        val app = context.applicationContext as TaniaApp
        val repository = remember { MediaRepository(context) }
        val playerManager = remember { app.musicPlayerManager }
        val viewModel: MediaViewModel = viewModel(
            factory = object : ViewModelProvider.Factory {
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return MediaViewModel(repository, playerManager) as T
                }
            }
        )

        LaunchedEffect(Unit) {
            viewModel.loadMedia()
        }

        val navController = rememberNavController()
        val currentBackStackEntry by navController.currentBackStackEntryAsState()
        val currentDestination = currentBackStackEntry?.destination

        val currentSong by viewModel.musicPlayerManager.currentSong.collectAsState()
        val isPlaying by viewModel.musicPlayerManager.isPlaying.collectAsState()

        val items = listOf(Screen.Home, Screen.Music, Screen.Video, Screen.Library)

        Scaffold(
            bottomBar = {
                if (currentDestination?.route != "video_player/{videoUri}") {
                    Column {
                        // Persistent Mini Player
                        if (currentDestination?.route != Screen.NowPlaying.route) {
                            MiniPlayer(
                                song = currentSong,
                                isPlaying = isPlaying,
                                onPlayPauseClick = { viewModel.musicPlayerManager.togglePlayPause() },
                                onNextClick = { viewModel.musicPlayerManager.skipToNext() },
                                onClick = { navController.navigate(Screen.NowPlaying.route) }
                            )
                        }

                        NavigationBar {
                            items.forEach { screen ->
                                NavigationBarItem(
                                    icon = { Icon(screen.icon, contentDescription = null) },
                                    label = { Text(screen.title) },
                                    selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true,
                                    onClick = {
                                        navController.navigate(screen.route) {
                                            popUpTo(navController.graph.findStartDestination().id) {
                                                saveState = true
                                            }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            },
            contentWindowInsets = WindowInsets(0, 0, 0, 0)
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = Screen.Home.route,
                modifier = Modifier.padding(innerPadding)
            ) {
                composable(Screen.Home.route) {
                    MainHomeScreen(
                        viewModel = viewModel,
                        onSongClick = { navController.navigate(Screen.NowPlaying.route) }
                    )
                }
                composable(Screen.Music.route) {
                    HomeScreen(
                        viewModel = viewModel,
                        onSongClick = { navController.navigate(Screen.NowPlaying.route) },
                        onVideoClick = {}
                    )
                }
                composable(Screen.Video.route) {
                    VideoScreen(
                        viewModel = viewModel,
                        onVideoClick = { video, playlist ->
                            // Use a unique key for the playlist in real app, here we just pass the URI
                            // We might need a better way to pass the playlist to VideoPlayerScreen
                            navController.navigate("video_player/${Uri.encode(video.contentUri.toString())}")
                        }
                    )
                }
                composable(Screen.Library.route) {
                    // Reuse or create a Library screen
                    HomeScreen(viewModel, { navController.navigate(Screen.NowPlaying.route) }, {})
                }
                composable(Screen.NowPlaying.route) {
                    NowPlayingScreen(
                        viewModel = viewModel,
                        onBackClick = { navController.popBackStack() }
                    )
                }
                composable("video_player/{videoUri}") { backStackEntry ->
                    val videoUri = backStackEntry.arguments?.getString("videoUri") ?: ""
                    VideoPlayerScreen(videoUri = videoUri, onBack = { navController.popBackStack() })
                }
            }
        }
    }
}

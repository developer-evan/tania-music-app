package com.mogeni.tania.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    object Home : Screen("home", "Home", Icons.Default.Home)
    object Music : Screen("music", "Music", Icons.Default.MusicNote)
    object Video : Screen("video", "Video", Icons.Default.PlayCircle)
    object Library : Screen("library", "Library", Icons.AutoMirrored.Filled.List)
    object NowPlaying : Screen("now_playing", "Now Playing", Icons.Default.MusicNote)
    object VideoPlayer : Screen("video_player/{videoUri}", "Video Player", Icons.Default.PlayCircle)
}

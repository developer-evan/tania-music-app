package com.mogeni.tania.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mogeni.tania.data.model.Song
import com.mogeni.tania.ui.components.MiniPlayer
import com.mogeni.tania.ui.components.SongItem
import com.mogeni.tania.viewmodel.MediaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: MediaViewModel,
    onSongClick: (Song) -> Unit,
    onVideoClick: (Long) -> Unit // Simplified for now
) {
    val songs by viewModel.songs.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("My Music") })
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            items(songs) { song ->
                SongItem(
                    song = song,
                    onClick = {
                        viewModel.playSong(song, songs)
                        onSongClick(song)
                    }
                )
            }
        }
    }
}

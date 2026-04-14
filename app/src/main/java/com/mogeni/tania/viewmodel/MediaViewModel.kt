package com.mogeni.tania.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mogeni.tania.data.model.Song
import com.mogeni.tania.data.model.Video
import com.mogeni.tania.data.repository.MediaRepository
import com.mogeni.tania.player.MusicPlayerManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MediaViewModel(
    private val repository: MediaRepository,
    val musicPlayerManager: MusicPlayerManager
) : ViewModel() {

    private val _songs = MutableStateFlow<List<Song>>(emptyList())
    val songs = _songs.asStateFlow()

    private val _recentSongs = MutableStateFlow<List<Song>>(emptyList())
    val recentSongs = _recentSongs.asStateFlow()

    private val _videos = MutableStateFlow<List<Video>>(emptyList())
    val videos = _videos.asStateFlow()

    fun loadMedia() {
        viewModelScope.launch {
            _songs.value = repository.fetchAudioFiles()
            _videos.value = repository.fetchVideoFiles()
        }
    }

    fun playSong(song: Song, playlist: List<Song>) {
        musicPlayerManager.playSong(song, playlist)
        updateRecentSongs(song)
    }

    private fun updateRecentSongs(song: Song) {
        val currentRecent = _recentSongs.value.toMutableList()
        currentRecent.remove(song)
        currentRecent.add(0, song)
        if (currentRecent.size > 10) {
            currentRecent.removeAt(currentRecent.size - 1)
        }
        _recentSongs.value = currentRecent
    }

    override fun onCleared() {
        super.onCleared()
        musicPlayerManager.release()
    }
}

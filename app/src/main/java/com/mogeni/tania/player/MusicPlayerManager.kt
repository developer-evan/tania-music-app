package com.mogeni.tania.player

import android.content.Context
import androidx.annotation.OptIn
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import com.mogeni.tania.data.model.Song
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MusicPlayerManager(context: Context) {

    private val _exoPlayer = ExoPlayer.Builder(context).build()
    val exoPlayer: Player = _exoPlayer

    private val _currentSong = MutableStateFlow<Song?>(null)
    val currentSong = _currentSong.asStateFlow()

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying = _isPlaying.asStateFlow()

    private val _currentPosition = MutableStateFlow(0L)
    val currentPosition = _currentPosition.asStateFlow()

    private val _duration = MutableStateFlow(0L)
    val duration = _duration.asStateFlow()

    private var progressJob: Job? = null
    private val scope = CoroutineScope(Dispatchers.Main + Job())

    private val _playlist = MutableStateFlow<List<Song>>(emptyList())

    init {
        _exoPlayer.addListener(object : Player.Listener {
            override fun onIsPlayingChanged(isPlaying: Boolean) {
                _isPlaying.value = isPlaying
                if (isPlaying) {
                    startProgressUpdate()
                } else {
                    stopProgressUpdate()
                }
            }

            override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                super.onMediaItemTransition(mediaItem, reason)
                _duration.value = _exoPlayer.duration.coerceAtLeast(0L)
                
                // Update current song based on playlist
                val currentIndex = _exoPlayer.currentMediaItemIndex
                if (currentIndex >= 0 && currentIndex < _playlist.value.size) {
                    _currentSong.value = _playlist.value[currentIndex]
                }
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                if (playbackState == Player.STATE_READY) {
                    _duration.value = _exoPlayer.duration
                }
            }
        })
    }

    @OptIn(UnstableApi::class)
    fun playSong(song: Song, playlist: List<Song>) {
        _playlist.value = playlist
        _currentSong.value = song
        val mediaItems = playlist.map { s ->
            MediaItem.Builder()
                .setMediaId(s.id.toString())
                .setUri(s.contentUri)
                .setMediaMetadata(
                    MediaMetadata.Builder()
                        .setTitle(s.title)
                        .setArtist(s.artist)
                        .setAlbumTitle(s.album)
                        .setArtworkUri(s.albumArtUri)
                        .build()
                )
                .build()
        }

        val startIndex = playlist.indexOf(song)
        _exoPlayer.setMediaItems(mediaItems, startIndex, 0L)
        _exoPlayer.prepare()
        _exoPlayer.play()
    }

    fun togglePlayPause() {
        if (_exoPlayer.isPlaying) {
            _exoPlayer.pause()
        } else {
            _exoPlayer.play()
        }
    }

    fun skipToNext() {
        if (_exoPlayer.hasNextMediaItem()) {
            _exoPlayer.seekToNext()
        }
    }

    fun skipToPrevious() {
        if (_exoPlayer.hasPreviousMediaItem()) {
            _exoPlayer.seekToPrevious()
        }
    }

    fun seekTo(position: Long) {
        _exoPlayer.seekTo(position)
    }

    private fun startProgressUpdate() {
        progressJob?.cancel()
        progressJob = scope.launch {
            while (true) {
                _currentPosition.value = _exoPlayer.currentPosition
                delay(1000)
            }
        }
    }

    private fun stopProgressUpdate() {
        progressJob?.cancel()
    }

    fun release() {
        _exoPlayer.release()
        stopProgressUpdate()
    }
}

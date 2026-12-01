package com.ivan.playlistmaker.player.data

import android.media.MediaPlayer
import com.ivan.playlistmaker.player.domain.api.PlayerRepository

class PlayerRepositoryImpl : PlayerRepository {

    private var mediaPlayer: MediaPlayer? = null

    override fun preparePlayer(url: String, onPrepared: () -> Unit) {
        mediaPlayer = MediaPlayer()
        mediaPlayer?.setDataSource(url)
        mediaPlayer?.setOnPreparedListener {
            onPrepared()
        }
        mediaPlayer?.setOnCompletionListener {
            onPrepared()
        }
        mediaPlayer?.prepareAsync()
    }

    override fun startPlayer(onPlay: () -> Unit) {
        mediaPlayer?.let {
            it.start()
            onPlay()
        }
    }

    override fun pausePlayer(onPause: () -> Unit) {
        mediaPlayer?.let {
            it.pause()
            onPause()
        }
    }

    override fun releaseTrack() {
        mediaPlayer?.release()
        mediaPlayer = null
    }

    override fun currentPosition(): Int {
        return mediaPlayer?.currentPosition ?: 0
    }

}

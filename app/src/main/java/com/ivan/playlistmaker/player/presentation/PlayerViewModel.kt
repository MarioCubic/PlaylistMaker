package com.ivan.playlistmaker.player.presentation

import android.icu.text.SimpleDateFormat
import android.os.Handler
import android.os.Looper
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.ivan.playlistmaker.player.domain.api.PlayerInteractor
import java.util.Locale

class PlayerViewModel(
    private val playerInteractor: PlayerInteractor, private val url: String?
) : ViewModel() {
    private val _screenState = MutableLiveData<PlayerScreenState>()
    internal val screenState: LiveData<PlayerScreenState> = _screenState

    companion object {
        const val CURRENT_TIME_TRACK = "00:00"
    }

    private var timer = CURRENT_TIME_TRACK
    private val handler = Handler(Looper.getMainLooper())
    private val timerRunnable = Runnable {
        if (_screenState.value is PlayerScreenState.OnPlay) {
            startTimerUpdate()
            _screenState.value = PlayerScreenState.OnPlay(timer)
        }
    }

    init {

        prepareTrack()
    }

    fun prepareTrack() {
        _screenState.value = PlayerScreenState.Default
        url?.let {
            playerInteractor.prepareTrack(
                it, onPrepared = {
                    _screenState.value = PlayerScreenState.Prepared(CURRENT_TIME_TRACK)
                })

        } ?: run {
            _screenState.value = PlayerScreenState.OnError
        }
    }


    fun onClickButtonPlay() {
        when (_screenState.value) {
            is PlayerScreenState.OnPlay -> pauseTrack()
            is PlayerScreenState.OnPause, is PlayerScreenState.Prepared -> playTrack()
            else -> {}
        }
    }

    private fun startTimerUpdate() {
        timer = localeTimeFormat()
        handler.postDelayed(timerRunnable, 500)
    }

    private fun playTrack() {
        playerInteractor.playTrack(
            onPlay = {
                _screenState.value = PlayerScreenState.OnPlay(timer)
                startTimerUpdate()
            })

    }

    private fun pauseTrack() {
        playerInteractor.pauseTrack(
            onPause = {
                _screenState.value = PlayerScreenState.OnPause
                pauseTimer()
            })

    }

    private fun releaseTrack() {
        playerInteractor.releaseTrack()
    }

    private fun pauseTimer() {
        handler.removeCallbacks(timerRunnable)
    }

    override fun onCleared() {
        super.onCleared()
        releaseTrack()
        handler.removeCallbacks(timerRunnable)
    }

    fun localeTimeFormat(): String {
        return SimpleDateFormat(
            "mm:ss", Locale.getDefault()
        ).format(playerInteractor.currentPosition())
    }
}


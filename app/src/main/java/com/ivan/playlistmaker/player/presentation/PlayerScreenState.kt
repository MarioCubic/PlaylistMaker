package com.ivan.playlistmaker.player.presentation

sealed class PlayerScreenState {
    data class OnPlay (val data : String) : PlayerScreenState()
    data object OnPause : PlayerScreenState()
    data object Default : PlayerScreenState()
    data class Prepared (val data : String) : PlayerScreenState()
    data object OnRelease : PlayerScreenState()
    data object OnError : PlayerScreenState()
}
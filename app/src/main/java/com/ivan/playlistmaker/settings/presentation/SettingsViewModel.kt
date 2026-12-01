package com.ivan.playlistmaker.settings.presentation

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.ivan.playlistmaker.settings.domain.api.SettingsInteractor
import com.ivan.playlistmaker.settings.domain.model.ThemeSettings
import com.ivan.playlistmaker.sharing.domain.api.SharingInteractor

class SettingsViewModel(
    private val sharingInteractor: SharingInteractor,
    private val settingsInteractor: SettingsInteractor
) : ViewModel() {
    private val _themeSettings = MutableLiveData<ThemeSettings>()
    val themeSettings: LiveData<ThemeSettings> = _themeSettings

    init {
        getThemeSettings()
    }

    fun getThemeSettings() {
        _themeSettings.value = settingsInteractor.getThemeSettings()
    }

    fun updateThemeSetting(isDarkTheme: Boolean) {
        settingsInteractor.updateThemeSetting(
            ThemeSettings(isDarkTheme)
        )
        getThemeSettings()
    }

    fun shareApp() {
        sharingInteractor.shareApp()
    }

    fun openSupport() {
        sharingInteractor.openSupport()
    }

    fun openTerms() {
        sharingInteractor.openTerms()
    }

    override fun onCleared() {
        super.onCleared()
    }
}

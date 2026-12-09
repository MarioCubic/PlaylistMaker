package com.ivan.playlistmaker

import android.app.Application
import com.ivan.playlistmaker.di.dataModule
import com.ivan.playlistmaker.di.domainModule
import com.ivan.playlistmaker.di.networkModule
import com.ivan.playlistmaker.di.viewModelModule
import com.ivan.playlistmaker.settings.domain.api.SettingsInteractor
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin
import org.koin.java.KoinJavaComponent.getKoin

class App : Application() {
    companion object {
        const val PLAYLIST_MAKER_PREFERENCES = "playlist_maker_preferences"
        const val DARK_THEME = "dark_theme"
        const val SEARCH_HISTORY = "search_history"
        const val ITUNES_URL = "https://itunes.apple.com/"
    }

    var darkTheme = false

    override fun onCreate() {
        super.onCreate()
        startKoin{
            androidContext(this@App)
            modules(dataModule, domainModule, viewModelModule, networkModule)
        }
        val settingsInteractor : SettingsInteractor = getKoin().get()
        darkTheme = settingsInteractor.getThemeSettings().isDarkTheme
        settingsInteractor.updateThemeSetting(settingsInteractor.getThemeSettings())
    }
}
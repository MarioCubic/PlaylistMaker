package com.ivan.playlistmaker.di

import android.content.Context
import com.ivan.playlistmaker.App
import com.ivan.playlistmaker.player.data.PlayerRepositoryImpl
import com.ivan.playlistmaker.player.domain.api.PlayerRepository
import com.ivan.playlistmaker.search.data.SearchHistoryRepositoryImpl
import com.ivan.playlistmaker.search.data.TracksRepositoryImpl
import com.ivan.playlistmaker.search.domain.api.SearchHistoryRepository
import com.ivan.playlistmaker.search.domain.api.TracksRepository
import com.ivan.playlistmaker.settings.data.SettingsRepositoryImpl
import com.ivan.playlistmaker.settings.domain.api.SettingsRepository
import com.ivan.playlistmaker.sharing.data.ExternalNavigatorImpl
import com.ivan.playlistmaker.sharing.domain.api.ExternalNavigator
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val dataModule = module {
    single<TracksRepository> { TracksRepositoryImpl (get()) }
    single<SearchHistoryRepository> { SearchHistoryRepositoryImpl(get()) }
    single<SettingsRepository> { SettingsRepositoryImpl(get(), App.DARK_THEME) }
    single<PlayerRepository> { PlayerRepositoryImpl() }
    single<ExternalNavigator> { ExternalNavigatorImpl(androidContext()) }


    single {
        androidContext().getSharedPreferences(
            App.PLAYLIST_MAKER_PREFERENCES,
            Context.MODE_PRIVATE
        )
    }

}


package com.ivan.playlistmaker.di

import com.ivan.playlistmaker.R
import com.ivan.playlistmaker.player.domain.api.PlayerInteractor
import com.ivan.playlistmaker.player.domain.impl.PlayerInteractorImpl
import com.ivan.playlistmaker.search.domain.api.SearchHistoryInteractor
import com.ivan.playlistmaker.search.domain.api.TracksInteractor
import com.ivan.playlistmaker.search.domain.impl.SearchHistoryInteractorImpl
import com.ivan.playlistmaker.search.domain.impl.TracksInteractorImpl
import com.ivan.playlistmaker.settings.domain.api.SettingsInteractor
import com.ivan.playlistmaker.settings.domain.impl.SettingsInteractorImpl
import com.ivan.playlistmaker.sharing.domain.api.SharingInteractor
import com.ivan.playlistmaker.sharing.domain.impl.SharingInteractorImpl
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val domainModule = module {
    factory<TracksInteractor> { TracksInteractorImpl(get()) }
    factory<SearchHistoryInteractor> { SearchHistoryInteractorImpl(get()) }
    factory<PlayerInteractor> { PlayerInteractorImpl(get()) }
    factory<SettingsInteractor> { SettingsInteractorImpl(get()) }

    single<SharingInteractor> {
        val context = androidContext()

        SharingInteractorImpl(
            externalNavigator = get(),
            shareAppString = context.getString(R.string.practicum_link),
            termsLinkString = context.getString(R.string.terms_link),
            emailString = context.getString(R.string.email),
            emailSubjectString = context.getString(R.string.theme_of_mail),
            emailMessageString = context.getString(R.string.message)
        )
    }
}



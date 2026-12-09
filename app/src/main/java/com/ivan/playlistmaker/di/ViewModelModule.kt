package com.ivan.playlistmaker.di
import com.ivan.playlistmaker.player.presentation.PlayerViewModel
import com.ivan.playlistmaker.search.presentation.SearchViewModel
import com.ivan.playlistmaker.settings.presentation.SettingsViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val viewModelModule = module {
    viewModel {
        SearchViewModel(
            get(), get()
        )
    }
    viewModel {
        SettingsViewModel(
            get(), get()
        )
    }
    viewModel { (url: String?) ->
        PlayerViewModel(
            get(),
            url
        )
    }
}


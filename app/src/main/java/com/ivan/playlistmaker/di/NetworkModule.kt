package com.ivan.playlistmaker.di

import com.ivan.playlistmaker.App
import com.ivan.playlistmaker.search.data.network.ItunesAPI
import org.koin.dsl.module
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

val networkModule = module {
    single<Retrofit> {
        Retrofit.Builder()
            .baseUrl(App.ITUNES_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }
    single <ItunesAPI> { get<Retrofit>().create(ItunesAPI::class.java) }

}
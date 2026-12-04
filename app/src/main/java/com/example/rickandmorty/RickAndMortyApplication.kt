package com.example.rickandmorty

import android.app.Application
import com.example.rickandmorty.data.AppContainer
import com.example.rickandmorty.data.DefaultAppContainer

/**
 * Класс приложения. Здесь создаётся контейнер зависимостей (DI),
 * который затем используется всеми ViewModel.
 */
class RickAndMortyApplication : Application() {

    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        container = DefaultAppContainer()
    }
}

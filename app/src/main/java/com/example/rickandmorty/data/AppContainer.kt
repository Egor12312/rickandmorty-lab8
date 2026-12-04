package com.example.rickandmorty.data

import com.example.rickandmorty.network.RickAndMortyApiService
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit

/** Контейнер зависимостей: хранит объекты, которые нужны всему приложению */
interface AppContainer {
    val charactersRepository: CharactersRepository
}

/** Обычная реализация контейнера зависимостей */
class DefaultAppContainer : AppContainer {

    private val baseUrl = "https://rickandmortyapi.com/api/"

    // Конвертер kotlinx.serialization превращает JSON в объекты Kotlin.
    // ignoreUnknownKeys = true — не падать на лишних полях в ответе API
    private val json = Json { ignoreUnknownKeys = true }

    private val retrofit = Retrofit.Builder()
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .baseUrl(baseUrl)
        .build()

    // Сервис создаётся лениво — при первом обращении к нему
    private val rickAndMortyApiService: RickAndMortyApiService by lazy {
        retrofit.create(RickAndMortyApiService::class.java)
    }

    // Репозиторий тоже создаётся лениво
    override val charactersRepository: CharactersRepository by lazy {
        NetworkCharactersRepository(rickAndMortyApiService)
    }
}

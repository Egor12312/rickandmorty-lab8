package com.example.rickandmorty.network

import com.example.rickandmorty.model.Character
import com.example.rickandmorty.model.CharacterResponse
import com.example.rickandmorty.model.Episode
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Описание запросов к https://rickandmortyapi.com/
 * Retrofit сам выполняет эти запросы в фоновом потоке (функции suspend).
 */
interface RickAndMortyApiService {

    // Список персонажей. Параметр page отвечает за пагинацию
    @GET("character")
    suspend fun getCharacters(@Query("page") page: Int): CharacterResponse

    // Информация о конкретном персонаже
    @GET("character/{id}")
    suspend fun getCharacter(@Path("id") id: Int): Character

    // Несколько серий сразу: episode/1,2,3
    @GET("episode/{ids}")
    suspend fun getEpisodes(@Path("ids") ids: String): List<Episode>

    // Одна серия: API возвращает один объект, а не массив
    @GET("episode/{id}")
    suspend fun getEpisode(@Path("id") id: Int): Episode
}

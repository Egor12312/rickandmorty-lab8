package com.example.rickandmorty.data

import com.example.rickandmorty.model.Character
import com.example.rickandmorty.model.CharacterResponse
import com.example.rickandmorty.model.Episode
import com.example.rickandmorty.network.RickAndMortyApiService

/**
 * Репозиторий — единственный источник данных для экранов.
 * ViewModel обращаются к репозиторию, а не напрямую к сети.
 */
interface CharactersRepository {
    suspend fun getCharacters(page: Int): CharacterResponse
    suspend fun getCharacter(id: Int): Character
    suspend fun getEpisodes(episodeUrls: List<String>): List<Episode>
}

/** Реализация репозитория, которая обращается к API через Retrofit */
class NetworkCharactersRepository(
    private val rickAndMortyApiService: RickAndMortyApiService
) : CharactersRepository {

    override suspend fun getCharacters(page: Int): CharacterResponse =
        rickAndMortyApiService.getCharacters(page)

    override suspend fun getCharacter(id: Int): Character =
        rickAndMortyApiService.getCharacter(id)

    /**
     * У персонажа список серий хранится как ссылки вида
     * https://rickandmortyapi.com/api/episode/12. Достаём из них id
     * и запрашиваем серии у API одним запросом.
     */
    override suspend fun getEpisodes(episodeUrls: List<String>): List<Episode> {
        val ids = episodeUrls.mapNotNull { it.substringAfterLast("/").toIntOrNull() }
        if (ids.isEmpty()) return emptyList()
        // Для одного id API возвращает один объект, для нескольких — массив
        return if (ids.size == 1) {
            listOf(rickAndMortyApiService.getEpisode(ids.first()))
        } else {
            rickAndMortyApiService.getEpisodes(ids.joinToString(","))
        }
    }
}

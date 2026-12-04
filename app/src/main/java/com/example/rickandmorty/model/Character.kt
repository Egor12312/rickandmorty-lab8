package com.example.rickandmorty.model

import kotlinx.serialization.Serializable

/** Ответ API со списком персонажей */
@Serializable
data class CharacterResponse(
    val info: PageInfo,
    val results: List<Character>
)

/** Информация о страницах — нужна для пагинации */
@Serializable
data class PageInfo(
    val count: Int,
    val pages: Int,
    val next: String? = null,
    val prev: String? = null
)

/** Персонаж из мультсериала «Rick and Morty» */
@Serializable
data class Character(
    val id: Int,
    val name: String,
    val status: String,
    val species: String,
    val type: String = "",
    val gender: String,
    val image: String,
    val origin: Origin = Origin(),
    val episode: List<String> = emptyList()
)

/** Место происхождения персонажа */
@Serializable
data class Origin(
    val name: String = "",
    val url: String = ""
)

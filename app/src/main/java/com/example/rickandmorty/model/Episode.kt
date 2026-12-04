package com.example.rickandmorty.model

import kotlinx.serialization.Serializable

/** Серия (эпизод) мультсериала */
@Serializable
data class Episode(
    val id: Int,
    val name: String,
    // Номер серии, например "S01E01"
    val episode: String
)

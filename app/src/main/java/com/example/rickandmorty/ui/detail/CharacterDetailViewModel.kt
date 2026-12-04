package com.example.rickandmorty.ui.detail

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.rickandmorty.RickAndMortyApplication
import com.example.rickandmorty.data.CharactersRepository
import com.example.rickandmorty.model.Character
import com.example.rickandmorty.model.Episode
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException

/** Состояние экрана «Персонаж» */
sealed interface CharacterDetailUiState {
    data class Success(
        val character: Character,
        val episodes: List<Episode>
    ) : CharacterDetailUiState

    object Error : CharacterDetailUiState
    object Loading : CharacterDetailUiState
}

/**
 * ViewModel экрана «Персонаж»: загружает информацию о персонаже
 * и список серий, где он появлялся.
 */
class CharacterDetailViewModel(
    private val characterId: Int,
    private val charactersRepository: CharactersRepository
) : ViewModel() {

    var uiState: CharacterDetailUiState by mutableStateOf(CharacterDetailUiState.Loading)
        private set

    init {
        loadCharacter()
    }

    fun loadCharacter() {
        viewModelScope.launch {
            uiState = CharacterDetailUiState.Loading
            try {
                // Сначала сам персонаж, затем по его ссылкам — серии
                val character = charactersRepository.getCharacter(characterId)
                val episodes = charactersRepository.getEpisodes(character.episode)
                uiState = CharacterDetailUiState.Success(character, episodes)
            } catch (e: CancellationException) {
                throw e // Отмену корутины не скрываем
            } catch (e: IOException) {
                uiState = CharacterDetailUiState.Error
            } catch (e: HttpException) {
                uiState = CharacterDetailUiState.Error
            } catch (e: SerializationException) {
                uiState = CharacterDetailUiState.Error
            }
        }
    }

    companion object {
        /** Фабрика: создаёт ViewModel с переданным id персонажа */
        fun Factory(characterId: Int): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]
                        as RickAndMortyApplication
                CharacterDetailViewModel(
                    characterId = characterId,
                    charactersRepository = application.container.charactersRepository
                )
            }
        }
    }
}

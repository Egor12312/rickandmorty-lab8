package com.example.rickandmorty.ui.characters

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
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException

/** Состояние экрана «Персонажи» */
sealed interface CharactersUiState {
    data class Success(
        val characters: List<Character>,
        // Идёт подгрузка следующей страницы
        val isLoadingMore: Boolean = false,
        // Подгрузка следующей страницы не удалась
        val loadMoreFailed: Boolean = false
    ) : CharactersUiState

    object Error : CharactersUiState
    object Loading : CharactersUiState
}

/**
 * ViewModel экрана «Персонажи»: загружает список персонажей
 * страницами (пагинация) через репозиторий.
 */
class CharactersViewModel(
    private val charactersRepository: CharactersRepository
) : ViewModel() {

    var uiState: CharactersUiState by mutableStateOf(CharactersUiState.Loading)
        private set

    private var currentPage = 1
    private var endReached = false
    private var loadingMore = false

    init {
        loadCharacters()
    }

    /** Загрузка первой страницы (или повторная попытка после ошибки) */
    fun loadCharacters() {
        viewModelScope.launch {
            uiState = CharactersUiState.Loading
            currentPage = 1
            endReached = false
            try {
                val response = charactersRepository.getCharacters(page = 1)
                endReached = response.info.next == null
                uiState = CharactersUiState.Success(response.results)
            } catch (e: CancellationException) {
                throw e // Отмену корутины не скрываем
            } catch (e: IOException) {
                uiState = CharactersUiState.Error
            } catch (e: HttpException) {
                uiState = CharactersUiState.Error
            } catch (e: SerializationException) {
                uiState = CharactersUiState.Error
            }
        }
    }

    /** Подгрузка следующей страницы — вызывается при прокрутке к концу списка */
    fun loadNextPage() {
        val state = uiState
        if (loadingMore || endReached || state !is CharactersUiState.Success) return

        loadingMore = true
        uiState = state.copy(isLoadingMore = true)

        viewModelScope.launch {
            try {
                val nextPage = currentPage + 1
                val response = charactersRepository.getCharacters(page = nextPage)
                currentPage = nextPage
                endReached = response.info.next == null
                uiState = CharactersUiState.Success(
                    characters = state.characters + response.results
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: IOException) {
                uiState = state.copy(isLoadingMore = false, loadMoreFailed = true)
            } catch (e: HttpException) {
                uiState = state.copy(isLoadingMore = false, loadMoreFailed = true)
            } catch (e: SerializationException) {
                uiState = state.copy(isLoadingMore = false, loadMoreFailed = true)
            } finally {
                loadingMore = false
            }
        }
    }

    /** Повторная подгрузка после ошибки (кнопка в конце списка) */
    fun retryLoadMore() {
        val state = uiState
        if (state is CharactersUiState.Success) {
            uiState = state.copy(loadMoreFailed = false)
        }
        loadNextPage()
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]
                        as RickAndMortyApplication
                CharactersViewModel(
                    charactersRepository = application.container.charactersRepository
                )
            }
        }
    }
}

package com.example.rickandmorty

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.rickandmorty.data.CharactersRepository
import com.example.rickandmorty.ui.characters.CharactersScreen
import com.example.rickandmorty.ui.characters.CharactersViewModel
import com.example.rickandmorty.ui.detail.CharacterDetailScreen
import com.example.rickandmorty.ui.detail.CharacterDetailViewModel
import com.example.rickandmorty.ui.theme.RickAndMortyTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val repository = (application as RickAndMortyApplication).container.charactersRepository
        setContent {
            RickAndMortyTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    RickAndMortyApp(repository)
                }
            }
        }
    }
}

/**
 * Переключение между двумя экранами приложения.
 * Самый простой способ навигации — переменная с id выбранного персонажа:
 * -1 — показываем список «Персонажи»,
 * иначе — экран «Персонаж» с этим id.
 */
@Composable
fun RickAndMortyApp(repository: CharactersRepository) {
    var selectedCharacterId by rememberSaveable { mutableStateOf(-1) }

    if (selectedCharacterId == -1) {
        val charactersViewModel = viewModel { CharactersViewModel(repository) }
        CharactersScreen(
            uiState = charactersViewModel.uiState,
            onLoadMore = charactersViewModel::loadNextPage,
            onRetryLoadMore = charactersViewModel::retryLoadMore,
            onRetry = charactersViewModel::loadCharacters,
            onSelectCharacter = { selectedCharacterId = it }
        )
    } else {
        val characterId = selectedCharacterId
        // Ключ с id персонажа: для каждого персонажа — своя ViewModel
        val detailViewModel = viewModel(key = "character_detail_$characterId") {
            CharacterDetailViewModel(characterId, repository)
        }
        CharacterDetailScreen(
            uiState = detailViewModel.uiState,
            onRetry = detailViewModel::loadCharacter,
            onBack = { selectedCharacterId = -1 }
        )
    }
}

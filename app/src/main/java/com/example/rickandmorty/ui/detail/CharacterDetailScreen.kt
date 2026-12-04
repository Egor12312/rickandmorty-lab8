package com.example.rickandmorty.ui.detail

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.rickandmorty.R
import com.example.rickandmorty.model.Character
import com.example.rickandmorty.model.Episode
import com.example.rickandmorty.ui.ErrorScreen
import com.example.rickandmorty.ui.LoadingScreen

/**
 * Экран «Персонаж»: фотография, информация о персонаже
 * и список серий, где он появлялся.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CharacterDetailScreen(
    uiState: CharacterDetailUiState,
    onRetry: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Кнопка «назад» на экране возвращает к списку персонажей
    BackHandler(onBack = onBack)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = stringResource(R.string.character_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.back)
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        when (val state = uiState) {
            is CharacterDetailUiState.Loading -> LoadingScreen(
                modifier = modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            )

            is CharacterDetailUiState.Error -> ErrorScreen(
                retryAction = onRetry,
                modifier = modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            )

            is CharacterDetailUiState.Success -> CharacterDetails(
                state = state,
                contentPadding = innerPadding,
                modifier = modifier
            )
        }
    }
}

@Composable
private fun CharacterDetails(
    state: CharacterDetailUiState.Success,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = contentPadding.calculateTopPadding() + 16.dp,
            bottom = contentPadding.calculateBottomPadding() + 16.dp
        )
    ) {
        // Информация о персонаже
        item {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(state.character.image)
                    .crossfade(true)
                    .build(),
                contentDescription = state.character.name,
                placeholder = painterResource(R.drawable.loading_img),
                error = painterResource(R.drawable.ic_broken_image),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = state.character.name,
                style = MaterialTheme.typography.headlineSmall
            )
            Spacer(modifier = Modifier.height(12.dp))
            CharacterInfo(character = state.character)
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = stringResource(R.string.episodes),
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(modifier = Modifier.height(8.dp))
        }

        // Серии, где появлялся персонаж
        items(items = state.episodes, key = { it.id }) { episode ->
            EpisodeRow(episode = episode)
        }

        if (state.episodes.isEmpty()) {
            item {
                Text(
                    text = stringResource(R.string.no_episodes),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

/** Строка с информацией о персонаже */
@Composable
private fun CharacterInfo(character: Character) {
    val unknown = stringResource(R.string.unknown)
    val rows = listOf(
        stringResource(R.string.status) to character.status,
        stringResource(R.string.species) to character.species,
        stringResource(R.string.gender) to character.gender,
        stringResource(R.string.type) to character.type,
        stringResource(R.string.origin) to character.origin.name
    )
    rows.forEach { (label, value) ->
        Text(
            text = "$label: ${value.ifBlank { unknown }}",
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp)
        )
    }
}

/** Одна серия: номер и название */
@Composable
private fun EpisodeRow(episode: Episode) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Text(
            text = episode.episode,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.padding(horizontal = 4.dp))
        Text(
            text = episode.name,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

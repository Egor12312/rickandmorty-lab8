package com.example.rickandmorty.ui.characters

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.rickandmorty.R
import com.example.rickandmorty.model.Character
import com.example.rickandmorty.ui.ErrorScreen
import com.example.rickandmorty.ui.LoadingScreen
import kotlinx.coroutines.flow.distinctUntilChanged

/**
 * Экран «Персонажи»: список персонажей с фотографиями, именем и типом.
 * Список подгружается постранично (пагинация).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CharactersScreen(
    uiState: CharactersUiState,
    onLoadMore: () -> Unit,
    onRetryLoadMore: () -> Unit,
    onRetry: () -> Unit,
    onSelectCharacter: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        topBar = {
            TopAppBar(title = { Text(text = stringResource(R.string.characters_title)) })
        }
    ) { innerPadding ->
        when (val state = uiState) {
            is CharactersUiState.Loading -> LoadingScreen(
                modifier = modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            )

            is CharactersUiState.Error -> ErrorScreen(
                retryAction = onRetry,
                modifier = modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            )

            is CharactersUiState.Success -> CharactersList(
                state = state,
                contentPadding = innerPadding,
                onLoadMore = onLoadMore,
                onRetryLoadMore = onRetryLoadMore,
                onSelectCharacter = onSelectCharacter,
                modifier = modifier
            )
        }
    }
}

@Composable
private fun CharactersList(
    state: CharactersUiState.Success,
    contentPadding: PaddingValues,
    onLoadMore: () -> Unit,
    onRetryLoadMore: () -> Unit,
    onSelectCharacter: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()

    // Пагинация: подгружаем следующую страницу,
    // когда пользователь доскроллил почти до конца списка
    LaunchedEffect(listState) {
        snapshotFlow {
            val layoutInfo = listState.layoutInfo
            val lastVisible = layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            lastVisible >= layoutInfo.totalItemsCount - 3
        }
            .distinctUntilChanged()
            .collect { nearEnd -> if (nearEnd) onLoadMore() }
    }

    LazyColumn(
        state = listState,
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 8.dp,
            end = 8.dp,
            top = contentPadding.calculateTopPadding() + 8.dp,
            bottom = contentPadding.calculateBottomPadding() + 8.dp
        ),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(items = state.characters, key = { it.id }) { character ->
            CharacterCard(
                character = character,
                onClick = { onSelectCharacter(character.id) }
            )
        }

        // Иникатор загрузки следующей страницы
        if (state.isLoadingMore) {
            item {
                CircularProgressIndicator(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                )
            }
        }

        // Ошибка при подгрузке: сообщение и кнопка повторить
        if (state.loadMoreFailed) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(text = stringResource(R.string.load_more_failed))
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(onClick = onRetryLoadMore) {
                        Text(text = stringResource(R.string.retry))
                    }
                }
            }
        }
    }
}

/** Карточка одного персонажа: фотография, имя и тип */
@Composable
private fun CharacterCard(
    character: Character,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Row(
            modifier = Modifier.padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(character.image)
                    .crossfade(true)
                    .build(),
                contentDescription = character.name,
                placeholder = painterResource(R.drawable.loading_img),
                error = painterResource(R.drawable.ic_broken_image),
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(96.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = character.name,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                // Тип персонажа: человек, пришелец и т.д.
                val type = character.species
                    .ifBlank { character.type }
                    .ifBlank { stringResource(R.string.unknown) }
                Text(
                    text = type,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

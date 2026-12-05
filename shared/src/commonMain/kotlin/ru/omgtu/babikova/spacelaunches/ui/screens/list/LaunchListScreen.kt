package ru.omgtu.babikova.spacelaunches.ui.screens.list

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.flow.first
import org.jetbrains.compose.resources.stringResource
import ru.omgtu.babikova.spacelaunches.resources.Res
import ru.omgtu.babikova.spacelaunches.resources.action_show_favorites
import ru.omgtu.babikova.spacelaunches.resources.favorites_empty
import ru.omgtu.babikova.spacelaunches.resources.list_from_cache
import ru.omgtu.babikova.spacelaunches.resources.nothing_found
import ru.omgtu.babikova.spacelaunches.resources.search_hint
import ru.omgtu.babikova.spacelaunches.ui.components.LaunchCard
import ru.omgtu.babikova.spacelaunches.ui.components.LoadContent
import ru.omgtu.babikova.spacelaunches.ui.components.LoadError
import ru.omgtu.babikova.spacelaunches.ui.components.LoadingIndicator
import ru.omgtu.babikova.spacelaunches.ui.LoadState
import ru.omgtu.babikova.spacelaunches.ui.list.LaunchListIntent
import ru.omgtu.babikova.spacelaunches.ui.list.LaunchListState
import ru.omgtu.babikova.spacelaunches.ui.list.NextPage

@Composable
fun LaunchListScreen(
    state: LaunchListState,
    onIntent: (LaunchListIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        val fromCache = (state.content as? LoadState.Loaded)?.value?.fromCache == true
        if (fromCache) {
            Text(
                text = stringResource(Res.string.list_from_cache),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onTertiaryContainer,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.tertiaryContainer)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
            )
        }
        OutlinedTextField(
            value = state.query,
            onValueChange = { onIntent(LaunchListIntent.QueryChanged(it)) },
            label = { Text(stringResource(Res.string.search_hint)) },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
        )
        FilterChip(
            selected = state.favoritesOnly,
            onClick = { onIntent(LaunchListIntent.FavoritesFilterToggled) },
            label = { Text(stringResource(Res.string.action_show_favorites)) },
            modifier = Modifier.padding(start = 16.dp, bottom = 8.dp),
        )
        LoadContent(
            state = state.content,
            onRetry = { onIntent(LaunchListIntent.Retry) },
            emptyText = if (state.favoritesOnly && state.favorites.isEmpty()) {
                stringResource(Res.string.favorites_empty)
            } else {
                stringResource(Res.string.nothing_found)
            },
        ) { content ->
            key(state.query) {
                val listState = rememberLazyListState()
                val loadNextPage = { onIntent(LaunchListIntent.LoadNextPage) }

                if (content.nextOffset != null && content.nextPage == NextPage.Idle) {
                    LaunchedEffect(listState, content.nextOffset) {
                        snapshotFlow { listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index }
                            .first { it != null && it >= content.items.lastIndex }
                        loadNextPage()
                    }
                }

                LazyColumn(
                    state = listState,
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(content.items, key = { it.id }) { card ->
                        LaunchCard(
                            card = card,
                            isFavorite = card.id in state.favorites,
                            onFavoriteClick = { onIntent(LaunchListIntent.FavoriteToggled(card.id)) },
                            onClick = { onIntent(LaunchListIntent.CardClicked(card.id)) },
                        )
                    }
                    when (content.nextPage) {
                        NextPage.Loading -> item { LoadingIndicator() }
                        NextPage.Error -> item { LoadError(loadNextPage) }
                        NextPage.Idle -> Unit
                    }
                }
            }
        }
    }
}

package ru.omgtu.babikova.spacelaunches.ui.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import ru.omgtu.babikova.spacelaunches.Screen
import ru.omgtu.babikova.spacelaunches.data.FavoritesStore
import ru.omgtu.babikova.spacelaunches.data.mergePage
import ru.omgtu.babikova.spacelaunches.domain.LaunchRepository
import ru.omgtu.babikova.spacelaunches.ui.LoadState
import ru.omgtu.babikova.spacelaunches.ui.loadState
import ru.omgtu.babikova.spacelaunches.ui.model.toCardUi
import ru.omgtu.babikova.spacelaunches.ui.navigation.Navigator

private const val SEARCH_DELAY_MS = 350L

class LaunchListViewModel(
    private val repository: LaunchRepository,
    private val favorites: FavoritesStore,
    private val navigator: Navigator,
) : ViewModel() {

    private val _state = MutableStateFlow(LaunchListState(favorites = favorites.ids.value))
    val state = _state.asStateFlow()

    private var request: Job? = null

    init {
        viewModelScope.launch {
            favorites.ids.collect { ids ->
                _state.value = _state.value.copy(favorites = ids)
                if (_state.value.favoritesOnly) showFavorites(_state.value.query)
            }
        }
        loadFirstPage("")
    }

    fun onIntent(intent: LaunchListIntent) {
        when (intent) {
            is LaunchListIntent.QueryChanged -> {
                if (_state.value.favoritesOnly) {
                    showFavorites(intent.value)
                } else {
                    loadFirstPage(intent.value, waitForTyping = true)
                }
            }
            is LaunchListIntent.CardClicked -> navigator.addToBackStack(Screen.Detail(intent.id))
            LaunchListIntent.Retry -> {
                if (_state.value.favoritesOnly) {
                    showFavorites(_state.value.query)
                } else {
                    loadFirstPage(_state.value.query)
                }
            }
            LaunchListIntent.LoadNextPage -> loadNextPage()
            is LaunchListIntent.FavoriteToggled -> favorites.toggle(intent.id)
            LaunchListIntent.FavoritesFilterToggled -> toggleFavorites()
        }
    }

    private fun toggleFavorites() {
        val favoritesOnly = !_state.value.favoritesOnly
        _state.value = _state.value.copy(favoritesOnly = favoritesOnly)
        if (favoritesOnly) showFavorites(_state.value.query) else loadFirstPage(_state.value.query)
    }

    private fun showFavorites(query: String) {
        request?.cancel()
        _state.value = _state.value.copy(query = query, content = LoadState.Loading)
        request = viewModelScope.launch {
            val content = loadState {
                val ids = favorites.ids.value
                val launches = repository.getCachedLaunches().filter {
                    it.id in ids && it.name.contains(query.trim(), ignoreCase = true)
                }
                if (launches.isEmpty()) null else LaunchListContent(
                    launches.map { it.toCardUi() },
                    nextOffset = null,
                )
            }
            _state.value = _state.value.copy(content = content)
        }
    }

    private fun loadFirstPage(query: String, waitForTyping: Boolean = false) {
        request?.cancel()
        _state.value = _state.value.copy(query = query, content = LoadState.Loading)
        request = viewModelScope.launch {
            if (waitForTyping) delay(SEARCH_DELAY_MS)
            val content = loadState {
                val page = repository.getLaunches(query, offset = 0)
                if (page.items.isEmpty()) null else withContext(Dispatchers.Default) {
                    LaunchListContent(
                        mergePage(emptyList(), page.items.map { it.toCardUi() }) { it.id },
                        page.nextOffset,
                        fromCache = page.fromCache,
                    )
                }
            }
            _state.value = _state.value.copy(content = content)
        }
    }

    private fun loadNextPage() {
        val current = _state.value
        val content = (current.content as? LoadState.Loaded)?.value ?: return
        val offset = content.nextOffset ?: return
        if (content.nextPage == NextPage.Loading) return

        _state.value = current.copy(content = LoadState.Loaded(content.copy(nextPage = NextPage.Loading)))
        request = viewModelScope.launch {
            val result = loadState {
                val page = repository.getLaunches(current.query, offset)
                withContext(Dispatchers.Default) {
                    val items = mergePage(content.items, page.items.map { it.toCardUi() }) { it.id }
                    LaunchListContent(items, page.nextOffset, fromCache = page.fromCache)
                }
            }
            _state.value = current.copy(
                content = when (result) {
                    is LoadState.Loaded -> result
                    else -> LoadState.Loaded(content.copy(nextPage = NextPage.Error))
                },
            )
        }
    }
}

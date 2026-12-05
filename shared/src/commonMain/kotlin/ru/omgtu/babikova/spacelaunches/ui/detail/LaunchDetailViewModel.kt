package ru.omgtu.babikova.spacelaunches.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import ru.omgtu.babikova.spacelaunches.Screen
import ru.omgtu.babikova.spacelaunches.data.FavoritesStore
import ru.omgtu.babikova.spacelaunches.domain.LaunchRepository
import ru.omgtu.babikova.spacelaunches.ui.LoadState
import ru.omgtu.babikova.spacelaunches.ui.loadState
import ru.omgtu.babikova.spacelaunches.ui.model.toDetailUi
import ru.omgtu.babikova.spacelaunches.ui.navigation.Navigator

class LaunchDetailViewModel(
    private val launchId: String,
    private val repository: LaunchRepository,
    private val favorites: FavoritesStore,
    private val navigator: Navigator,
) : ViewModel() {

    private val _state = MutableStateFlow(
        LaunchDetailState(isFavorite = launchId in favorites.ids.value),
    )
    val state = _state.asStateFlow()

    init {
        load()
        viewModelScope.launch {
            favorites.ids.collect { ids ->
                _state.value = _state.value.copy(isFavorite = launchId in ids)
            }
        }
    }

    fun load() {
        _state.value = _state.value.copy(launch = LoadState.Loading)
        viewModelScope.launch {
            _state.value = _state.value.copy(
                launch = loadState { repository.getLaunch(launchId)?.toDetailUi() },
            )
        }
    }

    fun onIntent(intent: LaunchDetailIntent) {
        when (intent) {
            is LaunchDetailIntent.ProviderClicked -> navigator.addToBackStack(Screen.Agency(intent.id))
            is LaunchDetailIntent.PadClicked -> navigator.addToBackStack(Screen.Pad(intent.id))
            LaunchDetailIntent.FavoriteToggled -> favorites.toggle(launchId)
        }
    }
}

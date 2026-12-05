package ru.omgtu.babikova.spacelaunches.ui.detail

import ru.omgtu.babikova.spacelaunches.ui.LoadState
import ru.omgtu.babikova.spacelaunches.ui.model.LaunchDetailUi

data class LaunchDetailState(
    val launch: LoadState<LaunchDetailUi> = LoadState.Loading,
    val isFavorite: Boolean = false,
)

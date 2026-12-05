package ru.omgtu.babikova.spacelaunches.ui.detail

sealed interface LaunchDetailIntent {
    data class ProviderClicked(val id: Int) : LaunchDetailIntent
    data class PadClicked(val id: Int) : LaunchDetailIntent
    data object FavoriteToggled : LaunchDetailIntent
}

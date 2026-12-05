package ru.omgtu.babikova.spacelaunches.ui.navigation

import ru.omgtu.babikova.spacelaunches.Screen

internal fun screenFromPath(path: String?): Screen? {
    val segments = path?.trim('/')?.split('/') ?: return null
    if (segments.size != 2) return null
    val id = segments[1]
    return when (segments[0]) {
        "launch" -> Screen.Detail(id)
        "agency" -> id.toIntOrNull()?.let(Screen::Agency)
        "pad" -> id.toIntOrNull()?.let(Screen::Pad)
        else -> null
    }
}

internal fun Screen.path(): String = when (this) {
    Screen.List -> "/"
    is Screen.Detail -> "/launch/$id"
    is Screen.Agency -> "/agency/$id"
    is Screen.Pad -> "/pad/$id"
}

internal fun initialScreens(path: String?): List<Screen> {
    val screen = screenFromPath(path) ?: return listOf(Screen.List)
    return listOf(Screen.List, screen)
}

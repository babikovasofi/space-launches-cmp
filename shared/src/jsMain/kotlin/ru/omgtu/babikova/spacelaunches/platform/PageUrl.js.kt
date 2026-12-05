package ru.omgtu.babikova.spacelaunches.platform

import kotlinx.browser.window

internal actual fun currentPagePath(): String? = window.location.pathname

internal actual fun replacePagePath(path: String) {
    window.history.replaceState(null, "", path)
}

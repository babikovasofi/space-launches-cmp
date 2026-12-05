@file:OptIn(kotlin.js.ExperimentalWasmJsInterop::class)

package ru.omgtu.babikova.spacelaunches.platform

internal actual fun currentPagePath(): String? = js("window.location.pathname")

internal actual fun replacePagePath(path: String) {
    js("window.history.replaceState(null, '', path)")
}

package ru.omgtu.babikova.spacelaunches

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application

fun main() {
    applySavedLocale()
    application {
        Window(
            onCloseRequest = ::exitApplication,
            title = "SpaceLaunches",
        ) {
            App()
        }
    }
}

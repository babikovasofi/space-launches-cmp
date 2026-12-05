package ru.omgtu.babikova.spacelaunches.data

import ru.omgtu.babikova.spacelaunches.store.KeyValueStore

class ThemeStore(private val store: KeyValueStore) {

    var dark: Boolean
        get() = store.getString(KEY) == DARK
        set(value) {
            store.putString(KEY, if (value) DARK else LIGHT)
        }

    private companion object {
        const val KEY = "theme"
        const val DARK = "dark"
        const val LIGHT = "light"
    }
}

package ru.omgtu.babikova.spacelaunches.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import ru.omgtu.babikova.spacelaunches.store.KeyValueStore

class FavoritesStore(private val store: KeyValueStore) {

    private val _ids = MutableStateFlow(read())
    val ids: StateFlow<Set<String>> = _ids.asStateFlow()

    fun toggle(id: String) {
        val next = if (id in _ids.value) _ids.value - id else _ids.value + id
        _ids.value = next
        if (next.isEmpty()) store.remove(KEY) else store.putString(KEY, next.joinToString(","))
    }

    private fun read(): Set<String> =
        store.getString(KEY)
            ?.split(",")
            ?.filter { it.isNotBlank() }
            ?.toSet()
            .orEmpty()

    private companion object {
        const val KEY = "favorites"
    }
}

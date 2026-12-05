package ru.omgtu.babikova.spacelaunches.data

import kotlinx.serialization.json.Json
import ru.omgtu.babikova.spacelaunches.domain.Launch
import ru.omgtu.babikova.spacelaunches.store.KeyValueStore

internal class LaunchCache(
    private val store: KeyValueStore,
    private val json: Json,
) {

    fun read(): List<Launch> {
        val raw = store.getString(KEY) ?: return emptyList()
        return try {
            json.decodeFromString<List<Launch>>(raw)
        } catch (exception: Exception) {
            store.remove(KEY)
            emptyList()
        }
    }

    fun find(id: String): Launch? = read().firstOrNull { it.id == id }

    fun upsert(launches: List<Launch>) {
        if (launches.isEmpty()) return
        val merged = read().toMutableList()
        launches.forEach { launch ->
            val index = merged.indexOfFirst { it.id == launch.id }
            if (index >= 0) merged[index] = launch else merged.add(launch)
        }
        store.putString(KEY, json.encodeToString(merged))
    }

    private companion object {
        const val KEY = "launch-cache"
    }
}

package ru.omgtu.babikova.spacelaunches.store

import ru.omgtu.babikova.spacelaunches.platform.localStorageGetItem
import ru.omgtu.babikova.spacelaunches.platform.localStorageRemoveItem
import ru.omgtu.babikova.spacelaunches.platform.localStorageSetItem

class LocalStorageKeyValueStore : KeyValueStore {

    override fun getString(key: String): String? = localStorageGetItem(scoped(key))

    override fun putString(key: String, value: String) {
        localStorageSetItem(scoped(key), value)
    }

    override fun remove(key: String) {
        localStorageRemoveItem(scoped(key))
    }

    private fun scoped(key: String) = "$STORE_NAME.$key"
}

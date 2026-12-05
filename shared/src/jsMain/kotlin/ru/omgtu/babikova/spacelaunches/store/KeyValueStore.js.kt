package ru.omgtu.babikova.spacelaunches.store

actual fun createKeyValueStore(): KeyValueStore = LocalStorageKeyValueStore()

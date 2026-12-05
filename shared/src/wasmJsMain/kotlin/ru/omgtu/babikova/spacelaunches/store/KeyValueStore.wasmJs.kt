@file:OptIn(kotlin.js.ExperimentalWasmJsInterop::class)

package ru.omgtu.babikova.spacelaunches.store

actual fun createKeyValueStore(): KeyValueStore = LocalStorageKeyValueStore()

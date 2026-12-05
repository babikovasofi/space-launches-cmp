package ru.omgtu.babikova.spacelaunches.store

import android.content.Context
import ru.omgtu.babikova.spacelaunches.platform.AndroidStoreContext

actual fun createKeyValueStore(): KeyValueStore {
    val context = requireNotNull(AndroidStoreContext.context) {
        "AndroidStoreContext.install must be called before createKeyValueStore"
    }
    return SharedPreferencesKeyValueStore(
        context.getSharedPreferences(STORE_NAME, Context.MODE_PRIVATE),
    )
}

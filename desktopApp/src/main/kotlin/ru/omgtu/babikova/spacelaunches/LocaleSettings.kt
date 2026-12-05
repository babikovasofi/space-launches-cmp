package ru.omgtu.babikova.spacelaunches

import java.util.Locale
import ru.omgtu.babikova.spacelaunches.store.createKeyValueStore

private const val LOCALE_KEY = "locale"
private const val LOCALE_PROPERTY = "space-launches.locale"

internal fun applySavedLocale() {
    val store = createKeyValueStore()
    val requested = System.getProperty(LOCALE_PROPERTY)
    val locale = if (requested != null) {
        store.putString(LOCALE_KEY, requested)
        requested
    } else {
        store.getString(LOCALE_KEY)
    } ?: return

    Locale.setDefault(Locale.forLanguageTag(locale))
    System.setProperty("user.language", locale)
    System.setProperty("user.country", "")
}

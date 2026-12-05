package ru.omgtu.babikova.spacelaunches.platform

import android.content.Context

object AndroidStoreContext {
    internal var context: Context? = null
        private set

    fun install(context: Context) {
        this.context = context.applicationContext
    }
}

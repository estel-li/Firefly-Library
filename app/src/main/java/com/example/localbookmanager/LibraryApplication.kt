package com.example.localbookmanager

import android.app.Application
import com.example.localbookmanager.di.AppContainer

class LibraryApplication : Application() {
    lateinit var appContainer: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        appContainer = AppContainer(this)
    }
}

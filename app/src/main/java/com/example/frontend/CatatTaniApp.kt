package com.example.frontend

import android.app.Application
import com.example.frontend.di.AppContainer

/** Dijalankan pertama kali saat aplikasi dibuka. */
class CatatTaniApp : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
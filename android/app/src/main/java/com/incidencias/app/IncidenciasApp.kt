package com.incidencias.app

import android.app.Application
import com.incidencias.app.data.AppContainer

class IncidenciasApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}

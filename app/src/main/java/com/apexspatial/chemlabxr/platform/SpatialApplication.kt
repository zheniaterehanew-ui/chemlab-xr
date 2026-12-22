package com.apexspatial.chemlabxr.platform

import android.app.Application
import com.pico.spatial.ui.foundation.dsl.launch
import com.apexspatial.chemlabxr.mainApp

class SpatialApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        launch(::mainApp)
    }
}

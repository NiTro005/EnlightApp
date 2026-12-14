
package com.example.enlightapp

import android.app.Application
import com.example.enlightapp.di.AppContainer

class EnlightApplication : Application() {

    val appContainer: AppContainer by lazy {
        AppContainer(applicationContext)
    }
}

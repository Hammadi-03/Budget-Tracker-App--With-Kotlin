package com.example

import android.app.Application
import com.example.di.AppContainer
import com.google.firebase.FirebaseApp

class BudgetKuApplication : Application() {
    lateinit var container: AppContainer
    
    override fun onCreate() {
        super.onCreate()
        FirebaseApp.initializeApp(this)
        container = AppContainer(this)
    }
}

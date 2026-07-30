package com.example.financeflow

import android.app.Application
import com.example.financeflow.di.AppContainer

class FinanceFlowApplication : Application() {
    lateinit var appContainer: AppContainer

    override fun onCreate() {
        super.onCreate()
        appContainer = AppContainer(this)
    }
}
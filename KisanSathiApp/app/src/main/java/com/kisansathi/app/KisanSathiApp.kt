package com.kisansathi.app

import android.app.Application
import com.kisansathi.app.data.local.KisanSathiDatabase

class KisanSathiApp : Application() {

    lateinit var database: KisanSathiDatabase
        private set

    override fun onCreate() {
        super.onCreate()
        instance = this
        database = KisanSathiDatabase.getInstance(this)
    }

    companion object {
        lateinit var instance: KisanSathiApp
            private set
    }
}

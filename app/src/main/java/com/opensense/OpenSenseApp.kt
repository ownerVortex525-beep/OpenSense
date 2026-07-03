package com.opensense

import android.app.Application
import com.opensense.data.database.ScanDatabase

class OpenSenseApp : Application() {

    val database: ScanDatabase by lazy {
        ScanDatabase.getDatabase(this)
    }

    override fun onCreate() {
        super.onCreate()
        instance = this
    }

    companion object {
        lateinit var instance: OpenSenseApp
            private set
    }
}

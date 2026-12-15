package com.servistrack.app

import android.app.Application
import com.servistrack.app.data.AkunDefault
import com.servistrack.app.data.local.database.ServisTrackDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class ServisTrackApplication : Application() {

    val database: ServisTrackDatabase by lazy { ServisTrackDatabase.getInstance(this) }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        scope.launch { AkunDefault.seed(database) }
    }
}

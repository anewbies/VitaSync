package com.vitasync.health

import android.app.Application
import com.vitasync.health.data.HealthRepository
import com.vitasync.health.data.healthconnect.HealthConnectManager
import com.vitasync.health.data.local.VitaSyncDatabase

class VitaSyncApplication : Application() {
    val database: VitaSyncDatabase by lazy { VitaSyncDatabase.getInstance(this) }
    val healthConnectManager: HealthConnectManager by lazy { HealthConnectManager(this) }
    val repository: HealthRepository by lazy { HealthRepository(database, healthConnectManager) }
}

package com.darooyad

import android.app.Application
import com.darooyad.data.database.AppDatabase
import com.darooyad.data.repository.MedicineRepository

class DarooYadApp : Application() {
    val database by lazy { AppDatabase.getInstance(this) }
    val repository by lazy {
        MedicineRepository(
            medicineDao = database.medicineDao(),
            doseLogDao = database.doseLogDao()
        )
    }
}

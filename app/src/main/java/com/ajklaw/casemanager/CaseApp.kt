package com.ajklaw.casemanager

import android.app.Application
import com.ajklaw.casemanager.data.AppDatabase
import com.ajklaw.casemanager.repository.CaseRepository

class CaseApp : Application() {
    val database by lazy { AppDatabase.getDatabase(this) }
    val repository by lazy { CaseRepository(database.caseDao()) }
}

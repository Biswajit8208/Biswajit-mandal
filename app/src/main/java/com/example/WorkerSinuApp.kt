package com.example

import android.app.Application
import com.example.data.local.datastore.UserPreferencesManager
import com.example.data.local.db.AppDatabase
import com.example.data.remote.gemini.WorkerSaathiRepository
import com.example.data.repository.*
import com.example.util.ads.AdManager

class WorkerSinuApp : Application() {

    val database: AppDatabase by lazy { AppDatabase.getDatabase(this) }
    val userPrefsManager: UserPreferencesManager by lazy { UserPreferencesManager(this) }

    val workerProfileRepository: WorkerProfileRepository by lazy {
        WorkerProfileRepository(database.workerProfileDao(), userPrefsManager)
    }

    val employmentRepository: EmploymentRepository by lazy {
        EmploymentRepository(database.employmentDao())
    }

    val attendanceRepository: AttendanceRepository by lazy {
        AttendanceRepository(database.attendanceDao())
    }

    val salaryRepository: SalaryRepository by lazy {
        SalaryRepository(database.salaryDao())
    }

    val documentRepository: DocumentRepository by lazy {
        DocumentRepository(database.documentDao())
    }

    val jobRepository: JobRepository by lazy {
        JobRepository(database.jobDao())
    }

    val trainingContentRepository: TrainingContentRepository by lazy {
        TrainingContentRepository(database.trainingDao())
    }

    val pfESIRepository: PFESIRepository by lazy {
        PFESIRepository()
    }

    val workerSaathiRepository: WorkerSaathiRepository by lazy {
        WorkerSaathiRepository(database.aiDao())
    }

    override fun onCreate() {
        super.onCreate()
        // Initialize AdMob Test Ad Engine safely
        AdManager.initialize(this)
    }
}

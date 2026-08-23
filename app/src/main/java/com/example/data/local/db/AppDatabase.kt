package com.example.data.local.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        WorkerProfileEntity::class,
        EmploymentRecordEntity::class,
        AttendanceRecordEntity::class,
        SalaryRecordEntity::class,
        DocumentEntity::class,
        SavedCalculationEntity::class,
        JobEntity::class,
        JobApplicationEntity::class,
        TrainingProgressEntity::class,
        AIConversationEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun workerProfileDao(): WorkerProfileDao
    abstract fun employmentDao(): EmploymentDao
    abstract fun attendanceDao(): AttendanceDao
    abstract fun salaryDao(): SalaryDao
    abstract fun documentDao(): DocumentDao
    abstract fun jobDao(): JobDao
    abstract fun trainingDao(): TrainingDao
    abstract fun aiDao(): AIDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "worker_sinu_db"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}

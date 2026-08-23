package com.example.data.local.db

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkerProfileDao {
    @Query("SELECT * FROM worker_profile WHERE id = 'primary_worker' LIMIT 1")
    fun getProfile(): Flow<WorkerProfileEntity?>

    @Query("SELECT * FROM worker_profile WHERE id = 'primary_worker' LIMIT 1")
    suspend fun getProfileSync(): WorkerProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfile(profile: WorkerProfileEntity)

    @Update
    suspend fun updateProfile(profile: WorkerProfileEntity)

    @Query("UPDATE worker_profile SET companyName = :companyName WHERE id = 'primary_worker'")
    suspend fun updateCompanyName(companyName: String)

    @Query("UPDATE worker_profile SET uanNumber = :uan, pfMemberId = :memberId WHERE id = 'primary_worker'")
    suspend fun updatePFDetails(uan: String, memberId: String)

    @Query("UPDATE worker_profile SET esiNumber = :esiNumber WHERE id = 'primary_worker'")
    suspend fun updateESIDetails(esiNumber: String)

    @Query("UPDATE worker_profile SET biometricEnabled = :enabled WHERE id = 'primary_worker'")
    suspend fun setBiometricEnabled(enabled: Boolean)

    @Query("DELETE FROM worker_profile")
    suspend fun clearProfile()
}

@Dao
interface EmploymentDao {
    @Query("SELECT * FROM employment_records ORDER BY isCurrent DESC, createdAt DESC")
    fun getAllEmploymentRecords(): Flow<List<EmploymentRecordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEmployment(record: EmploymentRecordEntity): Long

    @Update
    suspend fun updateEmployment(record: EmploymentRecordEntity)

    @Query("DELETE FROM employment_records WHERE id = :id")
    suspend fun deleteEmploymentById(id: Long)

    @Query("DELETE FROM employment_records")
    suspend fun clearAll()
}

@Dao
interface AttendanceDao {
    @Query("SELECT * FROM attendance_records ORDER BY dateStr DESC")
    fun getAllAttendance(): Flow<List<AttendanceRecordEntity>>

    @Query("SELECT * FROM attendance_records WHERE dateStr LIKE :yearMonthPrefix || '%' ORDER BY dateStr ASC")
    fun getAttendanceForMonth(yearMonthPrefix: String): Flow<List<AttendanceRecordEntity>>

    @Query("SELECT * FROM attendance_records WHERE dateStr = :dateStr LIMIT 1")
    suspend fun getRecordForDate(dateStr: String): AttendanceRecordEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(record: AttendanceRecordEntity)

    @Delete
    suspend fun deleteRecord(record: AttendanceRecordEntity)

    @Query("DELETE FROM attendance_records")
    suspend fun clearAll()
}

@Dao
interface SalaryDao {
    @Query("SELECT * FROM salary_records ORDER BY salaryYear DESC, createdAt DESC")
    fun getAllSalaryRecords(): Flow<List<SalaryRecordEntity>>

    @Query("SELECT * FROM salary_records WHERE companyName = :company ORDER BY salaryYear DESC, createdAt DESC")
    fun getSalaryRecordsByCompany(company: String): Flow<List<SalaryRecordEntity>>

    @Query("SELECT * FROM salary_records WHERE id = :id LIMIT 1")
    suspend fun getSalaryRecordById(id: Long): SalaryRecordEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSalaryRecord(record: SalaryRecordEntity): Long

    @Update
    suspend fun updateSalaryRecord(record: SalaryRecordEntity)

    @Query("DELETE FROM salary_records WHERE id = :id")
    suspend fun deleteSalaryRecordById(id: Long)

    @Query("SELECT * FROM saved_calculations ORDER BY timestamp DESC")
    fun getAllSavedCalculations(): Flow<List<SavedCalculationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSavedCalculation(calc: SavedCalculationEntity)

    @Query("DELETE FROM saved_calculations WHERE id = :id")
    suspend fun deleteSavedCalculationById(id: Long)

    @Query("DELETE FROM salary_records")
    suspend fun clearSalaryRecords()

    @Query("DELETE FROM saved_calculations")
    suspend fun clearSavedCalculations()
}

@Dao
interface DocumentDao {
    @Query("SELECT * FROM documents ORDER BY createdAt DESC")
    fun getAllDocuments(): Flow<List<DocumentEntity>>

    @Query("SELECT * FROM documents WHERE category = :category ORDER BY createdAt DESC")
    fun getDocumentsByCategory(category: String): Flow<List<DocumentEntity>>

    @Query("SELECT * FROM documents WHERE companyName = :company ORDER BY createdAt DESC")
    fun getDocumentsByCompany(company: String): Flow<List<DocumentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDocument(doc: DocumentEntity): Long

    @Query("UPDATE documents SET title = :newTitle WHERE id = :id")
    suspend fun updateDocumentTitle(id: Long, newTitle: String)

    @Query("DELETE FROM documents WHERE id = :id")
    suspend fun deleteDocumentById(id: Long)

    @Query("DELETE FROM documents")
    suspend fun clearDocuments()
}

@Dao
interface JobDao {
    @Query("SELECT * FROM jobs ORDER BY isFeatured DESC, id ASC")
    fun getAllJobs(): Flow<List<JobEntity>>

    @Query("SELECT * FROM jobs WHERE id = :id LIMIT 1")
    suspend fun getJobById(id: String): JobEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertJobs(jobs: List<JobEntity>)

    @Query("SELECT * FROM job_applications ORDER BY id DESC")
    fun getAllApplications(): Flow<List<JobApplicationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertApplication(application: JobApplicationEntity): Long

    @Query("DELETE FROM jobs")
    suspend fun clearJobs()

    @Query("DELETE FROM job_applications")
    suspend fun clearApplications()
}

@Dao
interface TrainingDao {
    @Query("SELECT * FROM training_progress")
    fun getAllProgress(): Flow<List<TrainingProgressEntity>>

    @Query("SELECT * FROM training_progress WHERE isCompleted = 1")
    fun getCompletedProgress(): Flow<List<TrainingProgressEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveProgress(progress: TrainingProgressEntity)

    @Query("DELETE FROM training_progress")
    suspend fun clearAll()
}

@Dao
interface AIDao {
    @Query("SELECT * FROM ai_conversations ORDER BY timestamp ASC")
    fun getAllMessages(): Flow<List<AIConversationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(msg: AIConversationEntity)

    @Query("DELETE FROM ai_conversations")
    suspend fun clearHistory()
}

package com.example.data.repository

import com.example.data.local.datastore.UserPreferencesManager
import com.example.data.local.db.*
import com.example.data.model.AadhaarStatus
import com.example.data.model.EPFOStatus
import com.example.data.model.ESIStatus
import com.example.data.model.SalaryCalculationResult
import kotlinx.coroutines.flow.Flow
import kotlin.math.roundToInt

class WorkerProfileRepository(
    private val profileDao: WorkerProfileDao,
    private val prefsManager: UserPreferencesManager
) {
    val profileFlow: Flow<WorkerProfileEntity?> = profileDao.getProfile()

    suspend fun saveProfile(profile: WorkerProfileEntity) {
        profileDao.insertProfile(profile)
        prefsManager.saveRegistrationState(
            isRegistered = true,
            userId = profile.id,
            userName = profile.fullName,
            preferredLanguage = profile.preferredLanguage,
            biometricEnabled = profile.biometricEnabled
        )
    }

    suspend fun updateCompanyName(companyName: String) {
        profileDao.updateCompanyName(companyName)
    }

    suspend fun updatePFDetails(uan: String, memberId: String) {
        profileDao.updatePFDetails(uan, memberId)
    }

    suspend fun updateESIDetails(esiNumber: String) {
        profileDao.updateESIDetails(esiNumber)
    }

    suspend fun setBiometricEnabled(enabled: Boolean) {
        profileDao.setBiometricEnabled(enabled)
        prefsManager.setBiometricEnabled(enabled)
    }

    suspend fun getProfileSync(): WorkerProfileEntity? {
        return profileDao.getProfileSync()
    }

    suspend fun setLanguage(language: String) {
        val current = profileDao.getProfileSync()
        if (current != null) {
            profileDao.updateProfile(current.copy(preferredLanguage = language))
        }
        prefsManager.setLanguage(language)
    }

    suspend fun deleteAccountAndClearAll(db: AppDatabase) {
        db.workerProfileDao().clearProfile()
        db.employmentDao().clearAll()
        db.attendanceDao().clearAll()
        db.salaryDao().clearSalaryRecords()
        db.salaryDao().clearSavedCalculations()
        db.documentDao().clearDocuments()
        db.jobDao().clearApplications()
        db.trainingDao().clearAll()
        db.aiDao().clearHistory()
        prefsManager.clearAllData()
    }
}

class EmploymentRepository(private val employmentDao: EmploymentDao) {
    val allEmploymentRecords: Flow<List<EmploymentRecordEntity>> = employmentDao.getAllEmploymentRecords()

    suspend fun addEmployment(record: EmploymentRecordEntity): Long {
        return employmentDao.insertEmployment(record)
    }

    suspend fun updateEmployment(record: EmploymentRecordEntity) {
        employmentDao.updateEmployment(record)
    }

    suspend fun deleteEmployment(id: Long) {
        employmentDao.deleteEmploymentById(id)
    }
}

class AttendanceRepository(private val attendanceDao: AttendanceDao) {
    fun getAllAttendance(): Flow<List<AttendanceRecordEntity>> = attendanceDao.getAllAttendance()
    fun getMonthAttendance(yearMonth: String): Flow<List<AttendanceRecordEntity>> = attendanceDao.getAttendanceForMonth(yearMonth)

    suspend fun markAttendance(record: AttendanceRecordEntity) {
        attendanceDao.insertOrUpdate(record)
    }

    suspend fun deleteRecord(record: AttendanceRecordEntity) {
        attendanceDao.deleteRecord(record)
    }
}

class SalaryRepository(private val salaryDao: SalaryDao) {
    val allSalaryRecords: Flow<List<SalaryRecordEntity>> = salaryDao.getAllSalaryRecords()
    val allSavedCalculations: Flow<List<SavedCalculationEntity>> = salaryDao.getAllSavedCalculations()

    fun getRecordsByCompany(company: String): Flow<List<SalaryRecordEntity>> {
        return salaryDao.getSalaryRecordsByCompany(company)
    }

    fun calculateSalary(
        monthlySalary: Double,
        basicSalaryInput: Double = 0.0,
        workingDaysInMonth: Int = 26,
        normalHoursPerDay: Double = 8.0,
        presentDays: Int = 26,
        otHours: Double = 0.0,
        otMultiplier: Double = 2.0,
        otHourlyRateCustom: Double? = null,
        bonus: Double = 0.0,
        hasPF: Boolean = true,
        hasESI: Boolean = true,
        otherDeductions: Double = 0.0,
        companyName: String = ""
    ): SalaryCalculationResult {
        return calculateSalaryResult(
            monthlySalary = monthlySalary,
            basicSalaryInput = basicSalaryInput,
            workingDaysInMonth = workingDaysInMonth,
            normalHoursPerDay = normalHoursPerDay,
            presentDays = presentDays,
            otHours = otHours,
            otMultiplier = otMultiplier,
            otHourlyRateCustom = otHourlyRateCustom,
            bonus = bonus,
            hasPF = hasPF,
            hasESI = hasESI,
            otherDeductions = otherDeductions,
            companyName = companyName
        )
    }

    companion object {
        fun calculateSalary(
            monthlyWage: Double,
            totalWorkingDays: Int = 26,
            presentDays: Int = 26,
            otHours: Double = 0.0,
            otMultiplier: Double = 2.0,
            standardHoursPerDay: Int = 8,
            bonus: Double = 0.0,
            otherDeductions: Double = 0.0,
            deductPf: Boolean = true,
            deductEsi: Boolean = true,
            companyName: String = ""
        ): SalaryCalculationResult {
            return calculateSalaryResult(
                monthlySalary = monthlyWage,
                basicSalaryInput = 0.0,
                workingDaysInMonth = totalWorkingDays,
                normalHoursPerDay = standardHoursPerDay.toDouble(),
                presentDays = presentDays,
                otHours = otHours,
                otMultiplier = otMultiplier,
                otHourlyRateCustom = null,
                bonus = bonus,
                hasPF = deductPf,
                hasESI = deductEsi,
                otherDeductions = otherDeductions,
                companyName = companyName
            )
        }

        fun calculateSalaryResult(
            monthlySalary: Double,
            basicSalaryInput: Double = 0.0,
            workingDaysInMonth: Int = 26,
            normalHoursPerDay: Double = 8.0,
            presentDays: Int = 26,
            otHours: Double = 0.0,
            otMultiplier: Double = 2.0, // 1.0x (Single), 1.5x (1.5x), 2.0x (Double OT)
            otHourlyRateCustom: Double? = null,
            bonus: Double = 0.0,
            hasPF: Boolean = true,
            hasESI: Boolean = true,
            otherDeductions: Double = 0.0,
            companyName: String = ""
        ): SalaryCalculationResult {
            val dailyRate = if (workingDaysInMonth > 0) monthlySalary / workingDaysInMonth else 0.0
            val normalHourlyRate = if (normalHoursPerDay > 0) dailyRate / normalHoursPerDay else 0.0

            val basicSalary = if (basicSalaryInput > 0.0) basicSalaryInput else (monthlySalary * 0.50) // Default 50% Basic

            // OT Rate based on selected multiplier (1.0x, 1.5x, 2.0x or custom)
            val effectiveOtRate = otHourlyRateCustom ?: (normalHourlyRate * otMultiplier)
            val otAmount = otHours * effectiveOtRate

            // Earned Monthly Wage based on present days
            val earnedWage = (monthlySalary / (if (workingDaysInMonth > 0) workingDaysInMonth else 26)) * presentDays
            val grossSalary = earnedWage + otAmount + bonus

            // PF is typically 12% of Basic (capped up to ₹15,000 basic = ₹1,800/mo)
            val pfBase = basicSalary.coerceAtMost(15000.0)
            val pfDeduction = if (hasPF && basicSalary > 0) (pfBase * 0.12) else 0.0

            // ESI is 0.75% of Gross if Gross <= ₹21,000
            val esiDeduction = if (hasESI && grossSalary <= 21000.0) (grossSalary * 0.0075) else 0.0

            val totalDeductions = pfDeduction + esiDeduction + otherDeductions
            val netTakeHome = (grossSalary - totalDeductions).coerceAtLeast(0.0)

            return SalaryCalculationResult(
                companyName = companyName,
                monthlySalary = monthlySalary,
                basicSalary = basicSalary,
                workingDays = workingDaysInMonth,
                normalHoursPerDay = normalHoursPerDay,
                normalHourlyRate = (normalHourlyRate * 100).roundToInt() / 100.0,
                otHours = otHours,
                otMultiplier = otMultiplier,
                otHourlyRate = (effectiveOtRate * 100).roundToInt() / 100.0,
                otAmount = (otAmount * 100).roundToInt() / 100.0,
                bonus = bonus,
                grossSalary = (grossSalary * 100).roundToInt() / 100.0,
                pfDeduction = (pfDeduction * 100).roundToInt() / 100.0,
                esiDeduction = (esiDeduction * 100).roundToInt() / 100.0,
                otherDeductions = otherDeductions,
                totalDeductions = (totalDeductions * 100).roundToInt() / 100.0,
                netTakeHomeSalary = (netTakeHome * 100).roundToInt() / 100.0
            )
        }
    }

    suspend fun saveSalaryRecord(record: SalaryRecordEntity): Long {
        return salaryDao.insertSalaryRecord(record)
    }

    suspend fun updateSalaryRecord(record: SalaryRecordEntity) {
        salaryDao.updateSalaryRecord(record)
    }

    suspend fun deleteSalaryRecord(id: Long) {
        salaryDao.deleteSalaryRecordById(id)
    }

    suspend fun saveCalculation(calc: SavedCalculationEntity) {
        salaryDao.insertSavedCalculation(calc)
    }

    suspend fun deleteCalculation(id: Long) {
        salaryDao.deleteSavedCalculationById(id)
    }
}

class DocumentRepository(private val documentDao: DocumentDao) {
    val allDocuments: Flow<List<DocumentEntity>> = documentDao.getAllDocuments()

    suspend fun addDocument(doc: DocumentEntity): Long {
        return documentDao.insertDocument(doc)
    }

    suspend fun renameDocument(id: Long, newTitle: String) {
        documentDao.updateDocumentTitle(id, newTitle)
    }

    suspend fun deleteDocument(id: Long) {
        documentDao.deleteDocumentById(id)
    }
}

class JobRepository(private val jobDao: JobDao) {
    val allJobs: Flow<List<JobEntity>> = jobDao.getAllJobs()
    val allApplications: Flow<List<JobApplicationEntity>> = jobDao.getAllApplications()

    // Flag indicating whether external real backend endpoint is currently configured
    val isExternalJobApiConfigured: Boolean = false

    suspend fun applyForJob(job: JobEntity, applicantNotes: String): Long {
        val app = JobApplicationEntity(
            jobId = job.id,
            jobTitle = job.title,
            company = job.company,
            location = job.locationCity,
            appliedDate = "Today",
            source = job.source,
            status = "APPLIED",
            notes = applicantNotes
        )
        return jobDao.insertApplication(app)
    }
}

class PFESIRepository {
    // Official status management without fake Aadhaar UIDAI / EPFO / ESIC pretending
    var aadhaarStatus: AadhaarStatus = AadhaarStatus.NOT_CONFIGURED
    var epfoStatus: EPFOStatus = EPFOStatus.NOT_CONFIGURED
    var esiStatus: ESIStatus = ESIStatus.NOT_CONFIGURED

    var savedUAN: String = ""
    var savedMemberId: String = ""
    var savedEsiNumber: String = ""

    val epfoMemberPortalUrl = "https://unifiedportal-mem.epfindia.gov.in/memberinterface/"
    val epfoPassbookPortalUrl = "https://passbook.epfindia.gov.in/MemberPassBook/login"
    val esicPortalUrl = "https://esic.gov.in/"
    val esicInsuredPersonUrl = "https://www.esic.in/IPPortal/login.aspx"

    fun requestAadhaarOtp(aadhaarNumber: String): Pair<Boolean, String> {
        return Pair(false, "UIDAI Aadhaar direct OTP integration is not configured on this device build.")
    }

    fun saveUANManually(uan: String, memberId: String) {
        this.savedUAN = uan
        this.savedMemberId = memberId
        this.epfoStatus = EPFOStatus.ACTIVE
    }

    fun saveESIManually(esiNumber: String) {
        this.savedEsiNumber = esiNumber
        this.esiStatus = ESIStatus.ACTIVE
    }
}

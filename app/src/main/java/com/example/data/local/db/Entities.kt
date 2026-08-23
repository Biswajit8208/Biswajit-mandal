package com.example.data.local.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "worker_profile")
data class WorkerProfileEntity(
    @PrimaryKey val id: String = "primary_worker",
    val fullName: String,
    val companyName: String = "",
    val mobileNumber: String,
    val dateOfBirth: String = "",
    val gender: String = "Male",
    val preferredLanguage: String = "Hindi",
    val currentCity: String = "",
    val state: String = "",
    val jobCategory: String = "Factory Worker",
    val experienceYears: Int = 1,
    val skills: String = "",
    val employeeId: String = "",
    val department: String = "",
    val joiningDate: String = "",
    val uanNumber: String = "",
    val pfMemberId: String = "",
    val esiNumber: String = "",
    val aadhaarStatus: String = "NOT_CONFIGURED",
    val biometricEnabled: Boolean = false,
    val isRegistered: Boolean = true,
    val profileCompleted: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "employment_records")
data class EmploymentRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val companyName: String,
    val jobRole: String,
    val department: String = "",
    val joiningDate: String = "",
    val leavingDate: String? = null,
    val isCurrent: Boolean = true,
    val experienceYears: Double = 1.0,
    val workLocation: String = "",
    val employmentType: String = "Full Time", // Full Time, Shift, Contract, Part Time
    val salaryRange: String = "",
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "attendance_records")
data class AttendanceRecordEntity(
    @PrimaryKey val dateStr: String, // format: "YYYY-MM-DD"
    val status: String, // PRESENT, ABSENT, HALF_DAY, LEAVE, WEEKLY_OFF, HOLIDAY
    val otHours: Double = 0.0,
    val shiftType: String = "General (8 Hrs)",
    val inTime: String = "",
    val outTime: String = "",
    val notes: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "salary_records")
data class SalaryRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val companyName: String = "",
    val employeeId: String = "",
    val monthYear: String, // e.g. "Aug 2026"
    val salaryMonth: String = "August",
    val salaryYear: Int = 2026,
    val monthlyWage: Double,
    val basicSalary: Double,
    val workingDays: Int,
    val presentDays: Int,
    val otHours: Double,
    val otRate: Double,
    val otMultiplier: Double = 2.0, // 1.0, 1.5, 2.0, custom
    val otAmount: Double,
    val bonus: Double,
    val pfDeduction: Double,
    val esiDeduction: Double,
    val otherDeductions: Double,
    val grossSalary: Double,
    val netTakeHome: Double,
    val slipImagePath: String? = null,
    val pdfPath: String? = null,
    val notes: String = "",
    val recordDate: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "documents")
data class DocumentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val category: String, // Aadhaar, PAN, Driving License, Employee ID, Salary Slip, Joining Letter, Experience Letter, Training Certificate, PF Documents, ESI Documents, Other
    val companyName: String? = null,
    val localUri: String,
    val fileSizeKb: Long = 0,
    val isVerified: Boolean = false,
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "saved_calculations")
data class SavedCalculationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val calculationType: String, // SALARY, OT, PF, ESI
    val monthlySalary: Double,
    val calculatedAmount: Double,
    val summaryDetails: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "jobs")
data class JobEntity(
    @PrimaryKey val id: String,
    val title: String,
    val company: String,
    val locationCity: String,
    val state: String,
    val salaryRange: String,
    val minSalary: Int,
    val maxSalary: Int,
    val experienceRequired: String,
    val jobType: String, // Full Time, Shift, Contract
    val category: String, // Factory Worker, Helper, CNC Operator, QA Inspector, Driver, etc.
    val description: String,
    val skillsRequired: String = "",
    val facilities: String = "", // OT Available, Canteen, PF/ESI, Room Provided
    val contactPhone: String = "",
    val applyUrl: String = "",
    val source: String = "WORKER SINU Job Exchange", // Job provider source
    val postedDate: String = "Today",
    val isFeatured: Boolean = false
)

@Entity(tableName = "job_applications")
data class JobApplicationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val jobId: String,
    val workerId: String = "primary_worker",
    val jobTitle: String,
    val company: String,
    val location: String,
    val appliedDate: String,
    val source: String = "WORKER SINU Verified",
    val status: String = "APPLIED", // APPLIED, UNDER_REVIEW, CONTACTED, SELECTED
    val notes: String = ""
)

@Entity(tableName = "training_progress")
data class TrainingProgressEntity(
    @PrimaryKey val lessonId: String,
    val industryId: String,
    val jobRoleId: String,
    val courseId: String,
    val isCompleted: Boolean = false,
    val quizScore: Int = 0,
    val maxQuizScore: Int = 100,
    val completedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "ai_conversations")
data class AIConversationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val text: String,
    val isUser: Boolean,
    val timestamp: Long = System.currentTimeMillis(),
    val category: String = "General"
)

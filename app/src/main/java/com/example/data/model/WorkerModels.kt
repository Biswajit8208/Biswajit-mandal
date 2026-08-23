package com.example.data.model

data class WorkerProfile(
    val id: String = "primary_worker",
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
    val aadhaarStatus: AadhaarStatus = AadhaarStatus.NOT_CONFIGURED,
    val biometricEnabled: Boolean = false,
    val isRegistered: Boolean = true,
    val profileCompleted: Boolean = true
)

enum class AadhaarStatus(val displayName: String) {
    NOT_STARTED("Aadhaar Not Started / शुरू नहीं किया"),
    OTP_REQUESTED("OTP Sent to Aadhaar Mobile / OTP भेजा गया"),
    OTP_PENDING("Verification Pending / सत्यापन लंबित"),
    VERIFIED("Verified with UIDAI / सत्यापित"),
    FAILED("Verification Failed / विफल"),
    SERVICE_UNAVAILABLE("UIDAI Service Busy / सेवा व्यस्त"),
    NOT_CONFIGURED("Service Not Configured / आधिकारिक सर्वर चालू नहीं है")
}

enum class EPFOStatus(val displayName: String) {
    NOT_CONFIGURED("Official EPFO Service (Portal Ready)"),
    PENDING_VERIFICATION("Pending Verification"),
    ACTIVE("PF Number Saved Locally")
}

enum class ESIStatus(val displayName: String) {
    NOT_CONFIGURED("Official ESIC Service (Portal Ready)"),
    ACTIVE("ESI Number Saved Locally")
}

enum class AttendanceStatus(val code: String, val labelHi: String, val labelEn: String, val colorHex: Long) {
    PRESENT("PRESENT", "Present (उपस्थित)", "Present", 0xFF16A34A),
    ABSENT("ABSENT", "Absent (अनुपस्थित)", "Absent", 0xFFDC2626),
    HALF_DAY("HALF_DAY", "Half Day (आधा दिन)", "Half Day", 0xFFF59E0B),
    LEAVE("LEAVE", "Leave (छुट्टी)", "Leave", 0xFF8B5CF6),
    WEEKLY_OFF("WEEKLY_OFF", "Weekly Off (साप्ताहिक अवकाश)", "Weekly Off", 0xFF64748B),
    HOLIDAY("HOLIDAY", "Paid Holiday (त्योहार/अवकाश)", "Holiday", 0xFF0284C7)
}

data class SalaryCalculationResult(
    val companyName: String = "",
    val monthlySalary: Double,
    val basicSalary: Double,
    val workingDays: Int,
    val normalHoursPerDay: Double,
    val normalHourlyRate: Double,
    val otHours: Double,
    val otMultiplier: Double = 2.0,
    val otHourlyRate: Double,
    val otAmount: Double,
    val bonus: Double,
    val grossSalary: Double,
    val pfDeduction: Double,
    val esiDeduction: Double,
    val otherDeductions: Double,
    val totalDeductions: Double,
    val netTakeHomeSalary: Double
)

// Scalable Skills & Training Hierarchy
data class Industry(
    val id: String,
    val nameEn: String,
    val nameHi: String,
    val iconCategory: String,
    val description: String,
    val jobRoles: List<JobRole>
)

data class JobRole(
    val id: String,
    val industryId: String,
    val titleEn: String,
    val titleHi: String,
    val description: String,
    val averageSalaryRange: String,
    val skills: List<Skill>
)

data class Skill(
    val id: String,
    val jobRoleId: String,
    val nameEn: String,
    val nameHi: String,
    val courses: List<TrainingCourse>
)

data class TrainingCourse(
    val id: String,
    val skillId: String,
    val title: String,
    val difficulty: String, // Beginner, Intermediate, Advanced
    val durationText: String,
    val lessons: List<Lesson>
)

data class Lesson(
    val id: String,
    val courseId: String,
    val title: String,
    val category: String,
    val durationText: String,
    val theoryPoints: List<String>,
    val practicalGuidance: List<String>,
    val safetyStandards: List<String>,
    val quizQuestions: List<QuizQuestion>
)

data class QuizQuestion(
    val question: String,
    val options: List<String>,
    val correctOptionIndex: Int,
    val explanation: String
)

data class CareerScore(
    val overallScore: Int, // 0 to 100
    val attendanceScore: Int, // 0 to 100 (20% weight)
    val skillScore: Int, // 0 to 100 (20% weight)
    val experienceScore: Int, // 0 to 100 (20% weight)
    val resumeScore: Int, // 0 to 100 (15% weight)
    val trainingScore: Int, // 0 to 100 (25% weight)
    val levelName: String, // Level 1 - Beginner, Level 2 - Worker, Level 3 - Skilled Worker, etc.
    val levelNumber: Int,
    val skillPoints: Int,
    val trainingPoints: Int,
    val badges: List<CareerBadge>,
    val recommendations: List<String>
)

data class CareerBadge(
    val id: String,
    val name: String,
    val description: String,
    val isUnlocked: Boolean,
    val iconType: String
)

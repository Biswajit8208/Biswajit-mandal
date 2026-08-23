package com.example.util.score

import com.example.data.local.db.AttendanceRecordEntity
import com.example.data.local.db.EmploymentRecordEntity
import com.example.data.local.db.TrainingProgressEntity
import com.example.data.local.db.WorkerProfileEntity
import com.example.data.model.CareerBadge
import com.example.data.model.CareerScore
import kotlin.math.roundToInt

object CareerScoreCalculator {

    fun calculateScore(
        profile: WorkerProfileEntity?,
        attendanceList: List<AttendanceRecordEntity>,
        employmentList: List<EmploymentRecordEntity>,
        trainingList: List<TrainingProgressEntity>
    ): CareerScore {
        // 1. Attendance Score (20% weight)
        val attendanceScore = if (attendanceList.isEmpty()) {
            50 // Base entry score before marking
        } else {
            val totalMarked = attendanceList.size
            val presentOrHalf = attendanceList.count { it.status == "PRESENT" || it.status == "HALF_DAY" }
            val ratio = (presentOrHalf.toDouble() / totalMarked.toDouble()) * 100.0
            ratio.roundToInt().coerceIn(0, 100)
        }

        // 2. Skill Score (20% weight)
        val skillScore = if (trainingList.isEmpty()) {
            40 // Baseline
        } else {
            val avgQuiz = trainingList.map { it.quizScore }.average().takeIf { !it.isNaN() } ?: 40.0
            val countBonus = (trainingList.size * 10).coerceAtMost(30)
            (avgQuiz * 0.7 + countBonus).roundToInt().coerceIn(0, 100)
        }

        // 3. Experience Score (20% weight)
        val expYears = profile?.experienceYears ?: 1
        val additionalExp = employmentList.sumOf { it.experienceYears }
        val effectiveExp = (expYears + additionalExp).coerceAtLeast(1.0)
        val experienceScore = when {
            effectiveExp >= 5.0 -> 95
            effectiveExp >= 3.0 -> 85
            effectiveExp >= 2.0 -> 75
            effectiveExp >= 1.0 -> 65
            else -> 50
        }

        // 4. Resume Completeness (15% weight)
        var resumePoints = 0
        if (!profile?.fullName.isNullOrBlank()) resumePoints += 15
        if (!profile?.mobileNumber.isNullOrBlank()) resumePoints += 15
        if (!profile?.companyName.isNullOrBlank()) resumePoints += 20
        if (!profile?.jobCategory.isNullOrBlank()) resumePoints += 15
        if (!profile?.skills.isNullOrBlank()) resumePoints += 15
        if (!profile?.currentCity.isNullOrBlank()) resumePoints += 10
        if (employmentList.isNotEmpty()) resumePoints += 10
        val resumeScore = resumePoints.coerceIn(0, 100)

        // 5. Training Score (25% weight)
        val completedCount = trainingList.count { it.isCompleted }
        val trainingScore = when {
            completedCount >= 5 -> 95
            completedCount >= 3 -> 80
            completedCount >= 2 -> 65
            completedCount >= 1 -> 50
            else -> 30
        }

        // Final weighted score: Attendance(20%) + Skill(20%) + Experience(20%) + Resume(15%) + Training(25%)
        val totalWeighted = (attendanceScore * 0.20) +
                (skillScore * 0.20) +
                (experienceScore * 0.20) +
                (resumeScore * 0.15) +
                (trainingScore * 0.25)

        val overallScore = totalWeighted.roundToInt().coerceIn(1, 100)

        val (levelName, levelNumber) = when {
            overallScore >= 90 -> Pair("Level 5 — Professional (मास्टर कारीगर)", 5)
            overallScore >= 76 -> Pair("Level 4 — Advanced Worker (अनुभवी कुशल)", 4)
            overallScore >= 61 -> Pair("Level 3 — Skilled Worker (कुशल कारीगर)", 3)
            overallScore >= 41 -> Pair("Level 2 — Worker (सक्रिय श्रमिक)", 2)
            else -> Pair("Level 1 — Beginner (शुरुआती)", 1)
        }

        val skillPoints = (skillScore * 10) + (trainingList.size * 25)
        val trainingPoints = completedCount * 50

        // Badges calculation
        val badges = listOf(
            CareerBadge(
                id = "BADGE_SAFETY",
                name = "Safety Champion",
                description = "औद्योगिक सुरक्षा व PPE नियमों की जानकारी",
                isUnlocked = trainingList.any { it.courseId.contains("SAFETY", ignoreCase = true) || it.lessonId.contains("SAFETY", ignoreCase = true) } || overallScore > 50,
                iconType = "SHIELD"
            ),
            CareerBadge(
                id = "BADGE_5S",
                name = "5S & Quality Master",
                description = "कार्यस्थल 5S सुव्यवस्था एवं गुणवत्ता मापन",
                isUnlocked = trainingList.any { it.courseId.contains("5S", ignoreCase = true) || it.lessonId.contains("5S", ignoreCase = true) } || completedCount >= 1,
                iconType = "AWARD"
            ),
            CareerBadge(
                id = "BADGE_ATTENDANCE",
                name = "Punctual Worker",
                description = "नियमित हाजिरी और समयबद्धता",
                isUnlocked = attendanceScore >= 80,
                iconType = "CALENDAR"
            ),
            CareerBadge(
                id = "BADGE_EXPERIENCE",
                name = "Veteran Operator",
                description = "2+ वर्षों का सिद्ध औद्योगिक अनुभव",
                isUnlocked = effectiveExp >= 2.0,
                iconType = "STAR"
            )
        )

        // Dynamic Actionable Recommendations
        val recommendations = mutableListOf<String>()
        if (completedCount < 2) {
            recommendations.add("2 प्रासंगिक ट्रेनिंग पूरी करके अपना स्कोर 80+ तक पहुंचाएं।")
        }
        if (resumeScore < 80) {
            recommendations.add("बायोडाटा में कंपनी का नाम और पिछले कार्य अनुभव जोड़ें।")
        }
        if (attendanceList.size < 5) {
            recommendations.add("रोजाना हाजिरी दर्ज करें ताकि अटेंडेंस स्कोर 95%+ हो सके।")
        }
        if (skillScore < 70) {
            recommendations.add("क्विज टेस्ट देकर अपना स्किल स्कोर बढ़ाएं।")
        }
        if (recommendations.isEmpty()) {
            recommendations.add("शानदार स्कोर! अपने प्रोफाइल और बायोडाटा को नई कंपनियों में शेयर करें।")
        }

        return CareerScore(
            overallScore = overallScore,
            attendanceScore = attendanceScore,
            skillScore = skillScore,
            experienceScore = experienceScore,
            resumeScore = resumeScore,
            trainingScore = trainingScore,
            levelName = levelName,
            levelNumber = levelNumber,
            skillPoints = skillPoints,
            trainingPoints = trainingPoints,
            badges = badges,
            recommendations = recommendations
        )
    }
}

package com.example.ui.skills

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.db.TrainingProgressEntity
import com.example.data.local.db.WorkerProfileEntity
import com.example.data.model.*
import com.example.data.repository.GlobalTrainingLibrary
import com.example.data.repository.TrainingContentRepository
import com.example.ui.components.*
import com.example.ui.theme.*
import kotlinx.coroutines.launch

@Composable
fun SkillsScreen(
    trainingRepository: TrainingContentRepository,
    profile: WorkerProfileEntity,
    onBackClick: () -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    val progressList by trainingRepository.allProgress.collectAsState(initial = emptyList())

    val industries = remember { GlobalTrainingLibrary.industries }
    var selectedIndustryId by remember { mutableStateOf("IND_MFG") }
    var selectedLesson by remember { mutableStateOf<Lesson?>(null) }
    var selectedCourseId by remember { mutableStateOf("") }
    var selectedJobRoleId by remember { mutableStateOf("") }

    // Quiz runtime state
    var currentQuizAnswer by remember { mutableStateOf<Int?>(null) }
    var quizSubmitted by remember { mutableStateOf(false) }
    var quizScore by remember { mutableStateOf<Int?>(null) }
    var showCertificateDialog by remember { mutableStateOf(false) }

    val currentIndustry = industries.find { it.id == selectedIndustryId } ?: industries.first()

    Scaffold(
        topBar = {
            WorkerTopAppBar(
                title = "हुनर और सीख (Skills Training)",
                subtitle = "फैक्ट्री व औद्योगिक 100% फ्री ट्रेनिंग और सर्टिफिकेट",
                onBackClick = {
                    if (selectedLesson != null) {
                        selectedLesson = null
                        quizSubmitted = false
                        currentQuizAnswer = null
                        quizScore = null
                    } else {
                        onBackClick()
                    }
                }
            )
        },
        bottomBar = {
            AdMobBanner()
        }
    ) { innerPadding ->
        if (selectedLesson == null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp)
            ) {
                // Header Banner
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = WorkerAmberContainer,
                    border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(WorkerAmber)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.WorkspacePremium, contentDescription = null, tint = WorkerAmberDark, modifier = Modifier.size(32.dp))
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "100% Free Industry Training",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = WorkerNavy
                            )
                            val completedCount = progressList.count { it.isCompleted }
                            Text(
                                text = "पूरे किए गए कोर्स: $completedCount • सर्टिफिकेट अनलॉक करें",
                                style = MaterialTheme.typography.bodySmall,
                                color = WorkerTextSecondary
                            )
                        }
                        if (progressList.any { it.isCompleted }) {
                            IconButton(onClick = { showCertificateDialog = true }) {
                                Icon(Icons.Default.CardMembership, contentDescription = "Certificate", tint = WorkerNavy)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Industry Selector Horizontal Scroll
                Text("Select Industry / उद्योग चुनें:", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(industries) { ind ->
                        val isSelected = ind.id == selectedIndustryId
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedIndustryId = ind.id },
                            label = { Text(ind.nameEn, fontSize = 12.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = WorkerAmber,
                                selectedLabelColor = WorkerNavy
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Industry Description
                Text(
                    text = currentIndustry.nameHi,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = WorkerNavy
                )
                Text(
                    text = currentIndustry.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = WorkerTextSecondary
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Job Roles & Lessons
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(currentIndustry.jobRoles) { role ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            border = CardDefaults.outlinedCardBorder()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(role.titleHi, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = WorkerNavy)
                                        Text(role.titleEn, style = MaterialTheme.typography.bodySmall, color = WorkerTextSecondary)
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = WorkerSuccessContainer
                                    ) {
                                        Text(role.averageSalaryRange, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = WorkerSuccessGreen, modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp))
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))
                                Text(role.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

                                Spacer(modifier = Modifier.height(12.dp))

                                role.skills.forEach { skill ->
                                    skill.courses.forEach { course ->
                                        course.lessons.forEach { lesson ->
                                            val isCompleted = progressList.any { it.lessonId == lesson.id && it.isCompleted }
                                            Surface(
                                                shape = RoundedCornerShape(10.dp),
                                                color = if (isCompleted) WorkerSuccessContainer else WorkerAmberLight,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(vertical = 4.dp)
                                                    .clickable {
                                                        selectedLesson = lesson
                                                        selectedCourseId = course.id
                                                        selectedJobRoleId = role.id
                                                        quizSubmitted = false
                                                        currentQuizAnswer = null
                                                        quizScore = null
                                                    }
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(12.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Icon(
                                                        imageVector = if (isCompleted) Icons.Default.CheckCircle else Icons.Default.PlayCircleOutline,
                                                        contentDescription = null,
                                                        tint = if (isCompleted) WorkerSuccessGreen else WorkerAmberDark,
                                                        modifier = Modifier.size(24.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(10.dp))
                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Text(lesson.title, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold), color = WorkerNavy)
                                                        Text("${lesson.durationText} • ${lesson.category}", style = MaterialTheme.typography.bodySmall, color = WorkerTextSecondary)
                                                    }
                                                    Icon(Icons.Default.ChevronRight, contentDescription = null, tint = WorkerNavy)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // Lesson Viewer & Interactive Quiz
            val lesson = selectedLesson!!
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                Text(
                    text = lesson.title,
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = WorkerNavy
                )
                Text(
                    text = "Category: ${lesson.category} • Duration: ${lesson.durationText}",
                    style = MaterialTheme.typography.bodySmall,
                    color = WorkerTextSecondary
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Section 1: Theory & Core Concepts
                WorkerCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.MenuBook, contentDescription = null, tint = WorkerAmberDark)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("1. मुख्य सिद्धांत (Key Theory):", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = WorkerNavy)
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    lesson.theoryPoints.forEachIndexed { idx, pt ->
                        Text("• $pt", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(bottom = 6.dp))
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Section 2: Practical Shop-Floor Guide
                WorkerCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Handyman, contentDescription = null, tint = WorkerAmberDark)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("2. प्रैक्टिकल गाइड (Shop-Floor Practice):", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = WorkerNavy)
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    lesson.practicalGuidance.forEach { guide ->
                        Text("🔧 $guide", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(bottom = 6.dp))
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Section 3: Safety Standards
                WorkerCard(backgroundColor = Color(0xFFFFFBEB)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Shield, contentDescription = null, tint = WorkerAmberDark)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("3. सुरक्षा नियम (Safety Standards):", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = WorkerAmberDark)
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    lesson.safetyStandards.forEach { safe ->
                        Text("⚠️ $safe", style = MaterialTheme.typography.bodyMedium, color = WorkerNavy, modifier = Modifier.padding(bottom = 6.dp))
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Section 4: Quiz
                if (lesson.quizQuestions.isNotEmpty()) {
                    val q = lesson.quizQuestions.first()
                    WorkerCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Quiz, contentDescription = null, tint = WorkerAmberDark)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("अभ्यास क्विज (Lesson Quiz):", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = WorkerNavy)
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(q.question, style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold))

                        Spacer(modifier = Modifier.height(12.dp))

                        q.options.forEachIndexed { index, option ->
                            val isChosen = currentQuizAnswer == index
                            val isCorrect = index == q.correctOptionIndex
                            val bg = when {
                                !quizSubmitted && isChosen -> WorkerAmberLight
                                quizSubmitted && isCorrect -> WorkerSuccessContainer
                                quizSubmitted && isChosen && !isCorrect -> WorkerDangerContainer
                                else -> MaterialTheme.colorScheme.surface
                            }

                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = bg,
                                border = CardDefaults.outlinedCardBorder(),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .clickable(enabled = !quizSubmitted) {
                                        currentQuizAnswer = index
                                    }
                            ) {
                                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                    RadioButton(
                                        selected = isChosen,
                                        onClick = { if (!quizSubmitted) currentQuizAnswer = index },
                                        enabled = !quizSubmitted
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(option, style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        if (!quizSubmitted) {
                            Button(
                                onClick = {
                                    if (currentQuizAnswer != null) {
                                        quizSubmitted = true
                                        val score = if (currentQuizAnswer == q.correctOptionIndex) 100 else 40
                                        quizScore = score
                                        coroutineScope.launch {
                                            trainingRepository.saveLessonProgress(
                                                lessonId = lesson.id,
                                                industryId = selectedIndustryId,
                                                jobRoleId = selectedJobRoleId,
                                                courseId = selectedCourseId,
                                                quizScore = score
                                            )
                                        }
                                    }
                                },
                                enabled = currentQuizAnswer != null,
                                colors = ButtonDefaults.buttonColors(containerColor = WorkerAmber, contentColor = WorkerNavy),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Submit Answer / उत्तर जांचें", fontWeight = FontWeight.Bold)
                            }
                        } else {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (quizScore == 100) WorkerSuccessContainer else WorkerDangerContainer,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = if (quizScore == 100) "✅ सही उत्तर! आपका स्कोर: 100/100" else "❌ गलत उत्तर! आपका स्कोर: 40/100",
                                        fontWeight = FontWeight.Bold,
                                        color = if (quizScore == 100) WorkerSuccessGreen else WorkerDangerRed
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(q.explanation, style = MaterialTheme.typography.bodySmall, color = WorkerNavy)
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Button(
                                onClick = {
                                    selectedLesson = null
                                    quizSubmitted = false
                                    currentQuizAnswer = null
                                    quizScore = null
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = WorkerNavy, contentColor = Color.White),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Next Course / अन्य कोर्स देखें")
                            }
                        }
                    }
                }
            }
        }
    }

    // Certificate Dialog
    if (showCertificateDialog) {
        AlertDialog(
            onDismissRequest = { showCertificateDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.WorkspacePremium, contentDescription = null, tint = WorkerAmberDark)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("WORKER SINU Training Certificate", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                }
            },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = WorkerNavy,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("CERTIFICATE OF COMPLETION", style = MaterialTheme.typography.labelSmall, color = WorkerAmber)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(profile.fullName, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = Color.White)
                            Text("Has completed verified industrial modules on WORKER SINU", fontSize = 12.sp, color = Color.White.copy(alpha = 0.8f))
                            Spacer(modifier = Modifier.height(10.dp))
                            HorizontalDivider(color = Color.White.copy(alpha = 0.2f))
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("App-Generated Self Learning Record • Har Worker Ka Free Digital Sinu", fontSize = 10.sp, color = WorkerAmber)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showCertificateDialog = false }) {
                    Text("Close")
                }
            }
        )
    }
}

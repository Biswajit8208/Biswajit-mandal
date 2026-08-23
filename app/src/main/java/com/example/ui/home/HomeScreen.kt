package com.example.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import com.example.data.local.db.AttendanceRecordEntity
import com.example.data.local.db.TrainingProgressEntity
import com.example.data.local.db.WorkerProfileEntity
import com.example.data.model.WorkerStrings
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.util.score.CareerScoreCalculator
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun HomeScreen(
    profile: WorkerProfileEntity,
    attendanceList: List<AttendanceRecordEntity>,
    trainingProgressList: List<TrainingProgressEntity> = emptyList(),
    onNavigateToSalaryCalc: () -> Unit,
    onNavigateToOTCalc: () -> Unit,
    onNavigateToAttendance: () -> Unit,
    onNavigateToJobs: () -> Unit,
    onNavigateToDocuments: () -> Unit,
    onNavigateToSkills: () -> Unit,
    onNavigateToPF: () -> Unit,
    onNavigateToAI: () -> Unit,
    onNavigateToEmergency: () -> Unit,
    onLanguageChange: (String) -> Unit
) {
    val lang = profile.preferredLanguage
    val todayDateStr = remember { SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()) }

    val todayRecord = attendanceList.find { it.dateStr == todayDateStr }
    val presentCount = attendanceList.count { it.status == "PRESENT" || it.status == "HALF_DAY" }
    val totalOtHours = attendanceList.sumOf { it.otHours }

    val careerScore = remember(profile, attendanceList, trainingProgressList) {
        CareerScoreCalculator.calculateScore(
            profile = profile,
            attendanceList = attendanceList,
            employmentList = emptyList(),
            trainingList = trainingProgressList
        )
    }

    var showLanguageDialog by remember { mutableStateOf(false) }
    var showCareerScoreDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            WorkerTopAppBar(
                title = "WORKER SINU",
                subtitle = WorkerStrings.getTagline(lang),
                onEmergencyClick = onNavigateToEmergency,
                onLanguageClick = { showLanguageDialog = true },
                currentLang = lang
            )
        },
        bottomBar = {
            AdMobBanner()
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            // Welcome Greeting & Profile Summary Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp)),
                colors = CardDefaults.cardColors(containerColor = WorkerNavy),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = WorkerStrings.getGoodMorning(profile.fullName, lang),
                                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Business,
                                    contentDescription = null,
                                    tint = WorkerAmber,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = profile.companyName.ifBlank { "Unassigned Company" },
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = WorkerAmber
                                )
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.LocationOn,
                                    contentDescription = null,
                                    tint = Color.White.copy(alpha = 0.7f),
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "${profile.currentCity} • ${profile.jobCategory}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.85f)
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = WorkerAmber
                        ) {
                            Text(
                                text = "FREE APP",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = WorkerNavy,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    HorizontalDivider(color = Color.White.copy(alpha = 0.15f))
                    Spacer(modifier = Modifier.height(14.dp))

                    // Monthly Work Quick Snapshot
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Aaj Ki Haziri", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.7f))
                            Text(
                                text = todayRecord?.status ?: "Mark Pending",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (todayRecord != null) WorkerAmber else WorkerSafetyOrange
                            )
                        }
                        Column {
                            Text("Month Present", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.7f))
                            Text(
                                text = "$presentCount Days",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                        }
                        Column {
                            Text("Total OT Hours", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.7f))
                            Text(
                                text = "${totalOtHours.toInt()} Hrs",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = WorkerAmber
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Career Score Snapshot Card
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = CardDefaults.outlinedCardBorder(),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showCareerScoreDialog = true }
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .background(WorkerAmberLight, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${careerScore.overallScore}",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = WorkerAmberDark
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "WORKER SINU Career Score",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = WorkerNavy
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = WorkerSuccessContainer
                            ) {
                                Text(
                                    text = careerScore.levelName.substringBefore("—").trim(),
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = WorkerSuccessGreen,
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        LinearProgressIndicator(
                            progress = { careerScore.overallScore / 100f },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = WorkerAmber,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant,
                        )
                    }
                    Icon(Icons.Default.ChevronRight, contentDescription = null, tint = WorkerNavy)
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // AI Saathi Quick Ask Bar
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { onNavigateToAI() }
                    .testTag("ai_saathi_quick_card"),
                colors = CardDefaults.cardColors(containerColor = WorkerAmberLight),
                border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(WorkerAmber))
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .background(WorkerAmber, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.SmartToy,
                            contentDescription = null,
                            tint = WorkerNavy,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Worker Saathi AI • साथी से पूछें",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = WorkerNavy
                        )
                        Text(
                            text = "OT का हिसाब, छुट्टी का मैसेज, सैलरी स्लिप समझना",
                            style = MaterialTheme.typography.bodySmall,
                            color = WorkerTextSecondary
                        )
                    }
                    Icon(
                        imageVector = Icons.Default.ArrowForward,
                        contentDescription = "Ask AI",
                        tint = WorkerNavy
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = "मुख्य सुविधाएं / Main Services",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Dashboard Grid Cards
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                WorkerDashboardCard(
                    title = WorkerStrings.getSalaryCalculator(lang),
                    subtitle = "कंपनी-वाइज सैलरी, OT (1.0x, 1.5x, 2.0x), PF, ESI और PDF स्लिप जनरेटर",
                    icon = Icons.Default.Calculate,
                    iconBgColor = WorkerAmberDark,
                    tag = "PDF स्लिप",
                    onClick = onNavigateToSalaryCalc,
                    testTag = "card_salary_calc"
                )

                WorkerDashboardCard(
                    title = WorkerStrings.getOTCalculator(lang),
                    subtitle = "1.0x, 1.5x और 2.0x (Double OT) दर की गणना व शुद्ध कमाई",
                    icon = Icons.Default.Timer,
                    iconBgColor = WorkerSafetyOrange,
                    tag = "Double OT",
                    onClick = onNavigateToOTCalc,
                    testTag = "card_ot_calc"
                )

                WorkerDashboardCard(
                    title = WorkerStrings.getAttendance(lang),
                    subtitle = "आज की हाजिरी दर्ज करें, कैलेंडर देखें (100% ऑफलाइन काम करता है)",
                    icon = Icons.Default.CalendarMonth,
                    iconBgColor = WorkerSuccessGreen,
                    onClick = onNavigateToAttendance,
                    testTag = "card_attendance"
                )

                WorkerDashboardCard(
                    title = WorkerStrings.getFindJobs(lang),
                    subtitle = "फैक्ट्री वर्कर, ऑपरेटर, QA, ड्राइवर नौकरियां और फ्री बायोडाटा",
                    icon = Icons.Default.Work,
                    iconBgColor = WorkerInfoBlue,
                    tag = "Free Jobs",
                    onClick = onNavigateToJobs,
                    testTag = "card_jobs"
                )

                WorkerDashboardCard(
                    title = WorkerStrings.getDocumentVault(lang),
                    subtitle = "आधार, पैन कार्ड, सैलरी स्लिप, आईडी कार्ड सुरक्षित वॉल्ट में रखें",
                    icon = Icons.Default.FolderSpecial,
                    iconBgColor = Color(0xFF8B5CF6),
                    onClick = onNavigateToDocuments,
                    testTag = "card_docs"
                )

                WorkerDashboardCard(
                    title = WorkerStrings.getSkills(lang),
                    subtitle = "मैन्युफैक्चरिंग, ऑटोमोटिव, इलेक्ट्रिकल, 5S सेफ्टी कोर्स व सर्टिफिकेट",
                    icon = Icons.Default.School,
                    iconBgColor = Color(0xFF0D9488),
                    tag = "सर्टिफिकेट",
                    onClick = onNavigateToSkills,
                    testTag = "card_skills"
                )

                WorkerDashboardCard(
                    title = "मेरा PF / ESI",
                    subtitle = "UAN, PF Member ID, ESI नंबर सहेजें व सरकारी पोर्टल लिंक",
                    icon = Icons.Default.AccountBalance,
                    iconBgColor = Color(0xFF4F46E5),
                    onClick = onNavigateToPF,
                    testTag = "card_pf"
                )

                WorkerDashboardCard(
                    title = WorkerStrings.getEmergencyHelp(lang),
                    subtitle = "एंबुलेंस (108/102), पुलिस (112), लेबर हेल्पलाइन और अस्पताल",
                    icon = Icons.Default.MedicalServices,
                    iconBgColor = WorkerDangerRed,
                    tag = "24x7 SOS",
                    onClick = onNavigateToEmergency,
                    testTag = "card_emergency"
                )
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }

    // Career Score Breakdown Dialog
    if (showCareerScoreDialog) {
        AlertDialog(
            onDismissRequest = { showCareerScoreDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.TrendingUp, contentDescription = null, tint = WorkerAmberDark)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Career Score Breakdown", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                }
            },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    Surface(
                        color = WorkerAmberContainer,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("TOTAL SCORE", style = MaterialTheme.typography.labelSmall, color = WorkerAmberDark)
                            Text("${careerScore.overallScore} / 100", style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold), color = WorkerNavy)
                            Text("Tier: ${careerScore.levelName}", fontWeight = FontWeight.Bold, color = WorkerSuccessGreen)
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    CalculationRow("1. Attendance Score (20% wt):", "${careerScore.attendanceScore} / 100")
                    CalculationRow("2. Industrial Skills (20% wt):", "${careerScore.skillScore} / 100")
                    CalculationRow("3. Work Experience (20% wt):", "${careerScore.experienceScore} / 100")
                    CalculationRow("4. Resume Completeness (15% wt):", "${careerScore.resumeScore} / 100")
                    CalculationRow("5. Training Progress (25% wt):", "${careerScore.trainingScore} / 100")

                    if (careerScore.recommendations.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("सुझाव (Recommendations):", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium)
                        careerScore.recommendations.forEach { rec ->
                            Text("• $rec", style = MaterialTheme.typography.bodySmall, color = WorkerTextSecondary)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showCareerScoreDialog = false }) {
                    Text("Close")
                }
            }
        )
    }

    // Language Switcher Dialog
    if (showLanguageDialog) {
        AlertDialog(
            onDismissRequest = { showLanguageDialog = false },
            title = { Text("Choose Language / भाषा चुनें", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    listOf("Hindi", "Hinglish", "English", "Marathi", "Bengali").forEach { langOption ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onLanguageChange(langOption)
                                    showLanguageDialog = false
                                }
                                .padding(vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = (lang == langOption),
                                onClick = {
                                    onLanguageChange(langOption)
                                    showLanguageDialog = false
                                }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = langOption,
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontWeight = if (lang == langOption) FontWeight.Bold else FontWeight.Normal
                                )
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showLanguageDialog = false }) {
                    Text("Close")
                }
            }
        )
    }
}

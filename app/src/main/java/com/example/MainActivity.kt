package com.example

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.*
import com.example.data.local.db.WorkerProfileEntity
import com.example.ui.ai.WorkerSaathiScreen
import com.example.ui.attendance.AttendanceScreen
import com.example.ui.auth.*
import com.example.ui.docs.DocumentVaultScreen
import com.example.ui.emergency.EmergencyScreen
import com.example.ui.home.HomeScreen
import com.example.ui.jobs.JobsScreen
import com.example.ui.jobs.ResumeScreen
import com.example.ui.pf.PFUANScreen
import com.example.ui.profile.ProfileSecurityScreen
import com.example.ui.salary.OTCalculatorScreen
import com.example.ui.salary.SalaryCalculatorScreen
import com.example.ui.salary.SalaryRecordsScreen
import com.example.ui.skills.SkillsScreen
import com.example.ui.theme.WorkerAmber
import com.example.ui.theme.WorkerNavy
import com.example.ui.theme.WorkerSinuTheme
import kotlinx.coroutines.launch

class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val app = application as WorkerSinuApp

        setContent {
            WorkerSinuTheme {
                MainRootView(app = app)
            }
        }
    }
}

@Composable
fun MainRootView(app: WorkerSinuApp) {
    val startupViewModel: StartupViewModel = viewModel(
        factory = StartupViewModelFactory(
            profileRepository = app.workerProfileRepository,
            prefsManager = app.userPrefsManager,
            appDatabase = app.database
        )
    )

    val startupState by startupViewModel.startupState.collectAsState()

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Crossfade(targetState = startupState, label = "startup_transition") { state ->
            when (state) {
                is StartupState.Loading -> {
                    SplashScreen()
                }
                is StartupState.RegistrationRequired -> {
                    RegistrationScreen(
                        onRegisterSuccess = { newProfile ->
                            startupViewModel.onRegistrationComplete(newProfile)
                        }
                    )
                }
                is StartupState.BiometricSetupRequired -> {
                    BiometricSetupScreen(
                        profile = state.profile,
                        onSetupDecision = { enableBiometric ->
                            startupViewModel.onBiometricSetupDecision(enableBiometric, state.profile)
                        }
                    )
                }
                is StartupState.BiometricPromptRequired -> {
                    BiometricLockScreen(
                        profile = state.profile,
                        onAuthenticated = {
                            startupViewModel.onBiometricAuthenticationSuccess(state.profile)
                        }
                    )
                }
                is StartupState.Authenticated -> {
                    WorkerSinuMainApp(
                        app = app,
                        initialProfile = state.profile,
                        onDeleteAccount = {
                            startupViewModel.deleteAccountAndReset()
                        },
                        onLanguageChange = { newLang ->
                            startupViewModel.setLanguage(newLang)
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun SplashScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(WorkerNavy),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(90.dp)
                    .clip(CircleShape)
                    .background(WorkerAmber),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Engineering,
                    contentDescription = null,
                    tint = WorkerNavy,
                    modifier = Modifier.size(54.dp)
                )
            }
            Spacer(modifier = Modifier.height(20.dp))
            Text(
                text = "WORKER SINU",
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = Color.White,
                letterSpacing = 2.sp
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Har Worker Ka Free Digital Sinu",
                style = MaterialTheme.typography.bodyMedium,
                color = WorkerAmber
            )
            Spacer(modifier = Modifier.height(28.dp))
            CircularProgressIndicator(
                modifier = Modifier.size(28.dp),
                color = WorkerAmber,
                strokeWidth = 3.dp
            )
        }
    }
}

sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    object Home : Screen("home", "Home", Icons.Default.Home)
    object Jobs : Screen("jobs", "Jobs", Icons.Default.Work)
    object Salary : Screen("salary", "Salary", Icons.Default.Calculate)
    object Skills : Screen("skills", "Skills", Icons.Default.School)
    object Profile : Screen("profile", "Profile", Icons.Default.Person)

    // Sub-screens
    object OTCalc : Screen("ot_calc", "OT Calc", Icons.Default.Timer)
    object SalaryRecords : Screen("salary_records", "Records", Icons.Default.ReceiptLong)
    object Attendance : Screen("attendance", "Attendance", Icons.Default.CalendarMonth)
    object Resume : Screen("resume", "Resume", Icons.Default.Description)
    object Documents : Screen("documents", "Documents", Icons.Default.FolderSpecial)
    object PFUAN : Screen("pf_uan", "PF / ESI", Icons.Default.AccountBalance)
    object AI : Screen("ai_saathi", "Worker Saathi", Icons.Default.SmartToy)
    object Emergency : Screen("emergency", "Emergency", Icons.Default.MedicalServices)
}

@Composable
fun WorkerSinuMainApp(
    app: WorkerSinuApp,
    initialProfile: WorkerProfileEntity,
    onDeleteAccount: () -> Unit,
    onLanguageChange: (String) -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val profileState by app.workerProfileRepository.profileFlow.collectAsState(initial = initialProfile)
    val currentProfile = profileState ?: initialProfile
    val attendanceList by app.attendanceRepository.getAllAttendance().collectAsState(initial = emptyList())
    val trainingProgressList by app.trainingContentRepository.allProgress.collectAsState(initial = emptyList())

    val bottomNavItems = listOf(
        Screen.Home,
        Screen.Jobs,
        Screen.Salary,
        Screen.Skills,
        Screen.Profile
    )

    val showBottomBar = currentRoute in bottomNavItems.map { it.route }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 8.dp
                ) {
                    bottomNavItems.forEach { screen ->
                        val isSelected = currentRoute == screen.route
                        NavigationBarItem(
                            icon = {
                                Icon(
                                    imageVector = screen.icon,
                                    contentDescription = screen.title
                                )
                            },
                            label = {
                                Text(
                                    text = screen.title,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            selected = isSelected,
                            onClick = {
                                if (currentRoute != screen.route) {
                                    navController.navigate(screen.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = WorkerNavy,
                                selectedTextColor = WorkerNavy,
                                indicatorColor = WorkerAmber
                            ),
                            modifier = Modifier.testTag("nav_tab_${screen.route}")
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Home.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Home.route) {
                HomeScreen(
                    profile = currentProfile,
                    attendanceList = attendanceList,
                    trainingProgressList = trainingProgressList,
                    onNavigateToSalaryCalc = { navController.navigate(Screen.Salary.route) },
                    onNavigateToOTCalc = { navController.navigate(Screen.OTCalc.route) },
                    onNavigateToAttendance = { navController.navigate(Screen.Attendance.route) },
                    onNavigateToJobs = { navController.navigate(Screen.Jobs.route) },
                    onNavigateToDocuments = { navController.navigate(Screen.Documents.route) },
                    onNavigateToSkills = { navController.navigate(Screen.Skills.route) },
                    onNavigateToPF = { navController.navigate(Screen.PFUAN.route) },
                    onNavigateToAI = { navController.navigate(Screen.AI.route) },
                    onNavigateToEmergency = { navController.navigate(Screen.Emergency.route) },
                    onLanguageChange = onLanguageChange
                )
            }

            composable(Screen.Jobs.route) {
                JobsScreen(
                    jobRepository = app.jobRepository,
                    profile = currentProfile,
                    onBackClick = { navController.navigate(Screen.Home.route) },
                    onViewResumeClick = { navController.navigate(Screen.Resume.route) }
                )
            }

            composable(Screen.Salary.route) {
                SalaryCalculatorScreen(
                    salaryRepository = app.salaryRepository,
                    profile = currentProfile,
                    onBackClick = { navController.navigate(Screen.Home.route) },
                    onViewRecordsClick = { navController.navigate(Screen.SalaryRecords.route) }
                )
            }

            composable(Screen.Skills.route) {
                SkillsScreen(
                    trainingRepository = app.trainingContentRepository,
                    profile = currentProfile,
                    onBackClick = { navController.navigate(Screen.Home.route) }
                )
            }

            composable(Screen.Profile.route) {
                ProfileSecurityScreen(
                    profile = currentProfile,
                    onUpdateBiometric = { enabled ->
                        coroutineScope.launch {
                            app.workerProfileRepository.setBiometricEnabled(enabled)
                        }
                    },
                    onUpdateCompany = { newComp ->
                        coroutineScope.launch {
                            app.workerProfileRepository.updateCompanyName(newComp)
                        }
                    },
                    onLanguageChange = onLanguageChange,
                    onDeleteAccount = onDeleteAccount,
                    onBackClick = { navController.navigate(Screen.Home.route) }
                )
            }

            // Sub-destinations
            composable(Screen.OTCalc.route) {
                OTCalculatorScreen(
                    salaryRepository = app.salaryRepository,
                    profile = currentProfile,
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable(Screen.SalaryRecords.route) {
                SalaryRecordsScreen(
                    salaryRepository = app.salaryRepository,
                    profile = currentProfile,
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable(Screen.Attendance.route) {
                AttendanceScreen(
                    attendanceRepository = app.attendanceRepository,
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable(Screen.Resume.route) {
                ResumeScreen(
                    profile = currentProfile,
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable(Screen.Documents.route) {
                DocumentVaultScreen(
                    documentRepository = app.documentRepository,
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable(Screen.PFUAN.route) {
                PFUANScreen(
                    pfESIRepository = app.pfESIRepository,
                    profileRepository = app.workerProfileRepository,
                    profile = currentProfile,
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable(Screen.AI.route) {
                WorkerSaathiScreen(
                    aiRepository = app.workerSaathiRepository,
                    profile = currentProfile,
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable(Screen.Emergency.route) {
                EmergencyScreen(
                    onBackClick = { navController.popBackStack() }
                )
            }
        }
    }
}

package com.example.ui.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.db.WorkerProfileEntity
import com.example.ui.components.BigWorkerButton
import com.example.ui.components.WorkerCard
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegistrationScreen(
    onRegisterSuccess: (WorkerProfileEntity) -> Unit
) {
    var fullName by remember { mutableStateOf("") }
    var companyName by remember { mutableStateOf("") }
    var mobileNumber by remember { mutableStateOf("") }
    var dateOfBirth by remember { mutableStateOf("15/08/1995") }
    var gender by remember { mutableStateOf("Male") }
    var selectedLanguage by remember { mutableStateOf("Hindi") }
    var currentCity by remember { mutableStateOf("Pune") }
    var currentState by remember { mutableStateOf("Maharashtra") }
    var jobCategory by remember { mutableStateOf("Factory Worker") }
    var experienceYears by remember { mutableStateOf("2") }
    var skills by remember { mutableStateOf("Machine Operating, 5S, Vernier Caliper") }

    var errorMessage by remember { mutableStateOf<String?>(null) }

    val languages = listOf("Hindi", "Hinglish", "English", "Marathi", "Bengali")
    val jobCategories = listOf(
        "Factory Worker", "Helper", "Machine Operator", "CNC Operator",
        "QA Inspector", "Production", "Warehouse", "Driver",
        "Technician", "Maintenance", "Packing", "Security", "Construction"
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(WorkerAmber),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Engineering,
                                contentDescription = null,
                                tint = WorkerNavy,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                "WORKER SINU",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                            )
                            Text(
                                "Har Worker Ka Free Digital Sinu",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header Banner
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = WorkerAmberContainer,
                border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(WorkerAmber)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Badge,
                        contentDescription = null,
                        tint = WorkerAmberDark,
                        modifier = Modifier.size(36.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "अपना WORKER SINU प्रोफाइल बनाएं",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = WorkerNavy
                        )
                        Text(
                            text = "100% मुफ़्त • सैलरी, OT, हाजिरी और जॉब्स के लिए",
                            style = MaterialTheme.typography.bodySmall,
                            color = WorkerTextSecondary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Preferred Language selector
            Text(
                text = "पसंदीदा भाषा (Choose Language):",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                languages.forEach { lang ->
                    val isSelected = selectedLanguage == lang
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedLanguage = lang },
                        label = { Text(lang, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = WorkerAmber,
                            selectedLabelColor = WorkerNavy
                        ),
                        modifier = Modifier.testTag("lang_chip_$lang")
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Worker Profile Inputs Card
            WorkerCard {
                // Name
                OutlinedTextField(
                    value = fullName,
                    onValueChange = { fullName = it },
                    label = { Text("Worker Name / पूरा नाम *") },
                    placeholder = { Text("उदा. रमेश कुमार / Amit Sharma") },
                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("reg_name_input"),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Company Name / Employer Name (MANDATORY REQUIREMENT)
                OutlinedTextField(
                    value = companyName,
                    onValueChange = { companyName = it },
                    label = { Text("Company / Employer Name (कंपनी का नाम) *") },
                    placeholder = { Text("उदा. SCS Precision Forge / Tata Motors") },
                    leadingIcon = { Icon(Icons.Default.Business, contentDescription = null) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("reg_company_input"),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Mobile Number
                OutlinedTextField(
                    value = mobileNumber,
                    onValueChange = { if (it.length <= 10) mobileNumber = it.filter { char -> char.isDigit() } },
                    label = { Text("Mobile Number / मोबाइल नंबर *") },
                    placeholder = { Text("10 अंकों का मोबाइल नंबर") },
                    leadingIcon = { Text("+91 ", fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 12.dp)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("reg_mobile_input"),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Gender & DOB Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    var expandedGender by remember { mutableStateOf(false) }
                    ExposedDropdownMenuBox(
                        expanded = expandedGender,
                        onExpandedChange = { expandedGender = !expandedGender },
                        modifier = Modifier.weight(1f)
                    ) {
                        OutlinedTextField(
                            value = gender,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Gender / लिंग") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedGender) },
                            modifier = Modifier
                                .menuAnchor()
                                .fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        )
                        ExposedDropdownMenu(
                            expanded = expandedGender,
                            onDismissRequest = { expandedGender = false }
                        ) {
                            listOf("Male", "Female", "Other").forEach { item ->
                                DropdownMenuItem(
                                    text = { Text(item) },
                                    onClick = {
                                        gender = item
                                        expandedGender = false
                                    }
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = dateOfBirth,
                        onValueChange = { dateOfBirth = it },
                        label = { Text("DOB / जन्मतिथि") },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // City & State
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = currentCity,
                        onValueChange = { currentCity = it },
                        label = { Text("City / शहर *") },
                        placeholder = { Text("उदा. Pune / Noida") },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("reg_city_input"),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = currentState,
                        onValueChange = { currentState = it },
                        label = { Text("State / राज्य") },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Job Category Dropdown
                var expandedJob by remember { mutableStateOf(false) }
                ExposedDropdownMenuBox(
                    expanded = expandedJob,
                    onExpandedChange = { expandedJob = !expandedJob },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = jobCategory,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Aapka Kaam / Job Category *") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedJob) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                            .testTag("reg_category_dropdown"),
                        shape = RoundedCornerShape(12.dp)
                    )
                    ExposedDropdownMenu(
                        expanded = expandedJob,
                        onDismissRequest = { expandedJob = false }
                    ) {
                        jobCategories.forEach { cat ->
                            DropdownMenuItem(
                                text = { Text(cat) },
                                onClick = {
                                    jobCategory = cat
                                    expandedJob = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Experience in Years
                OutlinedTextField(
                    value = experienceYears,
                    onValueChange = { experienceYears = it.filter { char -> char.isDigit() } },
                    label = { Text("Kitne Saal Ka Experience? (Years)") },
                    placeholder = { Text("उदा. 2") },
                    leadingIcon = { Icon(Icons.Default.WorkHistory, contentDescription = null) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("reg_exp_input"),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Skills
                OutlinedTextField(
                    value = skills,
                    onValueChange = { skills = it },
                    label = { Text("Aapki Skills / मुख्य हुनर") },
                    placeholder = { Text("उदा. CNC, Micrometer, Welding, Packaging") },
                    leadingIcon = { Icon(Icons.Default.Construction, contentDescription = null) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )
            }

            if (errorMessage != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = WorkerDangerContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = errorMessage ?: "",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                        color = WorkerDangerRed,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Submit Button: Direct Profile Creation & Biometric Setup (No Login OTP)
            BigWorkerButton(
                text = "Save Profile & Continue / आगे बढ़ें",
                icon = Icons.Default.CheckCircle,
                onClick = {
                    if (fullName.trim().isEmpty()) {
                        errorMessage = "कृपया अपना नाम दर्ज करें (Please enter full name)"
                        return@BigWorkerButton
                    }
                    if (companyName.trim().isEmpty()) {
                        errorMessage = "कृपया कंपनी का नाम दर्ज करें (Please enter company / employer name)"
                        return@BigWorkerButton
                    }
                    if (mobileNumber.trim().length < 10) {
                        errorMessage = "कृपया 10 अंकों का वैध मोबाइल नंबर दर्ज करें (Valid 10-digit mobile required)"
                        return@BigWorkerButton
                    }
                    if (currentCity.trim().isEmpty()) {
                        errorMessage = "कृपया अपने शहर का नाम दर्ज करें (Please enter city)"
                        return@BigWorkerButton
                    }
                    errorMessage = null

                    val profile = WorkerProfileEntity(
                        fullName = fullName.trim(),
                        companyName = companyName.trim(),
                        mobileNumber = mobileNumber.trim(),
                        dateOfBirth = dateOfBirth.trim(),
                        gender = gender,
                        preferredLanguage = selectedLanguage,
                        currentCity = currentCity.trim(),
                        state = currentState.trim(),
                        jobCategory = jobCategory,
                        experienceYears = experienceYears.toIntOrNull() ?: 1,
                        skills = skills.trim(),
                        biometricEnabled = false,
                        isRegistered = true,
                        profileCompleted = true
                    )
                    onRegisterSuccess(profile)
                },
                containerColor = WorkerAmber,
                contentColor = WorkerNavy,
                testTag = "reg_submit_button"
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "सुरक्षित और निजी • 100% स्थानीय फोन मेमोरी में सहेजा गया",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

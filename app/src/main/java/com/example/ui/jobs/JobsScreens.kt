package com.example.ui.jobs

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.db.JobEntity
import com.example.data.local.db.WorkerProfileEntity
import com.example.data.repository.JobRepository
import com.example.ui.components.*
import com.example.ui.theme.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JobsScreen(
    jobRepository: JobRepository,
    profile: WorkerProfileEntity,
    onBackClick: () -> Unit,
    onViewResumeClick: () -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    val allJobs by jobRepository.allJobs.collectAsState(initial = emptyList())
    val allApplications by jobRepository.allApplications.collectAsState(initial = emptyList())

    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    var selectedJobForApply by remember { mutableStateOf<JobEntity?>(null) }
    var appliedSuccessMessage by remember { mutableStateOf<String?>(null) }

    val categories = listOf("All", "CNC Operator", "QA Inspector", "Packing", "Production", "Warehouse", "Driver")

    val filteredJobs = allJobs.filter { job ->
        val matchesCategory = (selectedCategory == "All" || job.category.equals(selectedCategory, ignoreCase = true))
        val matchesSearch = (searchQuery.isEmpty() ||
                job.title.contains(searchQuery, ignoreCase = true) ||
                job.company.contains(searchQuery, ignoreCase = true) ||
                job.locationCity.contains(searchQuery, ignoreCase = true))
        matchesCategory && matchesSearch
    }

    Scaffold(
        topBar = {
            WorkerTopAppBar(
                title = "नौकरी खोजें (Jobs)",
                subtitle = "फैक्ट्री और इंडस्ट्रियल 100% फ्री नौकरियां",
                onBackClick = onBackClick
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
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            // Resume CTA Banner
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { onViewResumeClick() }
                    .testTag("btn_open_resume"),
                colors = CardDefaults.cardColors(containerColor = WorkerAmberLight),
                border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(WorkerAmber))
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Description,
                        contentDescription = null,
                        tint = WorkerAmberDark,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "मेरा फ्री बायोडाटा / Resume",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = WorkerNavy
                        )
                        Text(
                            text = "कंपनी या ठेकेदार को व्हाट्सएप पर भेजने के लिए तैयार",
                            style = MaterialTheme.typography.bodySmall,
                            color = WorkerTextSecondary
                        )
                    }
                    Icon(Icons.Default.ArrowForward, contentDescription = null, tint = WorkerNavy)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search job role, city or company...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Default.Clear, contentDescription = "Clear")
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("job_search_input"),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Category Filter Chips
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(categories) { cat ->
                    val isSelected = selectedCategory == cat
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = WorkerAmber,
                            selectedLabelColor = WorkerNavy
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (appliedSuccessMessage != null) {
                Surface(
                    color = WorkerSuccessContainer,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                ) {
                    Text(
                        text = appliedSuccessMessage ?: "",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                        color = WorkerSuccessGreen,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }

            // Job Listings
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(vertical = 8.dp)
            ) {
                items(filteredJobs, key = { it.id }) { job ->
                    val isAlreadyApplied = allApplications.any { it.jobId == job.id }

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        border = CardDefaults.outlinedCardBorder()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = job.title,
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = job.company,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = WorkerNavy
                                    )
                                }
                                if (job.isFeatured) {
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = WorkerAmber
                                    ) {
                                        Text(
                                            text = "FEATURED",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = WorkerNavy,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.LocationOn, contentDescription = null, tint = WorkerSafetyOrange, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("${job.locationCity}, ${job.state}", style = MaterialTheme.typography.bodySmall)
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.WorkHistory, contentDescription = null, tint = WorkerInfoBlue, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(job.experienceRequired, style = MaterialTheme.typography.bodySmall)
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = WorkerSuccessContainer
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.CurrencyRupee, contentDescription = null, tint = WorkerSuccessGreen, modifier = Modifier.size(16.dp))
                                    Text(
                                        text = job.salaryRange,
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = WorkerSuccessGreen
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = job.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = "🎁 ${job.facilities}",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                color = WorkerAmberDark
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = {
                                        selectedJobForApply = job
                                    },
                                    enabled = !isAlreadyApplied,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (isAlreadyApplied) MaterialTheme.colorScheme.surfaceVariant else WorkerAmber,
                                        contentColor = if (isAlreadyApplied) MaterialTheme.colorScheme.onSurfaceVariant else WorkerNavy
                                    ),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(if (isAlreadyApplied) Icons.Default.Check else Icons.Default.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(if (isAlreadyApplied) "Applied (आवेदन भेजा)" else "1-Click Apply (आवेदन करें)", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Apply Confirmation Dialog
    selectedJobForApply?.let { job ->
        AlertDialog(
            onDismissRequest = { selectedJobForApply = null },
            title = { Text("1-Click Job Application", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text("Apply for: ${job.title} at ${job.company}")
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Your Profile details will be submitted:")
                    Text("• Name: ${profile.fullName}")
                    Text("• Mobile: +91 ${profile.mobileNumber}")
                    Text("• Experience: ${profile.experienceYears} Years")
                    Text("• City: ${profile.currentCity}")
                    Text("• Category: ${profile.jobCategory}")
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        coroutineScope.launch {
                            jobRepository.applyForJob(job, "Applied via Worker Sinu profile")
                            appliedSuccessMessage = "आवेदन सफलतापूर्वक भेजा गया! कंपनी आपसे संपर्क करेगी।"
                            selectedJobForApply = null
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = WorkerAmber, contentColor = WorkerNavy)
                ) {
                    Text("Confirm & Send Application", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedJobForApply = null }) { Text("Cancel") }
            }
        )
    }
}

@Composable
fun ResumeScreen(
    profile: WorkerProfileEntity,
    onBackClick: () -> Unit
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    var copyStatus by remember { mutableStateOf<String?>(null) }

    val formattedResumeText = """
        *WORKER BIODATA / रेज़्यूमे*
        ------------------------------------
        👤 *नाम:* ${profile.fullName}
        📞 *मोबाइल:* +91 ${profile.mobileNumber}
        📍 *शहर:* ${profile.currentCity}, ${profile.state}
        🛠️ *कार्य श्रेणी:* ${profile.jobCategory}
        ⏱️ *अनुभव:* ${profile.experienceYears} वर्ष (Years)
        🎯 *हुनर / Skills:* ${profile.skills.ifEmpty { "Machine Operating, 5S, Measuring Instruments" }}
        🌐 *भाषाएं:* ${profile.preferredLanguage}, Hindi
        
        ✅ *उपलब्धता:* तुरंत जॉइनिंग (Immediate Joining)
        ------------------------------------
        _Generated for Free via WORKER SINU App_
    """.trimIndent()

    Scaffold(
        topBar = {
            WorkerTopAppBar(
                title = "मेरा बायोडाटा (Worker Resume)",
                subtitle = "कंपनी और ठेकेदार को 1-क्लिक में भेजें",
                onBackClick = onBackClick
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
                .padding(16.dp)
        ) {
            // Print-Ready Biodata Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp)),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(WorkerNavy)),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = profile.fullName.uppercase(),
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = WorkerNavy
                            )
                            Text(
                                text = profile.jobCategory,
                                style = MaterialTheme.typography.titleMedium,
                                color = WorkerAmberDark
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = WorkerAmberLight
                        ) {
                            Text(
                                text = "VERIFIED",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = WorkerNavy,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    HorizontalDivider(color = Color.LightGray)
                    Spacer(modifier = Modifier.height(14.dp))

                    ResumeItem("📞 Mobile:", "+91 ${profile.mobileNumber}")
                    ResumeItem("📍 Location:", "${profile.currentCity}, ${profile.state}")
                    ResumeItem("⏱️ Total Experience:", "${profile.experienceYears} Years")
                    ResumeItem("🛠️ Key Skills:", profile.skills.ifEmpty { "Machine Operating, 5S, Quality Inspection" })
                    ResumeItem("🎂 Date of Birth:", profile.dateOfBirth.ifEmpty { "15/08/1995" })
                    ResumeItem("🌐 Language:", "${profile.preferredLanguage}, Hindi")

                    Spacer(modifier = Modifier.height(14.dp))
                    HorizontalDivider(color = Color.LightGray)
                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "READY FOR IMMEDIATE JOINING • FULL TIME / OT",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = WorkerSuccessGreen
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Action Buttons
            BigWorkerButton(
                text = "Share on WhatsApp (व्हाट्सएप पर भेजें)",
                icon = Icons.Default.Share,
                onClick = {
                    val sendIntent = Intent().apply {
                        action = Intent.ACTION_SEND
                        putExtra(Intent.EXTRA_TEXT, formattedResumeText)
                        type = "text/plain"
                    }
                    val shareIntent = Intent.createChooser(sendIntent, "Share Worker Resume")
                    context.startActivity(shareIntent)
                },
                containerColor = WorkerSuccessGreen,
                contentColor = Color.White,
                testTag = "btn_share_whatsapp"
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedButton(
                onClick = {
                    clipboardManager.setText(AnnotatedString(formattedResumeText))
                    copyStatus = "बायोडाटा टेक्स्ट कॉपी हो गया है!"
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.ContentCopy, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Copy Resume Text / कॉपी करें")
            }

            if (copyStatus != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = copyStatus ?: "",
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                    color = WorkerSuccessGreen
                )
            }
        }
    }
}

@Composable
private fun ResumeItem(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
            color = Color.DarkGray,
            modifier = Modifier.width(130.dp)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = Color.Black
        )
    }
}

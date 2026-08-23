package com.example.ui.profile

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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.FragmentActivity
import com.example.data.local.db.WorkerProfileEntity
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.util.biometric.BiometricHelper

@Composable
fun ProfileSecurityScreen(
    profile: WorkerProfileEntity,
    onUpdateBiometric: (Boolean) -> Unit,
    onUpdateCompany: (String) -> Unit = {},
    onLanguageChange: (String) -> Unit,
    onDeleteAccount: () -> Unit,
    onBackClick: () -> Unit
) {
    val context = LocalContext.current
    val activity = context as? FragmentActivity

    var showEditCompanyDialog by remember { mutableStateOf(false) }
    var editCompanyText by remember { mutableStateOf(profile.companyName) }
    var showPrivacyDialog by remember { mutableStateOf(false) }
    var showTermsDialog by remember { mutableStateOf(false) }
    var showDeleteConfirmDialog by remember { mutableStateOf(false) }
    var showLanguageDialog by remember { mutableStateOf(false) }
    var securityFeedback by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            WorkerTopAppBar(
                title = "प्रोफाइल और सुरक्षा (Settings)",
                subtitle = "खाता विवरण, कंपनी, बायोमेट्रिक और गोपनीयता",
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
            // Worker Profile Header Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp)),
                colors = CardDefaults.cardColors(containerColor = WorkerNavy),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .background(WorkerAmber, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = null,
                            tint = WorkerNavy,
                            modifier = Modifier.size(36.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = profile.fullName,
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Business, contentDescription = null, tint = WorkerAmber, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = profile.companyName.ifBlank { "Unassigned Company" },
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = WorkerAmber
                            )
                        }
                        Text(
                            text = "+91 ${profile.mobileNumber}",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = WorkerAmber
                        ) {
                            Text(
                                text = "${profile.jobCategory} • ${profile.experienceYears} Yrs Exp",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = WorkerNavy,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Employer / Company Settings Card
            Text(
                text = "कंपनी व रोजगार (Employer Details):",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
            Spacer(modifier = Modifier.height(8.dp))

            WorkerCard {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showEditCompanyDialog = true }
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Business, contentDescription = null, tint = WorkerAmberDark, modifier = Modifier.size(24.dp))
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("कंपनी का नाम (Company Name)", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                            Text(profile.companyName.ifBlank { "बदलने के लिए यहां टैप करें" }, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    Icon(Icons.Default.Edit, contentDescription = "Edit Company", tint = WorkerNavy)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Security Settings
            Text(
                text = "सुरक्षा सेटिंग्स (Security Settings):",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
            Spacer(modifier = Modifier.height(8.dp))

            WorkerCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Fingerprint, contentDescription = null, tint = WorkerAmberDark, modifier = Modifier.size(28.dp))
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Biometric Lock (फिंगरप्रिंट / फेस)",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                            )
                            Text(
                                text = "ऐप खोलते ही बायोमेट्रिक सत्यापन मांगें",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Switch(
                        checked = profile.biometricEnabled,
                        onCheckedChange = { enable ->
                            if (enable) {
                                if (activity != null) {
                                    BiometricHelper.showBiometricPrompt(
                                        activity = activity,
                                        title = "Enable WORKER SINU Biometric",
                                        subtitle = "Verify with Fingerprint / PIN",
                                        description = "Biometric lock sakriya karne ke liye verify karein",
                                        onSuccess = {
                                            onUpdateBiometric(true)
                                            securityFeedback = "बायोमेट्रिक लॉक चालू कर दिया गया है!"
                                        },
                                        onError = { _, err ->
                                            securityFeedback = "Verification canceled: $err"
                                        },
                                        onFailed = {
                                            securityFeedback = "Verification failed."
                                        }
                                    )
                                } else {
                                    onUpdateBiometric(true)
                                }
                            } else {
                                onUpdateBiometric(false)
                                securityFeedback = "बायोमेट्रिक लॉक बंद कर दिया गया है।"
                            }
                        },
                        colors = SwitchDefaults.colors(checkedThumbColor = WorkerNavy, checkedTrackColor = WorkerAmber),
                        modifier = Modifier.testTag("toggle_biometric_switch")
                    )
                }

                if (securityFeedback != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = securityFeedback ?: "",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                        color = WorkerAmberDark
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // App Preferences
            Text(
                text = "ऐप वरीयताएं (App Preferences):",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
            Spacer(modifier = Modifier.height(8.dp))

            WorkerCard {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showLanguageDialog = true }
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Language, contentDescription = null, tint = WorkerInfoBlue, modifier = Modifier.size(24.dp))
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("भाषा (Language)", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                            Text("वर्तमान: ${profile.preferredLanguage}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    Icon(Icons.Default.ChevronRight, contentDescription = null)
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showPrivacyDialog = true }
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.PrivacyTip, contentDescription = null, tint = WorkerSuccessGreen, modifier = Modifier.size(24.dp))
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("गोपनीयता नीति (Privacy Policy)", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                            Text("डेटा सुरक्षा और शून्य डेटा बिक्री गारंटी", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    Icon(Icons.Default.ChevronRight, contentDescription = null)
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showTermsDialog = true }
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Gavel, contentDescription = null, tint = Color(0xFF8B5CF6), modifier = Modifier.size(24.dp))
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("सेवा की शर्तें (Terms of Service)", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                            Text("100% मुफ़्त वर्कर डिजिटल सेवा नियम", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    Icon(Icons.Default.ChevronRight, contentDescription = null)
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Delete Account / Reset App Button
            Button(
                onClick = { showDeleteConfirmDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = WorkerDangerContainer, contentColor = WorkerDangerRed),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("btn_delete_account_reset")
            ) {
                Icon(Icons.Default.DeleteForever, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Delete Account & Reset App / खाता हटाएं", fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }

    // Edit Company Dialog
    if (showEditCompanyDialog) {
        AlertDialog(
            onDismissRequest = { showEditCompanyDialog = false },
            title = { Text("कंपनी का नाम अपडेट करें", fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = editCompanyText,
                    onValueChange = { editCompanyText = it },
                    label = { Text("Company / Employer Name") },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateCompany(editCompanyText.trim())
                        showEditCompanyDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = WorkerAmber, contentColor = WorkerNavy)
                ) {
                    Text("Save / सहेजें", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditCompanyDialog = false }) { Text("Cancel") }
            }
        )
    }

    // Language Dialog
    if (showLanguageDialog) {
        AlertDialog(
            onDismissRequest = { showLanguageDialog = false },
            title = { Text("Choose Language / भाषा चुनें", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    listOf("Hindi", "Hinglish", "English", "Marathi", "Bengali").forEach { l ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onLanguageChange(l)
                                    showLanguageDialog = false
                                }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = profile.preferredLanguage == l, onClick = {
                                onLanguageChange(l)
                                showLanguageDialog = false
                            })
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(l, fontWeight = if (profile.preferredLanguage == l) FontWeight.Bold else FontWeight.Normal)
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showLanguageDialog = false }) { Text("Close") } }
        )
    }

    // Privacy Policy Dialog
    if (showPrivacyDialog) {
        AlertDialog(
            onDismissRequest = { showPrivacyDialog = false },
            title = { Text("Privacy Policy (गोपनीयता नीति)", fontWeight = FontWeight.Bold) },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    Text("1. **100% Free For Workers:** WORKER SINU किसी भी वर्कर से कोई शुल्क नहीं लेता है।")
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("2. **On-Device Storage:** आपकी हाजिरी, सैलरी गणना, और लॉकर दस्तावेज़ आपके फ़ोन के सुरक्षित स्टोरेज में रहते हैं।")
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("3. **Zero Data Selling:** हम आपका व्यक्तिगत डेटा या फ़ोन नंबर किसी भी तीसरे पक्ष को कभी नहीं बेचते हैं।")
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("4. **Responsible Ads:** ऐप को मुफ़्त रखने के लिए गैर-संवेदनशील स्क्रीन पर Google AdMob के गैर-दखलंदाजी विज्ञापनों का उपयोग किया जाता है। आपातकालीन स्क्रीन विज्ञापनों से 100% मुक्त है।")
                }
            },
            confirmButton = { Button(onClick = { showPrivacyDialog = false }) { Text("समझ गया / OK") } }
        )
    }

    // Terms Dialog
    if (showTermsDialog) {
        AlertDialog(
            onDismissRequest = { showTermsDialog = false },
            title = { Text("Terms of Service", fontWeight = FontWeight.Bold) },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    Text("• WORKER SINU एक स्वतंत्र डिजिटल उत्पादकता और सहायता ऐप है।")
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("• सैलरी, OT और PF गणना अनुमानित दिशा-निर्देश हैं। प्रत्येक कारखाने की अलग HR नीतियां हो सकती हैं।")
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("• आपातकालीन स्थिति में तुरंत सीधे 112 या 108 पर संपर्क करें।")
                }
            },
            confirmButton = { Button(onClick = { showTermsDialog = false }) { Text("OK") } }
        )
    }

    // Delete Account Confirmation Dialog
    if (showDeleteConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirmDialog = false },
            title = { Text("खाता हटाएं और डेटा रीसेट करें?", fontWeight = FontWeight.Bold, color = WorkerDangerRed) },
            text = {
                Text("क्या आप वाकई अपना प्रोफाइल, हाजिरी, सैलरी रिकॉर्ड और सभी दस्तावेज़ मिटाना चाहते हैं? यह क्रिया वापस नहीं ली जा सकती।")
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirmDialog = false
                        onDeleteAccount()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = WorkerDangerRed, contentColor = Color.White)
                ) {
                    Text("हां, सब मिटाएं (Delete All)", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirmDialog = false }) { Text("Cancel") }
            }
        )
    }
}

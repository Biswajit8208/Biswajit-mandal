package com.example.ui.pf

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.db.WorkerProfileEntity
import com.example.data.repository.PFESIRepository
import com.example.data.repository.WorkerProfileRepository
import com.example.ui.components.*
import com.example.ui.theme.*
import kotlinx.coroutines.launch

@Composable
fun PFUANScreen(
    pfESIRepository: PFESIRepository,
    profileRepository: WorkerProfileRepository,
    profile: WorkerProfileEntity,
    onBackClick: () -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val clipboardManager = LocalClipboardManager.current

    var selectedTab by remember { mutableStateOf(0) } // 0: PF / UAN, 1: ESI

    // PF States
    var uanInput by remember { mutableStateOf(profile.uanNumber.ifBlank { pfESIRepository.savedUAN.ifBlank { "101234567890" } }) }
    var memberIdInput by remember { mutableStateOf(profile.pfMemberId.ifBlank { pfESIRepository.savedMemberId.ifBlank { "MH/PUN/0012345/000/102" } }) }
    var hideUan by remember { mutableStateOf(false) }
    var isPfSaved by remember { mutableStateOf(false) }

    // ESI States
    var esiInput by remember { mutableStateOf(profile.esiNumber.ifBlank { pfESIRepository.savedEsiNumber.ifBlank { "31001234560001001" } }) }
    var hideEsi by remember { mutableStateOf(false) }
    var isEsiSaved by remember { mutableStateOf(false) }

    fun openWebPortal(url: String) {
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            // fallback
        }
    }

    Scaffold(
        topBar = {
            WorkerTopAppBar(
                title = "मेरा PF / ESI",
                subtitle = "भविष्य निधि (PF/UAN) और कर्मचारी राज्य बीमा (ESI)",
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
            // Section Switcher Tabs
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                contentColor = WorkerNavy,
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                        color = WorkerAmber
                    )
                },
                modifier = Modifier.clip(RoundedCornerShape(12.dp))
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("PF / UAN विवरण", fontWeight = FontWeight.Bold) },
                    icon = { Icon(Icons.Default.AccountBalance, contentDescription = null) }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("ESI बीमा विवरण", fontWeight = FontWeight.Bold) },
                    icon = { Icon(Icons.Default.HealthAndSafety, contentDescription = null) }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Compliant Security & Server Status Disclosure
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = WorkerInfoContainer,
                border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(WorkerInfoBlue))
            ) {
                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Shield, contentDescription = null, tint = WorkerInfoBlue, modifier = Modifier.size(28.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "सुरक्षित स्थानीय डेटा व आधिकारिक पोर्टल लिंक:",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = WorkerInfoBlue
                        )
                        Text(
                            text = "आपका PF/ESI नंबर केवल आपके फोन में सुरक्षित है। आधिकारिक बैलेंस या क्लेम स्थिति देखने के लिए नीचे दिए गए सीधे सरकारी पोर्टल लिंक का उपयोग करें।",
                            style = MaterialTheme.typography.bodySmall,
                            color = WorkerNavy
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (selectedTab == 0) {
                // ==================== PF / UAN SECTION ====================
                // UAN Digital Card
                WorkerCard(backgroundColor = WorkerNavy) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("EMPLOYEE PROVIDENT FUND (EPFO)", style = MaterialTheme.typography.labelSmall, color = WorkerAmber)
                        IconButton(onClick = { hideUan = !hideUan }) {
                            Icon(
                                imageVector = if (hideUan) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = "Toggle Visibility",
                                tint = WorkerAmber
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text("Universal Account Number (UAN):", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.7f))
                    val displayedUan = if (hideUan && uanInput.length >= 8) {
                        "${uanInput.take(4)} •••• ${uanInput.takeLast(4)}"
                    } else {
                        uanInput.ifEmpty { "10XXXXXXXXXX" }
                    }
                    Text(
                        text = displayedUan,
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold, letterSpacing = 2.sp),
                        color = Color.White
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text("Member ID / PF No:", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.7f))
                    Text(
                        text = memberIdInput.ifEmpty { "MH/XXX/0000000/000/000" },
                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = Color.White.copy(alpha = 0.9f)
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                clipboardManager.setText(AnnotatedString(uanInput))
                                isPfSaved = true
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = WorkerAmber, contentColor = WorkerNavy),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Copy UAN", fontWeight = FontWeight.Bold)
                        }

                        OutlinedButton(
                            onClick = { openWebPortal(pfESIRepository.epfoPassbookPortalUrl) },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                            border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(Color.White)),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.OpenInBrowser, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Passbook")
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Update UAN Form
                WorkerCard {
                    Text(
                        text = "अपना UAN और PF नंबर सुरक्षित सहेजें:",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = uanInput,
                        onValueChange = { if (it.length <= 12) uanInput = it.filter { char -> char.isDigit() } },
                        label = { Text("12-Digit UAN Number") },
                        leadingIcon = { Icon(Icons.Default.Pin, contentDescription = null) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth().testTag("input_uan_number"),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = memberIdInput,
                        onValueChange = { memberIdInput = it },
                        label = { Text("PF Member ID / सदस्य संख्या (Optional)") },
                        leadingIcon = { Icon(Icons.Default.Badge, contentDescription = null) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    BigWorkerButton(
                        text = "Save PF Details / सुरक्षित सहेजें",
                        icon = Icons.Default.Save,
                        onClick = {
                            coroutineScope.launch {
                                pfESIRepository.saveUANManually(uanInput, memberIdInput)
                                profileRepository.updatePFDetails(uanInput, memberIdInput)
                                isPfSaved = true
                            }
                        },
                        containerColor = WorkerAmber,
                        contentColor = WorkerNavy,
                        testTag = "btn_save_uan"
                    )
                }

                if (isPfSaved) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        color = WorkerSuccessContainer,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "UAN और PF विवरण आपके फोन में सुरक्षित सहेज लिया गया है!",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                            color = WorkerSuccessGreen,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Official EPFO Links Card
                WorkerCard {
                    Text(
                        text = "🏛️ आधिकारिक EPFO सरकारी पोर्टल्स:",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = WorkerNavy
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedButton(
                        onClick = { openWebPortal(pfESIRepository.epfoPassbookPortalUrl) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Default.AccountBalanceWallet, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("EPFO Passbook Portal (बैलेंस चेक करें)", fontWeight = FontWeight.Bold)
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedButton(
                        onClick = { openWebPortal(pfESIRepository.epfoMemberPortalUrl) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Default.Language, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("EPFO Unified Member Portal (ऑनलाइन क्लेम/केवाईसी)")
                    }
                }
            } else {
                // ==================== ESI SECTION ====================
                // ESI Digital Card
                WorkerCard(backgroundColor = Color(0xFF0F3E2E)) { // Forest Teal Card
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("EMPLOYEES' STATE INSURANCE (ESIC)", style = MaterialTheme.typography.labelSmall, color = WorkerAmber)
                        IconButton(onClick = { hideEsi = !hideEsi }) {
                            Icon(
                                imageVector = if (hideEsi) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = "Toggle Visibility",
                                tint = WorkerAmber
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text("ESI Insurance Number (बीमा संख्या):", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.7f))
                    val displayedEsi = if (hideEsi && esiInput.length >= 8) {
                        "${esiInput.take(4)} •••• ${esiInput.takeLast(4)}"
                    } else {
                        esiInput.ifEmpty { "31XXXXXXXXXXXXXXX" }
                    }
                    Text(
                        text = displayedEsi,
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold, letterSpacing = 2.sp),
                        color = Color.White
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text("Worker Name / कर्मचारी:", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.7f))
                    Text(
                        text = profile.fullName,
                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = Color.White.copy(alpha = 0.9f)
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                clipboardManager.setText(AnnotatedString(esiInput))
                                isEsiSaved = true
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = WorkerAmber, contentColor = WorkerNavy),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Copy ESI No.", fontWeight = FontWeight.Bold)
                        }

                        OutlinedButton(
                            onClick = { openWebPortal(pfESIRepository.esicInsuredPersonUrl) },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                            border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(Color.White)),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.OpenInBrowser, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("IP Portal")
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Update ESI Form
                WorkerCard {
                    Text(
                        text = "अपना ESI बीमा नंबर सहेजें:",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = esiInput,
                        onValueChange = { if (it.length <= 17) esiInput = it.filter { char -> char.isDigit() } },
                        label = { Text("ESI Insurance Number (10 या 17 अंक)") },
                        leadingIcon = { Icon(Icons.Default.HealthAndSafety, contentDescription = null) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth().testTag("input_esi_number"),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    BigWorkerButton(
                        text = "Save ESI Details / सुरक्षित सहेजें",
                        icon = Icons.Default.Save,
                        onClick = {
                            coroutineScope.launch {
                                pfESIRepository.saveESIManually(esiInput)
                                profileRepository.updateESIDetails(esiInput)
                                isEsiSaved = true
                            }
                        },
                        containerColor = WorkerAmber,
                        contentColor = WorkerNavy,
                        testTag = "btn_save_esi"
                    )
                }

                if (isEsiSaved) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        color = WorkerSuccessContainer,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "ESI बीमा संख्या आपके फोन में सुरक्षित सहेज लिया गया है!",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                            color = WorkerSuccessGreen,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Official ESIC Links Card
                WorkerCard {
                    Text(
                        text = "🏥 आधिकारिक ESIC सरकारी पोर्टल्स:",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = WorkerNavy
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedButton(
                        onClick = { openWebPortal(pfESIRepository.esicInsuredPersonUrl) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Default.LocalHospital, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("ESIC Insured Person (IP) Portal", fontWeight = FontWeight.Bold)
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedButton(
                        onClick = { openWebPortal(pfESIRepository.esicPortalUrl) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Default.Language, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("ESIC Main Website (डिस्पेंसरी व अस्पताल खोजें)")
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Knowledge & Rules Card
            WorkerCard {
                Text(
                    text = "📖 PF और ESI की जरूरी जानकारी:",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = WorkerNavy
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text("1. **PF (भविष्य निधि):** मूल वेतन का 12% कर्मचारी और 12% कंपनी जमा करती है (3.67% PF + 8.33% EPS पेंशन)।")
                Spacer(modifier = Modifier.height(6.dp))
                Text("2. **ESI (स्वास्थ्य बीमा):** सकल वेतन ₹21,000 या कम होने पर 0.75% कर्मचारी और 3.25% नियोक्ता अंशदान करता है, जिससे कर्मचारी और परिवार का फ्री इलाज होता है।")
                Spacer(modifier = Modifier.height(6.dp))
                Text("3. **पेंशन (EPS):** 10 साल की सेवा पूरी करने के बाद 58 वर्ष की आयु से आजीवन पेंशन का प्रावधान है।")
            }
        }
    }
}

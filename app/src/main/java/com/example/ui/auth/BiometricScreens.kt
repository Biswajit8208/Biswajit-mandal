package com.example.ui.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.FragmentActivity
import com.example.data.local.db.WorkerProfileEntity
import com.example.ui.components.BigWorkerButton
import com.example.ui.components.WorkerCard
import com.example.ui.theme.*
import com.example.util.biometric.BiometricHelper

@Composable
fun BiometricSetupScreen(
    profile: WorkerProfileEntity,
    onSetupDecision: (enableBiometric: Boolean) -> Unit
) {
    val context = LocalContext.current
    val activity = context as? FragmentActivity
    var statusMessage by remember { mutableStateOf<String?>(null) }

    Scaffold { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(96.dp)
                    .clip(CircleShape)
                    .background(WorkerAmberLight),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Fingerprint,
                    contentDescription = null,
                    tint = WorkerAmberDark,
                    modifier = Modifier.size(56.dp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Secure Your WORKER SINU",
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "अगली बार ऐप खोलते ही Fingerprint / Face से तुरंत और सुरक्षित लॉगिन करें।",
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(24.dp))

            WorkerCard(
                backgroundColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Shield,
                        contentDescription = null,
                        tint = WorkerSuccessGreen,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "100% On-Device Android Security",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = "आपका बायोमेट्रिक डेटा सुरक्षित रहता है और ऐप सर्वर पर कभी नहीं भेजा जाता।",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            if (statusMessage != null) {
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = statusMessage ?: "",
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                    color = WorkerSafetyOrange,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            BigWorkerButton(
                text = "Enable Biometric Login / चालू करें",
                icon = Icons.Default.Fingerprint,
                onClick = {
                    if (activity != null) {
                        BiometricHelper.showBiometricPrompt(
                            activity = activity,
                            title = "WORKER SINU Biometric Setup",
                            subtitle = "Touch sensor or verify screen lock",
                            description = "Fingerprint / Face ID se secure karein",
                            onSuccess = {
                                onSetupDecision(true)
                            },
                            onError = { code, err ->
                                statusMessage = "Biometric setup skipped: $err"
                                onSetupDecision(false)
                            },
                            onFailed = {
                                statusMessage = "Verification failed. Try again or skip."
                            }
                        )
                    } else {
                        onSetupDecision(true)
                    }
                },
                containerColor = WorkerAmber,
                contentColor = WorkerNavy,
                testTag = "enable_biometric_button"
            )

            Spacer(modifier = Modifier.height(14.dp))

            OutlinedButton(
                onClick = { onSetupDecision(false) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("skip_biometric_button"),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(
                    text = "Not Now / अभी नहीं",
                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 15.sp)
                )
            }
        }
    }
}

@Composable
fun BiometricLockScreen(
    profile: WorkerProfileEntity,
    onAuthenticated: () -> Unit
) {
    val context = LocalContext.current
    val activity = context as? FragmentActivity
    var authError by remember { mutableStateOf<String?>(null) }

    fun triggerPrompt() {
        if (activity != null) {
            BiometricHelper.showBiometricPrompt(
                activity = activity,
                title = "WORKER SINU Login",
                subtitle = "Namaste ${profile.fullName}",
                description = "Fingerprint ya Device PIN se unlock karein",
                onSuccess = {
                    authError = null
                    onAuthenticated()
                },
                onError = { code, err ->
                    authError = err.toString()
                },
                onFailed = {
                    authError = "Verification match nahi hua. Kripya punah prayas karein."
                }
            )
        } else {
            onAuthenticated()
        }
    }

    LaunchedEffect(Unit) {
        triggerPrompt()
    }

    Scaffold { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .clip(CircleShape)
                    .background(WorkerAmberLight),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = null,
                    tint = WorkerAmberDark,
                    modifier = Modifier.size(52.dp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "WORKER SINU Locked",
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Welcome back, ${profile.fullName} bhai!",
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center,
                color = WorkerAmberDark
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "App ko unlock karne ke liye fingerprint sensor touch karein ya device PIN enter karein.",
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (authError != null) {
                Spacer(modifier = Modifier.height(16.dp))
                Surface(
                    color = WorkerDangerContainer,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = authError ?: "",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                        color = WorkerDangerRed,
                        modifier = Modifier.padding(12.dp),
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            BigWorkerButton(
                text = "Unlock with Biometric / Device Lock",
                icon = Icons.Default.Fingerprint,
                onClick = { triggerPrompt() },
                containerColor = WorkerAmber,
                contentColor = WorkerNavy,
                testTag = "retry_biometric_unlock_button"
            )
        }
    }
}

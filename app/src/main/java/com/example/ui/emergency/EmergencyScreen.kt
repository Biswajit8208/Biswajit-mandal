package com.example.ui.emergency

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.*
import com.example.ui.theme.*

@Composable
fun EmergencyScreen(
    onBackClick: () -> Unit
) {
    val context = LocalContext.current

    val helplines = listOf(
        Triple("Ambulance / एंबुलेंस", "108", "राष्ट्रीय आपातकालीन एंबुलेंस सेवा"),
        Triple("Police / पुलिस", "112", "अखिल भारतीय आपातकालीन नंबर (All-India SOS)"),
        Triple("Fire Brigade / दमकल", "101", "आग और दुर्घटना आपातकालीन सेवा"),
        Triple("Labour Helpline / लेबर हेल्पलाइन", "14434", "श्रम एवं रोजगार मंत्रालय हेल्पलाइन"),
        Triple("ESIC Medical Helpline", "1800112526", "कर्मचारी राज्य बीमा निगम चिकित्सा सेवा"),
        Triple("Women Helpline / महिला सहायता", "1091", "24x7 महिला सुरक्षा हेल्पलाइन")
    )

    fun makeCall(phoneNumber: String) {
        val intent = Intent(Intent.ACTION_DIAL).apply {
            data = Uri.parse("tel:$phoneNumber")
        }
        context.startActivity(intent)
    }

    // STRICTLY NO ADS ON EMERGENCY SCREEN
    Scaffold(
        topBar = {
            WorkerTopAppBar(
                title = "आपातकालीन मदद (24x7 SOS)",
                subtitle = "हेल्पलाइन नंबर और तुरंत सहायता",
                onBackClick = onBackClick
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // High Priority SOS Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp)),
                colors = CardDefaults.cardColors(containerColor = WorkerDangerRed),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.Sos,
                        contentDescription = "SOS",
                        tint = Color.White,
                        modifier = Modifier.size(54.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "EMERGENCY DIAL 112",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "पुलिस, एंबुलेंस या दमकल के लिए तुरंत 112 डायल करें।",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Button(
                        onClick = { makeCall("112") },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = WorkerDangerRed),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("btn_sos_call_112")
                    ) {
                        Icon(Icons.Default.Phone, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("DIAL 112 IMMEDIATELY", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = "सभी आपातकालीन हेल्पलाइन (Direct Call):",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Helplines List
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                helplines.forEach { (name, number, desc) ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { makeCall(number) }
                            .testTag("helpline_$number"),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = CardDefaults.outlinedCardBorder(),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .background(WorkerDangerContainer, RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PhoneInTalk,
                                    contentDescription = null,
                                    tint = WorkerDangerRed,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = name,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = desc,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = WorkerAmber
                            ) {
                                Text(
                                    text = number,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = WorkerNavy,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Factory First-Aid & Safety Guide
            WorkerCard {
                Text(
                    text = "🛡️ प्राथमिक उपचार (First Aid) नियम:",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = WorkerNavy
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text("• **बिजली का झटका (Electric Shock):** कभी भी पीड़ित को सीधे न छुएं। मेन स्विच बंद करें या लकड़ी/रबर से अलग करें।")
                Spacer(modifier = Modifier.height(4.dp))
                Text("• **जलना (Burns):** जले हुए हिस्से पर 10-15 मिनट तक ठंडा पानी डालें। कोई तेल या राख न लगाएं।")
                Spacer(modifier = Modifier.height(4.dp))
                Text("• **गंभीर चोट/रक्तस्राव:** घाव पर साफ कपड़ा कसकर दबाएं और तुरंत एंबुलेंस (108) को फोन करें।")
            }
        }
    }
}

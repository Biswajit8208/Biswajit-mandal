package com.example.ui.ai

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.example.data.local.db.AIConversationEntity
import com.example.data.local.db.WorkerProfileEntity
import com.example.data.remote.gemini.WorkerSaathiRepository
import com.example.ui.components.WorkerTopAppBar
import com.example.ui.theme.*
import kotlinx.coroutines.launch

@Composable
fun WorkerSaathiScreen(
    aiRepository: WorkerSaathiRepository,
    profile: WorkerProfileEntity,
    onBackClick: () -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    val messages by aiRepository.chatMessages.collectAsState(initial = emptyList())
    val listState = rememberLazyListState()

    var inputPrompt by remember { mutableStateOf("") }
    var isThinking by remember { mutableStateOf(false) }

    val suggestedQuestions = listOf(
        "Mera OT ka paisa kitna hona chahiye?",
        "Supervisor ko leave ka message likho",
        "QA Inspector banne ke liye kya seekhna hai?",
        "Resume bana do",
        "PF ka paisa kaise check karein?",
        "Safety shoes aur PPE ke niyam"
    )

    fun sendUserMessage(promptText: String) {
        if (promptText.trim().isEmpty() || isThinking) return
        val currentPrompt = promptText.trim()
        inputPrompt = ""
        isThinking = true

        coroutineScope.launch {
            aiRepository.saveUserMessage(currentPrompt)
            val reply = aiRepository.askWorkerSaathi(
                userPrompt = currentPrompt,
                workerName = profile.fullName,
                lang = profile.preferredLanguage
            )
            aiRepository.saveAssistantMessage(reply)
            isThinking = false
            if (messages.isNotEmpty()) {
                listState.animateScrollToItem(messages.size)
            }
        }
    }

    Scaffold(
        topBar = {
            WorkerTopAppBar(
                title = "Worker Saathi AI",
                subtitle = "हर सवाल का सीधा और आसान जवाब",
                onBackClick = onBackClick
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Legal / Educational Disclaimer Banner
            Surface(
                color = WorkerAmberContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = WorkerAmberDark,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "यह सहायता सामान्य जानकारी हेतु है। आधिकारिक नियमों के लिए अपनी HR या EPFO से जांचें।",
                        style = MaterialTheme.typography.labelSmall,
                        color = WorkerNavy
                    )
                }
            }

            // Chat Messages List
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (messages.isEmpty()) {
                    item {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 16.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(54.dp)
                                        .background(WorkerAmber, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.SmartToy,
                                        contentDescription = null,
                                        tint = WorkerNavy,
                                        modifier = Modifier.size(32.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = "नमस्ते ${profile.fullName} भाई! मैं आपका डिजिटल साथी हूँ।",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = WorkerNavy
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "मुझसे ओवरटाइम का हिसाब, छुट्टी का मैसेज, सैलरी स्लिप समझना या इंटरव्यू की तैयारी के बारे में पूछें।",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                items(messages, key = { it.id }) { msg ->
                    ChatBubble(msg)
                }

                if (isThinking) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Start
                        ) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = WorkerAmberDark)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Worker Saathi सोच रहा है...", style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                }
            }

            // Quick Questions Carousel
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(suggestedQuestions) { question ->
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(WorkerAmber)),
                        modifier = Modifier.clickable { sendUserMessage(question) }
                    ) {
                        Text(
                            text = question,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = WorkerNavy,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            // Input Bar
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 8.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = inputPrompt,
                        onValueChange = { inputPrompt = it },
                        placeholder = { Text("अपना सवाल यहाँ लिखें (उदा. OT हिसाब)...") },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("ai_prompt_input"),
                        shape = RoundedCornerShape(24.dp),
                        maxLines = 3
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(
                        onClick = { sendUserMessage(inputPrompt) },
                        colors = IconButtonDefaults.iconButtonColors(
                            containerColor = WorkerAmber,
                            contentColor = WorkerNavy
                        ),
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("btn_send_ai_prompt")
                    ) {
                        Icon(Icons.Default.Send, contentDescription = "Send")
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatBubble(msg: AIConversationEntity) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (msg.isUser) Arrangement.End else Arrangement.Start
    ) {
        Surface(
            shape = RoundedCornerShape(
                topStart = 16.dp,
                topEnd = 16.dp,
                bottomStart = if (msg.isUser) 16.dp else 4.dp,
                bottomEnd = if (msg.isUser) 4.dp else 16.dp
            ),
            color = if (msg.isUser) WorkerAmber else WorkerNavy,
            modifier = Modifier.widthIn(max = 300.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = msg.text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (msg.isUser) WorkerNavy else Color.White
                )
            }
        }
    }
}

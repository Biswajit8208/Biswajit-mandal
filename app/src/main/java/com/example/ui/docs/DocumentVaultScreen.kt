package com.example.ui.docs

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import com.example.data.local.db.DocumentEntity
import com.example.data.repository.DocumentRepository
import com.example.ui.components.*
import com.example.ui.theme.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DocumentVaultScreen(
    documentRepository: DocumentRepository,
    onBackClick: () -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    val allDocs by documentRepository.allDocuments.collectAsState(initial = emptyList())

    var selectedCategory by remember { mutableStateOf("All") }
    var showAddDialog by remember { mutableStateOf(false) }
    var viewingDoc by remember { mutableStateOf<DocumentEntity?>(null) }

    val categories = listOf("All", "Aadhaar Card", "PAN Card", "Driving License", "Salary Slip", "Employee ID", "Certificate")

    val filteredDocs = allDocs.filter { doc ->
        selectedCategory == "All" || doc.category.equals(selectedCategory, ignoreCase = true)
    }

    Scaffold(
        topBar = {
            WorkerTopAppBar(
                title = "दस्तावेज़ वॉल्ट (Docs)",
                subtitle = "आपके जरूरी कागजात का सुरक्षित लॉकर",
                onBackClick = onBackClick
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = WorkerAmber,
                contentColor = WorkerNavy,
                modifier = Modifier.testTag("btn_add_document")
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Document")
            }
        },
        bottomBar = {
            AdMobBanner()
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            // Security badge
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = WorkerSuccessContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Security, contentDescription = null, tint = WorkerSuccessGreen, modifier = Modifier.size(24.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "100% On-Device Safe • आपके दस्तावेज़ केवल आपके फोन में सुरक्षित रहते हैं।",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                        color = WorkerSuccessGreen
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Category Filter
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

            Spacer(modifier = Modifier.height(12.dp))

            if (filteredDocs.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.FolderOpen,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "इस श्रेणी में कोई दस्तावेज़ नहीं है",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = "नीचे '+' बटन दबाकर आधार, पैन या सैलरी स्लिप जोड़ें।",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filteredDocs, key = { it.id }) { doc ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { viewingDoc = doc },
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
                                        .size(44.dp)
                                        .background(WorkerAmberLight, RoundedCornerShape(10.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = when {
                                            doc.category.contains("Aadhaar") -> Icons.Default.Badge
                                            doc.category.contains("PAN") -> Icons.Default.CreditCard
                                            doc.category.contains("License") -> Icons.Default.DriveEta
                                            doc.category.contains("Salary") -> Icons.Default.Receipt
                                            else -> Icons.Default.Description
                                        },
                                        contentDescription = null,
                                        tint = WorkerAmberDark,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = doc.title,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "${doc.category} • ${doc.createdAt}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        coroutineScope.launch {
                                            documentRepository.deleteDocument(doc.id)
                                        }
                                    }
                                ) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = WorkerDangerRed)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Add Document Dialog
    if (showAddDialog) {
        var docTitle by remember { mutableStateOf("") }
        var docCategory by remember { mutableStateOf("Aadhaar Card") }
        var docNotes by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("दस्तावेज़ सुरक्षित करें (Add Doc)", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    OutlinedTextField(
                        value = docTitle,
                        onValueChange = { docTitle = it },
                        label = { Text("दस्तावेज़ का नाम (Title) *") },
                        placeholder = { Text("उदा. Mera Aadhaar Card / Driving License") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    var expandedCat by remember { mutableStateOf(false) }
                    ExposedDropdownMenuBox(
                        expanded = expandedCat,
                        onExpandedChange = { expandedCat = !expandedCat }
                    ) {
                        OutlinedTextField(
                            value = docCategory,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Category / श्रेणी") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedCat) },
                            modifier = Modifier.menuAnchor().fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp)
                        )
                        ExposedDropdownMenu(
                            expanded = expandedCat,
                            onDismissRequest = { expandedCat = false }
                        ) {
                            categories.filter { it != "All" }.forEach { cat ->
                                DropdownMenuItem(
                                    text = { Text(cat) },
                                    onClick = {
                                        docCategory = cat
                                        expandedCat = false
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = docNotes,
                        onValueChange = { docNotes = it },
                        label = { Text("Document / ID Number (Optional)") },
                        placeholder = { Text("उदा. XXXX-XXXX-1234") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (docTitle.isNotBlank()) {
                            coroutineScope.launch {
                                documentRepository.addDocument(
                                    DocumentEntity(
                                        title = docTitle.trim(),
                                        category = docCategory,
                                        localUri = "content://worker_vault/doc_${System.currentTimeMillis()}",
                                        notes = docNotes.trim(),
                                        createdAt = System.currentTimeMillis()
                                    )
                                )
                                showAddDialog = false
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = WorkerAmber, contentColor = WorkerNavy)
                ) {
                    Text("Save to Locker", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("Cancel") }
            }
        )
    }

    // View Document Dialog
    viewingDoc?.let { doc ->
        AlertDialog(
            onDismissRequest = { viewingDoc = null },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = WorkerSuccessGreen)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(doc.title, fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column {
                    Text("Category: ${doc.category}")
                    if (doc.notes.isNotBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Details / ID: ${doc.notes}", fontWeight = FontWeight.SemiBold)
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                        color = WorkerAmberContainer,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("🔒 Encrypted On-Device Storage", fontWeight = FontWeight.Bold, color = WorkerNavy)
                            Text("यह दस्तावेज़ सुरक्षित रूप से आपके डिवाइस के प्राइवेट स्टोरेज में सुरक्षित है।", style = MaterialTheme.typography.bodySmall, color = WorkerTextSecondary)
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { viewingDoc = null },
                    colors = ButtonDefaults.buttonColors(containerColor = WorkerAmber, contentColor = WorkerNavy)
                ) {
                    Text("Close")
                }
            }
        )
    }
}

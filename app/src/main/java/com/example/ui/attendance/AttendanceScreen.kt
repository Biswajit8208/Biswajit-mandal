package com.example.ui.attendance

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.db.AttendanceRecordEntity
import com.example.data.model.AttendanceStatus
import com.example.data.repository.AttendanceRepository
import com.example.ui.components.*
import com.example.ui.theme.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun AttendanceScreen(
    attendanceRepository: AttendanceRepository,
    onBackClick: () -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    val allAttendance by attendanceRepository.getAllAttendance().collectAsState(initial = emptyList())

    val calendar = remember { Calendar.getInstance() }
    val currentMonthYearStr = remember { SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(Date()) }
    val currentMonthPrefix = remember { SimpleDateFormat("yyyy-MM", Locale.getDefault()).format(Date()) }

    var selectedDateStr by remember { mutableStateOf(SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())) }
    var selectedOtHours by remember { mutableDoubleStateOf(0.0) }
    var showEditDialog by remember { mutableStateOf(false) }

    val daysInMonth = remember { calendar.getActualMaximum(Calendar.DAY_OF_MONTH) }
    val monthRecords = allAttendance.filter { it.dateStr.startsWith(currentMonthPrefix) }

    val presentDays = monthRecords.count { it.status == AttendanceStatus.PRESENT.code }
    val absentDays = monthRecords.count { it.status == AttendanceStatus.ABSENT.code }
    val halfDays = monthRecords.count { it.status == AttendanceStatus.HALF_DAY.code }
    val leaveDays = monthRecords.count { it.status == AttendanceStatus.LEAVE.code }
    val holidayDays = monthRecords.count { it.status == AttendanceStatus.HOLIDAY.code }
    val weeklyOffDays = monthRecords.count { it.status == AttendanceStatus.WEEKLY_OFF.code }
    val totalOtHours = monthRecords.sumOf { it.otHours }

    val effectivePayableDays = presentDays + (halfDays * 0.5) + holidayDays + weeklyOffDays

    Scaffold(
        topBar = {
            WorkerTopAppBar(
                title = "हाजिरी (Attendance खता)",
                subtitle = "$currentMonthYearStr • 100% ऑफलाइन",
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
            // Quick Mark Today Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp)),
                colors = CardDefaults.cardColors(containerColor = WorkerNavy),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "आज की हाजिरी दर्ज करें:",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                        Text(
                            text = selectedDateStr,
                            style = MaterialTheme.typography.labelSmall,
                            color = WorkerAmber
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Status Chips Grid
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                coroutineScope.launch {
                                    attendanceRepository.markAttendance(
                                        AttendanceRecordEntity(
                                            dateStr = selectedDateStr,
                                            status = AttendanceStatus.PRESENT.code,
                                            otHours = selectedOtHours
                                        )
                                    )
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = WorkerSuccessGreen, contentColor = Color.White),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f).testTag("btn_mark_present")
                        ) {
                            Text("Present (P)", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }

                        Button(
                            onClick = {
                                coroutineScope.launch {
                                    attendanceRepository.markAttendance(
                                        AttendanceRecordEntity(
                                            dateStr = selectedDateStr,
                                            status = AttendanceStatus.HALF_DAY.code,
                                            otHours = selectedOtHours
                                        )
                                    )
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = WorkerAmber, contentColor = WorkerNavy),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f).testTag("btn_mark_half_day")
                        ) {
                            Text("Half Day (HD)", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                coroutineScope.launch {
                                    attendanceRepository.markAttendance(
                                        AttendanceRecordEntity(
                                            dateStr = selectedDateStr,
                                            status = AttendanceStatus.ABSENT.code,
                                            otHours = 0.0
                                        )
                                    )
                                }
                            },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = WorkerDangerRed),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f).testTag("btn_mark_absent")
                        ) {
                            Text("Absent (A)", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }

                        OutlinedButton(
                            onClick = {
                                coroutineScope.launch {
                                    attendanceRepository.markAttendance(
                                        AttendanceRecordEntity(
                                            dateStr = selectedDateStr,
                                            status = AttendanceStatus.LEAVE.code,
                                            otHours = 0.0
                                        )
                                    )
                                }
                            },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF8B5CF6)),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f).testTag("btn_mark_leave")
                        ) {
                            Text("Leave (L)", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // OT Hours Stepper
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "आज का OT (Overtime):",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { if (selectedOtHours >= 1.0) selectedOtHours -= 1.0 },
                                colors = IconButtonDefaults.iconButtonColors(contentColor = Color.White)
                            ) {
                                Icon(Icons.Default.RemoveCircleOutline, contentDescription = "Decrease OT")
                            }
                            Text(
                                text = "${selectedOtHours.toInt()} घंटे",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = WorkerAmber
                            )
                            IconButton(
                                onClick = { selectedOtHours += 1.0 },
                                colors = IconButtonDefaults.iconButtonColors(contentColor = Color.White)
                            ) {
                                Icon(Icons.Default.AddCircleOutline, contentDescription = "Increase OT")
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Monthly Summary Card
            WorkerCard {
                Text(
                    text = "$currentMonthYearStr का हिसाब",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    SummaryBadge("Present (उपस्थित)", "$presentDays दिन", WorkerSuccessGreen)
                    SummaryBadge("Half Day", "$halfDays दिन", WorkerAmberDark)
                    SummaryBadge("Absent", "$absentDays दिन", WorkerDangerRed)
                    SummaryBadge("Leave (छुट्टी)", "$leaveDays दिन", Color(0xFF8B5CF6))
                }

                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider()
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("कुल वेतन दिवस (Payable Days)", style = MaterialTheme.typography.labelSmall, color = WorkerTextSecondary)
                        Text("$effectivePayableDays दिन", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = WorkerNavy)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("कुल Overtime (OT)", style = MaterialTheme.typography.labelSmall, color = WorkerTextSecondary)
                        Text("${totalOtHours.toInt()} घंटे", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = WorkerSafetyOrange)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Monthly Calendar Grid
            WorkerCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "मासिक कैलेंडर (Calendar):",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = "तारीख पर टैप करके बदलें",
                        style = MaterialTheme.typography.labelSmall,
                        color = WorkerTextSecondary
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Days grid (1 to 31)
                LazyVerticalGrid(
                    columns = GridCells.Fixed(7),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(260.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    items(daysInMonth) { index ->
                        val dayNumber = index + 1
                        val dateFormatted = String.format(Locale.getDefault(), "%s-%02d", currentMonthPrefix, dayNumber)
                        val record = monthRecords.find { it.dateStr == dateFormatted }
                        val isSelected = selectedDateStr == dateFormatted

                        val statusColor = when (record?.status) {
                            "PRESENT" -> WorkerSuccessGreen
                            "ABSENT" -> WorkerDangerRed
                            "HALF_DAY" -> WorkerAmber
                            "LEAVE" -> Color(0xFF8B5CF6)
                            "WEEKLY_OFF" -> Color(0xFF64748B)
                            "HOLIDAY" -> WorkerInfoBlue
                            else -> MaterialTheme.colorScheme.surfaceVariant
                        }

                        Box(
                            modifier = Modifier
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    if (isSelected) WorkerAmberLight else statusColor.copy(alpha = 0.15f)
                                )
                                .clickable {
                                    selectedDateStr = dateFormatted
                                    selectedOtHours = record?.otHours ?: 0.0
                                    showEditDialog = true
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "$dayNumber",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = if (record != null) statusColor else MaterialTheme.colorScheme.onSurface
                                )
                                if (record != null) {
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(statusColor)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Edit Date Status Dialog
    if (showEditDialog) {
        var tempStatus by remember { mutableStateOf("PRESENT") }
        var tempOt by remember { mutableDoubleStateOf(selectedOtHours) }

        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            title = { Text("Update: $selectedDateStr", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text("Select Status for this date:")
                    Spacer(modifier = Modifier.height(10.dp))
                    listOf(
                        AttendanceStatus.PRESENT,
                        AttendanceStatus.HALF_DAY,
                        AttendanceStatus.ABSENT,
                        AttendanceStatus.LEAVE,
                        AttendanceStatus.WEEKLY_OFF,
                        AttendanceStatus.HOLIDAY
                    ).forEach { item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { tempStatus = item.code }
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = tempStatus == item.code,
                                onClick = { tempStatus = item.code }
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(item.labelHi, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("OT Hours:")
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { if (tempOt >= 1.0) tempOt -= 1.0 }) {
                                Icon(Icons.Default.Remove, contentDescription = null)
                            }
                            Text("${tempOt.toInt()} hrs", fontWeight = FontWeight.Bold)
                            IconButton(onClick = { tempOt += 1.0 }) {
                                Icon(Icons.Default.Add, contentDescription = null)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        coroutineScope.launch {
                            attendanceRepository.markAttendance(
                                AttendanceRecordEntity(
                                    dateStr = selectedDateStr,
                                    status = tempStatus,
                                    otHours = tempOt
                                )
                            )
                            showEditDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = WorkerAmber, contentColor = WorkerNavy)
                ) {
                    Text("Save Record")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun SummaryBadge(title: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = value, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = color)
        Text(text = title, style = MaterialTheme.typography.labelSmall, color = WorkerTextSecondary)
    }
}

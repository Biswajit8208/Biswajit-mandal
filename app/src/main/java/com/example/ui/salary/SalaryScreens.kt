package com.example.ui.salary

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.db.SalaryRecordEntity
import com.example.data.local.db.SavedCalculationEntity
import com.example.data.local.db.WorkerProfileEntity
import com.example.data.model.SalaryCalculationResult
import com.example.data.repository.SalaryRepository
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.util.pdf.SalaryPdfGenerator
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun OTCalculatorScreen(
    salaryRepository: SalaryRepository,
    profile: WorkerProfileEntity,
    onBackClick: () -> Unit
) {
    OvertimeCalculatorScreen(
        salaryRepository = salaryRepository,
        profile = profile,
        onBackClick = onBackClick
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SalaryCalculatorScreen(
    salaryRepository: SalaryRepository,
    profile: WorkerProfileEntity,
    onBackClick: () -> Unit,
    onViewRecordsClick: () -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    var companyName by remember { mutableStateOf(profile.companyName.ifBlank { "SCS Industrial Mfg." }) }
    var employeeId by remember { mutableStateOf(profile.employeeId.ifBlank { "" }) }
    var monthlySalaryStr by remember { mutableStateOf("18000") }
    var basicSalaryStr by remember { mutableStateOf("9000") }
    var workingDaysStr by remember { mutableStateOf("26") }
    var hoursPerDayStr by remember { mutableStateOf("8") }
    var presentDaysStr by remember { mutableStateOf("26") }
    var otHoursStr by remember { mutableStateOf("24") }
    var otMultiplierStr by remember { mutableStateOf("2.0") } // 1.0x, 1.5x, 2.0x
    var bonusStr by remember { mutableStateOf("0") }
    var hasPF by remember { mutableStateOf(true) }
    var hasESI by remember { mutableStateOf(true) }
    var otherDeductionsStr by remember { mutableStateOf("0") }
    var notesStr by remember { mutableStateOf("") }

    var calculationResult by remember { mutableStateOf<SalaryCalculationResult?>(null) }
    var showSaveRecordDialog by remember { mutableStateOf(false) }
    var saveSuccessMessage by remember { mutableStateOf<String?>(null) }

    fun performCalculation() {
        val monthlySalary = monthlySalaryStr.toDoubleOrNull() ?: 0.0
        val basicSalary = basicSalaryStr.toDoubleOrNull() ?: (monthlySalary * 0.5)
        val workingDays = workingDaysStr.toIntOrNull() ?: 26
        val hoursPerDay = hoursPerDayStr.toDoubleOrNull() ?: 8.0
        val presentDays = presentDaysStr.toIntOrNull() ?: 26
        val otHours = otHoursStr.toDoubleOrNull() ?: 0.0
        val otMultiplier = otMultiplierStr.toDoubleOrNull() ?: 2.0
        val bonus = bonusStr.toDoubleOrNull() ?: 0.0
        val otherDeductions = otherDeductionsStr.toDoubleOrNull() ?: 0.0

        calculationResult = salaryRepository.calculateSalary(
            monthlySalary = monthlySalary,
            basicSalaryInput = basicSalary,
            workingDaysInMonth = workingDays,
            normalHoursPerDay = hoursPerDay,
            presentDays = presentDays,
            otHours = otHours,
            otMultiplier = otMultiplier,
            bonus = bonus,
            hasPF = hasPF,
            hasESI = hasESI,
            otherDeductions = otherDeductions,
            companyName = companyName
        )
    }

    LaunchedEffect(Unit) {
        performCalculation()
    }

    Scaffold(
        topBar = {
            WorkerTopAppBar(
                title = "सैलरी कैलकुलेटर",
                subtitle = "सैलरी, OT, PF (12%) और ESI का सही हिसाब",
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
            // View Saved Records Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                OutlinedButton(
                    onClick = onViewRecordsClick,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.testTag("btn_view_salary_records")
                ) {
                    Icon(Icons.Default.ReceiptLong, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Saved Salary Slips")
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Inputs Card
            WorkerCard {
                Text(
                    text = "कंपनी व वेतन विवरण (Salary Details):",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(12.dp))

                // Company Name Field
                OutlinedTextField(
                    value = companyName,
                    onValueChange = { companyName = it },
                    label = { Text("Company / Employer Name (कंपनी का नाम)") },
                    leadingIcon = { Icon(Icons.Default.Business, contentDescription = null) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("salary_input_company"),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = monthlySalaryStr,
                    onValueChange = {
                        monthlySalaryStr = it
                        val wage = it.toDoubleOrNull() ?: 0.0
                        basicSalaryStr = (wage * 0.50).toInt().toString()
                    },
                    label = { Text("Monthly Fix Salary / वेतन (₹)") },
                    leadingIcon = { Text("₹ ", fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 12.dp)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("salary_input_monthly_wage"),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = basicSalaryStr,
                    onValueChange = { basicSalaryStr = it },
                    label = { Text("Basic Salary / मूल वेतन (PF 12% इसी पर कटता है)") },
                    leadingIcon = { Text("₹ ", fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 12.dp)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Working & Present Days
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = workingDaysStr,
                        onValueChange = { workingDaysStr = it },
                        label = { Text("Total Days") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = presentDaysStr,
                        onValueChange = { presentDaysStr = it },
                        label = { Text("Present Days") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("salary_input_present_days"),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Overtime Inputs
                OutlinedTextField(
                    value = otHoursStr,
                    onValueChange = { otHoursStr = it },
                    label = { Text("Total Overtime (OT) Hours") },
                    leadingIcon = { Icon(Icons.Default.Timelapse, contentDescription = null) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("salary_input_ot_hours"),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(10.dp))

                // OT Multiplier Selection (1.0x, 1.5x, 2.0x)
                Text("OT Rate Type:", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("1.0" to "1.0x Single OT", "1.5" to "1.5x OT", "2.0" to "2.0x Double OT").forEach { (mult, label) ->
                        val isSelected = otMultiplierStr == mult
                        FilterChip(
                            selected = isSelected,
                            onClick = { otMultiplierStr = mult },
                            label = { Text(label, fontSize = 12.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = WorkerAmber,
                                selectedLabelColor = WorkerNavy
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Deductions Switches
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("PF Deduction (12% of Basic):", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = hasPF, onCheckedChange = { hasPF = it })
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("ESI Deduction (0.75% of Gross):", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = hasESI, onCheckedChange = { hasESI = it })
                }

                Spacer(modifier = Modifier.height(6.dp))

                OutlinedTextField(
                    value = otherDeductionsStr,
                    onValueChange = { otherDeductionsStr = it },
                    label = { Text("Other / Advance Deductions (₹)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(14.dp))

                BigWorkerButton(
                    text = "Calculate / सही हिसाब लगाएं",
                    icon = Icons.Default.Calculate,
                    onClick = { performCalculation() },
                    containerColor = WorkerAmber,
                    contentColor = WorkerNavy,
                    testTag = "btn_calculate_salary"
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Result Display Card
            calculationResult?.let { res ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp)),
                    colors = CardDefaults.cardColors(containerColor = WorkerNavy),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "NET TAKE-HOME SALARY",
                                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
                                color = WorkerAmber
                            )
                            if (companyName.isNotBlank()) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = Color.White.copy(alpha = 0.15f)
                                ) {
                                    Text(
                                        text = companyName,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }

                        Text(
                            text = "₹ ${String.format(Locale.ENGLISH, "%,.2f", res.netTakeHomeSalary)}",
                            style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                        Text(
                            text = "खाते में आने वाला शुद्ध वेतन",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.8f)
                        )

                        Spacer(modifier = Modifier.height(14.dp))
                        HorizontalDivider(color = Color.White.copy(alpha = 0.15f))
                        Spacer(modifier = Modifier.height(12.dp))

                        // Breakdown rows
                        CalculationRow("Gross Salary (कुल कमाई):", "₹ ${String.format(Locale.ENGLISH, "%,.2f", res.grossSalary)}")
                        CalculationRow("Overtime OT Earning (${res.otHours} hrs @ ${res.otMultiplier}x):", "+ ₹ ${String.format(Locale.ENGLISH, "%,.2f", res.otAmount)}")
                        CalculationRow("PF Deduction (12%):", "- ₹ ${String.format(Locale.ENGLISH, "%,.2f", res.pfDeduction)}")
                        CalculationRow("ESI Deduction (0.75%):", "- ₹ ${String.format(Locale.ENGLISH, "%,.2f", res.esiDeduction)}")
                        CalculationRow("Other Deductions:", "- ₹ ${String.format(Locale.ENGLISH, "%,.2f", res.otherDeductions)}")
                        CalculationRow("Total Deductions (कुल कटौती):", "- ₹ ${String.format(Locale.ENGLISH, "%,.2f", res.totalDeductions)}", highlight = true)

                        Spacer(modifier = Modifier.height(16.dp))

                        // Action Buttons
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { showSaveRecordDialog = true },
                                colors = ButtonDefaults.buttonColors(containerColor = WorkerAmber, contentColor = WorkerNavy),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f).testTag("btn_save_salary_record")
                            ) {
                                Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Save Record", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }

                            Button(
                                onClick = {
                                    val currentMonth = SimpleDateFormat("MMMM", Locale.getDefault()).format(Date())
                                    val currentYear = Calendar.getInstance().get(Calendar.YEAR)
                                    val tempRecord = SalaryRecordEntity(
                                        companyName = companyName,
                                        employeeId = employeeId,
                                        monthYear = "$currentMonth $currentYear",
                                        salaryMonth = currentMonth,
                                        salaryYear = currentYear,
                                        monthlyWage = res.monthlySalary,
                                        basicSalary = res.basicSalary,
                                        workingDays = res.workingDays,
                                        presentDays = presentDaysStr.toIntOrNull() ?: 26,
                                        otHours = res.otHours,
                                        otRate = res.otHourlyRate,
                                        otMultiplier = res.otMultiplier,
                                        otAmount = res.otAmount,
                                        bonus = res.bonus,
                                        pfDeduction = res.pfDeduction,
                                        esiDeduction = res.esiDeduction,
                                        otherDeductions = res.otherDeductions,
                                        grossSalary = res.grossSalary,
                                        netTakeHome = res.netTakeHomeSalary,
                                        notes = notesStr
                                    )
                                    val pdfFile = SalaryPdfGenerator.generateSalaryPdf(context, profile, tempRecord)
                                    if (pdfFile != null) {
                                        SalaryPdfGenerator.viewPdf(context, pdfFile)
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.2f), contentColor = Color.White),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f).testTag("btn_generate_pdf_slip")
                            ) {
                                Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("PDF Slip", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }
                        }
                    }
                }
            }

            if (saveSuccessMessage != null) {
                Spacer(modifier = Modifier.height(12.dp))
                Surface(
                    color = WorkerSuccessContainer,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = saveSuccessMessage ?: "",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                        color = WorkerSuccessGreen,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }
    }

    // Save Record Dialog
    if (showSaveRecordDialog && calculationResult != null) {
        val res = calculationResult!!
        val months = listOf("January", "February", "March", "April", "May", "June", "July", "August", "September", "October", "November", "December")
        val currentYear = Calendar.getInstance().get(Calendar.YEAR)
        var selectedMonth by remember { mutableStateOf(SimpleDateFormat("MMMM", Locale.getDefault()).format(Date())) }
        var selectedYear by remember { mutableStateOf(currentYear) }
        var recordNotes by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showSaveRecordDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.BookmarkAdd, contentDescription = null, tint = WorkerAmberDark)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("सैलरी स्लिप सहेजें", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                }
            },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    Text("यह सैलरी रिकॉर्ड आपकी कंपनी के नाम के साथ सुरक्षित रहेगा:", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = companyName,
                        onValueChange = { companyName = it },
                        label = { Text("Company Name") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        var expandedMonth by remember { mutableStateOf(false) }
                        ExposedDropdownMenuBox(
                            expanded = expandedMonth,
                            onExpandedChange = { expandedMonth = !expandedMonth },
                            modifier = Modifier.weight(1f)
                        ) {
                            OutlinedTextField(
                                value = selectedMonth,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Month") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedMonth) },
                                modifier = Modifier.menuAnchor().fillMaxWidth()
                            )
                            ExposedDropdownMenu(
                                expanded = expandedMonth,
                                onDismissRequest = { expandedMonth = false }
                            ) {
                                months.forEach { m ->
                                    DropdownMenuItem(text = { Text(m) }, onClick = { selectedMonth = m; expandedMonth = false })
                                }
                            }
                        }

                        OutlinedTextField(
                            value = selectedYear.toString(),
                            onValueChange = { selectedYear = it.toIntOrNull() ?: currentYear },
                            label = { Text("Year") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = recordNotes,
                        onValueChange = { recordNotes = it },
                        label = { Text("Notes / रिमार्क (वैकल्पिक)") },
                        placeholder = { Text("उदा. 24 घंटे OT और ₹500 एडवांस") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        coroutineScope.launch {
                            val entity = SalaryRecordEntity(
                                companyName = companyName,
                                employeeId = employeeId,
                                monthYear = "$selectedMonth $selectedYear",
                                salaryMonth = selectedMonth,
                                salaryYear = selectedYear,
                                monthlyWage = res.monthlySalary,
                                basicSalary = res.basicSalary,
                                workingDays = res.workingDays,
                                presentDays = presentDaysStr.toIntOrNull() ?: 26,
                                otHours = res.otHours,
                                otRate = res.otHourlyRate,
                                otMultiplier = res.otMultiplier,
                                otAmount = res.otAmount,
                                bonus = res.bonus,
                                pfDeduction = res.pfDeduction,
                                esiDeduction = res.esiDeduction,
                                otherDeductions = res.otherDeductions,
                                grossSalary = res.grossSalary,
                                netTakeHome = res.netTakeHomeSalary,
                                notes = recordNotes
                            )
                            salaryRepository.saveSalaryRecord(entity)
                            showSaveRecordDialog = false
                            saveSuccessMessage = "सैलरी रिकॉर्ड '$companyName - $selectedMonth $selectedYear' सफलतापूर्वक सहेज लिया गया है!"
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = WorkerAmber, contentColor = WorkerNavy)
                ) {
                    Text("Save / सहेजें", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showSaveRecordDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun OvertimeCalculatorScreen(
    salaryRepository: SalaryRepository,
    profile: WorkerProfileEntity,
    onBackClick: () -> Unit
) {
    var monthlySalaryStr by remember { mutableStateOf("18000") }
    var workingDaysStr by remember { mutableStateOf("26") }
    var shiftHoursStr by remember { mutableStateOf("8") }
    var otHoursStr by remember { mutableStateOf("20") }
    var selectedMultiplier by remember { mutableStateOf("2.0") } // 1.0, 1.5, 2.0

    val monthlySalary = monthlySalaryStr.toDoubleOrNull() ?: 0.0
    val workingDays = workingDaysStr.toIntOrNull() ?: 26
    val shiftHours = shiftHoursStr.toDoubleOrNull() ?: 8.0
    val otHours = otHoursStr.toDoubleOrNull() ?: 0.0
    val multiplier = selectedMultiplier.toDoubleOrNull() ?: 2.0

    val dailyRate = if (workingDays > 0) monthlySalary / workingDays else 0.0
    val normalHourlyRate = if (shiftHours > 0) dailyRate / shiftHours else 0.0
    val otHourlyRate = normalHourlyRate * multiplier
    val totalOtAmount = otHourlyRate * otHours
    val estimatedTotal = monthlySalary + totalOtAmount

    Scaffold(
        topBar = {
            WorkerTopAppBar(
                title = "ओवरटाइम (OT) कैलकुलेटर",
                subtitle = "1.0x, 1.5x और 2.0x (Double OT) दर की गणना",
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
            // Legal Disclaimer & Information Banner
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = WorkerAmberContainer,
                border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(WorkerAmber))
            ) {
                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Schedule, contentDescription = null, tint = WorkerAmberDark, modifier = Modifier.size(32.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("Overtime Rules & Calculation:", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = WorkerNavy)
                        Text("फैक्ट्री कानून 1948 के तहत सामान्य 8 घंटे से अधिक कार्य पर 2.0x (डबल दर) भुगतान का नियम है। कंपनी नीति अनुसार 1.0x या 1.5x भी चुना जा सकता है।", style = MaterialTheme.typography.bodySmall, color = WorkerTextSecondary)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            WorkerCard {
                OutlinedTextField(
                    value = monthlySalaryStr,
                    onValueChange = { monthlySalaryStr = it },
                    label = { Text("Monthly Salary / मासिक वेतन (₹)") },
                    leadingIcon = { Text("₹ ", fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 12.dp)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth().testTag("ot_input_monthly_salary"),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = workingDaysStr,
                        onValueChange = { workingDaysStr = it },
                        label = { Text("Days (महीने के दिन)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = shiftHoursStr,
                        onValueChange = { shiftHoursStr = it },
                        label = { Text("Shift Hours (घंटे)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = otHoursStr,
                    onValueChange = { otHoursStr = it },
                    label = { Text("Total OT Hours (कुल ओवरटाइम घंटे)") },
                    leadingIcon = { Icon(Icons.Default.Timelapse, contentDescription = null) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth().testTag("ot_input_hours"),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(14.dp))

                Text("OT Multiplier Rate (दर प्रकार):", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("1.0" to "1.0x Single OT", "1.5" to "1.5x Single OT", "2.0" to "2.0x Double OT").forEach { (mult, label) ->
                        val isSelected = selectedMultiplier == mult
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedMultiplier = mult },
                            label = { Text(label, fontSize = 12.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = WorkerAmber, selectedLabelColor = WorkerNavy)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Result Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp)),
                colors = CardDefaults.cardColors(containerColor = WorkerNavy),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "कुल ओवरटाइम (OT) कमाई:",
                        style = MaterialTheme.typography.titleSmall,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                    Text(
                        text = "₹ ${String.format(Locale.ENGLISH, "%,.2f", totalOtAmount)}",
                        style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
                        color = WorkerAmber
                    )

                    Spacer(modifier = Modifier.height(14.dp))
                    HorizontalDivider(color = Color.White.copy(alpha = 0.2f))
                    Spacer(modifier = Modifier.height(12.dp))

                    CalculationRow("Normal Hourly Rate (सामान्य प्रति घंटा):", "₹ ${String.format(Locale.ENGLISH, "%,.2f", normalHourlyRate)} / hr")
                    CalculationRow("OT Hourly Rate ($selectedMultiplier x दर):", "₹ ${String.format(Locale.ENGLISH, "%,.2f", otHourlyRate)} / hr")
                    CalculationRow("Total OT Hours (कुल घंटे):", "$otHours घंटे")
                    CalculationRow("Estimated Total Wage (सैलरी + OT):", "₹ ${String.format(Locale.ENGLISH, "%,.2f", estimatedTotal)}", highlight = true)
                }
            }
        }
    }
}

@Composable
fun SalaryRecordsScreen(
    salaryRepository: SalaryRepository,
    profile: WorkerProfileEntity,
    onBackClick: () -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val records by salaryRepository.allSalaryRecords.collectAsState(initial = emptyList())

    var selectedCompanyFilter by remember { mutableStateOf("All") }
    var searchQuery by remember { mutableStateOf("") }
    var selectedRecordForDetail by remember { mutableStateOf<SalaryRecordEntity?>(null) }
    var recordToDelete by remember { mutableStateOf<SalaryRecordEntity?>(null) }
    var recordToEdit by remember { mutableStateOf<SalaryRecordEntity?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }

    val distinctCompanies = remember(records) {
        val list = records.map { it.companyName.ifBlank { "Unassigned Company" } }.distinct().toMutableList()
        list.add(0, "All")
        list
    }

    val filteredRecords = records.filter { rec ->
        val comp = rec.companyName.ifBlank { "Unassigned Company" }
        val matchesComp = selectedCompanyFilter == "All" || comp.equals(selectedCompanyFilter, ignoreCase = true)
        val matchesSearch = searchQuery.isBlank() ||
                rec.companyName.contains(searchQuery, ignoreCase = true) ||
                rec.monthYear.contains(searchQuery, ignoreCase = true) ||
                rec.salaryMonth.contains(searchQuery, ignoreCase = true)
        matchesComp && matchesSearch
    }

    Scaffold(
        topBar = {
            WorkerTopAppBar(
                title = "सैलरी स्लिप व रिकॉर्ड",
                subtitle = "कंपनी-वाइज सहेजे गए वेतन पर्चियां और PDF",
                onBackClick = onBackClick
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = WorkerAmber,
                contentColor = WorkerNavy
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Record")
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
            // Search & Filter
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search by company or month...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Company Filter Chips
            if (distinctCompanies.size > 1) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    distinctCompanies.forEach { comp ->
                        val isSelected = selectedCompanyFilter == comp
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedCompanyFilter = comp },
                            label = { Text(comp, fontSize = 12.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = WorkerAmber,
                                selectedLabelColor = WorkerNavy
                            )
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
            }

            if (filteredRecords.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.ReceiptLong,
                            contentDescription = null,
                            tint = WorkerNavy.copy(alpha = 0.4f),
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "कोई सैलरी रिकॉर्ड उपलब्ध नहीं है",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = WorkerNavy
                        )
                        Text(
                            text = "सैलरी कैलकुलेटर से या नीचे '+' बटन दबाकर स्लिप सहेजें",
                            style = MaterialTheme.typography.bodySmall,
                            color = WorkerTextSecondary
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filteredRecords) { record ->
                        SalaryRecordCard(
                            record = record,
                            onViewDetail = { selectedRecordForDetail = record },
                            onPdfClick = {
                                val pdfFile = SalaryPdfGenerator.generateSalaryPdf(context, profile, record)
                                if (pdfFile != null) {
                                    SalaryPdfGenerator.viewPdf(context, pdfFile)
                                }
                            },
                            onShareClick = {
                                val pdfFile = SalaryPdfGenerator.generateSalaryPdf(context, profile, record)
                                if (pdfFile != null) {
                                    SalaryPdfGenerator.sharePdf(context, pdfFile)
                                }
                            },
                            onPrintClick = {
                                val pdfFile = SalaryPdfGenerator.generateSalaryPdf(context, profile, record)
                                if (pdfFile != null) {
                                    SalaryPdfGenerator.printPdf(context, pdfFile)
                                }
                            },
                            onEditClick = { recordToEdit = record },
                            onDeleteClick = { recordToDelete = record }
                        )
                    }
                }
            }
        }
    }

    // Detail Dialog
    selectedRecordForDetail?.let { rec ->
        AlertDialog(
            onDismissRequest = { selectedRecordForDetail = null },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Receipt, contentDescription = null, tint = WorkerAmberDark)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("${rec.monthYear} - Salary Slip", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                }
            },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    Surface(
                        color = WorkerAmberContainer,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text("कंपनी: ${rec.companyName.ifBlank { "Not Specified" }}", fontWeight = FontWeight.Bold, color = WorkerNavy)
                            Text("कर्मचारी: ${profile.fullName} (ID: ${rec.employeeId.ifBlank { profile.employeeId.ifBlank { "N/A" } }})", fontSize = 12.sp, color = WorkerTextSecondary)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    CalculationRow("Monthly Fixed Salary:", "₹ ${String.format(Locale.ENGLISH, "%,.2f", rec.monthlyWage)}")
                    CalculationRow("Basic Wage (मूल वेतन):", "₹ ${String.format(Locale.ENGLISH, "%,.2f", rec.basicSalary)}")
                    CalculationRow("Working / Present Days:", "${rec.workingDays} / ${rec.presentDays} Days")
                    CalculationRow("Overtime (${rec.otHours} hrs @ ${rec.otMultiplier}x):", "₹ ${String.format(Locale.ENGLISH, "%,.2f", rec.otAmount)}")
                    CalculationRow("Gross Salary (सकल वेतन):", "₹ ${String.format(Locale.ENGLISH, "%,.2f", rec.grossSalary)}", highlight = true)
                    CalculationRow("PF Deduction (12%):", "- ₹ ${String.format(Locale.ENGLISH, "%,.2f", rec.pfDeduction)}")
                    CalculationRow("ESI Deduction (0.75%):", "- ₹ ${String.format(Locale.ENGLISH, "%,.2f", rec.esiDeduction)}")
                    CalculationRow("Other Deductions:", "- ₹ ${String.format(Locale.ENGLISH, "%,.2f", rec.otherDeductions)}")
                    HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))
                    CalculationRow("Net Take-Home Salary:", "₹ ${String.format(Locale.ENGLISH, "%,.2f", rec.netTakeHome)}", highlight = true)

                    if (rec.notes.isNotBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Notes: ${rec.notes}", fontSize = 12.sp, color = WorkerTextSecondary)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val pdfFile = SalaryPdfGenerator.generateSalaryPdf(context, profile, rec)
                        if (pdfFile != null) {
                            SalaryPdfGenerator.viewPdf(context, pdfFile)
                        }
                        selectedRecordForDetail = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = WorkerAmber, contentColor = WorkerNavy)
                ) {
                    Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Open PDF Slip")
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedRecordForDetail = null }) {
                    Text("Close")
                }
            }
        )
    }

    // Delete Confirmation Dialog
    recordToDelete?.let { rec ->
        AlertDialog(
            onDismissRequest = { recordToDelete = null },
            title = { Text("सैलरी रिकॉर्ड हटाएं?") },
            text = { Text("क्या आप '${rec.companyName} - ${rec.monthYear}' का वेतन रिकॉर्ड हटाना चाहते हैं?") },
            confirmButton = {
                Button(
                    onClick = {
                        coroutineScope.launch {
                            salaryRepository.deleteSalaryRecord(rec.id)
                            recordToDelete = null
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = WorkerDangerRed)
                ) {
                    Text("Delete / हटाएं", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { recordToDelete = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Edit Record Dialog
    recordToEdit?.let { rec ->
        var editComp by remember { mutableStateOf(rec.companyName) }
        var editWage by remember { mutableStateOf(rec.monthlyWage.toString()) }
        var editOtHours by remember { mutableStateOf(rec.otHours.toString()) }
        var editGross by remember { mutableStateOf(rec.grossSalary.toString()) }
        var editNet by remember { mutableStateOf(rec.netTakeHome.toString()) }
        var editNotes by remember { mutableStateOf(rec.notes) }

        AlertDialog(
            onDismissRequest = { recordToEdit = null },
            title = { Text("सैलरी रिकॉर्ड अपडेट करें") },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    OutlinedTextField(
                        value = editComp,
                        onValueChange = { editComp = it },
                        label = { Text("Company Name") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = editWage,
                        onValueChange = { editWage = it },
                        label = { Text("Monthly Salary (₹)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = editOtHours,
                        onValueChange = { editOtHours = it },
                        label = { Text("OT Hours") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = editNet,
                        onValueChange = { editNet = it },
                        label = { Text("Net Take-Home (₹)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = editNotes,
                        onValueChange = { editNotes = it },
                        label = { Text("Notes") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        coroutineScope.launch {
                            val updated = rec.copy(
                                companyName = editComp,
                                monthlyWage = editWage.toDoubleOrNull() ?: rec.monthlyWage,
                                otHours = editOtHours.toDoubleOrNull() ?: rec.otHours,
                                netTakeHome = editNet.toDoubleOrNull() ?: rec.netTakeHome,
                                notes = editNotes
                            )
                            salaryRepository.updateSalaryRecord(updated)
                            recordToEdit = null
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = WorkerAmber, contentColor = WorkerNavy)
                ) {
                    Text("Update / सहेजें", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { recordToEdit = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Add Record Dialog
    if (showAddDialog) {
        var newComp by remember { mutableStateOf(profile.companyName.ifBlank { "SCS Industrial Mfg." }) }
        val months = listOf("January", "February", "March", "April", "May", "June", "July", "August", "September", "October", "November", "December")
        val currentYear = Calendar.getInstance().get(Calendar.YEAR)
        var newMonth by remember { mutableStateOf(SimpleDateFormat("MMMM", Locale.getDefault()).format(Date())) }
        var newYear by remember { mutableStateOf(currentYear) }
        var newWage by remember { mutableStateOf("18000") }
        var newOtHours by remember { mutableStateOf("20") }
        var newNet by remember { mutableStateOf("19500") }
        var newNotes by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("नया वेतन रिकॉर्ड जोड़ें") },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    OutlinedTextField(
                        value = newComp,
                        onValueChange = { newComp = it },
                        label = { Text("Company Name (कंपनी का नाम)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = newMonth,
                            onValueChange = { newMonth = it },
                            label = { Text("Month") },
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = newYear.toString(),
                            onValueChange = { newYear = it.toIntOrNull() ?: currentYear },
                            label = { Text("Year") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = newWage,
                        onValueChange = { newWage = it },
                        label = { Text("Monthly Salary (₹)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = newOtHours,
                        onValueChange = { newOtHours = it },
                        label = { Text("OT Hours (ओवरटाइम घंटे)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = newNet,
                        onValueChange = { newNet = it },
                        label = { Text("Net Take-Home Salary (₹)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = newNotes,
                        onValueChange = { newNotes = it },
                        label = { Text("Notes / रिमार्क") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        coroutineScope.launch {
                            val wage = newWage.toDoubleOrNull() ?: 18000.0
                            val otH = newOtHours.toDoubleOrNull() ?: 0.0
                            val net = newNet.toDoubleOrNull() ?: wage
                            val record = SalaryRecordEntity(
                                companyName = newComp,
                                employeeId = profile.employeeId,
                                monthYear = "$newMonth $newYear",
                                salaryMonth = newMonth,
                                salaryYear = newYear,
                                monthlyWage = wage,
                                basicSalary = wage * 0.50,
                                workingDays = 26,
                                presentDays = 26,
                                otHours = otH,
                                otRate = (wage / 26 / 8) * 2.0,
                                otMultiplier = 2.0,
                                otAmount = (wage / 26 / 8) * 2.0 * otH,
                                bonus = 0.0,
                                pfDeduction = (wage * 0.50 * 0.12).coerceAtMost(1800.0),
                                esiDeduction = if (wage <= 21000) wage * 0.0075 else 0.0,
                                otherDeductions = 0.0,
                                grossSalary = wage + ((wage / 26 / 8) * 2.0 * otH),
                                netTakeHome = net,
                                notes = newNotes
                            )
                            salaryRepository.saveSalaryRecord(record)
                            showAddDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = WorkerAmber, contentColor = WorkerNavy)
                ) {
                    Text("Save / सहेजें", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun SalaryRecordCard(
    record: SalaryRecordEntity,
    onViewDetail: () -> Unit,
    onPdfClick: () -> Unit,
    onShareClick: () -> Unit,
    onPrintClick: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable { onViewDetail() },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = CardDefaults.outlinedCardBorder()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = WorkerAmberLight
                    ) {
                        Text(
                            text = record.companyName.ifBlank { "General Employment" },
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = WorkerAmberDark,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = record.monthYear,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = WorkerNavy
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "₹ ${String.format(Locale.ENGLISH, "%,.2f", record.netTakeHome)}",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = WorkerSuccessGreen
                    )
                    Text(
                        text = "Net Take-Home",
                        style = MaterialTheme.typography.labelSmall,
                        color = WorkerTextSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Present: ${record.presentDays}d • OT: ${record.otHours}h (${record.otMultiplier}x)",
                    style = MaterialTheme.typography.bodySmall,
                    color = WorkerTextSecondary
                )
                Text(
                    text = "Gross: ₹ ${String.format(Locale.ENGLISH, "%,.0f", record.grossSalary)}",
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                    color = WorkerNavy
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Action Row: PDF, Share, Print, Edit, Delete
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilledTonalButton(
                    onClick = onPdfClick,
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("PDF", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }

                FilledTonalButton(
                    onClick = onShareClick,
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Share", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }

                IconButton(
                    onClick = onPrintClick,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(Icons.Default.Print, contentDescription = "Print PDF", tint = WorkerNavy, modifier = Modifier.size(20.dp))
                }

                IconButton(
                    onClick = onEditClick,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(Icons.Default.Edit, contentDescription = "Edit", tint = WorkerNavy, modifier = Modifier.size(20.dp))
                }

                IconButton(
                    onClick = onDeleteClick,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = WorkerDangerRed, modifier = Modifier.size(20.dp))
                }
            }
        }
    }
}

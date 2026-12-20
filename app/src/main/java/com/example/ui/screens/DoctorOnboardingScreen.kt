package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.db.SubscriptionPlanConfigEntity
import com.example.data.model.AppLanguage
import com.example.data.model.BillingCycle
import com.example.data.model.DisplayCurrency
import com.example.data.model.DocType
import com.example.data.model.PaymentMethod
import com.example.data.model.PlanTier
import com.example.data.repo.DoctorRegistrationInput
import com.example.ui.components.SubscriptionPlanCard
import com.example.ui.i18n.AppStrings
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.IceBackground
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.MedicalBlue
import com.example.ui.theme.MedicalBlueSoft
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.PendingAmber
import com.example.ui.theme.PendingAmberSoft
import com.example.ui.theme.PureWhite
import com.example.ui.theme.VerifiedEmerald
import com.example.ui.theme.VerifiedEmeraldSoft
import com.example.ui.util.PlatformIntents

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DoctorOnboardingScreen(
    strings: AppStrings,
    language: AppLanguage,
    currency: DisplayCurrency,
    plans: List<SubscriptionPlanConfigEntity>,
    specialties: List<String>,
    onBack: () -> Unit,
    onSubmitDoctor: (DoctorRegistrationInput) -> Unit,
    onValidationError: (String) -> Unit
) {
    var step by remember { mutableIntStateOf(0) } // 0..3

    BackHandler {
        if (step > 0) step -= 1 else onBack()
    }

    val context = LocalContext.current

    // Step 1: Personal
    var fullName by remember { mutableStateOf("") }
    var photoUri by remember { mutableStateOf<Uri?>(null) }
    var dob by remember { mutableStateOf("1985-05-14") }
    var gender by remember { mutableStateOf("Female") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var country by remember { mutableStateOf("United Kingdom") }
    var city by remember { mutableStateOf("London") }
    var clinicAddress by remember { mutableStateOf("") }

    // Step 2: Professional
    var specialty by remember { mutableStateOf(specialties.firstOrNull() ?: "Cardiologist") }
    var subSpecialty by remember { mutableStateOf("") }
    var university by remember { mutableStateOf("") }
    var medicalDegree by remember { mutableStateOf("") }
    var yearsExpText by remember { mutableStateOf("8") }
    var bio by remember { mutableStateOf("") }
    var languagesSpoken by remember { mutableStateOf("English, French") }
    var consultationFeeText by remember { mutableStateOf("120") }
    var workingHours by remember { mutableStateOf("09:00 - 17:00") }
    var timezone by remember { mutableStateOf("UTC") }

    // Step 3: Verification Documents (private vault via zero-permission SAF picker)
    val uploadedDocs = remember { mutableStateMapOf<DocType, Pair<String, String>>() }
    var activeDocType by remember { mutableStateOf(DocType.MEDICAL_LICENSE) }

    val docPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            val name = PlatformIntents.queryDisplayName(context, uri)
            uploadedDocs[activeDocType] = name to uri.toString()
        }
    }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri -> if (uri != null) photoUri = uri }

    // Step 4: Plan Selection
    var chosenPlan by remember { mutableStateOf(PlanTier.PRO) }
    var billingCycle by remember { mutableStateOf(BillingCycle.MONTHLY) }
    var paymentMethod by remember { mutableStateOf(PaymentMethod.STRIPE_GLOBAL) }

    val stepLabels = listOf(
        strings.stepPersonal,
        strings.stepProfessional,
        strings.stepDocuments,
        strings.stepSubscription
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(IceBackground)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        // Top Header + Progress
        Surface(color = PureWhite, tonalElevation = 2.dp) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(onClick = { if (step > 0) step -= 1 else onBack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.back, tint = NavyPrimary)
                    }
                    Text(
                        text = "${strings.registerDoctor} (${step + 1}/4)",
                        style = MaterialTheme.typography.titleLarge,
                        color = NavyPrimary
                    )
                    Spacer(modifier = Modifier.width(48.dp))
                }
                LinearProgressIndicator(
                    progress = { (step + 1) / 4f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(50)),
                    color = MedicalBlue,
                    trackColor = MedicalBlueSoft
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    stepLabels.forEachIndexed { idx, label ->
                        Text(
                            text = "${idx + 1}. $label",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (idx == step) FontWeight.Bold else FontWeight.Normal
                            ),
                            color = if (idx <= step) MedicalBlue else InkSecondary
                        )
                    }
                }
            }
        }

        // Scrollable Step Content
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                when (step) {
                    0 -> {
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = PureWhite,
                            border = BorderStroke(1.dp, HairlineBorder)
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("Step 1 — Personal Information", style = MaterialTheme.typography.titleLarge, color = NavyPrimary)
                                Box(
                                    modifier = Modifier
                                        .size(86.dp)
                                        .clip(CircleShape)
                                        .background(MedicalBlueSoft)
                                        .clickable {
                                            photoPicker.launch(
                                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                            )
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (photoUri != null) {
                                        AsyncImage(
                                            model = photoUri,
                                            contentDescription = "Doctor profile photo",
                                            modifier = Modifier.fillMaxSize(),
                                            contentScale = ContentScale.Crop
                                        )
                                    } else {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Icon(Icons.Filled.AddAPhoto, contentDescription = null, tint = MedicalBlue)
                                            Text("Photo", style = MaterialTheme.typography.labelSmall, color = MedicalBlue)
                                        }
                                    }
                                }
                                OutlinedTextField(
                                    value = fullName,
                                    onValueChange = { fullName = it },
                                    label = { Text("Full Name (e.g., Dr. Elena Vance) *") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth().testTag("doc_name_input"),
                                    shape = RoundedCornerShape(14.dp)
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                    OutlinedTextField(
                                        value = dob,
                                        onValueChange = { dob = it },
                                        label = { Text("Date of Birth") },
                                        singleLine = true,
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(14.dp)
                                    )
                                    OutlinedTextField(
                                        value = gender,
                                        onValueChange = { gender = it },
                                        label = { Text("Gender") },
                                        singleLine = true,
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(14.dp)
                                    )
                                }
                                OutlinedTextField(
                                    value = email,
                                    onValueChange = { email = it },
                                    label = { Text("Professional Email *") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth().testTag("doc_email_input"),
                                    shape = RoundedCornerShape(14.dp)
                                )
                                OutlinedTextField(
                                    value = password,
                                    onValueChange = { password = it },
                                    label = { Text("Account Password (min 6 chars) *") },
                                    visualTransformation = PasswordVisualTransformation(),
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth().testTag("doc_password_input"),
                                    shape = RoundedCornerShape(14.dp)
                                )
                                OutlinedTextField(
                                    value = phone,
                                    onValueChange = { phone = it },
                                    label = { Text("Phone / WhatsApp Number *") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(14.dp)
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                    OutlinedTextField(
                                        value = country,
                                        onValueChange = { country = it },
                                        label = { Text("Country *") },
                                        singleLine = true,
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(14.dp)
                                    )
                                    OutlinedTextField(
                                        value = city,
                                        onValueChange = { city = it },
                                        label = { Text("City *") },
                                        singleLine = true,
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(14.dp)
                                    )
                                }
                                OutlinedTextField(
                                    value = clinicAddress,
                                    onValueChange = { clinicAddress = it },
                                    label = { Text("Clinic / Hospital Address *") },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(14.dp)
                                )
                            }
                        }
                    }

                    1 -> {
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = PureWhite,
                            border = BorderStroke(1.dp, HairlineBorder)
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text("Step 2 — Professional Information", style = MaterialTheme.typography.titleLarge, color = NavyPrimary)
                                Text("Medical Specialty *", style = MaterialTheme.typography.labelLarge, color = InkSecondary)
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    specialties.take(10).forEach { sp ->
                                        FilterChip(
                                            selected = specialty == sp,
                                            onClick = { specialty = sp },
                                            label = { Text(sp) },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = NavyPrimary,
                                                selectedLabelColor = PureWhite
                                            )
                                        )
                                    }
                                }
                                OutlinedTextField(
                                    value = subSpecialty,
                                    onValueChange = { subSpecialty = it },
                                    label = { Text("Sub-specialty") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(14.dp)
                                )
                                OutlinedTextField(
                                    value = university,
                                    onValueChange = { university = it },
                                    label = { Text("University / Medical School *") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(14.dp)
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                    OutlinedTextField(
                                        value = medicalDegree,
                                        onValueChange = { medicalDegree = it },
                                        label = { Text("Degree (MD, MBBS...) *") },
                                        singleLine = true,
                                        modifier = Modifier.weight(1.4f),
                                        shape = RoundedCornerShape(14.dp)
                                    )
                                    OutlinedTextField(
                                        value = yearsExpText,
                                        onValueChange = { yearsExpText = it.filter(Char::isDigit) },
                                        label = { Text("Years Exp") },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        singleLine = true,
                                        modifier = Modifier.weight(0.8f),
                                        shape = RoundedCornerShape(14.dp)
                                    )
                                }
                                OutlinedTextField(
                                    value = bio,
                                    onValueChange = { bio = it },
                                    label = { Text("Professional Biography") },
                                    minLines = 3,
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(14.dp)
                                )
                                OutlinedTextField(
                                    value = languagesSpoken,
                                    onValueChange = { languagesSpoken = it },
                                    label = { Text("Languages Spoken (comma separated)") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(14.dp)
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                    OutlinedTextField(
                                        value = consultationFeeText,
                                        onValueChange = { consultationFeeText = it.filter { c -> c.isDigit() || c == '.' } },
                                        label = { Text("Fee (USD)") },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                        singleLine = true,
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(14.dp)
                                    )
                                    OutlinedTextField(
                                        value = workingHours,
                                        onValueChange = { workingHours = it },
                                        label = { Text("Working Hours") },
                                        singleLine = true,
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(14.dp)
                                    )
                                }
                                OutlinedTextField(
                                    value = timezone,
                                    onValueChange = { timezone = it },
                                    label = { Text("Time Zone (e.g., Europe/Paris, Asia/Dubai)") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(14.dp)
                                )
                            }
                        }
                    }

                    2 -> {
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = PureWhite,
                            border = BorderStroke(1.dp, HairlineBorder)
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text("Step 3 — Verification Documents", style = MaterialTheme.typography.titleLarge, color = NavyPrimary)
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MedicalBlueSoft
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Filled.Lock, contentDescription = null, tint = MedicalBlue, modifier = Modifier.size(18.dp))
                                        Text(
                                            text = "Private Credential Vault: Documents are strictly hidden from patients and visible only to you and authorized administrators. Your account stays Pending until verified.",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = NavyPrimary
                                        )
                                    }
                                }

                                DocType.entries.forEach { docType ->
                                    val attached = uploadedDocs[docType]
                                    Surface(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(16.dp),
                                        color = if (attached != null) VerifiedEmeraldSoft else IceBackground,
                                        border = BorderStroke(1.dp, if (attached != null) VerifiedEmerald.copy(alpha = 0.4f) else HairlineBorder)
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Icon(
                                                imageVector = if (attached != null) Icons.Filled.CheckCircle else Icons.Filled.Description,
                                                contentDescription = null,
                                                tint = if (attached != null) VerifiedEmerald else MedicalBlue
                                            )
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(docType.label(language), style = MaterialTheme.typography.titleMedium, color = NavyPrimary)
                                                Text(
                                                    text = attached?.first ?: "PDF or image via Android Document Picker",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = InkSecondary
                                                )
                                            }
                                            OutlinedButton(
                                                onClick = {
                                                    activeDocType = docType
                                                    docPicker.launch(arrayOf("application/pdf", "image/*"))
                                                },
                                                shape = RoundedCornerShape(12.dp)
                                            ) {
                                                Icon(Icons.Filled.UploadFile, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(if (attached != null) "Replace" else "Attach")
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    3 -> {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text(strings.officialPlansTitle, style = MaterialTheme.typography.titleLarge, color = NavyPrimary)
                            Text(strings.officialPlansSubtitle, style = MaterialTheme.typography.bodyMedium, color = InkSecondary)

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                FilterChip(
                                    selected = billingCycle == BillingCycle.MONTHLY,
                                    onClick = { billingCycle = BillingCycle.MONTHLY },
                                    label = { Text(strings.monthly) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = NavyPrimary,
                                        selectedLabelColor = PureWhite
                                    )
                                )
                                FilterChip(
                                    selected = billingCycle == BillingCycle.ANNUAL,
                                    onClick = { billingCycle = BillingCycle.ANNUAL },
                                    label = { Text(strings.annual) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = NavyPrimary,
                                        selectedLabelColor = PureWhite
                                    )
                                )
                            }

                            plans.forEach { plan ->
                                SubscriptionPlanCard(
                                    plan = plan,
                                    billingCycle = billingCycle,
                                    currency = currency,
                                    strings = strings,
                                    isSelected = chosenPlan == plan.tier,
                                    onSelect = { chosenPlan = plan.tier }
                                )
                            }

                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = PureWhite,
                                border = BorderStroke(1.dp, HairlineBorder)
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text("Payment Method (Server-Confirmed)", style = MaterialTheme.typography.titleMedium, color = NavyPrimary)
                                    PaymentMethod.entries.forEach { method ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(12.dp))
                                                .clickable { paymentMethod = method }
                                                .padding(vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            RadioButton(
                                                selected = paymentMethod == method,
                                                onClick = { paymentMethod = method }
                                            )
                                            Text(method.label, style = MaterialTheme.typography.bodyMedium, color = NavyPrimary)
                                        }
                                    }
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = PendingAmberSoft
                            ) {
                                Text(
                                    text = strings.paymentPendingNotice,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = PendingAmber,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Sticky Bottom Step Bar
        Surface(color = PureWhite, tonalElevation = 4.dp) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (step > 0) {
                    OutlinedButton(
                        onClick = { step -= 1 },
                        modifier = Modifier.height(50.dp).weight(1f),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(strings.back)
                    }
                }
                Button(
                    onClick = {
                        when (step) {
                            0 -> {
                                if (fullName.isBlank() || !email.contains("@") || password.length < 6) {
                                    onValidationError("Enter your full name, valid email, and password (6+ chars).")
                                } else step = 1
                            }
                            1 -> {
                                if (university.isBlank() || medicalDegree.isBlank()) {
                                    onValidationError("Enter your university and medical degree.")
                                } else step = 2
                            }
                            2 -> step = 3
                            3 -> {
                                onSubmitDoctor(
                                    DoctorRegistrationInput(
                                        fullName = fullName,
                                        email = email,
                                        password = password,
                                        phone = phone,
                                        whatsappNumber = phone,
                                        dateOfBirth = dob,
                                        gender = gender,
                                        country = country,
                                        city = city,
                                        clinicAddress = clinicAddress,
                                        profileImageUri = photoUri?.toString(),
                                        specialty = specialty,
                                        subSpecialty = subSpecialty,
                                        university = university,
                                        medicalDegree = medicalDegree,
                                        yearsExperience = yearsExpText.toIntOrNull() ?: 0,
                                        biography = bio,
                                        languagesSpoken = languagesSpoken,
                                        consultationFeeUsd = consultationFeeText.toDoubleOrNull() ?: 0.0,
                                        availableDays = "Mon,Tue,Wed,Thu,Fri",
                                        workingHours = workingHours,
                                        timezone = timezone,
                                        documents = uploadedDocs.map { it.key to it.value },
                                        chosenPlan = chosenPlan,
                                        billingCycle = billingCycle,
                                        paymentMethod = paymentMethod
                                    )
                                )
                            }
                        }
                    },
                    modifier = Modifier
                        .height(50.dp)
                        .weight(1.5f)
                        .testTag("doctor_onboarding_next_btn"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary)
                ) {
                    Text(if (step < 3) strings.next else "Submit Application & Request Plan", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

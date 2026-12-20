package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.db.AppointmentEntity
import com.example.data.db.DoctorProfileEntity
import com.example.data.db.PaymentRecordEntity
import com.example.data.db.ReviewEntity
import com.example.data.db.SubscriptionPlanConfigEntity
import com.example.data.db.UserEntity
import com.example.data.db.VerificationDocumentEntity
import com.example.data.model.AppLanguage
import com.example.data.model.AppointmentStatus
import com.example.data.model.BillingCycle
import com.example.data.model.DisplayCurrency
import com.example.data.model.DocType
import com.example.data.model.PaymentMethod
import com.example.data.model.PaymentStatus
import com.example.data.model.PlanTier
import com.example.data.model.SubscriptionStatus
import com.example.data.model.VerificationStatus
import com.example.ui.components.CurrencyMenuButton
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.LanguageMenuButton
import com.example.ui.components.MyDoctorBrandMark
import com.example.ui.components.PlanTierBadge
import com.example.ui.components.StatusPill
import com.example.ui.components.SubscriptionPlanCard
import com.example.ui.components.VerifiedBadge
import com.example.ui.i18n.AppStrings
import com.example.ui.theme.DangerRose
import com.example.ui.theme.DangerRoseSoft
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.IceBackground
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.MedicalBlue
import com.example.ui.theme.MedicalBlueSoft
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.PendingAmber
import com.example.ui.theme.PendingAmberSoft
import com.example.ui.theme.PureWhite
import com.example.ui.theme.StarGold
import com.example.ui.theme.VerifiedEmerald
import com.example.ui.theme.VerifiedEmeraldSoft
import com.example.ui.util.PlatformIntents

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DoctorDashboardScreen(
    doctorUser: UserEntity,
    profile: DoctorProfileEntity?,
    strings: AppStrings,
    language: AppLanguage,
    currency: DisplayCurrency,
    plans: List<SubscriptionPlanConfigEntity>,
    appointments: List<AppointmentEntity>,
    payments: List<PaymentRecordEntity>,
    documents: List<VerificationDocumentEntity>,
    reviews: List<ReviewEntity>,
    unreadAlerts: Int,
    onLanguageChange: (AppLanguage) -> Unit,
    onCurrencyChange: (DisplayCurrency) -> Unit,
    onOpenNotifications: () -> Unit,
    onAppointmentStatus: (String, AppointmentStatus) -> Unit,
    onSaveProfile: (DoctorProfileEntity) -> Unit,
    onUploadDocument: (DocType, String, String) -> Unit,
    onRequestSubscriptionChange: (PlanTier, BillingCycle, PaymentMethod) -> Unit,
    onCancelSubscription: () -> Unit,
    onSignOut: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val context = LocalContext.current
    var docUploadType by remember { mutableStateOf(DocType.MEDICAL_LICENSE) }
    val docPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            onUploadDocument(docUploadType, PlatformIntents.queryDisplayName(context, uri), uri.toString())
        }
    }

    val navItems = listOf(
        Triple(strings.navDashboard, Icons.Filled.Assessment, 0),
        Triple(strings.navSchedule, Icons.Filled.CalendarMonth, 1),
        Triple("Profile", Icons.Filled.Edit, 2),
        Triple(strings.navPlans, Icons.Filled.CreditCard, 3)
    )

    val currentPlanConfig = plans.firstOrNull { it.tier == profile?.planTier }
    val monthlyCap = currentPlanConfig?.monthlyAppointmentLimit ?: 50
    val pendingApptsCount = appointments.count { it.status == AppointmentStatus.PENDING }

    val expiresSoon = remember(profile?.subscriptionExpiresAt) {
        val exp = profile?.subscriptionExpiresAt ?: return@remember false
        val daysLeft = (exp - System.currentTimeMillis()) / (24L * 60L * 60L * 1000L)
        daysLeft in 0..7
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(IceBackground)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        val isWide = maxWidth >= 720.dp

        val mainContent: @Composable () -> Unit = {
            Column(modifier = Modifier.fillMaxSize()) {
                Surface(color = PureWhite, tonalElevation = 2.dp) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        MyDoctorBrandMark()
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            LanguageMenuButton(language, onLanguageChange)
                            CurrencyMenuButton(currency, onCurrencyChange)
                            IconButton(onClick = onOpenNotifications) {
                                BadgedBox(badge = { if (unreadAlerts > 0) Badge { Text(unreadAlerts.toString()) } }) {
                                    Icon(Icons.Filled.Notifications, contentDescription = strings.navAlerts, tint = NavyPrimary)
                                }
                            }
                            IconButton(onClick = onSignOut) {
                                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = strings.signOut, tint = DangerRose)
                            }
                        }
                    }
                }

                Box(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    if (profile == null) {
                        EmptyStateCard("Loading doctor workspace...", "Preparing your professional credentials.")
                    } else {
                        when (selectedTab) {
                            0 -> LazyColumn(
                                modifier = Modifier.fillMaxSize().widthIn(max = 920.dp),
                                contentPadding = PaddingValues(16.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                item {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(doctorUser.fullName, style = MaterialTheme.typography.headlineMedium, color = NavyPrimary)
                                        if (profile.verificationStatus == VerificationStatus.APPROVED) {
                                            VerifiedBadge(strings.verifiedBadge)
                                        }
                                        PlanTierBadge(profile.planTier, profile.subscriptionStatus)
                                    }
                                    Text("${profile.specialty} • ${doctorUser.city}, ${doctorUser.country}", style = MaterialTheme.typography.bodyMedium, color = InkSecondary)
                                }

                                // Verification status notice
                                if (profile.verificationStatus != VerificationStatus.APPROVED) {
                                    item {
                                        Surface(
                                            shape = RoundedCornerShape(18.dp),
                                            color = if (profile.verificationStatus == VerificationStatus.PENDING) PendingAmberSoft else DangerRoseSoft,
                                            border = BorderStroke(1.dp, if (profile.verificationStatus == VerificationStatus.PENDING) PendingAmber else DangerRose)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(14.dp),
                                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                                verticalAlignment = Alignment.Top
                                            ) {
                                                Icon(
                                                    Icons.Filled.WarningAmber,
                                                    contentDescription = null,
                                                    tint = if (profile.verificationStatus == VerificationStatus.PENDING) PendingAmber else DangerRose
                                                )
                                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                                    Text(
                                                        text = if (profile.verificationStatus == VerificationStatus.PENDING) {
                                                            "Account Pending Verification — Not Publicly Listed"
                                                        } else "Verification Declined",
                                                        style = MaterialTheme.typography.titleMedium,
                                                        color = NavyPrimary
                                                    )
                                                    Text(
                                                        text = if (profile.verificationStatus == VerificationStatus.PENDING) {
                                                            "An administrator must review and approve your uploaded credentials before patients can discover your profile."
                                                        } else profile.rejectionReason.ifBlank { "Please re-upload valid credentials in Profile & Docs." },
                                                        style = MaterialTheme.typography.bodyMedium,
                                                        color = InkSecondary
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                if (expiresSoon && profile.subscriptionStatus == SubscriptionStatus.ACTIVE) {
                                    item {
                                        Surface(
                                            shape = RoundedCornerShape(16.dp),
                                            color = PendingAmberSoft
                                        ) {
                                            Text(
                                                text = "Reminder: Your ${profile.planTier.name} subscription expires within 7 days. Renew under Plans to keep uninterrupted priority listing.",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = PendingAmber,
                                                modifier = Modifier.padding(12.dp)
                                            )
                                        }
                                    }
                                }

                                item {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        KpiTile("Profile Views", profile.profileViews.toString(), Modifier.weight(1f))
                                        KpiTile("Pending Requests", pendingApptsCount.toString(), Modifier.weight(1f))
                                    }
                                }
                                item {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        KpiTile(
                                            "Rating",
                                            if (profile.reviewCount > 0) "${String.format("%.1f", profile.ratingAvg)}★ (${profile.reviewCount})" else "New",
                                            Modifier.weight(1f)
                                        )
                                        KpiTile(
                                            "Plan Status",
                                            "${profile.planTier.name}\n${profile.subscriptionStatus.name.replace('_', ' ')}",
                                            Modifier.weight(1f)
                                        )
                                    }
                                }

                                // Monthly appointment request quota meter
                                item {
                                    Surface(
                                        shape = RoundedCornerShape(20.dp),
                                        color = PureWhite,
                                        border = BorderStroke(1.dp, HairlineBorder)
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(16.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            val capLabel = if (monthlyCap < 0) "Unlimited (fair-use)" else "$monthlyCap / month"
                                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                                Text("Monthly Booking Quota", style = MaterialTheme.typography.titleMedium, color = NavyPrimary)
                                                Text("${profile.monthlyAppointmentsUsed} / $capLabel", style = MaterialTheme.typography.labelLarge, color = MedicalBlue)
                                            }
                                            if (monthlyCap > 0) {
                                                LinearProgressIndicator(
                                                    progress = { (profile.monthlyAppointmentsUsed.toFloat() / monthlyCap.toFloat()).coerceIn(0f, 1f) },
                                                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(50)),
                                                    color = MedicalBlue,
                                                    trackColor = MedicalBlueSoft
                                                )
                                            }
                                        }
                                    }
                                }

                                // Reviews snippet
                                item {
                                    Text("Recent Patient Reviews (${reviews.size})", style = MaterialTheme.typography.titleLarge, color = NavyPrimary)
                                }
                                if (reviews.isEmpty()) {
                                    item { EmptyStateCard("No reviews yet", "Patient feedback appears here after completed visits.") }
                                } else {
                                    items(reviews.take(4), key = { it.id }) { rev ->
                                        Surface(
                                            shape = RoundedCornerShape(16.dp),
                                            color = PureWhite,
                                            border = BorderStroke(1.dp, HairlineBorder)
                                        ) {
                                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                                    Text(rev.patientName, style = MaterialTheme.typography.titleMedium, color = NavyPrimary)
                                                    Row { repeat(rev.rating) { Icon(Icons.Filled.Star, null, tint = StarGold, modifier = Modifier.size(15.dp)) } }
                                                }
                                                Text(rev.comment, style = MaterialTheme.typography.bodyMedium, color = InkSecondary)
                                            }
                                        }
                                    }
                                }
                            }

                            1 -> LazyColumn(
                                modifier = Modifier.fillMaxSize().widthIn(max = 860.dp),
                                contentPadding = PaddingValues(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                item {
                                    Text("Appointment Requests (${appointments.size})", style = MaterialTheme.typography.headlineMedium, color = NavyPrimary)
                                }
                                if (appointments.isEmpty()) {
                                    item { EmptyStateCard("No appointment requests", "Incoming patient bookings will appear here.") }
                                } else {
                                    items(appointments, key = { it.id }) { appt ->
                                        Surface(
                                            shape = RoundedCornerShape(20.dp),
                                            color = PureWhite,
                                            border = BorderStroke(1.dp, HairlineBorder)
                                        ) {
                                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Text(appt.patientName, style = MaterialTheme.typography.titleLarge, color = NavyPrimary)
                                                        Text("${appt.dateIso} • ${appt.timeSlot} (${appt.patientTimezone})", style = MaterialTheme.typography.labelLarge, color = MedicalBlue)
                                                    }
                                                    val (bg, fg) = when (appt.status) {
                                                        AppointmentStatus.ACCEPTED, AppointmentStatus.COMPLETED -> VerifiedEmeraldSoft to VerifiedEmerald
                                                        AppointmentStatus.PENDING -> PendingAmberSoft to PendingAmber
                                                        else -> DangerRoseSoft to DangerRose
                                                    }
                                                    StatusPill(appt.status.name, bg, fg)
                                                }
                                                Text("Contact: ${appt.patientPhone} • ${appt.patientEmail}", style = MaterialTheme.typography.labelMedium, color = InkSecondary)
                                                if (appt.message.isNotBlank()) {
                                                    Text("Note: ${appt.message}", style = MaterialTheme.typography.bodyMedium, color = NavyPrimary)
                                                }
                                                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                    if (appt.status == AppointmentStatus.PENDING) {
                                                        Button(
                                                            onClick = { onAppointmentStatus(appt.id, AppointmentStatus.ACCEPTED) },
                                                            shape = RoundedCornerShape(12.dp),
                                                            colors = ButtonDefaults.buttonColors(containerColor = VerifiedEmerald)
                                                        ) { Text(strings.accept) }
                                                        OutlinedButton(
                                                            onClick = { onAppointmentStatus(appt.id, AppointmentStatus.REJECTED) },
                                                            shape = RoundedCornerShape(12.dp)
                                                        ) { Text(strings.reject, color = DangerRose) }
                                                    }
                                                    if (appt.status == AppointmentStatus.ACCEPTED) {
                                                        Button(
                                                            onClick = { onAppointmentStatus(appt.id, AppointmentStatus.COMPLETED) },
                                                            shape = RoundedCornerShape(12.dp),
                                                            colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary)
                                                        ) { Text("Mark Completed") }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            2 -> {
                                var bio by remember(profile.biography) { mutableStateOf(profile.biography) }
                                var feeText by remember(profile.consultationFeeUsd) { mutableStateOf(profile.consultationFeeUsd.toInt().toString()) }
                                var days by remember(profile.availableDays) { mutableStateOf(profile.availableDays) }
                                var hours by remember(profile.workingHours) { mutableStateOf(profile.workingHours) }
                                var address by remember(profile.clinicAddress) { mutableStateOf(profile.clinicAddress) }
                                var branches by remember(profile.clinicBranches) { mutableStateOf(profile.clinicBranches) }
                                var team by remember(profile.teamMembers) { mutableStateOf(profile.teamMembers) }

                                LazyColumn(
                                    modifier = Modifier.fillMaxSize().widthIn(max = 780.dp),
                                    contentPadding = PaddingValues(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    item {
                                        Surface(
                                            shape = RoundedCornerShape(22.dp),
                                            color = PureWhite,
                                            border = BorderStroke(1.dp, HairlineBorder)
                                        ) {
                                            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                                Text("Clinic & Schedule Settings", style = MaterialTheme.typography.titleLarge, color = NavyPrimary)
                                                OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Clinic Address") }, modifier = Modifier.fillMaxWidth())
                                                OutlinedTextField(value = days, onValueChange = { days = it }, label = { Text("Available Days (e.g., Mon,Tue,Thu)") }, modifier = Modifier.fillMaxWidth())
                                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                                    OutlinedTextField(value = hours, onValueChange = { hours = it }, label = { Text("Working Hours") }, modifier = Modifier.weight(1f))
                                                    OutlinedTextField(value = feeText, onValueChange = { feeText = it.filter(Char::isDigit) }, label = { Text("Fee (USD)") }, modifier = Modifier.weight(1f))
                                                }
                                                OutlinedTextField(value = bio, onValueChange = { bio = it }, label = { Text("Professional Biography") }, minLines = 3, modifier = Modifier.fillMaxWidth())
                                                if (profile.planTier == PlanTier.PRO_MAX || profile.planTier == PlanTier.PRO) {
                                                    OutlinedTextField(value = team, onValueChange = { team = it }, label = { Text("Medical Team (PRO / PRO MAX)") }, modifier = Modifier.fillMaxWidth())
                                                }
                                                if (profile.planTier == PlanTier.PRO_MAX) {
                                                    OutlinedTextField(value = branches, onValueChange = { branches = it }, label = { Text("Multiple Clinic Branches (PRO MAX)") }, modifier = Modifier.fillMaxWidth())
                                                }
                                                Button(
                                                    onClick = {
                                                        onSaveProfile(
                                                            profile.copy(
                                                                clinicAddress = address,
                                                                availableDays = days,
                                                                workingHours = hours,
                                                                consultationFeeUsd = feeText.toDoubleOrNull() ?: profile.consultationFeeUsd,
                                                                biography = bio,
                                                                teamMembers = team,
                                                                clinicBranches = branches
                                                            )
                                                        )
                                                    },
                                                    modifier = Modifier.fillMaxWidth().height(50.dp),
                                                    shape = RoundedCornerShape(14.dp),
                                                    colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary)
                                                ) { Text(strings.save) }
                                            }
                                        }
                                    }

                                    item {
                                        Surface(
                                            shape = RoundedCornerShape(22.dp),
                                            color = PureWhite,
                                            border = BorderStroke(1.dp, HairlineBorder)
                                        ) {
                                            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                    Icon(Icons.Filled.Lock, contentDescription = null, tint = MedicalBlue)
                                                    Text("Private Verification Documents (${documents.size})", style = MaterialTheme.typography.titleMedium, color = NavyPrimary)
                                                }
                                                documents.forEach { d ->
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth().background(IceBackground, RoundedCornerShape(12.dp)).padding(10.dp),
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                    ) {
                                                        Icon(Icons.Filled.Description, null, tint = MedicalBlue, modifier = Modifier.size(18.dp))
                                                        Column(modifier = Modifier.weight(1f)) {
                                                            Text(d.docType.label(language), style = MaterialTheme.typography.labelLarge, color = NavyPrimary)
                                                            Text(d.fileName, style = MaterialTheme.typography.labelSmall, color = InkSecondary)
                                                        }
                                                        StatusPill(d.status, if (d.status == "VERIFIED") VerifiedEmeraldSoft else PendingAmberSoft, if (d.status == "VERIFIED") VerifiedEmerald else PendingAmber)
                                                    }
                                                }
                                                OutlinedButton(
                                                    onClick = {
                                                        docUploadType = DocType.ADDITIONAL_CERT
                                                        docPicker.launch(arrayOf("application/pdf", "image/*"))
                                                    },
                                                    modifier = Modifier.fillMaxWidth(),
                                                    shape = RoundedCornerShape(14.dp)
                                                ) {
                                                    Icon(Icons.Filled.UploadFile, contentDescription = null, modifier = Modifier.size(18.dp))
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text("Upload Additional Certificate")
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            3 -> {
                                var cycle by remember { mutableStateOf(profile.billingCycle) }
                                var method by remember { mutableStateOf(PaymentMethod.STRIPE_GLOBAL) }
                                LazyColumn(
                                    modifier = Modifier.fillMaxSize().widthIn(max = 900.dp),
                                    contentPadding = PaddingValues(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    item {
                                        Text(strings.officialPlansTitle, style = MaterialTheme.typography.headlineMedium, color = NavyPrimary)
                                        Text(strings.officialPlansSubtitle, style = MaterialTheme.typography.bodyMedium, color = InkSecondary)
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            FilterChip(
                                                selected = cycle == BillingCycle.MONTHLY,
                                                onClick = { cycle = BillingCycle.MONTHLY },
                                                label = { Text(strings.monthly) },
                                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = NavyPrimary, selectedLabelColor = PureWhite)
                                            )
                                            FilterChip(
                                                selected = cycle == BillingCycle.ANNUAL,
                                                onClick = { cycle = BillingCycle.ANNUAL },
                                                label = { Text(strings.annual) },
                                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = NavyPrimary, selectedLabelColor = PureWhite)
                                            )
                                        }
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(top = 6.dp)) {
                                            PaymentMethod.entries.forEach { m ->
                                                FilterChip(
                                                    selected = method == m,
                                                    onClick = { method = m },
                                                    label = { Text(m.name.replace('_', ' '), maxLines = 1) }
                                                )
                                            }
                                        }
                                    }

                                    items(plans, key = { it.tier.name }) { plan ->
                                        val isActiveThis = profile.planTier == plan.tier && profile.subscriptionStatus == SubscriptionStatus.ACTIVE
                                        SubscriptionPlanCard(
                                            plan = plan,
                                            billingCycle = cycle,
                                            currency = currency,
                                            strings = strings,
                                            isSelected = isActiveThis,
                                            isCurrentActive = isActiveThis,
                                            actionLabel = if (isActiveThis) "Renew ${plan.displayName}" else "Switch to ${plan.displayName}",
                                            onSelect = { onRequestSubscriptionChange(plan.tier, cycle, method) }
                                        )
                                    }

                                    if (profile.subscriptionStatus == SubscriptionStatus.ACTIVE) {
                                        item {
                                            TextButton(onClick = onCancelSubscription) {
                                                Text("Cancel Recurring Subscription", color = DangerRose)
                                            }
                                        }
                                    }

                                    item {
                                        Text("Payment History (${payments.size})", style = MaterialTheme.typography.titleLarge, color = NavyPrimary)
                                    }
                                    items(payments, key = { it.id }) { pay ->
                                        Surface(
                                            shape = RoundedCornerShape(16.dp),
                                            color = PureWhite,
                                            border = BorderStroke(1.dp, HairlineBorder)
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column {
                                                    Text("${pay.planTier.name} (${pay.billingCycle.name})", style = MaterialTheme.typography.titleMedium, color = NavyPrimary)
                                                    Text("${pay.referenceCode} • ${pay.paymentMethod.label}", style = MaterialTheme.typography.labelSmall, color = InkSecondary)
                                                }
                                                Column(horizontalAlignment = Alignment.End) {
                                                    Text("$${pay.amountUsd.toInt()} USD", style = MaterialTheme.typography.titleMedium, color = NavyPrimary)
                                                    StatusPill(
                                                        pay.status.name.replace('_', ' '),
                                                        if (pay.status == PaymentStatus.CONFIRMED) VerifiedEmeraldSoft else PendingAmberSoft,
                                                        if (pay.status == PaymentStatus.CONFIRMED) VerifiedEmerald else PendingAmber
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (isWide) {
            Row(modifier = Modifier.fillMaxSize()) {
                NavigationRail(containerColor = PureWhite) {
                    Spacer(modifier = Modifier.height(16.dp))
                    navItems.forEach { (label, icon, idx) ->
                        NavigationRailItem(selected = selectedTab == idx, onClick = { selectedTab = idx }, icon = { Icon(icon, label) }, label = { Text(label) })
                    }
                }
                Box(modifier = Modifier.weight(1f).fillMaxHeight()) { mainContent() }
            }
        } else {
            Column(modifier = Modifier.fillMaxSize()) {
                Box(modifier = Modifier.weight(1f).fillMaxWidth()) { mainContent() }
                NavigationBar(containerColor = PureWhite) {
                    navItems.forEach { (label, icon, idx) ->
                        NavigationBarItem(
                            selected = selectedTab == idx,
                            onClick = { selectedTab = idx },
                            icon = { Icon(icon, label) },
                            label = { Text(label, maxLines = 1) },
                            colors = NavigationBarItemDefaults.colors(selectedIconColor = MedicalBlue, selectedTextColor = NavyPrimary, indicatorColor = MedicalBlueSoft)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun KpiTile(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = PureWhite,
        border = BorderStroke(1.dp, HairlineBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = InkSecondary)
            Text(value, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = NavyPrimary)
        }
    }
}

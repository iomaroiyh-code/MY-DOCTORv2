package com.example.ui.screens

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.db.AppointmentEntity
import com.example.data.db.DoctorListing
import com.example.data.db.PaymentRecordEntity
import com.example.data.db.ReferenceDataEntity
import com.example.data.db.ReviewEntity
import com.example.data.db.SubscriptionPlanConfigEntity
import com.example.data.db.UserEntity
import com.example.data.db.VerificationDocumentEntity
import com.example.data.model.PaymentStatus
import com.example.data.model.SubscriptionStatus
import com.example.data.model.UserRole
import com.example.data.model.VerificationStatus
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.MyDoctorBrandMark
import com.example.ui.components.StatusPill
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
import com.example.ui.theme.VerifiedEmerald
import com.example.ui.theme.VerifiedEmeraldSoft

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminDashboardScreen(
    admin: UserEntity,
    strings: AppStrings,
    allUsers: List<UserEntity>,
    allDoctors: List<DoctorListing>,
    allAppointments: List<AppointmentEntity>,
    allPayments: List<PaymentRecordEntity>,
    allDocuments: List<VerificationDocumentEntity>,
    allReviews: List<ReviewEntity>,
    plans: List<SubscriptionPlanConfigEntity>,
    specialties: List<ReferenceDataEntity>,
    locations: List<ReferenceDataEntity>,
    unreadAlerts: Int,
    onOpenNotifications: () -> Unit,
    onReviewDoctor: (String, Boolean, String) -> Unit,
    onConfirmPayment: (String, Boolean) -> Unit,
    onToggleSuspend: (String, Boolean) -> Unit,
    onUpdatePlan: (SubscriptionPlanConfigEntity) -> Unit,
    onAddReference: (String, String, String) -> Unit,
    onDeleteReference: (String, String) -> Unit,
    onDeleteReview: (String, String) -> Unit,
    onSignOut: () -> Unit
) {
    if (admin.role != UserRole.ADMIN) {
        Box(modifier = Modifier.fillMaxSize().background(IceBackground), contentAlignment = Alignment.Center) {
            EmptyStateCard("Access Denied", "Only authorized administrators can access this console.")
        }
        return
    }

    var selectedTab by remember { mutableIntStateOf(0) }
    var rejectDoctorId by remember { mutableStateOf<String?>(null) }
    var editPlanTarget by remember { mutableStateOf<SubscriptionPlanConfigEntity?>(null) }

    val totalDoctors = allDoctors.size
    val totalPatients = allUsers.count { it.role == UserRole.PATIENT }
    val pendingDoctors = allDoctors.filter { it.profile.verificationStatus == VerificationStatus.PENDING }
    val approvedDoctors = allDoctors.count { it.profile.verificationStatus == VerificationStatus.APPROVED }
    val rejectedDoctors = allDoctors.count { it.profile.verificationStatus == VerificationStatus.REJECTED }
    val activeSubs = allDoctors.count { it.profile.subscriptionStatus == SubscriptionStatus.ACTIVE }
    val pendingPayments = allPayments.filter { it.status == PaymentStatus.PENDING_CONFIRMATION }
    val confirmedRevenueUsd = allPayments.filter { it.status == PaymentStatus.CONFIRMED }.sumOf { it.amountUsd }

    val navItems = listOf(
        Triple("KPIs", Icons.Filled.Assessment, 0),
        Triple(strings.navQueue, Icons.Filled.FactCheck, 1),
        Triple(strings.navUsers, Icons.Filled.Group, 2),
        Triple(strings.navConfig, Icons.Filled.Settings, 3)
    )

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(IceBackground)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        val isWide = maxWidth >= 720.dp

        val mainContent: @Composable () -> Unit = {
            Column(modifier = Modifier.fillMaxSize()) {
                Surface(color = NavyPrimary, tonalElevation = 4.dp) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        MyDoctorBrandMark(lightOnDark = true)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            StatusPill("ADMIN", MedicalBlueSoft, NavyPrimary)
                            IconButton(onClick = onOpenNotifications) {
                                BadgedBox(badge = { if (unreadAlerts > 0) Badge { Text(unreadAlerts.toString()) } }) {
                                    Icon(Icons.Filled.Notifications, contentDescription = strings.navAlerts, tint = PureWhite)
                                }
                            }
                            IconButton(onClick = onSignOut) {
                                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = strings.signOut, tint = PureWhite)
                            }
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
                    when (selectedTab) {
                        0 -> LazyColumn(
                            modifier = Modifier.fillMaxSize().widthIn(max = 960.dp),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            item {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(Icons.Filled.AdminPanelSettings, null, tint = MedicalBlue)
                                    Text("Global Operations Console", style = MaterialTheme.typography.headlineMedium, color = NavyPrimary)
                                }
                            }
                            item {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    KpiTile("Total Users", allUsers.size.toString(), Modifier.weight(1f))
                                    KpiTile("Doctors / Patients", "$totalDoctors / $totalPatients", Modifier.weight(1f))
                                }
                            }
                            item {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    KpiTile("Pending Verifications", pendingDoctors.size.toString(), Modifier.weight(1f))
                                    KpiTile("Approved / Rejected", "$approvedDoctors / $rejectedDoctors", Modifier.weight(1f))
                                }
                            }
                            item {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    KpiTile("Active Subscriptions", activeSubs.toString(), Modifier.weight(1f))
                                    KpiTile("Confirmed Revenue", "$${confirmedRevenueUsd.toInt()} USD", Modifier.weight(1f))
                                }
                            }
                            item {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    KpiTile("Total Appointments", allAppointments.size.toString(), Modifier.weight(1f))
                                    KpiTile("Pending Payments", pendingPayments.size.toString(), Modifier.weight(1f))
                                }
                            }
                            item {
                                Text("Moderation — Reviews (${allReviews.size})", style = MaterialTheme.typography.titleLarge, color = NavyPrimary)
                            }
                            items(allReviews, key = { it.id }) { rev ->
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = if (rev.isReported) DangerRoseSoft else PureWhite,
                                    border = BorderStroke(1.dp, HairlineBorder)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                Text("${rev.patientName} • ${rev.rating}★", style = MaterialTheme.typography.titleMedium, color = NavyPrimary)
                                                if (rev.isReported) StatusPill("REPORTED", DangerRose, PureWhite)
                                            }
                                            Text(rev.comment, style = MaterialTheme.typography.bodyMedium, color = InkSecondary)
                                        }
                                        IconButton(onClick = { onDeleteReview(rev.id, rev.doctorUserId) }) {
                                            Icon(Icons.Filled.Delete, contentDescription = "Delete review", tint = DangerRose)
                                        }
                                    }
                                }
                            }
                        }

                        1 -> LazyColumn(
                            modifier = Modifier.fillMaxSize().widthIn(max = 900.dp),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            item {
                                Text("Pending Doctor Verifications (${pendingDoctors.size})", style = MaterialTheme.typography.titleLarge, color = NavyPrimary)
                            }
                            if (pendingDoctors.isEmpty()) {
                                item { EmptyStateCard("Verification queue clear", "All submitted doctor credentials have been reviewed.") }
                            } else {
                                items(pendingDoctors, key = { it.user.id }) { doc ->
                                    val docs = allDocuments.filter { it.doctorUserId == doc.user.id }
                                    Surface(
                                        shape = RoundedCornerShape(20.dp),
                                        color = PureWhite,
                                        border = BorderStroke(1.dp, HairlineBorder)
                                    ) {
                                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Text(doc.user.fullName, style = MaterialTheme.typography.titleLarge, color = NavyPrimary)
                                            Text("${doc.profile.specialty} • ${doc.profile.medicalDegree} • ${doc.profile.university}", style = MaterialTheme.typography.bodyMedium, color = MedicalBlue)
                                            Text("${doc.user.city}, ${doc.user.country} • ${doc.user.email}", style = MaterialTheme.typography.labelMedium, color = InkSecondary)
                                            Text("Private Vault Docs (${docs.size}): ${docs.joinToString { "${it.docType.name}: ${it.fileName}" }.ifBlank { "None attached" }}", style = MaterialTheme.typography.labelSmall, color = InkSecondary)
                                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                                Button(
                                                    onClick = { onReviewDoctor(doc.user.id, true, "") },
                                                    colors = ButtonDefaults.buttonColors(containerColor = VerifiedEmerald),
                                                    shape = RoundedCornerShape(12.dp),
                                                    modifier = Modifier.testTag("admin_approve_doc_${doc.user.id}")
                                                ) { Text(strings.approve) }
                                                OutlinedButton(
                                                    onClick = { rejectDoctorId = doc.user.id },
                                                    shape = RoundedCornerShape(12.dp)
                                                ) { Text(strings.reject, color = DangerRose) }
                                            }
                                        }
                                    }
                                }
                            }

                            item {
                                Text("Pending Payment Confirmations (${pendingPayments.size})", style = MaterialTheme.typography.titleLarge, color = NavyPrimary)
                                Text("Confirm only after Stripe / bank settlement is verified.", style = MaterialTheme.typography.bodyMedium, color = InkSecondary)
                            }
                            if (pendingPayments.isEmpty()) {
                                item { EmptyStateCard("No pending payments", "All doctor payments have been reconciled.") }
                            } else {
                                items(pendingPayments, key = { it.id }) { pay ->
                                    Surface(
                                        shape = RoundedCornerShape(20.dp),
                                        color = PureWhite,
                                        border = BorderStroke(1.dp, PendingAmber.copy(alpha = 0.5f))
                                    ) {
                                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                                Text(pay.doctorName, style = MaterialTheme.typography.titleMedium, color = NavyPrimary)
                                                StatusPill("$${pay.amountUsd.toInt()} USD", PendingAmberSoft, PendingAmber)
                                            }
                                            Text("${pay.planTier.name} (${pay.billingCycle.name}) • ${pay.paymentMethod.label} • Ref: ${pay.referenceCode}", style = MaterialTheme.typography.labelMedium, color = InkSecondary)
                                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                                Button(
                                                    onClick = { onConfirmPayment(pay.id, true) },
                                                    colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary),
                                                    shape = RoundedCornerShape(12.dp),
                                                    modifier = Modifier.testTag("admin_confirm_pay_${pay.id}")
                                                ) { Text("Confirm & Activate Plan") }
                                                OutlinedButton(
                                                    onClick = { onConfirmPayment(pay.id, false) },
                                                    shape = RoundedCornerShape(12.dp)
                                                ) { Text("Decline", color = DangerRose) }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        2 -> LazyColumn(
                            modifier = Modifier.fillMaxSize().widthIn(max = 900.dp),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            item {
                                Text("Manage Users & Accounts (${allUsers.size})", style = MaterialTheme.typography.headlineMedium, color = NavyPrimary)
                            }
                            items(allUsers, key = { it.id }) { u ->
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = PureWhite,
                                    border = BorderStroke(1.dp, HairlineBorder)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                                Text(u.fullName, style = MaterialTheme.typography.titleMedium, color = NavyPrimary)
                                                StatusPill(u.role.name, MedicalBlueSoft, MedicalBlue)
                                                if (u.isSuspended) StatusPill("SUSPENDED", DangerRoseSoft, DangerRose)
                                            }
                                            Text("${u.email} • ${u.city}, ${u.country}", style = MaterialTheme.typography.labelSmall, color = InkSecondary)
                                        }
                                        if (u.id != admin.id) {
                                            OutlinedButton(
                                                onClick = { onToggleSuspend(u.id, !u.isSuspended) },
                                                shape = RoundedCornerShape(12.dp)
                                            ) {
                                                Text(if (u.isSuspended) "Reactivate" else "Suspend", color = if (u.isSuspended) VerifiedEmerald else DangerRose)
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        3 -> {
                            var newSpecialty by remember { mutableStateOf("") }
                            var newCountry by remember { mutableStateOf("") }
                            var newCity by remember { mutableStateOf("") }

                            LazyColumn(
                                modifier = Modifier.fillMaxSize().widthIn(max = 900.dp),
                                contentPadding = PaddingValues(16.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                item {
                                    Text("Subscription Pricing & Limits", style = MaterialTheme.typography.titleLarge, color = NavyPrimary)
                                }
                                items(plans, key = { it.tier.name }) { plan ->
                                    Surface(
                                        shape = RoundedCornerShape(18.dp),
                                        color = PureWhite,
                                        border = BorderStroke(1.dp, HairlineBorder)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text("${plan.displayName} — $${plan.monthlyPriceUsd.toInt()}/mo • $${plan.annualPriceUsd.toInt()}/yr", style = MaterialTheme.typography.titleMedium, color = NavyPrimary)
                                                Text("Limit: ${if (plan.monthlyAppointmentLimit < 0) "Unlimited" else plan.monthlyAppointmentLimit.toString()} requests/mo", style = MaterialTheme.typography.labelMedium, color = InkSecondary)
                                            }
                                            OutlinedButton(onClick = { editPlanTarget = plan }, shape = RoundedCornerShape(12.dp)) {
                                                Text("Configure")
                                            }
                                        }
                                    }
                                }

                                item {
                                    Surface(shape = RoundedCornerShape(20.dp), color = PureWhite, border = BorderStroke(1.dp, HairlineBorder)) {
                                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                            Text("Medical Specialties (${specialties.size})", style = MaterialTheme.typography.titleMedium, color = NavyPrimary)
                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                                OutlinedTextField(value = newSpecialty, onValueChange = { newSpecialty = it }, label = { Text("Add Specialty") }, singleLine = true, modifier = Modifier.weight(1f))
                                                Button(onClick = {
                                                    onAddReference("SPECIALTY", newSpecialty, "")
                                                    newSpecialty = ""
                                                }) { Text("Add") }
                                            }
                                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                                specialties.forEach { s ->
                                                    StatusPill(s.value, MedicalBlueSoft, NavyPrimary)
                                                }
                                            }
                                        }
                                    }
                                }

                                item {
                                    Surface(shape = RoundedCornerShape(20.dp), color = PureWhite, border = BorderStroke(1.dp, HairlineBorder)) {
                                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                            Text("Countries & Cities (${locations.size})", style = MaterialTheme.typography.titleMedium, color = NavyPrimary)
                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                                OutlinedTextField(value = newCountry, onValueChange = { newCountry = it }, label = { Text("Country") }, singleLine = true, modifier = Modifier.weight(1f))
                                                OutlinedTextField(value = newCity, onValueChange = { newCity = it }, label = { Text("City") }, singleLine = true, modifier = Modifier.weight(1f))
                                                Button(onClick = {
                                                    if (newCountry.isNotBlank() && newCity.isNotBlank()) {
                                                        onAddReference("LOCATION", "$newCountry | $newCity", newCountry)
                                                        newCountry = ""; newCity = ""
                                                    }
                                                }) { Text("Add") }
                                            }
                                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                                locations.forEach { loc ->
                                                    Surface(shape = RoundedCornerShape(50), color = VerifiedEmeraldSoft) {
                                                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(start = 10.dp, end = 4.dp, top = 2.dp, bottom = 2.dp)) {
                                                            Text(loc.value, style = MaterialTheme.typography.labelSmall, color = NavyPrimary)
                                                            IconButton(onClick = { onDeleteReference("LOCATION", loc.value) }) {
                                                                Icon(Icons.Filled.Delete, contentDescription = "Delete location", tint = DangerRose)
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

    rejectDoctorId?.let { targetId ->
        var reason by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { rejectDoctorId = null },
            title = { Text("Reject Verification") },
            text = {
                OutlinedTextField(
                    value = reason,
                    onValueChange = { reason = it },
                    label = { Text("Reason sent to doctor") },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onReviewDoctor(targetId, false, reason)
                        rejectDoctorId = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DangerRose)
                ) { Text("Confirm Reject") }
            },
            dismissButton = { TextButton(onClick = { rejectDoctorId = null }) { Text(strings.cancel) } }
        )
    }

    editPlanTarget?.let { plan ->
        var monthly by remember { mutableStateOf(plan.monthlyPriceUsd.toInt().toString()) }
        var annual by remember { mutableStateOf(plan.annualPriceUsd.toInt().toString()) }
        var limit by remember { mutableStateOf(plan.monthlyAppointmentLimit.toString()) }
        var features by remember { mutableStateOf(plan.featuresPipeSeparated) }
        AlertDialog(
            onDismissRequest = { editPlanTarget = null },
            title = { Text("Configure ${plan.displayName}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = monthly, onValueChange = { monthly = it.filter(Char::isDigit) }, label = { Text("Monthly USD") })
                    OutlinedTextField(value = annual, onValueChange = { annual = it.filter(Char::isDigit) }, label = { Text("Annual USD") })
                    OutlinedTextField(value = limit, onValueChange = { limit = it }, label = { Text("Monthly Limit (-1 = Unlimited)") })
                    OutlinedTextField(value = features, onValueChange = { features = it }, label = { Text("Features (pipe | separated)") }, minLines = 3)
                }
            },
            confirmButton = {
                Button(onClick = {
                    onUpdatePlan(
                        plan.copy(
                            monthlyPriceUsd = monthly.toDoubleOrNull() ?: plan.monthlyPriceUsd,
                            annualPriceUsd = annual.toDoubleOrNull() ?: plan.annualPriceUsd,
                            monthlyAppointmentLimit = limit.toIntOrNull() ?: plan.monthlyAppointmentLimit,
                            featuresPipeSeparated = features
                        )
                    )
                    editPlanTarget = null
                }) { Text(strings.save) }
            },
            dismissButton = { TextButton(onClick = { editPlanTarget = null }) { Text(strings.cancel) } }
        )
    }
}

package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.WorkHistory
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.db.DoctorListing
import com.example.data.db.ReviewEntity
import com.example.data.db.UserEntity
import com.example.data.model.DisplayCurrency
import com.example.data.model.PlanTier
import com.example.data.model.SubscriptionStatus
import com.example.data.model.VerificationStatus
import com.example.ui.components.DoctorAvatar
import com.example.ui.components.EmergencyDisclaimerBanner
import com.example.ui.components.PlanTierBadge
import com.example.ui.components.VerifiedBadge
import com.example.ui.i18n.AppStrings
import com.example.ui.theme.DangerRose
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.IceBackground
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.MedicalBlue
import com.example.ui.theme.MedicalBlueSoft
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.PureWhite
import com.example.ui.theme.StarGold
import com.example.ui.theme.VerifiedEmerald
import com.example.ui.theme.WhatsAppGreen
import com.example.ui.util.PlatformIntents
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DoctorProfileScreen(
    doctor: DoctorListing,
    currentUser: UserEntity?,
    strings: AppStrings,
    currency: DisplayCurrency,
    isFavorite: Boolean,
    reviews: List<ReviewEntity>,
    bookedSlotsForSelectedDate: List<String>,
    selectedDateIso: String,
    onSelectDate: (String) -> Unit,
    onToggleFavorite: () -> Unit,
    onBack: () -> Unit,
    onBookAppointment: (
        dateIso: String,
        timeSlot: String,
        phone: String,
        email: String,
        timezone: String,
        message: String
    ) -> Unit,
    onReportReview: (String) -> Unit
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val profile = doctor.profile
    val user = doctor.user

    val dates = remember {
        val isoFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val labelFmt = SimpleDateFormat("EEE d", Locale.getDefault())
        (0..6).map { offset ->
            val cal = Calendar.getInstance()
            cal.add(Calendar.DAY_OF_YEAR, offset)
            isoFmt.format(cal.time) to labelFmt.format(cal.time)
        }
    }
    val allTimeSlots = remember {
        listOf("09:00", "09:30", "10:30", "11:30", "13:00", "14:00", "15:30", "16:30")
    }

    var selectedSlot by remember { mutableStateOf("") }
    var contactPhone by remember(currentUser) { mutableStateOf(currentUser?.phone ?: "") }
    var contactEmail by remember(currentUser) { mutableStateOf(currentUser?.email ?: "") }
    var timezone by remember { mutableStateOf(profile.timezone) }
    var bookingMessage by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(IceBackground)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        // Header
        Surface(color = PureWhite, tonalElevation = 2.dp) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("doctor_detail_back")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.back, tint = NavyPrimary)
                }
                Text("Doctor Profile", style = MaterialTheme.typography.titleLarge, color = NavyPrimary)
                IconButton(onClick = onToggleFavorite) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                        contentDescription = "Save favorite",
                        tint = if (isFavorite) DangerRose else NavyPrimary
                    )
                }
            }
        }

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
                    .widthIn(max = 780.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Hero Profile Card
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = PureWhite,
                    border = BorderStroke(1.dp, HairlineBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            DoctorAvatar(
                                fullName = user.fullName,
                                profileImageUri = user.profileImageUri,
                                avatarPreset = profile.avatarPreset,
                                size = 86.dp
                            )
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    if (profile.verificationStatus == VerificationStatus.APPROVED) {
                                        VerifiedBadge(strings.verifiedBadge)
                                    }
                                    PlanTierBadge(profile.planTier, profile.subscriptionStatus)
                                }
                                Text(user.fullName, style = MaterialTheme.typography.headlineMedium, color = NavyPrimary)
                                Text(profile.specialty, style = MaterialTheme.typography.titleMedium, color = MedicalBlue)
                                if (profile.subSpecialty.isNotBlank()) {
                                    Text(profile.subSpecialty, style = MaterialTheme.typography.bodyMedium, color = InkSecondary)
                                }
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MedicalBlueSoft, RoundedCornerShape(14.dp))
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            StatBlock("Rating", if (profile.reviewCount > 0) "${String.format("%.1f", profile.ratingAvg)}★" else "New")
                            StatBlock("Experience", "${profile.yearsExperience} yrs")
                            StatBlock("Fee", currency.formatFromUsd(profile.consultationFeeUsd))
                            StatBlock("Views", profile.profileViews.toString())
                        }

                        Text(profile.biography, style = MaterialTheme.typography.bodyLarge, color = InkSecondary)

                        InfoRow(Icons.Filled.School, "${profile.medicalDegree} • ${profile.university}")
                        InfoRow(Icons.Filled.LocationOn, "${profile.clinicAddress}, ${user.city}, ${user.country}")
                        InfoRow(Icons.Filled.Language, "Languages: ${profile.languagesSpoken}")
                        InfoRow(Icons.Filled.WorkHistory, "${profile.availableDays} • ${profile.workingHours} (${profile.timezone})")

                        if (profile.clinicBranches.isNotBlank() && profile.planTier == PlanTier.PRO_MAX && profile.subscriptionStatus == SubscriptionStatus.ACTIVE) {
                            InfoRow(Icons.Filled.Apartment, "Branches: ${profile.clinicBranches}")
                        }
                        if (profile.teamMembers.isNotBlank()) {
                            InfoRow(Icons.Filled.WorkHistory, "Medical Team: ${profile.teamMembers}")
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = {
                                    PlatformIntents.openWhatsApp(
                                        context,
                                        profile.whatsappNumber,
                                        "Hello ${user.fullName}, I found your verified profile on MY DOCTOR."
                                    )
                                },
                                modifier = Modifier.weight(1f).height(48.dp),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen)
                            ) {
                                Text(strings.whatsapp, fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = {
                                    PlatformIntents.openEmail(
                                        context,
                                        user.email,
                                        "Inquiry via MY DOCTOR",
                                        "Hello ${user.fullName},"
                                    )
                                },
                                modifier = Modifier.weight(1f).height(48.dp),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(Icons.Filled.Email, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(strings.email)
                            }
                        }
                    }
                }

                // Appointment Booking Card (Prevents Double-Booking)
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = PureWhite,
                    border = BorderStroke(1.5.dp, MedicalBlue.copy(alpha = 0.3f))
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Filled.CalendarMonth, contentDescription = null, tint = MedicalBlue)
                            Text(strings.bookAppointment, style = MaterialTheme.typography.titleLarge, color = NavyPrimary)
                        }

                        Text("1. Select Available Date", style = MaterialTheme.typography.labelLarge, color = InkSecondary)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            dates.forEach { (iso, label) ->
                                FilterChip(
                                    selected = selectedDateIso == iso,
                                    onClick = {
                                        onSelectDate(iso)
                                        selectedSlot = ""
                                    },
                                    label = { Text(label) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = NavyPrimary,
                                        selectedLabelColor = PureWhite
                                    )
                                )
                            }
                        }

                        Text("2. Choose Time Slot (double-booking locked)", style = MaterialTheme.typography.labelLarge, color = InkSecondary)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            allTimeSlots.forEach { slot ->
                                val isBooked = bookedSlotsForSelectedDate.contains(slot)
                                FilterChip(
                                    selected = selectedSlot == slot && !isBooked,
                                    enabled = !isBooked,
                                    onClick = { selectedSlot = slot },
                                    label = { Text(if (isBooked) "$slot (Booked)" else slot) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MedicalBlue,
                                        selectedLabelColor = PureWhite
                                    )
                                )
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            OutlinedTextField(
                                value = contactPhone,
                                onValueChange = { contactPhone = it },
                                label = { Text("Phone / WhatsApp") },
                                singleLine = true,
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(14.dp)
                            )
                            OutlinedTextField(
                                value = timezone,
                                onValueChange = { timezone = it },
                                label = { Text("Time Zone") },
                                singleLine = true,
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(14.dp)
                            )
                        }
                        OutlinedTextField(
                            value = contactEmail,
                            onValueChange = { contactEmail = it },
                            label = { Text("Email Address") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp)
                        )
                        OutlinedTextField(
                            value = bookingMessage,
                            onValueChange = { bookingMessage = it },
                            label = { Text("Optional message / reason for visit") },
                            minLines = 2,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp)
                        )

                        Button(
                            onClick = {
                                if (selectedSlot.isNotBlank()) {
                                    onBookAppointment(selectedDateIso, selectedSlot, contactPhone, contactEmail, timezone, bookingMessage)
                                }
                            },
                            enabled = selectedSlot.isNotBlank(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("confirm_booking_btn"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary)
                        ) {
                            Text(
                                text = if (selectedSlot.isBlank()) "Select a time slot" else "Request $selectedDateIso • $selectedSlot",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // Patient Reviews
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = PureWhite,
                    border = BorderStroke(1.dp, HairlineBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("Patient Reviews (${reviews.size})", style = MaterialTheme.typography.titleLarge, color = NavyPrimary)
                        if (reviews.isEmpty()) {
                            Text("No reviews yet. Complete an appointment to leave verified feedback.", style = MaterialTheme.typography.bodyMedium, color = InkSecondary)
                        } else {
                            reviews.forEach { rev ->
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = IceBackground
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(rev.patientName, style = MaterialTheme.typography.titleMedium, color = NavyPrimary)
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                repeat(rev.rating) {
                                                    Icon(Icons.Filled.Star, contentDescription = null, tint = StarGold, modifier = Modifier.size(14.dp))
                                                }
                                                TextButton(onClick = { onReportReview(rev.id) }) {
                                                    Icon(Icons.Filled.Flag, contentDescription = "Report review", tint = InkMuted, modifier = Modifier.size(14.dp))
                                                }
                                            }
                                        }
                                        Text(rev.comment, style = MaterialTheme.typography.bodyMedium, color = InkSecondary)
                                    }
                                }
                            }
                        }
                    }
                }

                EmergencyDisclaimerBanner(text = strings.emergencyWarning)
            }
        }
    }
}

@Composable
private fun StatBlock(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = NavyPrimary)
        Text(label, style = MaterialTheme.typography.labelSmall, color = InkSecondary)
    }
}

@Composable
private fun InfoRow(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Icon(icon, contentDescription = null, tint = MedicalBlue, modifier = Modifier.size(17.dp))
        Text(text, style = MaterialTheme.typography.bodyMedium, color = NavyPrimary)
    }
}

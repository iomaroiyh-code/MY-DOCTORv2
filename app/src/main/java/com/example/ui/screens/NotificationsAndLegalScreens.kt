package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.db.NotificationEntity
import com.example.ui.components.EmergencyDisclaimerBanner
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.StatusPill
import com.example.ui.i18n.AppStrings
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.IceBackground
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.MedicalBlue
import com.example.ui.theme.MedicalBlueSoft
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.PureWhite
import com.example.ui.theme.VerifiedEmerald
import com.example.ui.theme.VerifiedEmeraldSoft
import com.example.ui.viewmodel.LegalDocType

@Composable
fun NotificationsScreen(
    strings: AppStrings,
    notifications: List<NotificationEntity>,
    onBack: () -> Unit,
    onMarkRead: (String) -> Unit,
    onMarkAllRead: () -> Unit
) {
    BackHandler { onBack() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(IceBackground)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        Surface(color = PureWhite, tonalElevation = 2.dp) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.back, tint = NavyPrimary)
                }
                Text(strings.navAlerts, style = MaterialTheme.typography.titleLarge, color = NavyPrimary)
                TextButton(onClick = onMarkAllRead) {
                    Icon(Icons.Filled.DoneAll, contentDescription = "Mark all read")
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("All")
                }
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 780.dp)
                .align(Alignment.CenterHorizontally),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (notifications.isEmpty()) {
                item {
                    EmptyStateCard("No notifications yet", "Appointment confirmations, verification updates, and billing reminders appear here.")
                }
            } else {
                items(notifications, key = { it.id }) { n ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onMarkRead(n.id) },
                        shape = RoundedCornerShape(18.dp),
                        color = if (n.isRead) PureWhite else MedicalBlueSoft,
                        border = BorderStroke(1.dp, if (n.isRead) HairlineBorder else MedicalBlue.copy(alpha = 0.35f))
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = n.title,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = if (n.isRead) FontWeight.SemiBold else FontWeight.Bold
                                    ),
                                    color = NavyPrimary,
                                    modifier = Modifier.weight(1f)
                                )
                                StatusPill(
                                    text = n.channel.name.replace('_', ' '),
                                    containerColor = if (n.channel.name.contains("WHATSAPP")) VerifiedEmeraldSoft else PureWhite,
                                    contentColor = if (n.channel.name.contains("WHATSAPP")) VerifiedEmerald else MedicalBlue
                                )
                            }
                            Text(n.message, style = MaterialTheme.typography.bodyMedium, color = InkSecondary)
                            StatusPill(n.category.name, PureWhite, NavyPrimary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LegalDocumentScreen(
    docType: LegalDocType,
    strings: AppStrings,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val (title, sections) = when (docType) {
        LegalDocType.PRIVACY -> strings.privacyPolicy to listOf(
            "Data Minimization & Medical Privacy" to "MY DOCTOR collects only the personal and appointment contact information strictly required to coordinate consultations between patients and verified specialists.",
            "Private Verification Documents" to "Doctor licenses, medical degree certificates, and government identity documents are stored privately and are never exposed publicly to patients or third parties. Only the submitting doctor and authorized administrators may review them.",
            "Role-Based Access Control" to "Doctors only see patient details relevant to their own appointment requests. Passwords are stored using salted SHA-256 hashing. When Firebase or a cloud backend is connected, enforce equivalent server-side security rules."
        )
        LegalDocType.TERMS -> strings.termsOfService to listOf(
            "Doctor Verification Requirement" to "No doctor profile is listed publicly or permitted to display a Verified badge until an authorized MY DOCTOR administrator approves their submitted credentials.",
            "Official Subscription Pricing" to "Doctor subscriptions are billed in USD at the official rates: BASIC ($20/month or $240/year), PRO ($50/month or $600/year), and PRO MAX ($200/month or $2400/year). Paid plan benefits activate only after confirmed payment verification.",
            "Cancellations & Fair Use" to "Doctors may upgrade, downgrade, renew, or cancel recurring subscriptions at any time. Unlimited appointment requests on PRO MAX remain subject to reasonable anti-abuse fair-use safeguards."
        )
        LegalDocType.MEDICAL_DISCLAIMER -> strings.medicalDisclaimer to listOf(
            "Not an Emergency Service" to "MY DOCTOR is an appointment discovery and scheduling platform — NOT an emergency medical service. If you are experiencing a medical emergency, chest pain, severe bleeding, or a life-threatening condition, call your local emergency number immediately.",
            "Independent Medical Professionals" to "Medical advice, diagnoses, and treatments are provided solely by independent healthcare professionals listed on the platform. MY DOCTOR verifies submitted credentials at onboarding but does not practice medicine.",
            "International Time Zones & Tele-Consults" to "Always double-check both the clinic's local time zone and your device time zone before confirming an appointment request."
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(IceBackground)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        Surface(color = PureWhite, tonalElevation = 2.dp) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.back, tint = NavyPrimary)
                }
                Text(title, style = MaterialTheme.typography.titleLarge, color = NavyPrimary)
                Spacer(modifier = Modifier.width(48.dp))
            }
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().widthIn(max = 760.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                EmergencyDisclaimerBanner(text = strings.emergencyWarning)
                sections.forEach { (heading, body) ->
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = PureWhite,
                        border = BorderStroke(1.dp, HairlineBorder)
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(heading, style = MaterialTheme.typography.titleMedium, color = NavyPrimary)
                            Text(body, style = MaterialTheme.typography.bodyMedium, color = InkSecondary)
                        }
                    }
                }
            }
        }
    }
}

package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.MedicalInformation
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Workspaces
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.db.DoctorListing
import com.example.data.db.SubscriptionPlanConfigEntity
import com.example.data.model.AppLanguage
import com.example.data.model.BillingCycle
import com.example.data.model.DisplayCurrency
import com.example.ui.components.CurrencyMenuButton
import com.example.ui.components.EmergencyDisclaimerBanner
import com.example.ui.components.LanguageMenuButton
import com.example.ui.components.MyDoctorBrandMark
import com.example.ui.components.SubscriptionPlanCard
import com.example.ui.i18n.AppStrings
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.IceBackground
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.MedicalBlue
import com.example.ui.theme.MedicalBlueBright
import com.example.ui.theme.MedicalBlueSoft
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.PureWhite
import com.example.ui.theme.VerifiedEmerald
import com.example.ui.viewmodel.LegalDocType

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LandingScreen(
    strings: AppStrings,
    language: AppLanguage,
    currency: DisplayCurrency,
    plans: List<SubscriptionPlanConfigEntity>,
    verifiedDoctors: List<DoctorListing>,
    onLanguageChange: (AppLanguage) -> Unit,
    onCurrencyChange: (DisplayCurrency) -> Unit,
    onContinuePatient: () -> Unit,
    onRegisterDoctor: () -> Unit,
    onSignIn: () -> Unit,
    onOpenLegal: (LegalDocType) -> Unit
) {
    var billingCycle by remember { mutableStateOf(BillingCycle.MONTHLY) }
    val scroll = rememberScrollState()

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(IceBackground)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        val isWide = maxWidth >= 780.dp

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scroll),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 1120.dp)
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // Top Brand Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MyDoctorBrandMark()
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        LanguageMenuButton(language, onLanguageChange)
                        CurrencyMenuButton(currency, onCurrencyChange)
                        TextButton(
                            onClick = onSignIn,
                            modifier = Modifier.testTag("landing_sign_in_button")
                        ) {
                            Text(strings.signIn, fontWeight = FontWeight.SemiBold, color = NavyPrimary)
                        }
                    }
                }

                // Editorial Hero Banner with Generated Architectural Photography
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(if (isWide) 320.dp else 300.dp)
                        .clip(RoundedCornerShape(28.dp))
                        .background(NavyPrimary)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_hero_medical_1797785766265),
                        contentDescription = "Global medical network atrium",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        NavyDeep.copy(alpha = 0.92f),
                                        NavyPrimary.copy(alpha = 0.78f),
                                        MedicalBlue.copy(alpha = 0.38f)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color.White.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.28f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.VerifiedUser,
                                    contentDescription = null,
                                    tint = Color(0xFF6EE7B7),
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = strings.tagline,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = PureWhite
                                )
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = strings.verifiedGlobalDoctors,
                                style = MaterialTheme.typography.displayLarge.copy(
                                    fontSize = if (isWide) 38.sp else 28.sp,
                                    lineHeight = if (isWide) 44.sp else 34.sp
                                ),
                                color = PureWhite
                            )
                            Text(
                                text = strings.heroSubtitle,
                                style = MaterialTheme.typography.bodyLarge,
                                color = Color(0xFFE2E8F0),
                                modifier = Modifier.widthIn(max = 580.dp)
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                                Text(
                                    text = "${verifiedDoctors.size}+ Verified Experts",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color(0xFF93C5FD)
                                )
                                Text(
                                    text = "EN • العربية • FR",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color(0xFFCBD5E1)
                                )
                            }
                        }
                    }
                }

                // Primary Two Clear Registration Options
                if (isWide) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        RegistrationOptionCard(
                            title = strings.continuePatient,
                            subtitle = "Search verified doctors worldwide, filter by specialty & country, book appointments, save favorites, and leave reviews.",
                            icon = Icons.Filled.PersonAdd,
                            isPrimary = true,
                            buttonText = strings.continuePatient,
                            testTag = "continue_as_patient_btn",
                            onClick = onContinuePatient,
                            modifier = Modifier.weight(1f)
                        )
                        RegistrationOptionCard(
                            title = strings.registerDoctor,
                            subtitle = "4-step onboarding: Personal info, credentials, private license verification, and official monthly or annual subscription plans.",
                            icon = Icons.Filled.MedicalInformation,
                            isPrimary = false,
                            buttonText = strings.registerDoctor,
                            testTag = "register_as_doctor_btn",
                            onClick = onRegisterDoctor,
                            modifier = Modifier.weight(1f)
                        )
                    }
                } else {
                    RegistrationOptionCard(
                        title = strings.continuePatient,
                        subtitle = "Search verified specialists worldwide, book appointments across time zones, and manage your visits.",
                        icon = Icons.Filled.PersonAdd,
                        isPrimary = true,
                        buttonText = strings.continuePatient,
                        testTag = "continue_as_patient_btn",
                        onClick = onContinuePatient
                    )
                    RegistrationOptionCard(
                        title = strings.registerDoctor,
                        subtitle = "Complete your 4-step verification & pick BASIC ($20/mo), PRO ($50/mo), or PRO MAX ($200/mo).",
                        icon = Icons.Filled.MedicalInformation,
                        isPrimary = false,
                        buttonText = strings.registerDoctor,
                        testTag = "register_as_doctor_btn",
                        onClick = onRegisterDoctor
                    )
                }

                // Trust Strip
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = PureWhite,
                    border = BorderStroke(1.dp, HairlineBorder)
                ) {
                    FlowRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        TrustPill(Icons.Filled.VerifiedUser, "Mandatory Admin Verification")
                        TrustPill(Icons.Filled.Security, "Private Credential Vault")
                        TrustPill(Icons.Filled.Workspaces, "Multi-Timezone Booking")
                    }
                }

                // Official Doctor Subscription Plans Preview
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.officialPlansTitle,
                                style = MaterialTheme.typography.headlineMedium,
                                color = NavyPrimary
                            )
                            Text(
                                text = strings.officialPlansSubtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = InkSecondary
                            )
                        }
                    }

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
                    Text(
                        text = strings.billedInUsd,
                        style = MaterialTheme.typography.labelSmall,
                        color = MedicalBlue
                    )

                    if (isWide && plans.size == 3) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            plans.forEach { plan ->
                                SubscriptionPlanCard(
                                    plan = plan,
                                    billingCycle = billingCycle,
                                    currency = currency,
                                    strings = strings,
                                    isSelected = false,
                                    actionLabel = strings.registerDoctor,
                                    onSelect = onRegisterDoctor,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    } else {
                        plans.forEach { plan ->
                            SubscriptionPlanCard(
                                plan = plan,
                                billingCycle = billingCycle,
                                currency = currency,
                                strings = strings,
                                isSelected = false,
                                actionLabel = strings.registerDoctor,
                                onSelect = onRegisterDoctor
                            )
                        }
                    }
                }

                // Compliance & Emergency Notice Footer
                EmergencyDisclaimerBanner(text = strings.emergencyWarning)

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = MedicalBlueSoft
                ) {
                    Text(
                        text = strings.localSandboxNotice,
                        style = MaterialTheme.typography.labelSmall,
                        color = NavyPrimary,
                        modifier = Modifier.padding(12.dp)
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 24.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = { onOpenLegal(LegalDocType.PRIVACY) }) {
                        Text(strings.privacyPolicy, color = InkSecondary)
                    }
                    Text("•", color = InkSecondary)
                    TextButton(onClick = { onOpenLegal(LegalDocType.TERMS) }) {
                        Text(strings.termsOfService, color = InkSecondary)
                    }
                    Text("•", color = InkSecondary)
                    TextButton(onClick = { onOpenLegal(LegalDocType.MEDICAL_DISCLAIMER) }) {
                        Text(strings.medicalDisclaimer, color = InkSecondary)
                    }
                }
            }
        }
    }
}

@Composable
private fun RegistrationOptionCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isPrimary: Boolean,
    buttonText: String,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = if (isPrimary) MedicalBlue else PureWhite,
        border = if (isPrimary) null else BorderStroke(1.5.dp, NavyPrimary.copy(alpha = 0.16f)),
        tonalElevation = 2.dp
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (isPrimary) Color.White.copy(alpha = 0.18f) else MedicalBlueSoft),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (isPrimary) PureWhite else MedicalBlue,
                    modifier = Modifier.size(24.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                color = if (isPrimary) PureWhite else NavyPrimary
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = if (isPrimary) Color(0xFFE0EEFF) else InkSecondary
            )
            if (isPrimary) {
                Button(
                    onClick = onClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag(testTag),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PureWhite,
                        contentColor = NavyPrimary
                    )
                ) {
                    Text(buttonText, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                }
            } else {
                OutlinedButton(
                    onClick = onClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag(testTag),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.5.dp, NavyPrimary),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = NavyPrimary)
                ) {
                    Text(buttonText, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@Composable
private fun TrustPill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(icon, contentDescription = null, tint = VerifiedEmerald, modifier = Modifier.size(18.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = NavyPrimary
        )
    }
}

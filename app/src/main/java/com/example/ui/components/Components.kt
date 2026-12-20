package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.db.DoctorListing
import com.example.data.db.SubscriptionPlanConfigEntity
import com.example.data.model.AppLanguage
import com.example.data.model.BillingCycle
import com.example.data.model.DisplayCurrency
import com.example.data.model.PlanTier
import com.example.data.model.SubscriptionStatus
import com.example.data.model.VerificationStatus
import com.example.ui.i18n.AppStrings
import com.example.ui.theme.DangerRose
import com.example.ui.theme.DangerRoseSoft
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.MedicalBlue
import com.example.ui.theme.MedicalBlueBright
import com.example.ui.theme.MedicalBlueSoft
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.PendingAmber
import com.example.ui.theme.PendingAmberSoft
import com.example.ui.theme.ProGold
import com.example.ui.theme.ProGoldSoft
import com.example.ui.theme.PureWhite
import com.example.ui.theme.StarGold
import com.example.ui.theme.SurfaceMuted
import com.example.ui.theme.VerifiedEmerald
import com.example.ui.theme.VerifiedEmeraldSoft

@Composable
fun MyDoctorBrandMark(
    modifier: Modifier = Modifier,
    lightOnDark: Boolean = false
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_launcher_mark),
            contentDescription = "MY DOCTOR Emblem",
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(10.dp)),
            contentScale = ContentScale.Crop
        )
        Column {
            Text(
                text = "MY DOCTOR",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp
                ),
                color = if (lightOnDark) PureWhite else NavyPrimary
            )
            Text(
                text = "GLOBAL CARE",
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.4.sp),
                color = if (lightOnDark) Color(0xFFB3D1F5) else MedicalBlue
            )
        }
    }
}

@Composable
fun DoctorAvatar(
    fullName: String,
    profileImageUri: String?,
    avatarPreset: String,
    size: Dp = 64.dp,
    modifier: Modifier = Modifier
) {
    val presetRes = when (avatarPreset) {
        "female_cardio" -> R.drawable.img_doc_female_cardio_1797785766911
        "male_neuro" -> R.drawable.img_doc_male_neuro_1797785768003
        "female_peds" -> R.drawable.img_doc_female_peds_1797785767133
        else -> null
    }
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.linearGradient(listOf(NavyPrimary, MedicalBlue))
            )
            .border(1.dp, HairlineBorder, RoundedCornerShape(18.dp)),
        contentAlignment = Alignment.Center
    ) {
        when {
            !profileImageUri.isNullOrBlank() -> {
                AsyncImage(
                    model = profileImageUri,
                    contentDescription = fullName,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }
            presetRes != null -> {
                Image(
                    painter = painterResource(id = presetRes),
                    contentDescription = fullName,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }
            else -> {
                val initials = fullName
                    .removePrefix("Dr.")
                    .trim()
                    .split(" ")
                    .filter { it.isNotBlank() }
                    .take(2)
                    .joinToString("") { it.first().uppercase() }
                    .ifBlank { "DR" }
                Text(
                    text = initials,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = PureWhite
                )
            }
        }
    }
}

@Composable
fun VerifiedBadge(label: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = VerifiedEmeraldSoft
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Verified,
                contentDescription = label,
                tint = VerifiedEmerald,
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = VerifiedEmerald,
                maxLines = 1
            )
        }
    }
}

@Composable
fun StatusPill(
    text: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = containerColor
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = contentColor,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
            maxLines = 1
        )
    }
}

@Composable
fun PlanTierBadge(
    tier: PlanTier,
    status: SubscriptionStatus,
    modifier: Modifier = Modifier
) {
    if (status != SubscriptionStatus.ACTIVE || tier == PlanTier.NONE || tier == PlanTier.BASIC) return
    val isMax = tier == PlanTier.PRO_MAX
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = if (isMax) NavyPrimary else MedicalBlueSoft,
        border = if (isMax) BorderStroke(1.dp, StarGold.copy(alpha = 0.6f)) else null
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.WorkspacePremium,
                contentDescription = tier.name,
                tint = if (isMax) StarGold else MedicalBlue,
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = if (isMax) "PRO MAX" else "PRO",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = if (isMax) PureWhite else MedicalBlue,
                maxLines = 1
            )
        }
    }
}

@Composable
fun LanguageMenuButton(
    current: AppLanguage,
    onSelect: (AppLanguage) -> Unit,
    lightOnDark: Boolean = false
) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        TextButton(
            onClick = { expanded = true },
            modifier = Modifier.testTag("language_selector_button")
        ) {
            Icon(
                imageVector = Icons.Filled.Language,
                contentDescription = "Language",
                tint = if (lightOnDark) PureWhite else NavyPrimary,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = current.code.uppercase(),
                style = MaterialTheme.typography.labelLarge,
                color = if (lightOnDark) PureWhite else NavyPrimary
            )
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            AppLanguage.entries.forEach { lang ->
                DropdownMenuItem(
                    text = { Text(lang.nativeName) },
                    onClick = {
                        onSelect(lang)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
fun CurrencyMenuButton(
    current: DisplayCurrency,
    onSelect: (DisplayCurrency) -> Unit,
    lightOnDark: Boolean = false
) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        TextButton(
            onClick = { expanded = true },
            modifier = Modifier.testTag("currency_selector_button")
        ) {
            Icon(
                imageVector = Icons.Filled.Public,
                contentDescription = "Currency",
                tint = if (lightOnDark) PureWhite else MedicalBlue,
                modifier = Modifier.size(17.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = current.code,
                style = MaterialTheme.typography.labelLarge,
                color = if (lightOnDark) PureWhite else NavyPrimary
            )
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            DisplayCurrency.entries.forEach { c ->
                DropdownMenuItem(
                    text = { Text("${c.code} (${c.symbol.trim()})") },
                    onClick = {
                        onSelect(c)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
fun DoctorCard(
    listing: DoctorListing,
    strings: AppStrings,
    currency: DisplayCurrency,
    isFavorite: Boolean,
    showFavoriteAction: Boolean,
    onToggleFavorite: () -> Unit,
    onViewProfile: () -> Unit,
    onBookAppointment: () -> Unit,
    modifier: Modifier = Modifier
) {
    val profile = listing.profile
    val user = listing.user
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("doctor_card_${user.id}")
            .clickable { onViewProfile() },
        shape = RoundedCornerShape(22.dp),
        color = PureWhite,
        border = BorderStroke(
            width = if (profile.planTier == PlanTier.PRO_MAX && profile.subscriptionStatus == SubscriptionStatus.ACTIVE) 1.5.dp else 1.dp,
            color = if (profile.planTier == PlanTier.PRO_MAX && profile.subscriptionStatus == SubscriptionStatus.ACTIVE) {
                MedicalBlue.copy(alpha = 0.45f)
            } else HairlineBorder
        ),
        tonalElevation = 1.dp
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                DoctorAvatar(
                    fullName = user.fullName,
                    profileImageUri = user.profileImageUri,
                    avatarPreset = profile.avatarPreset,
                    size = 68.dp
                )
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (profile.verificationStatus == VerificationStatus.APPROVED) {
                            VerifiedBadge(label = strings.verifiedBadge)
                        } else {
                            StatusPill(strings.pendingBadge, PendingAmberSoft, PendingAmber)
                        }
                        PlanTierBadge(tier = profile.planTier, status = profile.subscriptionStatus)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = user.fullName,
                        style = MaterialTheme.typography.titleLarge,
                        color = NavyPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = profile.specialty,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MedicalBlue,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.LocationOn,
                            contentDescription = null,
                            tint = InkMuted,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "${user.city}, ${user.country}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                if (showFavoriteAction) {
                    IconButton(
                        onClick = onToggleFavorite,
                        modifier = Modifier.testTag("favorite_btn_${user.id}")
                    ) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                            contentDescription = "Save favorite",
                            tint = if (isFavorite) DangerRose else InkMuted
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(SurfaceMuted)
                    .padding(horizontal = 12.dp, vertical = 9.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(Icons.Filled.Star, contentDescription = null, tint = StarGold, modifier = Modifier.size(16.dp))
                    Text(
                        text = if (profile.reviewCount > 0) String.format("%.1f (%d)", profile.ratingAvg, profile.reviewCount) else "New",
                        style = MaterialTheme.typography.labelLarge,
                        color = NavyPrimary
                    )
                }
                Text(
                    text = "${profile.yearsExperience} ${strings.yearsExp}",
                    style = MaterialTheme.typography.labelMedium,
                    color = InkSecondary
                )
                Text(
                    text = if (profile.consultationFeeUsd > 0) currency.formatFromUsd(profile.consultationFeeUsd) else "—",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = NavyPrimary
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(Icons.Filled.Schedule, contentDescription = null, tint = VerifiedEmerald, modifier = Modifier.size(14.dp))
                Text(
                    text = "${profile.availableDays.replace(",", ", ")} • ${profile.workingHours} (${profile.timezone})",
                    style = MaterialTheme.typography.labelSmall,
                    color = InkSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onViewProfile,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("view_profile_${user.id}"),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, MedicalBlue.copy(alpha = 0.4f))
                ) {
                    Text(strings.viewProfile, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Button(
                    onClick = onBookAppointment,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("book_appointment_${user.id}"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary)
                ) {
                    Text(strings.bookAppointment, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

@Composable
fun SubscriptionPlanCard(
    plan: SubscriptionPlanConfigEntity,
    billingCycle: BillingCycle,
    currency: DisplayCurrency,
    strings: AppStrings,
    isSelected: Boolean,
    isCurrentActive: Boolean = false,
    actionLabel: String? = null,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isProMax = plan.tier == PlanTier.PRO_MAX
    val isPro = plan.tier == PlanTier.PRO
    val priceUsd = if (billingCycle == BillingCycle.MONTHLY) plan.monthlyPriceUsd else plan.annualPriceUsd
    val containerColor = if (isProMax) NavyPrimary else PureWhite
    val primaryText = if (isProMax) PureWhite else NavyPrimary
    val secondaryText = if (isProMax) Color(0xFFCBD5E1) else InkSecondary
    val accent = if (isProMax) StarGold else MedicalBlue

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("plan_card_${plan.tier.name}")
            .clickable { onSelect() },
        shape = RoundedCornerShape(24.dp),
        color = containerColor,
        border = BorderStroke(
            width = if (isSelected) 2.5.dp else 1.dp,
            color = when {
                isSelected -> if (isProMax) StarGold else MedicalBlue
                isPro -> MedicalBlue.copy(alpha = 0.4f)
                isProMax -> NavyDeep
                else -> HairlineBorder
            }
        ),
        tonalElevation = if (isProMax) 6.dp else 2.dp
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = plan.displayName,
                        style = MaterialTheme.typography.headlineMedium,
                        color = primaryText
                    )
                    if (isCurrentActive) {
                        StatusPill("Active", VerifiedEmeraldSoft, VerifiedEmerald)
                    } else if (isPro) {
                        StatusPill("Popular", MedicalBlueSoft, MedicalBlue)
                    } else if (isProMax) {
                        StatusPill("Priority", ProGoldSoft, ProGold)
                    }
                }
                if (isSelected) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = "Selected",
                        tint = accent,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "$${priceUsd.toInt()} USD",
                    style = MaterialTheme.typography.displayLarge.copy(fontSize = 30.sp),
                    color = primaryText
                )
                Text(
                    text = if (billingCycle == BillingCycle.MONTHLY) strings.perMonth else strings.perYear,
                    style = MaterialTheme.typography.bodyMedium,
                    color = secondaryText,
                    modifier = Modifier.padding(bottom = 5.dp)
                )
            }
            if (currency != DisplayCurrency.USD) {
                Text(
                    text = "≈ ${currency.formatFromUsd(priceUsd)} ${currency.code} (display estimate)",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isProMax) Color(0xFF93C5FD) else MedicalBlue
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = if (plan.monthlyAppointmentLimit < 0) {
                    "Unlimited appointment requests (fair-use)"
                } else {
                    "Up to ${plan.monthlyAppointmentLimit} appointment requests / month"
                },
                style = MaterialTheme.typography.labelMedium,
                color = if (isProMax) StarGold else VerifiedEmerald
            )

            Spacer(modifier = Modifier.height(14.dp))

            val features = plan.featuresPipeSeparated.split("|").filter { it.isNotBlank() }
            features.forEach { feature ->
                Row(
                    modifier = Modifier.padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = null,
                        tint = if (isProMax) StarGold else MedicalBlue,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = feature,
                        style = MaterialTheme.typography.bodyMedium,
                        color = primaryText
                    )
                }
            }

            if (actionLabel != null) {
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = onSelect,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isProMax) MedicalBlueBright else NavyPrimary,
                        contentColor = PureWhite
                    )
                ) {
                    Text(actionLabel)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GlobalRegionMapCard(
    availableCountries: List<String>,
    selectedCountry: String,
    doctorCountsByCountry: Map<String, Int>,
    strings: AppStrings,
    onSelectCountry: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = NavyPrimary,
        tonalElevation = 3.dp
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Filled.Public, contentDescription = null, tint = Color(0xFF93C5FD), modifier = Modifier.size(18.dp))
                Text(
                    text = "Global Medical Network",
                    style = MaterialTheme.typography.titleMedium,
                    color = PureWhite
                )
            }
            Spacer(modifier = Modifier.height(10.dp))

            // Stylized interactive world map hub visualization
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFF0E294D))
            ) {
                val w = size.width
                val h = size.height

                // Latitude / Longitude subtle grid
                for (i in 1..4) {
                    drawLine(
                        color = Color.White.copy(alpha = 0.06f),
                        start = Offset(0f, h * i / 5f),
                        end = Offset(w, h * i / 5f),
                        strokeWidth = 1f
                    )
                }
                for (i in 1..7) {
                    drawLine(
                        color = Color.White.copy(alpha = 0.06f),
                        start = Offset(w * i / 8f, 0f),
                        end = Offset(w * i / 8f, h),
                        strokeWidth = 1f
                    )
                }

                // Simplified continental silhouettes
                val americas = Path().apply {
                    moveTo(w * 0.14f, h * 0.25f)
                    lineTo(w * 0.26f, h * 0.22f)
                    lineTo(w * 0.24f, h * 0.45f)
                    lineTo(w * 0.29f, h * 0.62f)
                    lineTo(w * 0.25f, h * 0.85f)
                    lineTo(w * 0.20f, h * 0.66f)
                    lineTo(w * 0.16f, h * 0.48f)
                    close()
                }
                val eurasia = Path().apply {
                    moveTo(w * 0.43f, h * 0.28f)
                    lineTo(w * 0.62f, h * 0.18f)
                    lineTo(w * 0.83f, h * 0.26f)
                    lineTo(w * 0.80f, h * 0.48f)
                    lineTo(w * 0.66f, h * 0.56f)
                    lineTo(w * 0.54f, h * 0.46f)
                    lineTo(w * 0.44f, h * 0.46f)
                    close()
                }
                val africa = Path().apply {
                    moveTo(w * 0.45f, h * 0.49f)
                    lineTo(w * 0.57f, h * 0.50f)
                    lineTo(w * 0.59f, h * 0.68f)
                    lineTo(w * 0.52f, h * 0.84f)
                    lineTo(w * 0.47f, h * 0.65f)
                    close()
                }
                val continentColor = Color(0xFF1D4477)
                drawPath(americas, continentColor)
                drawPath(eurasia, continentColor)
                drawPath(africa, continentColor)

                // Medical hub nodes + connecting arcs
                val ny = Offset(w * 0.23f, h * 0.36f)
                val london = Offset(w * 0.46f, h * 0.30f)
                val paris = Offset(w * 0.49f, h * 0.36f)
                val madrid = Offset(w * 0.45f, h * 0.43f)
                val dubai = Offset(w * 0.62f, h * 0.49f)
                val casablanca = Offset(w * 0.44f, h * 0.50f)

                val arcColor = Color(0xFF60A5FA).copy(alpha = 0.45f)
                listOf(ny to london, london to paris, paris to dubai, madrid to casablanca, london to dubai)
                    .forEach { (start, end) ->
                        val arcPath = Path().apply {
                            moveTo(start.x, start.y)
                            quadraticTo((start.x + end.x) / 2f, minOf(start.y, end.y) - h * 0.14f, end.x, end.y)
                        }
                        drawPath(arcPath, arcColor, style = Stroke(width = 1.6f, cap = StrokeCap.Round))
                    }

                listOf(
                    "United States" to ny,
                    "United Kingdom" to london,
                    "France" to paris,
                    "Spain" to madrid,
                    "United Arab Emirates" to dubai,
                    "Morocco" to casablanca
                ).forEach { (country, pt) ->
                    val isSel = selectedCountry.equals(country, ignoreCase = true)
                    drawCircle(
                        color = if (isSel) StarGold.copy(alpha = 0.35f) else Color(0xFF38BDF8).copy(alpha = 0.25f),
                        radius = if (isSel) 15f else 9f,
                        center = pt
                    )
                    drawCircle(
                        color = if (isSel) StarGold else Color(0xFF93C5FD),
                        radius = if (isSel) 6f else 4f,
                        center = pt
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                FilterChip(
                    selected = selectedCountry.isBlank(),
                    onClick = { onSelectCountry("") },
                    label = { Text(strings.allCountries, maxLines = 1) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MedicalBlueBright,
                        selectedLabelColor = PureWhite,
                        containerColor = Color(0xFF16355F),
                        labelColor = Color(0xFFCBD5E1)
                    ),
                    border = null
                )
                availableCountries.forEach { country ->
                    val count = doctorCountsByCountry[country] ?: 0
                    val label = if (count > 0) "$country ($count)" else country
                    FilterChip(
                        selected = selectedCountry.equals(country, ignoreCase = true),
                        onClick = { onSelectCountry(if (selectedCountry == country) "" else country) },
                        label = { Text(label, maxLines = 1) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = StarGold,
                            selectedLabelColor = NavyPrimary,
                            containerColor = Color(0xFF16355F),
                            labelColor = PureWhite
                        ),
                        border = null
                    )
                }
            }
        }
    }
}

@Composable
fun EmergencyDisclaimerBanner(
    text: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = DangerRoseSoft,
        border = BorderStroke(1.dp, DangerRose.copy(alpha = 0.25f))
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.WarningAmber,
                contentDescription = "Medical notice",
                tint = DangerRose,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium,
                color = NavyPrimary
            )
        }
    }
}

@Composable
fun EmptyStateCard(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = PureWhite,
        border = BorderStroke(1.dp, HairlineBorder)
    ) {
        Column(
            modifier = Modifier
                .padding(28.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(MedicalBlueSoft),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.MedicalServices, contentDescription = null, tint = MedicalBlue, modifier = Modifier.size(26.dp))
            }
            Text(title, style = MaterialTheme.typography.titleMedium, color = NavyPrimary)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = InkSecondary)
        }
    }
}

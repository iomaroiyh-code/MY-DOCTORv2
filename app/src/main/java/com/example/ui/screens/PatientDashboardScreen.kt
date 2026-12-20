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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.RateReview
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.material3.Slider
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
import com.example.data.db.DoctorListing
import com.example.data.db.UserEntity
import com.example.data.model.AppLanguage
import com.example.data.model.AppointmentStatus
import com.example.data.model.DisplayCurrency
import com.example.ui.components.CurrencyMenuButton
import com.example.ui.components.DoctorCard
import com.example.ui.components.EmergencyDisclaimerBanner
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.GlobalRegionMapCard
import com.example.ui.components.LanguageMenuButton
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
import com.example.ui.theme.StarGold
import com.example.ui.theme.VerifiedEmerald
import com.example.ui.theme.VerifiedEmeraldSoft
import com.example.ui.util.PlatformIntents
import com.example.ui.viewmodel.LegalDocType
import com.example.ui.viewmodel.SearchFilters

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PatientDashboardScreen(
    patient: UserEntity,
    strings: AppStrings,
    language: AppLanguage,
    currency: DisplayCurrency,
    verifiedDoctors: List<DoctorListing>,
    specialties: List<String>,
    appointments: List<AppointmentEntity>,
    favoriteIds: List<String>,
    unreadAlerts: Int,
    filters: SearchFilters,
    onUpdateFilters: ((SearchFilters) -> SearchFilters) -> Unit,
    onLanguageChange: (AppLanguage) -> Unit,
    onCurrencyChange: (DisplayCurrency) -> Unit,
    onOpenNotifications: () -> Unit,
    onViewDoctor: (String) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onCancelAppointment: (String) -> Unit,
    onSubmitReview: (AppointmentEntity, Int, String) -> Unit,
    onOpenLegal: (LegalDocType) -> Unit,
    onSignOut: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var showFilterDialog by remember { mutableStateOf(false) }
    var reviewTarget by remember { mutableStateOf<AppointmentEntity?>(null) }
    val context = LocalContext.current

    val doctorCountsByCountry = remember(verifiedDoctors) {
        verifiedDoctors.groupingBy { it.user.country }.eachCount()
    }
    val availableCountries = remember(verifiedDoctors) {
        verifiedDoctors.map { it.user.country }.distinct().sorted()
    }

    val filteredDoctors = remember(verifiedDoctors, filters) {
        verifiedDoctors.filter { doc ->
            val q = filters.query.trim().lowercase()
            val matchesQuery = q.isBlank() ||
                doc.user.fullName.lowercase().contains(q) ||
                doc.profile.specialty.lowercase().contains(q) ||
                doc.user.city.lowercase().contains(q) ||
                doc.user.country.lowercase().contains(q)
            val matchesSpec = filters.specialty.isBlank() ||
                doc.profile.specialty.equals(filters.specialty, ignoreCase = true)
            val matchesCountry = filters.country.isBlank() ||
                doc.user.country.equals(filters.country, ignoreCase = true)
            val matchesPrice = doc.profile.consultationFeeUsd <= filters.maxPriceUsd
            val matchesRating = doc.profile.reviewCount == 0 || doc.profile.ratingAvg >= filters.minRating
            val matchesLang = filters.language.isBlank() ||
                doc.profile.languagesSpoken.contains(filters.language, ignoreCase = true)
            val matchesDay = filters.availableDay.isBlank() ||
                doc.profile.availableDays.contains(filters.availableDay, ignoreCase = true)
            matchesQuery && matchesSpec && matchesCountry && matchesPrice && matchesRating && matchesLang && matchesDay
        }
    }

    val navItems = listOf(
        Triple(strings.navDiscover, Icons.Filled.Search, 0),
        Triple(strings.navAppointments, Icons.Filled.CalendarMonth, 1),
        Triple(strings.navFavorites, Icons.Filled.Favorite, 2),
        Triple(strings.navProfile, Icons.Filled.Person, 3)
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
                // Header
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
                            IconButton(
                                onClick = onOpenNotifications,
                                modifier = Modifier.testTag("notifications_bell_btn")
                            ) {
                                BadgedBox(
                                    badge = {
                                        if (unreadAlerts > 0) {
                                            Badge { Text(unreadAlerts.toString()) }
                                        }
                                    }
                                ) {
                                    Icon(Icons.Filled.Notifications, contentDescription = strings.navAlerts, tint = NavyPrimary)
                                }
                            }
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    when (selectedTab) {
                        0 -> LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .widthIn(max = 980.dp),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            item {
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = "Hello, ${patient.fullName.substringBefore(" ")}",
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = NavyPrimary
                                    )
                                    Text(
                                        text = "${filteredDoctors.size} verified specialists ready worldwide",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = InkSecondary
                                    )
                                }
                            }

                            item {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    OutlinedTextField(
                                        value = filters.query,
                                        onValueChange = { q -> onUpdateFilters { it.copy(query = q) } },
                                        placeholder = { Text(strings.searchPlaceholder) },
                                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                                        singleLine = true,
                                        shape = RoundedCornerShape(16.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("patient_search_input")
                                    )
                                    Surface(
                                        onClick = { showFilterDialog = true },
                                        shape = RoundedCornerShape(16.dp),
                                        color = NavyPrimary,
                                        modifier = Modifier
                                            .size(54.dp)
                                            .testTag("open_filters_btn")
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(Icons.Filled.Tune, contentDescription = strings.filters, tint = PureWhite)
                                        }
                                    }
                                }
                            }

                            item {
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    item {
                                        FilterChip(
                                            selected = filters.specialty.isBlank(),
                                            onClick = { onUpdateFilters { it.copy(specialty = "") } },
                                            label = { Text(strings.allSpecialties) },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = MedicalBlue,
                                                selectedLabelColor = PureWhite
                                            )
                                        )
                                    }
                                    items(specialties) { spec ->
                                        FilterChip(
                                            selected = filters.specialty.equals(spec, ignoreCase = true),
                                            onClick = {
                                                onUpdateFilters {
                                                    it.copy(specialty = if (it.specialty == spec) "" else spec)
                                                }
                                            },
                                            label = { Text(spec) },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = NavyPrimary,
                                                selectedLabelColor = PureWhite
                                            )
                                        )
                                    }
                                }
                            }

                            item {
                                GlobalRegionMapCard(
                                    availableCountries = availableCountries,
                                    selectedCountry = filters.country,
                                    doctorCountsByCountry = doctorCountsByCountry,
                                    strings = strings,
                                    onSelectCountry = { country -> onUpdateFilters { it.copy(country = country) } }
                                )
                            }

                            if (filteredDoctors.isEmpty()) {
                                item {
                                    EmptyStateCard(
                                        title = "No matching verified doctors",
                                        subtitle = "Try clearing your country, specialty, or price filters."
                                    )
                                }
                            } else {
                                items(filteredDoctors, key = { it.user.id }) { doc ->
                                    DoctorCard(
                                        listing = doc,
                                        strings = strings,
                                        currency = currency,
                                        isFavorite = favoriteIds.contains(doc.user.id),
                                        showFavoriteAction = true,
                                        onToggleFavorite = { onToggleFavorite(doc.user.id) },
                                        onViewProfile = { onViewDoctor(doc.user.id) },
                                        onBookAppointment = { onViewDoctor(doc.user.id) }
                                    )
                                }
                            }

                            item { EmergencyDisclaimerBanner(text = strings.emergencyWarning) }
                        }

                        1 -> LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .widthIn(max = 860.dp),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            item {
                                Text(
                                    text = "My Appointments (${appointments.size})",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = NavyPrimary
                                )
                            }
                            if (appointments.isEmpty()) {
                                item {
                                    EmptyStateCard(
                                        title = "No appointments yet",
                                        subtitle = "Discover verified doctors and request your first consultation."
                                    )
                                }
                            } else {
                                items(appointments, key = { it.id }) { appt ->
                                    val docListing = verifiedDoctors.firstOrNull { it.user.id == appt.doctorUserId }
                                    Surface(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(20.dp),
                                        color = PureWhite,
                                        border = BorderStroke(1.dp, HairlineBorder)
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(16.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(appt.doctorName, style = MaterialTheme.typography.titleLarge, color = NavyPrimary)
                                                    Text(appt.doctorSpecialty, style = MaterialTheme.typography.labelLarge, color = MedicalBlue)
                                                }
                                                val (bg, fg) = when (appt.status) {
                                                    AppointmentStatus.ACCEPTED, AppointmentStatus.COMPLETED -> VerifiedEmeraldSoft to VerifiedEmerald
                                                    AppointmentStatus.PENDING -> PendingAmberSoft to PendingAmber
                                                    else -> DangerRoseSoft to DangerRose
                                                }
                                                StatusPill(appt.status.name, bg, fg)
                                            }
                                            Text(
                                                text = "${appt.dateIso} • ${appt.timeSlot} (${appt.patientTimezone})",
                                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                                color = NavyPrimary
                                            )
                                            if (appt.message.isNotBlank()) {
                                                Text(appt.message, style = MaterialTheme.typography.bodyMedium, color = InkSecondary)
                                            }
                                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                if (docListing != null) {
                                                    OutlinedButton(
                                                        onClick = {
                                                            PlatformIntents.openWhatsApp(
                                                                context,
                                                                docListing.profile.whatsappNumber,
                                                                "Hello ${appt.doctorName}, regarding my appointment on ${appt.dateIso} at ${appt.timeSlot}."
                                                            )
                                                        },
                                                        shape = RoundedCornerShape(12.dp)
                                                    ) { Text(strings.whatsapp) }
                                                    OutlinedButton(
                                                        onClick = {
                                                            PlatformIntents.openEmail(
                                                                context,
                                                                docListing.user.email,
                                                                "Appointment ${appt.dateIso}",
                                                                "Hello ${appt.doctorName},"
                                                            )
                                                        },
                                                        shape = RoundedCornerShape(12.dp)
                                                    ) { Text(strings.email) }
                                                }
                                                if (appt.status == AppointmentStatus.PENDING || appt.status == AppointmentStatus.ACCEPTED) {
                                                    TextButton(onClick = { onCancelAppointment(appt.id) }) {
                                                        Text(strings.cancel, color = DangerRose)
                                                    }
                                                }
                                                if (appt.status == AppointmentStatus.COMPLETED) {
                                                    Button(
                                                        onClick = { reviewTarget = appt },
                                                        shape = RoundedCornerShape(12.dp),
                                                        colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary)
                                                    ) {
                                                        Icon(Icons.Filled.RateReview, contentDescription = null, modifier = Modifier.size(16.dp))
                                                        Spacer(modifier = Modifier.width(6.dp))
                                                        Text("Review Doctor")
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        2 -> {
                            val favDocs = verifiedDoctors.filter { favoriteIds.contains(it.user.id) }
                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .widthIn(max = 900.dp),
                                contentPadding = PaddingValues(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                item {
                                    Text("Saved Doctors (${favDocs.size})", style = MaterialTheme.typography.headlineMedium, color = NavyPrimary)
                                }
                                if (favDocs.isEmpty()) {
                                    item {
                                        EmptyStateCard(
                                            title = "No favorites saved yet",
                                            subtitle = "Tap the heart icon on any doctor profile to save them here."
                                        )
                                    }
                                } else {
                                    items(favDocs, key = { it.user.id }) { doc ->
                                        DoctorCard(
                                            listing = doc,
                                            strings = strings,
                                            currency = currency,
                                            isFavorite = true,
                                            showFavoriteAction = true,
                                            onToggleFavorite = { onToggleFavorite(doc.user.id) },
                                            onViewProfile = { onViewDoctor(doc.user.id) },
                                            onBookAppointment = { onViewDoctor(doc.user.id) }
                                        )
                                    }
                                }
                            }
                        }

                        3 -> LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .widthIn(max = 680.dp),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            item {
                                Surface(
                                    shape = RoundedCornerShape(22.dp),
                                    color = PureWhite,
                                    border = BorderStroke(1.dp, HairlineBorder)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(20.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(patient.fullName, style = MaterialTheme.typography.headlineMedium, color = NavyPrimary)
                                        Text(patient.email, style = MaterialTheme.typography.bodyMedium, color = InkSecondary)
                                        Text("${patient.city}, ${patient.country} • ${patient.phone}", style = MaterialTheme.typography.bodyMedium, color = MedicalBlue)
                                        Spacer(modifier = Modifier.height(6.dp))
                                        StatusPill("PATIENT ACCOUNT", MedicalBlueSoft, MedicalBlue)
                                    }
                                }
                            }
                            item {
                                Surface(
                                    shape = RoundedCornerShape(20.dp),
                                    color = PureWhite,
                                    border = BorderStroke(1.dp, HairlineBorder)
                                ) {
                                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text("Legal & Medical Safety", style = MaterialTheme.typography.titleMedium, color = NavyPrimary)
                                        TextButton(onClick = { onOpenLegal(LegalDocType.PRIVACY) }) { Text(strings.privacyPolicy) }
                                        TextButton(onClick = { onOpenLegal(LegalDocType.TERMS) }) { Text(strings.termsOfService) }
                                        TextButton(onClick = { onOpenLegal(LegalDocType.MEDICAL_DISCLAIMER) }) { Text(strings.medicalDisclaimer) }
                                    }
                                }
                            }
                            item { EmergencyDisclaimerBanner(text = strings.emergencyWarning) }
                            item {
                                OutlinedButton(
                                    onClick = onSignOut,
                                    modifier = Modifier.fillMaxWidth().height(50.dp),
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, DangerRose)
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = DangerRose)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(strings.signOut, color = DangerRose, fontWeight = FontWeight.Bold)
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
                        NavigationRailItem(
                            selected = selectedTab == idx,
                            onClick = { selectedTab = idx },
                            icon = { Icon(icon, contentDescription = label) },
                            label = { Text(label) }
                        )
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
                            icon = { Icon(icon, contentDescription = label) },
                            label = { Text(label, maxLines = 1) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MedicalBlue,
                                selectedTextColor = NavyPrimary,
                                indicatorColor = MedicalBlueSoft
                            )
                        )
                    }
                }
            }
        }
    }

    if (showFilterDialog) {
        var maxPrice by remember { mutableStateOf(filters.maxPriceUsd.toFloat()) }
        var minRating by remember { mutableStateOf(filters.minRating.toFloat()) }
        var langFilter by remember { mutableStateOf(filters.language) }
        var dayFilter by remember { mutableStateOf(filters.availableDay) }

        AlertDialog(
            onDismissRequest = { showFilterDialog = false },
            title = { Text(strings.filters) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Max Consultation Fee: ${currency.formatFromUsd(maxPrice.toDouble())}")
                    Slider(
                        value = maxPrice,
                        onValueChange = { maxPrice = it },
                        valueRange = 50f..500f
                    )
                    Text("Minimum Rating: ${String.format("%.1f", minRating)} ★")
                    Slider(
                        value = minRating,
                        onValueChange = { minRating = it },
                        valueRange = 0f..5f
                    )
                    OutlinedTextField(
                        value = langFilter,
                        onValueChange = { langFilter = it },
                        label = { Text("Language (e.g., Arabic, French, English)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = dayFilter,
                        onValueChange = { dayFilter = it },
                        label = { Text("Available Day (e.g., Mon, Thu, Sun)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    onUpdateFilters {
                        it.copy(
                            maxPriceUsd = maxPrice.toDouble(),
                            minRating = minRating.toDouble(),
                            language = langFilter,
                            availableDay = dayFilter
                        )
                    }
                    showFilterDialog = false
                }) { Text("Apply") }
            },
            dismissButton = {
                TextButton(onClick = {
                    onUpdateFilters { SearchFilters() }
                    showFilterDialog = false
                }) { Text("Reset") }
            }
        )
    }

    reviewTarget?.let { appt ->
        var rating by remember { mutableIntStateOf(5) }
        var comment by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { reviewTarget = null },
            title = { Text("Review ${appt.doctorName}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        (1..5).forEach { star ->
                            IconButton(onClick = { rating = star }) {
                                Icon(
                                    imageVector = Icons.Filled.Star,
                                    contentDescription = "$star stars",
                                    tint = if (star <= rating) StarGold else HairlineBorder,
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                        }
                    }
                    OutlinedTextField(
                        value = comment,
                        onValueChange = { comment = it },
                        label = { Text("Share your consultation experience") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    onSubmitReview(appt, rating, comment)
                    reviewTarget = null
                }) { Text(strings.submit) }
            },
            dismissButton = {
                TextButton(onClick = { reviewTarget = null }) { Text(strings.cancel) }
            }
        )
    }
}

package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.db.MyDoctorDatabase
import com.example.data.prefs.AppPreferences
import com.example.data.repo.MyDoctorRepository
import com.example.ui.i18n.stringsFor
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.DoctorDashboardScreen
import com.example.ui.screens.DoctorOnboardingScreen
import com.example.ui.screens.DoctorProfileScreen
import com.example.ui.screens.LandingScreen
import com.example.ui.screens.LegalDocumentScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.PatientDashboardScreen
import com.example.ui.screens.PatientRegisterScreen
import com.example.ui.theme.DangerRose
import com.example.ui.theme.MyDoctorTheme
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.PureWhite
import com.example.ui.viewmodel.AppRoute
import com.example.ui.viewmodel.MyDoctorViewModel
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val db = MyDoctorDatabase.getInstance(applicationContext)
        val prefs = AppPreferences(applicationContext)
        val repository = MyDoctorRepository(db)

        setContent {
            val vm: MyDoctorViewModel = viewModel(
                factory = viewModelFactory {
                    initializer { MyDoctorViewModel(repository, prefs) }
                }
            )
            MyDoctorApp(vm)
        }
    }
}

@Composable
private fun MyDoctorApp(vm: MyDoctorViewModel) {
    val language by vm.language.collectAsStateWithLifecycle()
    val currency by vm.currency.collectAsStateWithLifecycle()
    val route by vm.route.collectAsStateWithLifecycle()
    val currentUser by vm.currentUser.collectAsStateWithLifecycle()
    val verifiedDoctors by vm.verifiedDoctors.collectAsStateWithLifecycle()
    val allDoctors by vm.allDoctors.collectAsStateWithLifecycle()
    val allUsers by vm.allUsers.collectAsStateWithLifecycle()
    val allAppointments by vm.allAppointments.collectAsStateWithLifecycle()
    val allPayments by vm.allPayments.collectAsStateWithLifecycle()
    val allReviews by vm.allReviews.collectAsStateWithLifecycle()
    val allDocuments by vm.allDocuments.collectAsStateWithLifecycle()
    val plans by vm.subscriptionPlans.collectAsStateWithLifecycle()
    val specialties by vm.specialties.collectAsStateWithLifecycle()
    val locations by vm.locations.collectAsStateWithLifecycle()
    val notifications by vm.currentNotifications.collectAsStateWithLifecycle()
    val patientAppointments by vm.patientAppointments.collectAsStateWithLifecycle()
    val favoriteIds by vm.patientFavoriteIds.collectAsStateWithLifecycle()
    val doctorProfile by vm.currentDoctorProfile.collectAsStateWithLifecycle()
    val doctorAppointments by vm.currentDoctorAppointments.collectAsStateWithLifecycle()
    val doctorPayments by vm.currentDoctorPayments.collectAsStateWithLifecycle()
    val doctorDocs by vm.currentDoctorDocs.collectAsStateWithLifecycle()
    val filters by vm.filters.collectAsStateWithLifecycle()
    val banner by vm.statusBanner.collectAsStateWithLifecycle()

    val strings = remember(language) { stringsFor(language) }
    val unreadCount = remember(notifications) { notifications.count { !it.isRead } }

    LaunchedEffect(banner) {
        if (banner != null) {
            delay(3600)
            vm.dismissMessage()
        }
    }

    MyDoctorTheme(isArabic = language.isRtl) {
        Box(modifier = Modifier.fillMaxSize()) {
            when (val r = route) {
                is AppRoute.Landing -> LandingScreen(
                    strings = strings,
                    language = language,
                    currency = currency,
                    plans = plans,
                    verifiedDoctors = verifiedDoctors,
                    onLanguageChange = vm::setLanguage,
                    onCurrencyChange = vm::setCurrency,
                    onContinuePatient = { vm.navigate(AppRoute.PatientRegister) },
                    onRegisterDoctor = { vm.navigate(AppRoute.DoctorOnboarding) },
                    onSignIn = { vm.navigate(AppRoute.Login) },
                    onOpenLegal = { vm.navigate(AppRoute.Legal(it)) }
                )

                is AppRoute.Login -> LoginScreen(
                    strings = strings,
                    onBack = vm::navigateBack,
                    onLogin = vm::login,
                    onGoPatientRegister = { vm.navigate(AppRoute.PatientRegister) },
                    onGoDoctorRegister = { vm.navigate(AppRoute.DoctorOnboarding) }
                )

                is AppRoute.PatientRegister -> PatientRegisterScreen(
                    strings = strings,
                    onBack = vm::navigateBack,
                    onRegister = vm::registerPatient
                )

                is AppRoute.DoctorOnboarding -> DoctorOnboardingScreen(
                    strings = strings,
                    language = language,
                    currency = currency,
                    plans = plans,
                    specialties = specialties.map { it.value },
                    onBack = vm::navigateBack,
                    onSubmitDoctor = vm::registerDoctor,
                    onValidationError = { vm.showMessage(it, isError = true) }
                )

                is AppRoute.PatientHome -> {
                    val user = currentUser
                    if (user == null) {
                        LandingScreen(
                            strings = strings,
                            language = language,
                            currency = currency,
                            plans = plans,
                            verifiedDoctors = verifiedDoctors,
                            onLanguageChange = vm::setLanguage,
                            onCurrencyChange = vm::setCurrency,
                            onContinuePatient = { vm.navigate(AppRoute.PatientRegister) },
                            onRegisterDoctor = { vm.navigate(AppRoute.DoctorOnboarding) },
                            onSignIn = { vm.navigate(AppRoute.Login) },
                            onOpenLegal = { vm.navigate(AppRoute.Legal(it)) }
                        )
                    } else {
                        PatientDashboardScreen(
                            patient = user,
                            strings = strings,
                            language = language,
                            currency = currency,
                            verifiedDoctors = verifiedDoctors,
                            specialties = specialties.map { it.value },
                            appointments = patientAppointments,
                            favoriteIds = favoriteIds,
                            unreadAlerts = unreadCount,
                            filters = filters,
                            onUpdateFilters = vm::updateFilters,
                            onLanguageChange = vm::setLanguage,
                            onCurrencyChange = vm::setCurrency,
                            onOpenNotifications = { vm.navigate(AppRoute.Notifications) },
                            onViewDoctor = vm::openDoctorProfile,
                            onToggleFavorite = vm::toggleFavorite,
                            onCancelAppointment = { id ->
                                vm.updateAppointmentStatus(id, com.example.data.model.AppointmentStatus.CANCELLED)
                            },
                            onSubmitReview = vm::submitReview,
                            onOpenLegal = { vm.navigate(AppRoute.Legal(it)) },
                            onSignOut = vm::signOut
                        )
                    }
                }

                is AppRoute.DoctorDetail -> {
                    val doc = verifiedDoctors.firstOrNull { it.user.id == r.doctorUserId }
                        ?: allDoctors.firstOrNull { it.user.id == r.doctorUserId }
                    if (doc == null) {
                        vm.navigateBack()
                    } else {
                        var selectedDate by remember(doc.user.id) {
                            mutableStateOf(SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()))
                        }
                        val bookedSlots by remember(doc.user.id, selectedDate) {
                            vm.observeBookedSlots(doc.user.id, selectedDate)
                        }.collectAsStateWithLifecycle(initialValue = emptyList())
                        val reviews by remember(doc.user.id) {
                            vm.observeDoctorReviews(doc.user.id)
                        }.collectAsStateWithLifecycle(initialValue = emptyList())

                        DoctorProfileScreen(
                            doctor = doc,
                            currentUser = currentUser,
                            strings = strings,
                            currency = currency,
                            isFavorite = favoriteIds.contains(doc.user.id),
                            reviews = reviews,
                            bookedSlotsForSelectedDate = bookedSlots,
                            selectedDateIso = selectedDate,
                            onSelectDate = { selectedDate = it },
                            onToggleFavorite = { vm.toggleFavorite(doc.user.id) },
                            onBack = vm::navigateBack,
                            onBookAppointment = { date, slot, phone, email, tz, msg ->
                                vm.bookAppointment(doc, date, slot, phone, email, tz, msg) {
                                    vm.navigateBack()
                                }
                            },
                            onReportReview = vm::reportReview
                        )
                    }
                }

                is AppRoute.DoctorDashboard -> {
                    val user = currentUser
                    if (user != null) {
                        val docReviews by remember(user.id) {
                            vm.observeDoctorReviews(user.id)
                        }.collectAsStateWithLifecycle(initialValue = emptyList())

                        DoctorDashboardScreen(
                            doctorUser = user,
                            profile = doctorProfile,
                            strings = strings,
                            language = language,
                            currency = currency,
                            plans = plans,
                            appointments = doctorAppointments,
                            payments = doctorPayments,
                            documents = doctorDocs,
                            reviews = docReviews,
                            unreadAlerts = unreadCount,
                            onLanguageChange = vm::setLanguage,
                            onCurrencyChange = vm::setCurrency,
                            onOpenNotifications = { vm.navigate(AppRoute.Notifications) },
                            onAppointmentStatus = vm::updateAppointmentStatus,
                            onSaveProfile = vm::updateDoctorProfile,
                            onUploadDocument = vm::addDoctorDocument,
                            onRequestSubscriptionChange = vm::requestSubscriptionChange,
                            onCancelSubscription = vm::cancelSubscription,
                            onSignOut = vm::signOut
                        )
                    }
                }

                is AppRoute.AdminDashboard -> {
                    val user = currentUser
                    if (user != null) {
                        AdminDashboardScreen(
                            admin = user,
                            strings = strings,
                            allUsers = allUsers,
                            allDoctors = allDoctors,
                            allAppointments = allAppointments,
                            allPayments = allPayments,
                            allDocuments = allDocuments,
                            allReviews = allReviews,
                            plans = plans,
                            specialties = specialties,
                            locations = locations,
                            unreadAlerts = unreadCount,
                            onOpenNotifications = { vm.navigate(AppRoute.Notifications) },
                            onReviewDoctor = vm::adminReviewDoctor,
                            onConfirmPayment = vm::adminConfirmPayment,
                            onToggleSuspend = vm::adminToggleSuspend,
                            onUpdatePlan = vm::adminUpdatePlan,
                            onAddReference = vm::adminAddReference,
                            onDeleteReference = vm::adminDeleteReference,
                            onDeleteReview = vm::adminDeleteReview,
                            onSignOut = vm::signOut
                        )
                    }
                }

                is AppRoute.Notifications -> NotificationsScreen(
                    strings = strings,
                    notifications = notifications,
                    onBack = vm::navigateBack,
                    onMarkRead = vm::markNotificationRead,
                    onMarkAllRead = vm::markAllNotificationsRead
                )

                is AppRoute.Legal -> LegalDocumentScreen(
                    docType = r.docType,
                    strings = strings,
                    onBack = vm::navigateBack
                )
            }

            // Global Floating Status Toast Banner
            AnimatedVisibility(
                visible = banner != null,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                banner?.let { (message, isError) ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (isError) DangerRose else NavyPrimary,
                        tonalElevation = 6.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(start = 16.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = PureWhite,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            IconButton(onClick = vm::dismissMessage) {
                                Icon(Icons.Filled.Close, contentDescription = "Dismiss", tint = PureWhite)
                            }
                        }
                    }
                }
            }
        }
    }
}

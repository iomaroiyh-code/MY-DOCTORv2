package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.db.AppointmentEntity
import com.example.data.db.DoctorListing
import com.example.data.db.DoctorProfileEntity
import com.example.data.db.NotificationEntity
import com.example.data.db.PaymentRecordEntity
import com.example.data.db.ReferenceDataEntity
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
import com.example.data.model.PlanTier
import com.example.data.model.UserRole
import com.example.data.prefs.AppPreferences
import com.example.data.repo.DoctorRegistrationInput
import com.example.data.repo.MyDoctorRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class LegalDocType { PRIVACY, TERMS, MEDICAL_DISCLAIMER }

sealed interface AppRoute {
    data object Landing : AppRoute
    data object Login : AppRoute
    data object PatientRegister : AppRoute
    data object DoctorOnboarding : AppRoute
    data object PatientHome : AppRoute
    data class DoctorDetail(val doctorUserId: String) : AppRoute
    data object DoctorDashboard : AppRoute
    data object AdminDashboard : AppRoute
    data object Notifications : AppRoute
    data class Legal(val docType: LegalDocType) : AppRoute
}

data class SearchFilters(
    val query: String = "",
    val specialty: String = "",
    val country: String = "",
    val maxPriceUsd: Double = 500.0,
    val minRating: Double = 0.0,
    val language: String = "",
    val availableDay: String = ""
)

@OptIn(ExperimentalCoroutinesApi::class)
class MyDoctorViewModel(
    private val repository: MyDoctorRepository,
    private val prefs: AppPreferences
) : ViewModel() {

    private val _route = MutableStateFlow<AppRoute>(AppRoute.Landing)
    val route: StateFlow<AppRoute> = _route.asStateFlow()

    private val _backStack = mutableListOf<AppRoute>()

    private val _statusBanner = MutableStateFlow<Pair<String, Boolean>?>(null) // message to isError
    val statusBanner: StateFlow<Pair<String, Boolean>?> = _statusBanner.asStateFlow()

    private val _filters = MutableStateFlow(SearchFilters())
    val filters: StateFlow<SearchFilters> = _filters.asStateFlow()

    val language: StateFlow<AppLanguage> = prefs.languageFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppLanguage.EN)

    val currency: StateFlow<DisplayCurrency> = prefs.currencyFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DisplayCurrency.USD)

    val currentUser: StateFlow<UserEntity?> = prefs.loggedInUserIdFlow
        .flatMapLatest { uid ->
            if (uid.isNullOrBlank()) flowOf(null) else repository.observeUser(uid)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val verifiedDoctors: StateFlow<List<DoctorListing>> = repository.verifiedPublicDoctors
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allDoctors: StateFlow<List<DoctorListing>> = repository.allDoctorListings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allUsers: StateFlow<List<UserEntity>> = repository.allUsers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allAppointments: StateFlow<List<AppointmentEntity>> = repository.allAppointments
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allPayments: StateFlow<List<PaymentRecordEntity>> = repository.allPayments
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allReviews: StateFlow<List<ReviewEntity>> = repository.allReviews
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allDocuments: StateFlow<List<VerificationDocumentEntity>> = repository.allDocuments
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val subscriptionPlans: StateFlow<List<SubscriptionPlanConfigEntity>> = repository.subscriptionPlans
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val specialties: StateFlow<List<ReferenceDataEntity>> = repository.specialties
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val locations: StateFlow<List<ReferenceDataEntity>> = repository.locations
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val currentNotifications: StateFlow<List<NotificationEntity>> = currentUser
        .flatMapLatest { user ->
            if (user == null) flowOf(emptyList()) else repository.observeNotifications(user.id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val patientAppointments: StateFlow<List<AppointmentEntity>> = currentUser
        .flatMapLatest { user ->
            if (user == null || user.role != UserRole.PATIENT) flowOf(emptyList())
            else repository.observePatientAppointments(user.id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val patientFavoriteIds: StateFlow<List<String>> = currentUser
        .flatMapLatest { user ->
            if (user == null || user.role != UserRole.PATIENT) flowOf(emptyList())
            else repository.observeFavoriteIds(user.id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val currentDoctorProfile: StateFlow<DoctorProfileEntity?> = currentUser
        .flatMapLatest { user ->
            if (user == null || user.role != UserRole.DOCTOR) flowOf(null)
            else repository.observeDoctorProfile(user.id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val currentDoctorAppointments: StateFlow<List<AppointmentEntity>> = currentUser
        .flatMapLatest { user ->
            if (user == null || user.role != UserRole.DOCTOR) flowOf(emptyList())
            else repository.observeDoctorAppointments(user.id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val currentDoctorPayments: StateFlow<List<PaymentRecordEntity>> = currentUser
        .flatMapLatest { user ->
            if (user == null || user.role != UserRole.DOCTOR) flowOf(emptyList())
            else repository.observeDoctorPayments(user.id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val currentDoctorDocs: StateFlow<List<VerificationDocumentEntity>> = currentUser
        .flatMapLatest { user ->
            if (user == null || user.role != UserRole.DOCTOR) flowOf(emptyList())
            else repository.observePrivateDocuments(user, user.id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            repository.initialize()
            prefs.loggedInUserIdFlow.collect { uid ->
                if (!uid.isNullOrBlank() && _route.value == AppRoute.Landing) {
                    val existing = repository.getUserById(uid)
                    if (existing != null && !existing.isSuspended) {
                        navigateForRole(existing.role)
                    }
                }
            }
        }
    }

    fun navigate(target: AppRoute, clearStack: Boolean = false) {
        if (clearStack) {
            _backStack.clear()
        } else {
            _backStack.add(_route.value)
        }
        _route.value = target
    }

    fun navigateBack() {
        if (_backStack.isNotEmpty()) {
            _route.value = _backStack.removeAt(_backStack.lastIndex)
        } else {
            val user = currentUser.value
            _route.value = when (user?.role) {
                UserRole.PATIENT -> AppRoute.PatientHome
                UserRole.DOCTOR -> AppRoute.DoctorDashboard
                UserRole.ADMIN -> AppRoute.AdminDashboard
                null -> AppRoute.Landing
            }
        }
    }

    fun navigateForRole(role: UserRole) {
        val target = when (role) {
            UserRole.PATIENT -> AppRoute.PatientHome
            UserRole.DOCTOR -> AppRoute.DoctorDashboard
            UserRole.ADMIN -> AppRoute.AdminDashboard
        }
        navigate(target, clearStack = true)
    }

    fun setLanguage(lang: AppLanguage) {
        viewModelScope.launch { prefs.setLanguage(lang) }
    }

    fun setCurrency(currency: DisplayCurrency) {
        viewModelScope.launch { prefs.setCurrency(currency) }
    }

    fun updateFilters(update: (SearchFilters) -> SearchFilters) {
        _filters.value = update(_filters.value)
    }

    fun showMessage(msg: String, isError: Boolean = false) {
        _statusBanner.value = msg to isError
    }

    fun dismissMessage() {
        _statusBanner.value = null
    }

    fun observeBookedSlots(doctorId: String, dateIso: String): Flow<List<String>> =
        repository.observeBookedSlots(doctorId, dateIso)

    fun observeDoctorReviews(doctorId: String): Flow<List<ReviewEntity>> =
        repository.observeDoctorReviews(doctorId)

    fun openDoctorProfile(doctorUserId: String) {
        viewModelScope.launch { repository.recordDoctorView(doctorUserId) }
        navigate(AppRoute.DoctorDetail(doctorUserId))
    }

    fun login(email: String, password: String) {
        viewModelScope.launch {
            repository.login(email, password)
                .onSuccess { user ->
                    prefs.setLoggedInUserId(user.id)
                    showMessage("Welcome back, ${user.fullName}")
                    navigateForRole(user.role)
                }
                .onFailure { showMessage(it.message ?: "Sign in failed.", isError = true) }
        }
    }

    fun signOut() {
        viewModelScope.launch {
            prefs.setLoggedInUserId(null)
            _filters.value = SearchFilters()
            navigate(AppRoute.Landing, clearStack = true)
        }
    }

    fun registerPatient(
        fullName: String,
        email: String,
        phone: String,
        password: String,
        country: String,
        city: String,
        profileImageUri: String?
    ) {
        viewModelScope.launch {
            repository.registerPatient(fullName, email, phone, password, country, city, profileImageUri)
                .onSuccess { user ->
                    prefs.setLoggedInUserId(user.id)
                    showMessage("Account created! Welcome to MY DOCTOR.")
                    navigate(AppRoute.PatientHome, clearStack = true)
                }
                .onFailure { showMessage(it.message ?: "Registration failed.", isError = true) }
        }
    }

    fun registerDoctor(input: DoctorRegistrationInput) {
        viewModelScope.launch {
            repository.registerDoctor(input)
                .onSuccess { user ->
                    prefs.setLoggedInUserId(user.id)
                    showMessage("Doctor application submitted. Verification & payment confirmation pending.")
                    navigate(AppRoute.DoctorDashboard, clearStack = true)
                }
                .onFailure { showMessage(it.message ?: "Doctor registration failed.", isError = true) }
        }
    }

    fun bookAppointment(
        doctor: DoctorListing,
        dateIso: String,
        timeSlot: String,
        phone: String,
        email: String,
        timezone: String,
        message: String,
        onBooked: () -> Unit
    ) {
        val patient = currentUser.value
        if (patient == null) {
            showMessage("Please sign in as a patient to book an appointment.", isError = true)
            navigate(AppRoute.Login)
            return
        }
        viewModelScope.launch {
            repository.bookAppointment(patient, doctor, dateIso, timeSlot, phone, email, timezone, message)
                .onSuccess {
                    showMessage("Appointment request sent for $dateIso at $timeSlot!")
                    onBooked()
                }
                .onFailure { showMessage(it.message ?: "Could not book slot.", isError = true) }
        }
    }

    fun updateAppointmentStatus(appointmentId: String, status: AppointmentStatus) {
        viewModelScope.launch {
            repository.updateAppointmentStatus(appointmentId, status)
                .onSuccess { showMessage("Appointment marked ${status.name.lowercase()}.") }
                .onFailure { showMessage(it.message ?: "Update failed.", isError = true) }
        }
    }

    fun toggleFavorite(doctorUserId: String) {
        val patient = currentUser.value ?: run {
            showMessage("Sign in as a patient to save favorite doctors.", isError = true)
            return
        }
        val isFav = patientFavoriteIds.value.contains(doctorUserId)
        viewModelScope.launch {
            repository.toggleFavorite(patient.id, doctorUserId, isFav)
            showMessage(if (isFav) "Removed from favorites." else "Saved to favorites.")
        }
    }

    fun submitReview(appointment: AppointmentEntity, rating: Int, comment: String) {
        val patient = currentUser.value ?: return
        viewModelScope.launch {
            repository.submitReview(appointment, patient, rating, comment)
                .onSuccess { showMessage("Thank you! Your review has been published.") }
                .onFailure { showMessage(it.message ?: "Could not submit review.", isError = true) }
        }
    }

    fun reportReview(reviewId: String) {
        viewModelScope.launch {
            repository.reportReview(reviewId)
            showMessage("Review flagged for administrator moderation.")
        }
    }

    fun updateDoctorProfile(profile: DoctorProfileEntity) {
        viewModelScope.launch {
            repository.updateDoctorProfile(profile)
            showMessage("Profile & clinic details saved.")
        }
    }

    fun addDoctorDocument(docType: DocType, fileName: String, fileUri: String) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            repository.addDoctorVerificationDocument(user.id, docType, fileName, fileUri)
            showMessage("Document securely added for admin review.")
        }
    }

    fun requestSubscriptionChange(tier: PlanTier, cycle: BillingCycle, method: PaymentMethod) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            repository.requestSubscriptionChange(user.id, user.fullName, tier, cycle, method)
                .onSuccess { rec ->
                    showMessage("Request ${rec.referenceCode} submitted. Awaiting payment confirmation.")
                }
                .onFailure { showMessage(it.message ?: "Subscription update failed.", isError = true) }
        }
    }

    fun cancelSubscription() {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            repository.cancelDoctorSubscription(user.id)
            showMessage("Subscription cancellation requested.")
        }
    }

    // Admin actions
    fun adminReviewDoctor(doctorUserId: String, approve: Boolean, reason: String) {
        val admin = currentUser.value ?: return
        viewModelScope.launch {
            repository.adminReviewDoctor(admin, doctorUserId, approve, reason)
                .onSuccess {
                    showMessage(if (approve) "Doctor approved and listed publicly." else "Doctor application rejected.")
                }
                .onFailure { showMessage(it.message ?: "Action denied.", isError = true) }
        }
    }

    fun adminConfirmPayment(paymentId: String, confirm: Boolean) {
        val admin = currentUser.value ?: return
        viewModelScope.launch {
            repository.adminConfirmPayment(admin, paymentId, confirm)
                .onSuccess {
                    showMessage(if (confirm) "Payment confirmed & plan activated." else "Payment declined.")
                }
                .onFailure { showMessage(it.message ?: "Action failed.", isError = true) }
        }
    }

    fun adminToggleSuspend(targetUserId: String, suspend: Boolean) {
        val admin = currentUser.value ?: return
        viewModelScope.launch {
            repository.adminToggleSuspendUser(admin, targetUserId, suspend)
                .onSuccess { showMessage(if (suspend) "Account suspended." else "Account reactivated.") }
                .onFailure { showMessage(it.message ?: "Action failed.", isError = true) }
        }
    }

    fun adminUpdatePlan(config: SubscriptionPlanConfigEntity) {
        val admin = currentUser.value ?: return
        viewModelScope.launch {
            repository.adminUpdatePlanConfig(admin, config)
                .onSuccess { showMessage("${config.displayName} plan configuration updated.") }
                .onFailure { showMessage(it.message ?: "Update failed.", isError = true) }
        }
    }

    fun adminAddReference(kind: String, value: String, secondary: String = "") {
        val admin = currentUser.value ?: return
        viewModelScope.launch {
            repository.adminAddReferenceItem(admin, kind, value, secondary)
                .onSuccess { showMessage("Added successfully.") }
                .onFailure { showMessage(it.message ?: "Could not add item.", isError = true) }
        }
    }

    fun adminDeleteReference(kind: String, value: String) {
        val admin = currentUser.value ?: return
        viewModelScope.launch {
            repository.adminDeleteReferenceItem(admin, kind, value)
                .onSuccess { showMessage("Removed.") }
                .onFailure { showMessage(it.message ?: "Could not remove.", isError = true) }
        }
    }

    fun adminDeleteReview(reviewId: String, doctorUserId: String) {
        val admin = currentUser.value ?: return
        viewModelScope.launch {
            repository.adminDeleteReview(admin, reviewId, doctorUserId)
                .onSuccess { showMessage("Review removed and rating recalculated.") }
                .onFailure { showMessage(it.message ?: "Could not remove review.", isError = true) }
        }
    }

    fun markNotificationRead(id: String) {
        viewModelScope.launch { repository.markNotificationRead(id) }
    }

    fun markAllNotificationsRead() {
        val user = currentUser.value ?: return
        viewModelScope.launch { repository.markAllNotificationsRead(user.id) }
    }
}

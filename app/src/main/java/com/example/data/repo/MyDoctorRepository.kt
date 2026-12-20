package com.example.data.repo

import com.example.data.db.AppointmentEntity
import com.example.data.db.DoctorListing
import com.example.data.db.DoctorProfileEntity
import com.example.data.db.FavoriteDoctorEntity
import com.example.data.db.MyDoctorDatabase
import com.example.data.db.NotificationEntity
import com.example.data.db.PaymentRecordEntity
import com.example.data.db.ReferenceDataEntity
import com.example.data.db.ReviewEntity
import com.example.data.db.SubscriptionPlanConfigEntity
import com.example.data.db.UserEntity
import com.example.data.db.VerificationDocumentEntity
import com.example.data.model.AppointmentStatus
import com.example.data.model.BillingCycle
import com.example.data.model.DocType
import com.example.data.model.NotificationCategory
import com.example.data.model.NotificationChannel
import com.example.data.model.PaymentMethod
import com.example.data.model.PaymentStatus
import com.example.data.model.PlanTier
import com.example.data.model.SubscriptionStatus
import com.example.data.model.UserRole
import com.example.data.model.VerificationStatus
import com.example.data.security.PasswordHasher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.util.UUID

data class DoctorRegistrationInput(
    val fullName: String,
    val email: String,
    val password: String,
    val phone: String,
    val whatsappNumber: String,
    val dateOfBirth: String,
    val gender: String,
    val country: String,
    val city: String,
    val clinicAddress: String,
    val profileImageUri: String?,
    val specialty: String,
    val subSpecialty: String,
    val university: String,
    val medicalDegree: String,
    val yearsExperience: Int,
    val biography: String,
    val languagesSpoken: String,
    val consultationFeeUsd: Double,
    val availableDays: String,
    val workingHours: String,
    val timezone: String,
    val documents: List<Pair<DocType, Pair<String, String>>>, // docType -> (fileName, uri)
    val chosenPlan: PlanTier,
    val billingCycle: BillingCycle,
    val paymentMethod: PaymentMethod
)

class MyDoctorRepository(private val db: MyDoctorDatabase) {

    val allUsers: Flow<List<UserEntity>> = db.userDao().observeAllUsers()
    val allProfiles: Flow<List<DoctorProfileEntity>> = db.doctorProfileDao().observeAllProfiles()
    val allAppointments: Flow<List<AppointmentEntity>> = db.appointmentDao().observeAllAppointments()
    val allReviews: Flow<List<ReviewEntity>> = db.reviewDao().observeAllReviews()
    val allPayments: Flow<List<PaymentRecordEntity>> = db.paymentDao().observeAllPayments()
    val allDocuments: Flow<List<VerificationDocumentEntity>> = db.verificationDocumentDao().observeAllDocuments()
    val subscriptionPlans: Flow<List<SubscriptionPlanConfigEntity>> = db.subscriptionPlanDao().observePlans()
    val specialties: Flow<List<ReferenceDataEntity>> = db.referenceDataDao().observeByKind("SPECIALTY")
    val locations: Flow<List<ReferenceDataEntity>> = db.referenceDataDao().observeByKind("LOCATION")

    /**
     * All doctor listings joined with user metadata, sorted strictly by subscription priority
     * (PRO MAX -> PRO -> BASIC -> NONE) and rating.
     */
    val allDoctorListings: Flow<List<DoctorListing>> = combine(allUsers, allProfiles) { users, profiles ->
        val userMap = users.associateBy { it.id }
        profiles.mapNotNull { profile ->
            val user = userMap[profile.userId] ?: return@mapNotNull null
            DoctorListing(user = user, profile = profile)
        }.sortedWith(
            compareByDescending<DoctorListing> {
                if (it.profile.subscriptionStatus == SubscriptionStatus.ACTIVE) it.profile.planTier.rank else 0
            }
                .thenByDescending { it.profile.isFeatured }
                .thenByDescending { it.profile.ratingAvg }
                .thenByDescending { it.profile.yearsExperience }
        )
    }

    /**
     * Publicly visible doctors strictly gated behind administrator verification AND non-suspended status.
     */
    val verifiedPublicDoctors: Flow<List<DoctorListing>> = combine(allDoctorListings) { arrays ->
        arrays.first().filter {
            it.profile.verificationStatus == VerificationStatus.APPROVED && !it.user.isSuspended
        }
    }

    suspend fun initialize() {
        SeedData.seedIfNeeded(db)
    }

    suspend fun getUserById(userId: String): UserEntity? = db.userDao().getUserById(userId)

    fun observeUser(userId: String): Flow<UserEntity?> = db.userDao().observeUserById(userId)

    fun observeDoctorProfile(userId: String): Flow<DoctorProfileEntity?> =
        db.doctorProfileDao().observeProfile(userId)

    fun observePatientAppointments(patientId: String): Flow<List<AppointmentEntity>> =
        db.appointmentDao().observePatientAppointments(patientId)

    fun observeDoctorAppointments(doctorId: String): Flow<List<AppointmentEntity>> =
        db.appointmentDao().observeDoctorAppointments(doctorId)

    fun observeBookedSlots(doctorId: String, dateIso: String): Flow<List<String>> =
        db.appointmentDao().observeBookedSlots(doctorId, dateIso)

    fun observeDoctorReviews(doctorId: String): Flow<List<ReviewEntity>> =
        db.reviewDao().observeDoctorReviews(doctorId)

    fun observeFavoriteIds(patientId: String): Flow<List<String>> =
        db.favoriteDao().observeFavoriteDoctorIds(patientId)

    fun observeDoctorPayments(doctorId: String): Flow<List<PaymentRecordEntity>> =
        db.paymentDao().observeDoctorPayments(doctorId)

    fun observeNotifications(userId: String): Flow<List<NotificationEntity>> =
        db.notificationDao().observeForUser(userId)

    /**
     * Role-enforced private document access: only owning doctor or authorized Admin may view verification files.
     */
    fun observePrivateDocuments(requester: UserEntity, doctorUserId: String): Flow<List<VerificationDocumentEntity>> {
        require(requester.role == UserRole.ADMIN || requester.id == doctorUserId) {
            "Unauthorized access to doctor verification documents."
        }
        return db.verificationDocumentDao().observeDocumentsForDoctor(doctorUserId)
    }

    suspend fun login(email: String, password: String): Result<UserEntity> {
        val cleanEmail = email.trim().lowercase()
        val user = db.userDao().getUserByEmail(cleanEmail)
            ?: return Result.failure(IllegalArgumentException("No account found for this email."))
        if (user.isSuspended) {
            return Result.failure(IllegalStateException("This account is suspended. Please contact support."))
        }
        if (!PasswordHasher.verify(password, user.passwordSalt, user.passwordHash)) {
            return Result.failure(IllegalArgumentException("Incorrect password. Please try again."))
        }
        return Result.success(user)
    }

    suspend fun registerPatient(
        fullName: String,
        email: String,
        phone: String,
        password: String,
        country: String,
        city: String,
        profileImageUri: String?
    ): Result<UserEntity> {
        val cleanEmail = email.trim().lowercase()
        if (fullName.isBlank() || cleanEmail.isBlank() || !cleanEmail.contains("@") || password.length < 6) {
            return Result.failure(IllegalArgumentException("Please enter a valid name, email, and password (min 6 chars)."))
        }
        if (db.userDao().getUserByEmail(cleanEmail) != null) {
            return Result.failure(IllegalStateException("An account with this email already exists."))
        }
        val salt = PasswordHasher.generateSalt()
        val user = UserEntity(
            id = "pat-${UUID.randomUUID().toString().take(8)}",
            fullName = fullName.trim(),
            email = cleanEmail,
            phone = phone.trim(),
            passwordHash = PasswordHasher.hash(password, salt),
            passwordSalt = salt,
            role = UserRole.PATIENT,
            country = country.trim(),
            city = city.trim(),
            profileImageUri = profileImageUri
        )
        db.userDao().insertUser(user)
        pushNotification(
            userId = user.id,
            title = "Welcome to MY DOCTOR",
            message = "Your patient account is ready. Discover verified specialists worldwide.",
            category = NotificationCategory.SYSTEM,
            channel = NotificationChannel.IN_APP
        )
        return Result.success(user)
    }

    suspend fun registerDoctor(input: DoctorRegistrationInput): Result<UserEntity> {
        val cleanEmail = input.email.trim().lowercase()
        if (input.fullName.isBlank() || !cleanEmail.contains("@") || input.password.length < 6) {
            return Result.failure(IllegalArgumentException("Complete required personal and account credentials."))
        }
        if (input.specialty.isBlank() || input.university.isBlank() || input.medicalDegree.isBlank()) {
            return Result.failure(IllegalArgumentException("Complete your medical specialty and degree details."))
        }
        if (db.userDao().getUserByEmail(cleanEmail) != null) {
            return Result.failure(IllegalStateException("An account with this email already exists."))
        }

        val salt = PasswordHasher.generateSalt()
        val userId = "doc-${UUID.randomUUID().toString().take(8)}"
        val user = UserEntity(
            id = userId,
            fullName = input.fullName.trim(),
            email = cleanEmail,
            phone = input.phone.trim(),
            passwordHash = PasswordHasher.hash(input.password, salt),
            passwordSalt = salt,
            role = UserRole.DOCTOR,
            country = input.country.trim(),
            city = input.city.trim(),
            profileImageUri = input.profileImageUri
        )
        val profile = DoctorProfileEntity(
            userId = userId,
            dateOfBirth = input.dateOfBirth.trim(),
            gender = input.gender.trim(),
            whatsappNumber = input.whatsappNumber.ifBlank { input.phone }.trim(),
            clinicAddress = input.clinicAddress.trim(),
            specialty = input.specialty.trim(),
            subSpecialty = input.subSpecialty.trim(),
            university = input.university.trim(),
            medicalDegree = input.medicalDegree.trim(),
            yearsExperience = input.yearsExperience.coerceAtLeast(0),
            biography = input.biography.trim(),
            languagesSpoken = input.languagesSpoken.trim(),
            consultationFeeUsd = input.consultationFeeUsd.coerceAtLeast(0.0),
            availableDays = input.availableDays.ifBlank { "Mon,Tue,Wed,Thu,Fri" },
            workingHours = input.workingHours.ifBlank { "09:00 - 17:00" },
            timezone = input.timezone.ifBlank { "UTC" },
            verificationStatus = VerificationStatus.PENDING,
            planTier = input.chosenPlan,
            billingCycle = input.billingCycle,
            subscriptionStatus = SubscriptionStatus.PENDING_PAYMENT // Never activate until confirmed!
        )

        db.userDao().insertUser(user)
        db.doctorProfileDao().upsertProfile(profile)

        input.documents.forEach { (docType, fileInfo) ->
            db.verificationDocumentDao().insertDocument(
                VerificationDocumentEntity(
                    id = "vdoc-${UUID.randomUUID().toString().take(8)}",
                    doctorUserId = userId,
                    docType = docType,
                    fileName = fileInfo.first,
                    fileUri = fileInfo.second,
                    status = "UPLOADED"
                )
            )
        }

        // Record pending subscription payment (awaiting server-side confirmation)
        val planConfig = db.subscriptionPlanDao().getPlan(input.chosenPlan)
        val amountUsd = when (input.billingCycle) {
            BillingCycle.MONTHLY -> planConfig?.monthlyPriceUsd ?: 20.0
            BillingCycle.ANNUAL -> planConfig?.annualPriceUsd ?: 240.0
        }
        val refCode = "PAY-${UUID.randomUUID().toString().take(6).uppercase()}"
        db.paymentDao().insertPayment(
            PaymentRecordEntity(
                id = "pay-${UUID.randomUUID().toString().take(8)}",
                doctorUserId = userId,
                doctorName = user.fullName,
                planTier = input.chosenPlan,
                billingCycle = input.billingCycle,
                amountUsd = amountUsd,
                currency = "USD",
                paymentMethod = input.paymentMethod,
                status = PaymentStatus.PENDING_CONFIRMATION,
                referenceCode = refCode
            )
        )

        pushNotification(
            userId = userId,
            title = "Application Submitted — Pending Review",
            message = "Your credentials and ${input.chosenPlan.name} payment ($refCode) are awaiting verification. Paid features unlock only after confirmation.",
            category = NotificationCategory.VERIFICATION,
            channel = NotificationChannel.EMAIL_READY
        )
        pushNotification(
            userId = "admin-1",
            title = "New Doctor Registration",
            message = "${user.fullName} (${profile.specialty}, ${user.country}) awaits credential review.",
            category = NotificationCategory.VERIFICATION,
            channel = NotificationChannel.IN_APP
        )
        return Result.success(user)
    }

    suspend fun bookAppointment(
        patient: UserEntity,
        doctor: DoctorListing,
        dateIso: String,
        timeSlot: String,
        contactPhone: String,
        contactEmail: String,
        timezone: String,
        message: String
    ): Result<AppointmentEntity> {
        if (doctor.profile.verificationStatus != VerificationStatus.APPROVED) {
            return Result.failure(IllegalStateException("This doctor is not yet verified for public bookings."))
        }
        // Double-booking prevention check
        val existingCount = db.appointmentDao().countActiveSlotBookings(
            doctorId = doctor.user.id,
            dateIso = dateIso,
            timeSlot = timeSlot
        )
        if (existingCount > 0) {
            return Result.failure(IllegalStateException("This time slot is already booked. Please choose another time."))
        }

        // Enforce backend subscription monthly request cap
        val planConfig = db.subscriptionPlanDao().getPlan(doctor.profile.planTier)
        val limit = planConfig?.monthlyAppointmentLimit ?: 50
        if (limit > 0 && doctor.profile.monthlyAppointmentsUsed >= limit) {
            return Result.failure(IllegalStateException("This doctor has reached their monthly booking request limit."))
        }

        val appt = AppointmentEntity(
            id = "appt-${UUID.randomUUID().toString().take(8)}",
            patientUserId = patient.id,
            patientName = patient.fullName,
            patientPhone = contactPhone.trim(),
            patientEmail = contactEmail.trim(),
            doctorUserId = doctor.user.id,
            doctorName = doctor.user.fullName,
            doctorSpecialty = doctor.profile.specialty,
            dateIso = dateIso,
            timeSlot = timeSlot,
            patientTimezone = timezone,
            message = message.trim(),
            status = AppointmentStatus.PENDING
        )
        db.appointmentDao().insertAppointment(appt)
        db.doctorProfileDao().upsertProfile(
            doctor.profile.copy(monthlyAppointmentsUsed = doctor.profile.monthlyAppointmentsUsed + 1)
        )

        pushNotification(
            userId = doctor.user.id,
            title = "New Appointment Request",
            message = "${patient.fullName} requested $dateIso at $timeSlot ($timezone).",
            category = NotificationCategory.APPOINTMENT,
            channel = NotificationChannel.WHATSAPP_READY
        )
        pushNotification(
            userId = patient.id,
            title = "Request Sent",
            message = "Your request with ${doctor.user.fullName} on $dateIso at $timeSlot is pending approval.",
            category = NotificationCategory.APPOINTMENT,
            channel = NotificationChannel.EMAIL_READY
        )
        return Result.success(appt)
    }

    suspend fun updateAppointmentStatus(
        appointmentId: String,
        newStatus: AppointmentStatus
    ): Result<Unit> {
        val appt = db.appointmentDao().getById(appointmentId)
            ?: return Result.failure(IllegalArgumentException("Appointment not found."))
        db.appointmentDao().updateStatus(appointmentId, newStatus)
        val title = when (newStatus) {
            AppointmentStatus.ACCEPTED -> "Appointment Confirmed"
            AppointmentStatus.REJECTED -> "Appointment Declined"
            AppointmentStatus.CANCELLED -> "Appointment Cancelled"
            AppointmentStatus.COMPLETED -> "Appointment Completed"
            AppointmentStatus.PENDING -> "Appointment Pending"
        }
        val msg = when (newStatus) {
            AppointmentStatus.ACCEPTED -> "${appt.doctorName} accepted your appointment on ${appt.dateIso} at ${appt.timeSlot}."
            AppointmentStatus.REJECTED -> "${appt.doctorName} could not accept your slot on ${appt.dateIso} at ${appt.timeSlot}."
            AppointmentStatus.CANCELLED -> "Appointment on ${appt.dateIso} at ${appt.timeSlot} with ${appt.doctorName} was cancelled."
            AppointmentStatus.COMPLETED -> "Visit completed with ${appt.doctorName}. You can now leave a verified review."
            AppointmentStatus.PENDING -> "Appointment status updated."
        }
        pushNotification(appt.patientUserId, title, msg, NotificationCategory.APPOINTMENT, NotificationChannel.WHATSAPP_READY)
        if (newStatus == AppointmentStatus.CANCELLED) {
            pushNotification(appt.doctorUserId, title, "Patient ${appt.patientName} cancelled ${appt.dateIso} at ${appt.timeSlot}.", NotificationCategory.APPOINTMENT)
        }
        return Result.success(Unit)
    }

    suspend fun toggleFavorite(patientId: String, doctorUserId: String, isCurrentlyFavorite: Boolean) {
        if (isCurrentlyFavorite) {
            db.favoriteDao().removeFavorite(patientId, doctorUserId)
        } else {
            db.favoriteDao().addFavorite(FavoriteDoctorEntity(patientId, doctorUserId))
        }
    }

    suspend fun recordDoctorView(doctorUserId: String) {
        db.doctorProfileDao().incrementViews(doctorUserId)
    }

    suspend fun submitReview(
        appointment: AppointmentEntity,
        patient: UserEntity,
        rating: Int,
        comment: String
    ): Result<Unit> {
        if (appointment.status != AppointmentStatus.COMPLETED) {
            return Result.failure(IllegalStateException("You can review a doctor after a completed appointment."))
        }
        val cleanRating = rating.coerceIn(1, 5)
        db.reviewDao().insertReview(
            ReviewEntity(
                id = "rev-${UUID.randomUUID().toString().take(8)}",
                appointmentId = appointment.id,
                doctorUserId = appointment.doctorUserId,
                patientUserId = patient.id,
                patientName = patient.fullName,
                rating = cleanRating,
                comment = comment.trim()
            )
        )
        recalculateDoctorRating(appointment.doctorUserId)
        pushNotification(
            userId = appointment.doctorUserId,
            title = "New Patient Review ($cleanRating★)",
            message = "${patient.fullName} left feedback on your profile.",
            category = NotificationCategory.SYSTEM
        )
        return Result.success(Unit)
    }

    private suspend fun recalculateDoctorRating(doctorUserId: String) {
        val reviews = db.reviewDao().getDoctorReviews(doctorUserId)
        val count = reviews.size
        val avg = if (count == 0) 0.0 else reviews.map { it.rating }.average()
        db.doctorProfileDao().updateRating(doctorUserId, avg, count)
    }

    suspend fun updateDoctorProfile(profile: DoctorProfileEntity) {
        db.doctorProfileDao().upsertProfile(profile)
    }

    suspend fun addDoctorVerificationDocument(
        doctorUserId: String,
        docType: DocType,
        fileName: String,
        fileUri: String
    ) {
        db.verificationDocumentDao().insertDocument(
            VerificationDocumentEntity(
                id = "vdoc-${UUID.randomUUID().toString().take(8)}",
                doctorUserId = doctorUserId,
                docType = docType,
                fileName = fileName,
                fileUri = fileUri,
                status = "UPLOADED"
            )
        )
    }

    suspend fun requestSubscriptionChange(
        doctorUserId: String,
        doctorName: String,
        tier: PlanTier,
        cycle: BillingCycle,
        method: PaymentMethod
    ): Result<PaymentRecordEntity> {
        val plan = db.subscriptionPlanDao().getPlan(tier)
            ?: return Result.failure(IllegalArgumentException("Subscription plan not found."))
        val amount = if (cycle == BillingCycle.MONTHLY) plan.monthlyPriceUsd else plan.annualPriceUsd
        val refCode = "SUB-${UUID.randomUUID().toString().take(6).uppercase()}"
        val record = PaymentRecordEntity(
            id = "pay-${UUID.randomUUID().toString().take(8)}",
            doctorUserId = doctorUserId,
            doctorName = doctorName,
            planTier = tier,
            billingCycle = cycle,
            amountUsd = amount,
            currency = "USD",
            paymentMethod = method,
            status = PaymentStatus.PENDING_CONFIRMATION,
            referenceCode = refCode
        )
        db.paymentDao().insertPayment(record)
        pushNotification(
            userId = doctorUserId,
            title = "Subscription Payment Pending",
            message = "Your ${plan.displayName} (${cycle.name.lowercase()}) request $refCode ($${amount.toInt()} USD) is awaiting server confirmation before activating.",
            category = NotificationCategory.PAYMENT,
            channel = NotificationChannel.EMAIL_READY
        )
        pushNotification(
            userId = "admin-1",
            title = "Payment Verification Request",
            message = "$doctorName requested ${plan.displayName} (${cycle.name}) ref $refCode.",
            category = NotificationCategory.PAYMENT
        )
        return Result.success(record)
    }

    suspend fun cancelDoctorSubscription(doctorUserId: String) {
        val profile = db.doctorProfileDao().getProfile(doctorUserId) ?: return
        db.doctorProfileDao().upsertProfile(
            profile.copy(subscriptionStatus = SubscriptionStatus.CANCELLED)
        )
        pushNotification(
            userId = doctorUserId,
            title = "Subscription Cancelled",
            message = "Your recurring billing is cancelled. Paid perks stop at expiration.",
            category = NotificationCategory.SUBSCRIPTION
        )
    }

    // --- ADMIN OPERATIONS (Role-Checked) ---
    suspend fun adminReviewDoctor(
        admin: UserEntity,
        doctorUserId: String,
        approve: Boolean,
        reason: String
    ): Result<Unit> {
        if (admin.role != UserRole.ADMIN) {
            return Result.failure(SecurityException("Administrator permissions required."))
        }
        val status = if (approve) VerificationStatus.APPROVED else VerificationStatus.REJECTED
        db.doctorProfileDao().updateVerification(doctorUserId, status, reason.trim())
        db.verificationDocumentDao().updateStatusForDoctor(
            doctorUserId,
            if (approve) "VERIFIED" else "REJECTED"
        )
        pushNotification(
            userId = doctorUserId,
            title = if (approve) "Profile Verified!" else "Verification Update",
            message = if (approve) {
                "Your medical credentials were approved. Your profile is now publicly listed worldwide."
            } else {
                "Your verification was declined: ${reason.ifBlank { "Please re-upload valid credentials." }}"
            },
            category = NotificationCategory.VERIFICATION,
            channel = NotificationChannel.EMAIL_READY
        )
        return Result.success(Unit)
    }

    /**
     * Explicit server-side confirmation step: ONLY here do paid plan perks activate.
     */
    suspend fun adminConfirmPayment(
        admin: UserEntity,
        paymentId: String,
        confirm: Boolean
    ): Result<Unit> {
        if (admin.role != UserRole.ADMIN) {
            return Result.failure(SecurityException("Administrator permissions required."))
        }
        val payment = db.paymentDao().getById(paymentId)
            ?: return Result.failure(IllegalArgumentException("Payment record not found."))
        val now = System.currentTimeMillis()
        if (!confirm) {
            db.paymentDao().updatePaymentStatus(paymentId, PaymentStatus.FAILED, null)
            pushNotification(
                userId = payment.doctorUserId,
                title = "Payment Declined",
                message = "Payment ref ${payment.referenceCode} could not be confirmed. Plan not activated.",
                category = NotificationCategory.PAYMENT
            )
            return Result.success(Unit)
        }
        db.paymentDao().updatePaymentStatus(paymentId, PaymentStatus.CONFIRMED, now)
        val profile = db.doctorProfileDao().getProfile(payment.doctorUserId)
        if (profile != null) {
            val durationMs = if (payment.billingCycle == BillingCycle.ANNUAL) {
                365L * 24L * 60L * 60L * 1000L
            } else {
                30L * 24L * 60L * 60L * 1000L
            }
            db.doctorProfileDao().upsertProfile(
                profile.copy(
                    planTier = payment.planTier,
                    billingCycle = payment.billingCycle,
                    subscriptionStatus = SubscriptionStatus.ACTIVE,
                    subscriptionExpiresAt = now + durationMs,
                    isFeatured = payment.planTier == PlanTier.PRO_MAX
                )
            )
        }
        pushNotification(
            userId = payment.doctorUserId,
            title = "Payment Confirmed — ${payment.planTier.name} Active",
            message = "Reference ${payment.referenceCode} ($${payment.amountUsd.toInt()} USD) verified. Your plan features are now active.",
            category = NotificationCategory.PAYMENT,
            channel = NotificationChannel.EMAIL_READY
        )
        return Result.success(Unit)
    }

    suspend fun adminToggleSuspendUser(admin: UserEntity, targetUserId: String, suspend: Boolean): Result<Unit> {
        if (admin.role != UserRole.ADMIN) {
            return Result.failure(SecurityException("Administrator permissions required."))
        }
        if (targetUserId == admin.id) {
            return Result.failure(IllegalArgumentException("Cannot suspend your own administrator account."))
        }
        db.userDao().setSuspended(targetUserId, suspend)
        return Result.success(Unit)
    }

    suspend fun adminUpdatePlanConfig(admin: UserEntity, config: SubscriptionPlanConfigEntity): Result<Unit> {
        if (admin.role != UserRole.ADMIN) {
            return Result.failure(SecurityException("Administrator permissions required."))
        }
        db.subscriptionPlanDao().upsertPlan(config.copy(updatedAt = System.currentTimeMillis()))
        return Result.success(Unit)
    }

    suspend fun adminAddReferenceItem(admin: UserEntity, kind: String, value: String, secondary: String = ""): Result<Unit> {
        if (admin.role != UserRole.ADMIN) {
            return Result.failure(SecurityException("Administrator permissions required."))
        }
        if (value.isBlank()) return Result.failure(IllegalArgumentException("Value cannot be empty."))
        db.referenceDataDao().upsert(ReferenceDataEntity(kind, value.trim(), secondary.trim()))
        return Result.success(Unit)
    }

    suspend fun adminDeleteReferenceItem(admin: UserEntity, kind: String, value: String): Result<Unit> {
        if (admin.role != UserRole.ADMIN) {
            return Result.failure(SecurityException("Administrator permissions required."))
        }
        db.referenceDataDao().delete(kind, value)
        return Result.success(Unit)
    }

    suspend fun reportReview(reviewId: String) {
        db.reviewDao().setReported(reviewId, true)
    }

    suspend fun adminDeleteReview(admin: UserEntity, reviewId: String, doctorUserId: String): Result<Unit> {
        if (admin.role != UserRole.ADMIN) {
            return Result.failure(SecurityException("Administrator permissions required."))
        }
        db.reviewDao().deleteReview(reviewId)
        recalculateDoctorRating(doctorUserId)
        return Result.success(Unit)
    }

    suspend fun markNotificationRead(id: String) = db.notificationDao().markRead(id)
    suspend fun markAllNotificationsRead(userId: String) = db.notificationDao().markAllRead(userId)

    private suspend fun pushNotification(
        userId: String,
        title: String,
        message: String,
        category: NotificationCategory,
        channel: NotificationChannel = NotificationChannel.IN_APP
    ) {
        db.notificationDao().insert(
            NotificationEntity(
                id = "notif-${UUID.randomUUID().toString().take(8)}",
                userId = userId,
                title = title,
                message = message,
                channel = channel,
                category = category
            )
        )
    }
}

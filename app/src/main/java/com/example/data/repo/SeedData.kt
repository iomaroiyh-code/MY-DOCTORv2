package com.example.data.repo

import com.example.data.db.AppointmentEntity
import com.example.data.db.DoctorProfileEntity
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
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

private fun offsetIsoDate(daysOffset: Int): String {
    val cal = Calendar.getInstance()
    cal.add(Calendar.DAY_OF_YEAR, daysOffset)
    return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
}

object SeedData {
    private val defaultPlans = listOf(
        SubscriptionPlanConfigEntity(
            tier = PlanTier.BASIC,
            displayName = "BASIC",
            monthlyPriceUsd = 20.0,
            annualPriceUsd = 240.0,
            monthlyAppointmentLimit = 50,
            searchPriorityRank = 1,
            featuresPipeSeparated = listOf(
                "Professional doctor profile",
                "Global search listing",
                "Up to 50 appointment requests/month",
                "Appointment management",
                "WhatsApp contact button",
                "Basic profile statistics",
                "Patient reviews & ratings"
            ).joinToString("|")
        ),
        SubscriptionPlanConfigEntity(
            tier = PlanTier.PRO,
            displayName = "PRO",
            monthlyPriceUsd = 50.0,
            annualPriceUsd = 600.0,
            monthlyAppointmentLimit = 300,
            searchPriorityRank = 2,
            featuresPipeSeparated = listOf(
                "Everything in BASIC",
                "Up to 300 appointment requests/month",
                "Improved search visibility",
                "PRO badge on profile",
                "Advanced analytics dashboard",
                "Clinic gallery & team photos",
                "Advanced availability management",
                "Profile customization",
                "Priority support"
            ).joinToString("|")
        ),
        SubscriptionPlanConfigEntity(
            tier = PlanTier.PRO_MAX,
            displayName = "PRO MAX",
            monthlyPriceUsd = 200.0,
            annualPriceUsd = 2400.0,
            monthlyAppointmentLimit = -1,
            searchPriorityRank = 3,
            featuresPipeSeparated = listOf(
                "Everything in PRO",
                "Unlimited requests (fair-use policy)",
                "Highest search visibility priority",
                "PRO MAX premium badge",
                "Advanced profile customization",
                "Multiple clinic branches",
                "Medical team management",
                "Advanced analytics & monthly reports",
                "VIP support",
                "Featured doctor placement"
            ).joinToString("|")
        )
    )

    private val defaultSpecialties = listOf(
        "Cardiologist",
        "Dermatologist",
        "Dentist",
        "Pediatrician",
        "Neurologist",
        "Psychologist",
        "Ophthalmologist",
        "Orthopedic Specialist",
        "General Practitioner",
        "Gynecologist",
        "Endocrinologist",
        "ENT Specialist"
    )

    private val defaultLocations = listOf(
        "United Kingdom" to "London",
        "France" to "Paris",
        "United Arab Emirates" to "Dubai",
        "United States" to "New York",
        "Spain" to "Madrid",
        "Canada" to "Toronto",
        "Switzerland" to "Zurich",
        "Saudi Arabia" to "Riyadh",
        "Morocco" to "Casablanca",
        "Germany" to "Munich"
    )

    suspend fun seedIfNeeded(db: MyDoctorDatabase) {
        if (db.userDao().countUsers() > 0) return

        val now = System.currentTimeMillis()
        val thirtyDaysMs = 30L * 24L * 60L * 60L * 1000L

        db.subscriptionPlanDao().upsertPlans(defaultPlans)
        db.referenceDataDao().upsertAll(
            defaultSpecialties.map { ReferenceDataEntity("SPECIALTY", it) } +
                defaultLocations.map { (country, city) ->
                    ReferenceDataEntity("LOCATION", "$country | $city", country)
                }
        )

        fun makeUser(
            id: String,
            name: String,
            email: String,
            phone: String,
            password: String,
            role: UserRole,
            country: String,
            city: String
        ): UserEntity {
            val salt = PasswordHasher.generateSalt()
            return UserEntity(
                id = id,
                fullName = name,
                email = email,
                phone = phone,
                passwordHash = PasswordHasher.hash(password, salt),
                passwordSalt = salt,
                role = role,
                country = country,
                city = city
            )
        }

        // Core platform accounts
        val admin = makeUser(
            id = "admin-1",
            name = "Dr. Karim Mansouri (Admin)",
            email = "admin@mydoctor.global",
            phone = "+41445001122",
            password = "password123",
            role = UserRole.ADMIN,
            country = "Switzerland",
            city = "Zurich"
        )
        val patient = makeUser(
            id = "patient-1",
            name = "Sarah Benali",
            email = "patient@mydoctor.global",
            phone = "+447700900123",
            password = "password123",
            role = UserRole.PATIENT,
            country = "United Kingdom",
            city = "London"
        )
        db.userDao().insertUser(admin)
        db.userDao().insertUser(patient)

        // Seed international doctors (verified + 1 pending for admin review queue)
        data class DocSeed(
            val user: UserEntity,
            val profile: DoctorProfileEntity
        )

        val doctors = listOf(
            DocSeed(
                makeUser(
                    "doc-1", "Dr. Nadia Al-Mansoor", "nadia@mydoctor.global", "+442079460958",
                    "password123", UserRole.DOCTOR, "United Kingdom", "London"
                ),
                DoctorProfileEntity(
                    userId = "doc-1",
                    dateOfBirth = "1986-04-12",
                    gender = "Female",
                    whatsappNumber = "+442079460958",
                    clinicAddress = "42 Harley Street, Marylebone, London",
                    clinicBranches = "Harley Street Flagship | Kensington Heart Clinic",
                    teamMembers = "Dr. James Miller (Echo Specialist) | Nurse Elena Ortiz",
                    specialty = "Cardiologist",
                    subSpecialty = "Interventional Cardiology & Preventive Heart Care",
                    university = "Imperial College London",
                    medicalDegree = "MBBS, FRCP, MD",
                    yearsExperience = 14,
                    biography = "Consultant cardiologist specializing in minimally invasive diagnostics, preventive heart health, and complex arrhythmia management for international patients.",
                    languagesSpoken = "English, Arabic, French",
                    consultationFeeUsd = 180.0,
                    availableDays = "Mon,Tue,Wed,Thu,Fri",
                    workingHours = "09:00 - 17:00",
                    timezone = "Europe/London (GMT+0)",
                    avatarPreset = "female_cardio",
                    verificationStatus = VerificationStatus.APPROVED,
                    profileViews = 1482,
                    isFeatured = true,
                    ratingAvg = 4.9,
                    reviewCount = 2,
                    planTier = PlanTier.PRO_MAX,
                    billingCycle = BillingCycle.ANNUAL,
                    subscriptionStatus = SubscriptionStatus.ACTIVE,
                    subscriptionExpiresAt = now + thirtyDaysMs * 8,
                    monthlyAppointmentsUsed = 34
                )
            ),
            DocSeed(
                makeUser(
                    "doc-2", "Dr. Thomas Laurent", "thomas@mydoctor.global", "+33142685300",
                    "password123", UserRole.DOCTOR, "France", "Paris"
                ),
                DoctorProfileEntity(
                    userId = "doc-2",
                    dateOfBirth = "1979-11-03",
                    gender = "Male",
                    whatsappNumber = "+33142685300",
                    clinicAddress = "18 Avenue Montaigne, 75008 Paris",
                    clinicBranches = "Paris Montaigne Center",
                    teamMembers = "Dr. Claire Moreau (Neurophysiology)",
                    specialty = "Neurologist",
                    subSpecialty = "Migraine, Sleep & Cognitive Disorders",
                    university = "Sorbonne Université",
                    medicalDegree = "MD, PhD Neurology",
                    yearsExperience = 19,
                    biography = "Head of outpatient neurology focusing on evidence-based headache therapy, sleep architecture recovery, and neuro-preventive consultations in French and English.",
                    languagesSpoken = "French, English, Spanish",
                    consultationFeeUsd = 140.0,
                    availableDays = "Mon,Tue,Thu,Fri",
                    workingHours = "09:30 - 18:00",
                    timezone = "Europe/Paris (CET)",
                    avatarPreset = "male_neuro",
                    verificationStatus = VerificationStatus.APPROVED,
                    profileViews = 924,
                    isFeatured = true,
                    ratingAvg = 4.8,
                    reviewCount = 1,
                    planTier = PlanTier.PRO,
                    billingCycle = BillingCycle.MONTHLY,
                    subscriptionStatus = SubscriptionStatus.ACTIVE,
                    subscriptionExpiresAt = now + (4L * 24L * 60L * 60L * 1000L), // Expiring soon reminder!
                    monthlyAppointmentsUsed = 28
                )
            ),
            DocSeed(
                makeUser(
                    "doc-3", "Dr. Amina Haddad", "amina@mydoctor.global", "+97143998120",
                    "password123", UserRole.DOCTOR, "United Arab Emirates", "Dubai"
                ),
                DoctorProfileEntity(
                    userId = "doc-3",
                    dateOfBirth = "1988-08-21",
                    gender = "Female",
                    whatsappNumber = "+97143998120",
                    clinicAddress = "Building 64, Dubai Healthcare City",
                    clinicBranches = "DHCC Main Wing | Marina Family Suite",
                    teamMembers = "Dr. Yousef Saleh (Allergy) | Nurse Priya Nair",
                    specialty = "Pediatrician",
                    subSpecialty = "Neonatal Care & Childhood Development",
                    university = "American University of Beirut",
                    medicalDegree = "MD, ABP Board Certified",
                    yearsExperience = 11,
                    biography = "Compassionate board-certified pediatrician providing newborn guidance, developmental milestones tracking, immunization planning, and family tele-consults across Gulf time zones.",
                    languagesSpoken = "Arabic, English, French",
                    consultationFeeUsd = 120.0,
                    availableDays = "Sun,Mon,Tue,Wed,Thu",
                    workingHours = "10:00 - 18:30",
                    timezone = "Asia/Dubai (GST)",
                    avatarPreset = "female_peds",
                    verificationStatus = VerificationStatus.APPROVED,
                    profileViews = 1165,
                    isFeatured = true,
                    ratingAvg = 5.0,
                    reviewCount = 1,
                    planTier = PlanTier.PRO_MAX,
                    billingCycle = BillingCycle.MONTHLY,
                    subscriptionStatus = SubscriptionStatus.ACTIVE,
                    subscriptionExpiresAt = now + thirtyDaysMs,
                    monthlyAppointmentsUsed = 47
                )
            ),
            DocSeed(
                makeUser(
                    "doc-4", "Dr. Sophia Chen", "sophia@mydoctor.global", "+12125550198",
                    "password123", UserRole.DOCTOR, "United States", "New York"
                ),
                DoctorProfileEntity(
                    userId = "doc-4",
                    dateOfBirth = "1987-01-19",
                    gender = "Female",
                    whatsappNumber = "+12125550198",
                    clinicAddress = "520 Madison Avenue, Suite 14, New York",
                    specialty = "Dermatologist",
                    subSpecialty = "Clinical & Cosmetic Dermatology",
                    university = "Johns Hopkins University",
                    medicalDegree = "MD, FAAD",
                    yearsExperience = 12,
                    biography = "Board-certified dermatologist treating eczema, acne scarring, pigmentation, and comprehensive skin screenings using non-invasive imaging.",
                    languagesSpoken = "English, Mandarin",
                    consultationFeeUsd = 210.0,
                    availableDays = "Mon,Wed,Fri",
                    workingHours = "09:00 - 16:30",
                    timezone = "America/New_York (EST)",
                    avatarPreset = "monogram",
                    verificationStatus = VerificationStatus.APPROVED,
                    profileViews = 640,
                    ratingAvg = 4.7,
                    reviewCount = 0,
                    planTier = PlanTier.PRO,
                    billingCycle = BillingCycle.ANNUAL,
                    subscriptionStatus = SubscriptionStatus.ACTIVE,
                    subscriptionExpiresAt = now + thirtyDaysMs * 6,
                    monthlyAppointmentsUsed = 19
                )
            ),
            DocSeed(
                makeUser(
                    "doc-5", "Dr. Carlos Vega", "carlos@mydoctor.global", "+34915550144",
                    "password123", UserRole.DOCTOR, "Spain", "Madrid"
                ),
                DoctorProfileEntity(
                    userId = "doc-5",
                    dateOfBirth = "1982-06-10",
                    gender = "Male",
                    whatsappNumber = "+34915550144",
                    clinicAddress = "Calle de Serrano 92, Madrid",
                    specialty = "Orthopedic Specialist",
                    subSpecialty = "Sports Medicine & Joint Preservation",
                    university = "Universidad Complutense de Madrid",
                    medicalDegree = "MD, Orthopaedic Surgery",
                    yearsExperience = 16,
                    biography = "Specializing in knee and shoulder rehabilitation, sports injury recovery, and conservative joint preservation for active adults.",
                    languagesSpoken = "Spanish, English",
                    consultationFeeUsd = 110.0,
                    availableDays = "Mon,Tue,Thu,Fri",
                    workingHours = "08:30 - 15:30",
                    timezone = "Europe/Madrid (CET)",
                    avatarPreset = "monogram",
                    verificationStatus = VerificationStatus.APPROVED,
                    profileViews = 412,
                    ratingAvg = 4.6,
                    reviewCount = 0,
                    planTier = PlanTier.BASIC,
                    billingCycle = BillingCycle.MONTHLY,
                    subscriptionStatus = SubscriptionStatus.ACTIVE,
                    subscriptionExpiresAt = now + thirtyDaysMs,
                    monthlyAppointmentsUsed = 14
                )
            ),
            DocSeed(
                makeUser(
                    "doc-6", "Dr. Youssef El Idrissi", "youssef@mydoctor.global", "+212661001234",
                    "password123", UserRole.DOCTOR, "Morocco", "Casablanca"
                ),
                DoctorProfileEntity(
                    userId = "doc-6",
                    dateOfBirth = "1990-02-27",
                    gender = "Male",
                    whatsappNumber = "+212661001234",
                    clinicAddress = "Boulevard d'Anfa 114, Casablanca",
                    specialty = "Dentist",
                    subSpecialty = "Digital Implantology & Orthodontics",
                    university = "Faculté de Médecine Dentaire de Casablanca",
                    medicalDegree = "DDS, MSc",
                    yearsExperience = 8,
                    biography = "Modern pain-free dentistry focused on 3D-guided implants, smile design, and preventive family dental care.",
                    languagesSpoken = "Arabic, French, English",
                    consultationFeeUsd = 65.0,
                    availableDays = "Mon,Tue,Wed,Thu,Fri,Sat",
                    workingHours = "09:00 - 19:00",
                    timezone = "Africa/Casablanca (GMT+1)",
                    avatarPreset = "monogram",
                    verificationStatus = VerificationStatus.PENDING,
                    profileViews = 0,
                    ratingAvg = 0.0,
                    reviewCount = 0,
                    planTier = PlanTier.PRO,
                    billingCycle = BillingCycle.MONTHLY,
                    subscriptionStatus = SubscriptionStatus.PENDING_PAYMENT,
                    monthlyAppointmentsUsed = 0
                )
            )
        )

        doctors.forEach { (user, profile) ->
            db.userDao().insertUser(user)
            db.doctorProfileDao().upsertProfile(profile)
        }

        // Seed private verification docs (visible ONLY to owning doctor & Admin!)
        db.verificationDocumentDao().insertDocument(
            VerificationDocumentEntity(
                id = "vdoc-1",
                doctorUserId = "doc-6",
                docType = DocType.MEDICAL_LICENSE,
                fileName = "Morocco_Dental_Council_License_2026.pdf",
                fileUri = "private://vault/doc-6/license.pdf",
                status = "UPLOADED"
            )
        )
        db.verificationDocumentDao().insertDocument(
            VerificationDocumentEntity(
                id = "vdoc-2",
                doctorUserId = "doc-6",
                docType = DocType.DEGREE_CERTIFICATE,
                fileName = "DDS_Casablanca_Certificate.pdf",
                fileUri = "private://vault/doc-6/degree.pdf",
                status = "UPLOADED"
            )
        )
        db.verificationDocumentDao().insertDocument(
            VerificationDocumentEntity(
                id = "vdoc-3",
                doctorUserId = "doc-6",
                docType = DocType.IDENTITY_DOC,
                fileName = "National_ID_Verified_Scan.jpg",
                fileUri = "private://vault/doc-6/id.jpg",
                status = "UPLOADED"
            )
        )

        // Seed sample appointments (1 upcoming, 1 completed for immediate review workflow)
        db.appointmentDao().insertAppointment(
            AppointmentEntity(
                id = "appt-1",
                patientUserId = "patient-1",
                patientName = "Sarah Benali",
                patientPhone = "+447700900123",
                patientEmail = "patient@mydoctor.global",
                doctorUserId = "doc-1",
                doctorName = "Dr. Nadia Al-Mansoor",
                doctorSpecialty = "Cardiologist",
                dateIso = offsetIsoDate(2),
                timeSlot = "10:30",
                patientTimezone = "Europe/London (GMT+0)",
                message = "Annual preventive ECG follow-up consultation.",
                status = AppointmentStatus.ACCEPTED
            )
        )
        db.appointmentDao().insertAppointment(
            AppointmentEntity(
                id = "appt-2",
                patientUserId = "patient-1",
                patientName = "Sarah Benali",
                patientPhone = "+447700900123",
                patientEmail = "patient@mydoctor.global",
                doctorUserId = "doc-2",
                doctorName = "Dr. Thomas Laurent",
                doctorSpecialty = "Neurologist",
                dateIso = offsetIsoDate(-5),
                timeSlot = "14:00",
                patientTimezone = "Europe/London (GMT+0)",
                message = "Migraine frequency review.",
                status = AppointmentStatus.COMPLETED
            )
        )
        db.appointmentDao().insertAppointment(
            AppointmentEntity(
                id = "appt-3",
                patientUserId = "patient-1",
                patientName = "Sarah Benali",
                patientPhone = "+447700900123",
                patientEmail = "patient@mydoctor.global",
                doctorUserId = "doc-3",
                doctorName = "Dr. Amina Haddad",
                doctorSpecialty = "Pediatrician",
                dateIso = offsetIsoDate(4),
                timeSlot = "11:30",
                patientTimezone = "Asia/Dubai (GST)",
                message = "Vaccination schedule check for our toddler.",
                status = AppointmentStatus.PENDING
            )
        )

        // Seed verified reviews
        db.reviewDao().insertReview(
            ReviewEntity(
                id = "rev-1",
                appointmentId = "appt-old-1",
                doctorUserId = "doc-1",
                patientUserId = "patient-1",
                patientName = "Sarah Benali",
                rating = 5,
                comment = "Exceptionally thorough and calming consultation. Explained every ECG metric clearly."
            )
        )
        db.reviewDao().insertReview(
            ReviewEntity(
                id = "rev-2",
                appointmentId = "appt-old-2",
                doctorUserId = "doc-1",
                patientUserId = "patient-ext",
                patientName = "Olivier Martin",
                rating = 5,
                comment = "Prompt scheduling, multilingual care, and clear preventive follow-up plan."
            )
        )
        db.reviewDao().insertReview(
            ReviewEntity(
                id = "rev-3",
                appointmentId = "appt-2",
                doctorUserId = "doc-2",
                patientUserId = "patient-1",
                patientName = "Sarah Benali",
                rating = 5,
                comment = "Thoughtful diagnostic approach and practical sleep adjustments."
            )
        )
        db.reviewDao().insertReview(
            ReviewEntity(
                id = "rev-4",
                appointmentId = "appt-old-3",
                doctorUserId = "doc-3",
                patientUserId = "patient-ext-2",
                patientName = "Layla Al-Rashid",
                rating = 5,
                comment = "Warm and patient with children. Truly reassuring pediatric care."
            )
        )

        // Seed payment records (including 1 PENDING_CONFIRMATION for server verification queue)
        db.paymentDao().insertPayment(
            PaymentRecordEntity(
                id = "pay-1",
                doctorUserId = "doc-1",
                doctorName = "Dr. Nadia Al-Mansoor",
                planTier = PlanTier.PRO_MAX,
                billingCycle = BillingCycle.ANNUAL,
                amountUsd = 2400.0,
                currency = "USD",
                paymentMethod = PaymentMethod.STRIPE_GLOBAL,
                status = PaymentStatus.CONFIRMED,
                referenceCode = "STR-MD-90124",
                confirmedAt = now - thirtyDaysMs * 4
            )
        )
        db.paymentDao().insertPayment(
            PaymentRecordEntity(
                id = "pay-2",
                doctorUserId = "doc-2",
                doctorName = "Dr. Thomas Laurent",
                planTier = PlanTier.PRO,
                billingCycle = BillingCycle.MONTHLY,
                amountUsd = 50.0,
                currency = "USD",
                paymentMethod = PaymentMethod.STRIPE_GLOBAL,
                status = PaymentStatus.CONFIRMED,
                referenceCode = "STR-MD-90451",
                confirmedAt = now - twentySixDaysAgo()
            )
        )
        db.paymentDao().insertPayment(
            PaymentRecordEntity(
                id = "pay-3",
                doctorUserId = "doc-3",
                doctorName = "Dr. Amina Haddad",
                planTier = PlanTier.PRO_MAX,
                billingCycle = BillingCycle.MONTHLY,
                amountUsd = 200.0,
                currency = "USD",
                paymentMethod = PaymentMethod.STRIPE_GLOBAL,
                status = PaymentStatus.CONFIRMED,
                referenceCode = "STR-MD-90588",
                confirmedAt = now - 5L * 24L * 60L * 60L * 1000L
            )
        )
        db.paymentDao().insertPayment(
            PaymentRecordEntity(
                id = "pay-4",
                doctorUserId = "doc-6",
                doctorName = "Dr. Youssef El Idrissi",
                planTier = PlanTier.PRO,
                billingCycle = BillingCycle.MONTHLY,
                amountUsd = 50.0,
                currency = "USD",
                paymentMethod = PaymentMethod.LOCAL_BANK_TRANSFER,
                status = PaymentStatus.PENDING_CONFIRMATION,
                referenceCode = "BNK-MA-22819",
                confirmedAt = null
            )
        )

        // Seed helpful initial notifications
        db.notificationDao().insert(
            NotificationEntity(
                id = "notif-1",
                userId = "patient-1",
                title = "Appointment Confirmed",
                message = "Dr. Nadia Al-Mansoor accepted your appointment for ${offsetIsoDate(2)} at 10:30.",
                channel = NotificationChannel.WHATSAPP_READY,
                category = NotificationCategory.APPOINTMENT
            )
        )
        db.notificationDao().insert(
            NotificationEntity(
                id = "notif-2",
                userId = "doc-2",
                title = "Subscription Renewal Reminder",
                message = "Your PRO subscription ($50/month) renews in 4 days. Manage billing anytime.",
                channel = NotificationChannel.EMAIL_READY,
                category = NotificationCategory.SUBSCRIPTION
            )
        )
        db.notificationDao().insert(
            NotificationEntity(
                id = "notif-3",
                userId = "admin-1",
                title = "Doctor Verification Pending",
                message = "Dr. Youssef El Idrissi submitted 3 credential documents for review.",
                channel = NotificationChannel.IN_APP,
                category = NotificationCategory.VERIFICATION
            )
        )
        db.notificationDao().insert(
            NotificationEntity(
                id = "notif-4",
                userId = "admin-1",
                title = "Payment Verification Needed",
                message = "Pending PRO transfer ($50 USD) ref BNK-MA-22819 awaits server confirmation.",
                channel = NotificationChannel.IN_APP,
                category = NotificationCategory.PAYMENT
            )
        )
    }

    private fun twentySixDaysAgo(): Long = 26L * 24L * 60L * 60L * 1000L
}

package com.example.data.db

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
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

@Entity(
    tableName = "users",
    indices = [Index(value = ["email"], unique = true)]
)
data class UserEntity(
    @PrimaryKey val id: String,
    val fullName: String,
    val email: String,
    val phone: String,
    val passwordHash: String,
    val passwordSalt: String,
    val role: UserRole,
    val country: String,
    val city: String,
    val profileImageUri: String? = null,
    val isSuspended: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "doctor_profiles")
data class DoctorProfileEntity(
    @PrimaryKey val userId: String,
    val dateOfBirth: String,
    val gender: String,
    val whatsappNumber: String,
    val clinicAddress: String,
    val clinicBranches: String = "",
    val teamMembers: String = "",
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
    val timezone: String = "UTC",
    val galleryUris: String = "",
    val avatarPreset: String = "monogram",
    val verificationStatus: VerificationStatus = VerificationStatus.PENDING,
    val rejectionReason: String = "",
    val profileViews: Int = 0,
    val isFeatured: Boolean = false,
    val ratingAvg: Double = 0.0,
    val reviewCount: Int = 0,
    val planTier: PlanTier = PlanTier.NONE,
    val billingCycle: BillingCycle = BillingCycle.MONTHLY,
    val subscriptionStatus: SubscriptionStatus = SubscriptionStatus.INACTIVE,
    val subscriptionExpiresAt: Long? = null,
    val monthlyAppointmentsUsed: Int = 0
)

@Entity(
    tableName = "verification_documents",
    indices = [Index(value = ["doctorUserId"])]
)
data class VerificationDocumentEntity(
    @PrimaryKey val id: String,
    val doctorUserId: String,
    val docType: DocType,
    val fileName: String,
    val fileUri: String,
    val status: String = "UPLOADED",
    val uploadedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "appointments",
    indices = [
        Index(value = ["doctorUserId", "dateIso", "timeSlot"]),
        Index(value = ["patientUserId"])
    ]
)
data class AppointmentEntity(
    @PrimaryKey val id: String,
    val patientUserId: String,
    val patientName: String,
    val patientPhone: String,
    val patientEmail: String,
    val doctorUserId: String,
    val doctorName: String,
    val doctorSpecialty: String,
    val dateIso: String,
    val timeSlot: String,
    val patientTimezone: String,
    val message: String,
    val status: AppointmentStatus = AppointmentStatus.PENDING,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "reviews",
    indices = [Index(value = ["doctorUserId"])]
)
data class ReviewEntity(
    @PrimaryKey val id: String,
    val appointmentId: String,
    val doctorUserId: String,
    val patientUserId: String,
    val patientName: String,
    val rating: Int,
    val comment: String,
    val isReported: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "favorites",
    primaryKeys = ["patientUserId", "doctorUserId"]
)
data class FavoriteDoctorEntity(
    val patientUserId: String,
    val doctorUserId: String,
    val savedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "subscription_plans")
data class SubscriptionPlanConfigEntity(
    @PrimaryKey val tier: PlanTier,
    val displayName: String,
    val monthlyPriceUsd: Double,
    val annualPriceUsd: Double,
    val monthlyAppointmentLimit: Int, // -1 means unlimited subject to fair use
    val searchPriorityRank: Int,
    val featuresPipeSeparated: String,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "payment_records",
    indices = [Index(value = ["doctorUserId"])]
)
data class PaymentRecordEntity(
    @PrimaryKey val id: String,
    val doctorUserId: String,
    val doctorName: String,
    val planTier: PlanTier,
    val billingCycle: BillingCycle,
    val amountUsd: Double,
    val currency: String = "USD",
    val paymentMethod: PaymentMethod,
    val status: PaymentStatus = PaymentStatus.PENDING_CONFIRMATION,
    val referenceCode: String,
    val createdAt: Long = System.currentTimeMillis(),
    val confirmedAt: Long? = null
)

@Entity(
    tableName = "notifications",
    indices = [Index(value = ["userId"])]
)
data class NotificationEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val title: String,
    val message: String,
    val channel: NotificationChannel = NotificationChannel.IN_APP,
    val category: NotificationCategory = NotificationCategory.SYSTEM,
    val isRead: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "reference_data",
    primaryKeys = ["kind", "value"]
)
data class ReferenceDataEntity(
    val kind: String, // "SPECIALTY" or "LOCATION" ("Country | City")
    val value: String,
    val secondary: String = ""
)

data class DoctorListing(
    val user: UserEntity,
    val profile: DoctorProfileEntity
)

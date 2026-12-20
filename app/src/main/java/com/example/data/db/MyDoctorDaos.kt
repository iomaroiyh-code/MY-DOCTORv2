package com.example.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.AppointmentStatus
import com.example.data.model.PaymentStatus
import com.example.data.model.PlanTier
import com.example.data.model.VerificationStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM users ORDER BY createdAt DESC")
    fun observeAllUsers(): Flow<List<UserEntity>>

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    fun observeUserById(id: String): Flow<UserEntity?>

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    suspend fun getUserById(id: String): UserEntity?

    @Query("SELECT * FROM users WHERE LOWER(email) = LOWER(:email) LIMIT 1")
    suspend fun getUserByEmail(email: String): UserEntity?

    @Query("SELECT COUNT(*) FROM users")
    suspend fun countUsers(): Int

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertUser(user: UserEntity)

    @Update
    suspend fun updateUser(user: UserEntity)

    @Query("UPDATE users SET isSuspended = :suspended WHERE id = :userId")
    suspend fun setSuspended(userId: String, suspended: Boolean)
}

@Dao
interface DoctorProfileDao {
    @Query("SELECT * FROM doctor_profiles")
    fun observeAllProfiles(): Flow<List<DoctorProfileEntity>>

    @Query("SELECT * FROM doctor_profiles WHERE userId = :userId LIMIT 1")
    fun observeProfile(userId: String): Flow<DoctorProfileEntity?>

    @Query("SELECT * FROM doctor_profiles WHERE userId = :userId LIMIT 1")
    suspend fun getProfile(userId: String): DoctorProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: DoctorProfileEntity)

    @Query("UPDATE doctor_profiles SET profileViews = profileViews + 1 WHERE userId = :userId")
    suspend fun incrementViews(userId: String)

    @Query("UPDATE doctor_profiles SET verificationStatus = :status, rejectionReason = :reason WHERE userId = :userId")
    suspend fun updateVerification(userId: String, status: VerificationStatus, reason: String)

    @Query("UPDATE doctor_profiles SET ratingAvg = :avg, reviewCount = :count WHERE userId = :userId")
    suspend fun updateRating(userId: String, avg: Double, count: Int)
}

@Dao
interface VerificationDocumentDao {
    @Query("SELECT * FROM verification_documents WHERE doctorUserId = :doctorUserId ORDER BY uploadedAt DESC")
    fun observeDocumentsForDoctor(doctorUserId: String): Flow<List<VerificationDocumentEntity>>

    @Query("SELECT * FROM verification_documents ORDER BY uploadedAt DESC")
    fun observeAllDocuments(): Flow<List<VerificationDocumentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDocument(doc: VerificationDocumentEntity)

    @Query("UPDATE verification_documents SET status = :status WHERE doctorUserId = :doctorUserId")
    suspend fun updateStatusForDoctor(doctorUserId: String, status: String)

    @Query("DELETE FROM verification_documents WHERE id = :docId")
    suspend fun deleteDocument(docId: String)
}

@Dao
interface AppointmentDao {
    @Query("SELECT * FROM appointments ORDER BY createdAt DESC")
    fun observeAllAppointments(): Flow<List<AppointmentEntity>>

    @Query("SELECT * FROM appointments WHERE patientUserId = :patientId ORDER BY dateIso ASC, timeSlot ASC")
    fun observePatientAppointments(patientId: String): Flow<List<AppointmentEntity>>

    @Query("SELECT * FROM appointments WHERE doctorUserId = :doctorId ORDER BY dateIso ASC, timeSlot ASC")
    fun observeDoctorAppointments(doctorId: String): Flow<List<AppointmentEntity>>

    @Query(
        "SELECT COUNT(*) FROM appointments " +
            "WHERE doctorUserId = :doctorId AND dateIso = :dateIso AND timeSlot = :timeSlot " +
            "AND status NOT IN ('CANCELLED', 'REJECTED')"
    )
    suspend fun countActiveSlotBookings(doctorId: String, dateIso: String, timeSlot: String): Int

    @Query(
        "SELECT timeSlot FROM appointments " +
            "WHERE doctorUserId = :doctorId AND dateIso = :dateIso " +
            "AND status NOT IN ('CANCELLED', 'REJECTED')"
    )
    fun observeBookedSlots(doctorId: String, dateIso: String): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertAppointment(appointment: AppointmentEntity)

    @Query("UPDATE appointments SET status = :status WHERE id = :id")
    suspend fun updateStatus(id: String, status: AppointmentStatus)

    @Query("SELECT * FROM appointments WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): AppointmentEntity?
}

@Dao
interface ReviewDao {
    @Query("SELECT * FROM reviews ORDER BY createdAt DESC")
    fun observeAllReviews(): Flow<List<ReviewEntity>>

    @Query("SELECT * FROM reviews WHERE doctorUserId = :doctorUserId ORDER BY createdAt DESC")
    fun observeDoctorReviews(doctorUserId: String): Flow<List<ReviewEntity>>

    @Query("SELECT * FROM reviews WHERE doctorUserId = :doctorUserId")
    suspend fun getDoctorReviews(doctorUserId: String): List<ReviewEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReview(review: ReviewEntity)

    @Query("UPDATE reviews SET isReported = :reported WHERE id = :reviewId")
    suspend fun setReported(reviewId: String, reported: Boolean)

    @Query("DELETE FROM reviews WHERE id = :reviewId")
    suspend fun deleteReview(reviewId: String)
}

@Dao
interface FavoriteDao {
    @Query("SELECT doctorUserId FROM favorites WHERE patientUserId = :patientUserId")
    fun observeFavoriteDoctorIds(patientUserId: String): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addFavorite(fav: FavoriteDoctorEntity)

    @Query("DELETE FROM favorites WHERE patientUserId = :patientUserId AND doctorUserId = :doctorUserId")
    suspend fun removeFavorite(patientUserId: String, doctorUserId: String)
}

@Dao
interface SubscriptionPlanDao {
    @Query("SELECT * FROM subscription_plans ORDER BY searchPriorityRank ASC")
    fun observePlans(): Flow<List<SubscriptionPlanConfigEntity>>

    @Query("SELECT * FROM subscription_plans WHERE tier = :tier LIMIT 1")
    suspend fun getPlan(tier: PlanTier): SubscriptionPlanConfigEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPlan(plan: SubscriptionPlanConfigEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPlans(plans: List<SubscriptionPlanConfigEntity>)
}

@Dao
interface PaymentDao {
    @Query("SELECT * FROM payment_records ORDER BY createdAt DESC")
    fun observeAllPayments(): Flow<List<PaymentRecordEntity>>

    @Query("SELECT * FROM payment_records WHERE doctorUserId = :doctorUserId ORDER BY createdAt DESC")
    fun observeDoctorPayments(doctorUserId: String): Flow<List<PaymentRecordEntity>>

    @Query("SELECT * FROM payment_records WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): PaymentRecordEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPayment(payment: PaymentRecordEntity)

    @Query("UPDATE payment_records SET status = :status, confirmedAt = :confirmedAt WHERE id = :id")
    suspend fun updatePaymentStatus(id: String, status: PaymentStatus, confirmedAt: Long?)
}

@Dao
interface NotificationDao {
    @Query("SELECT * FROM notifications WHERE userId = :userId ORDER BY createdAt DESC")
    fun observeForUser(userId: String): Flow<List<NotificationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(notification: NotificationEntity)

    @Query("UPDATE notifications SET isRead = 1 WHERE id = :id")
    suspend fun markRead(id: String)

    @Query("UPDATE notifications SET isRead = 1 WHERE userId = :userId")
    suspend fun markAllRead(userId: String)
}

@Dao
interface ReferenceDataDao {
    @Query("SELECT * FROM reference_data WHERE kind = :kind ORDER BY value ASC")
    fun observeByKind(kind: String): Flow<List<ReferenceDataEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<ReferenceDataEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: ReferenceDataEntity)

    @Query("DELETE FROM reference_data WHERE kind = :kind AND value = :value")
    suspend fun delete(kind: String, value: String)
}

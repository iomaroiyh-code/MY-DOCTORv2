package com.example.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        UserEntity::class,
        DoctorProfileEntity::class,
        VerificationDocumentEntity::class,
        AppointmentEntity::class,
        ReviewEntity::class,
        FavoriteDoctorEntity::class,
        SubscriptionPlanConfigEntity::class,
        PaymentRecordEntity::class,
        NotificationEntity::class,
        ReferenceDataEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class MyDoctorDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun doctorProfileDao(): DoctorProfileDao
    abstract fun verificationDocumentDao(): VerificationDocumentDao
    abstract fun appointmentDao(): AppointmentDao
    abstract fun reviewDao(): ReviewDao
    abstract fun favoriteDao(): FavoriteDao
    abstract fun subscriptionPlanDao(): SubscriptionPlanDao
    abstract fun paymentDao(): PaymentDao
    abstract fun notificationDao(): NotificationDao
    abstract fun referenceDataDao(): ReferenceDataDao

    companion object {
        @Volatile
        private var INSTANCE: MyDoctorDatabase? = null

        fun getInstance(context: Context): MyDoctorDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    MyDoctorDatabase::class.java,
                    "my_doctor_platform.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}

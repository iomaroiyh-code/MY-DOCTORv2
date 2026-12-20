package com.example.data.model

enum class UserRole { PATIENT, DOCTOR, ADMIN }

enum class VerificationStatus { PENDING, APPROVED, REJECTED }

enum class PlanTier(val rank: Int) {
    NONE(0),
    BASIC(1),
    PRO(2),
    PRO_MAX(3)
}

enum class BillingCycle { MONTHLY, ANNUAL }

enum class SubscriptionStatus { INACTIVE, PENDING_PAYMENT, ACTIVE, CANCELLED, EXPIRED }

enum class AppointmentStatus { PENDING, ACCEPTED, REJECTED, CANCELLED, COMPLETED }

enum class DocType(val labelEn: String, val labelAr: String, val labelFr: String) {
    MEDICAL_LICENSE("Medical License", "الترخيص الطبي", "Licence médicale"),
    DEGREE_CERTIFICATE("Medical Degree Certificate", "شهادة التخرج الطبي", "Diplôme de médecine"),
    IDENTITY_DOC("Government Identity Document", "وثيقة الهوية", "Pièce d'identité"),
    CLINIC_INFO("Clinic / Hospital Accreditation", "بيانات العيادة أو المستشفى", "Accréditation clinique / hôpital"),
    ADDITIONAL_CERT("Additional Professional Certificate", "شهادات مهنية إضافية", "Certificat professionnel supplémentaire");

    fun label(lang: AppLanguage): String = when (lang) {
        AppLanguage.EN -> labelEn
        AppLanguage.AR -> labelAr
        AppLanguage.FR -> labelFr
    }
}

enum class PaymentStatus { PENDING_CONFIRMATION, CONFIRMED, FAILED, REFUNDED }

enum class PaymentMethod(val label: String) {
    STRIPE_GLOBAL("Stripe (International Card)"),
    LOCAL_BANK_TRANSFER("Local Bank Transfer"),
    REGIONAL_WALLET("Regional Payment Gateway")
}

enum class NotificationChannel { IN_APP, EMAIL_READY, WHATSAPP_READY }

enum class NotificationCategory { APPOINTMENT, VERIFICATION, SUBSCRIPTION, PAYMENT, SYSTEM }

enum class AppLanguage(val code: String, val nativeName: String, val isRtl: Boolean) {
    EN("en", "English", false),
    AR("ar", "العربية", true),
    FR("fr", "Français", false);

    companion object {
        fun fromCode(code: String): AppLanguage =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: EN
    }
}

enum class DisplayCurrency(
    val code: String,
    val symbol: String,
    val rateFromUsd: Double
) {
    USD("USD", "$", 1.0),
    EUR("EUR", "€", 0.92),
    GBP("GBP", "£", 0.79),
    AED("AED", "AED ", 3.67),
    SAR("SAR", "SAR ", 3.75),
    MAD("MAD", "MAD ", 10.0),
    CAD("CAD", "CA$", 1.38);

    fun formatFromUsd(amountUsd: Double): String {
        val converted = amountUsd * rateFromUsd
        val formatted = if (converted % 1.0 == 0.0) {
            converted.toInt().toString()
        } else {
            String.format("%.2f", converted)
        }
        return "$symbol$formatted"
    }

    companion object {
        fun fromCode(code: String): DisplayCurrency =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: USD
    }
}

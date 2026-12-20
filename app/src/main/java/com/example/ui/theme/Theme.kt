package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

private val MyDoctorColorScheme = lightColorScheme(
    primary = MedicalBlue,
    onPrimary = PureWhite,
    primaryContainer = MedicalBlueSoft,
    onPrimaryContainer = NavyPrimary,
    secondary = NavyPrimary,
    onSecondary = PureWhite,
    secondaryContainer = SurfaceMuted,
    onSecondaryContainer = InkPrimary,
    tertiary = VerifiedEmerald,
    onTertiary = PureWhite,
    tertiaryContainer = VerifiedEmeraldSoft,
    onTertiaryContainer = NavyPrimary,
    background = IceBackground,
    onBackground = InkPrimary,
    surface = PureWhite,
    onSurface = InkPrimary,
    surfaceVariant = SurfaceMuted,
    onSurfaceVariant = InkSecondary,
    outline = HairlineBorder,
    outlineVariant = SurfaceMuted,
    error = DangerRose,
    onError = PureWhite,
    errorContainer = DangerRoseSoft,
    onErrorContainer = DangerRose
)

val MyDoctorShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun MyDoctorTheme(
    isArabic: Boolean = false,
    content: @Composable () -> Unit
) {
    val direction = if (isArabic) LayoutDirection.Rtl else LayoutDirection.Ltr
    CompositionLocalProvider(LocalLayoutDirection provides direction) {
        MaterialTheme(
            colorScheme = MyDoctorColorScheme,
            typography = buildAppTypography(isArabic),
            shapes = MyDoctorShapes,
            content = content
        )
    }
}

package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

@Immutable
data class LedgerColors(
    val paid: Color,
    val paidContainer: Color,
    val onPaidContainer: Color,
    val udhaar: Color,
    val udhaarContainer: Color,
    val onUdhaarContainer: Color,
    val process: Color,
    val processContainer: Color,
    val onProcessContainer: Color,
    val heroStart: Color,
    val heroEnd: Color
)

val LocalLedgerColors = staticCompositionLocalOf {
    LedgerColors(
        paid = EmeraldPaid,
        paidContainer = EmeraldPaidContainer,
        onPaidContainer = OnEmeraldPaidContainer,
        udhaar = CrimsonUdhaar,
        udhaarContainer = CrimsonUdhaarContainer,
        onUdhaarContainer = OnCrimsonUdhaarContainer,
        process = AmberProcess,
        processContainer = AmberProcessContainer,
        onProcessContainer = OnAmberProcessContainer,
        heroStart = CivicIndigo,
        heroEnd = CivicIndigoDeep
    )
}

private val LightLedgerColors = LedgerColors(
    paid = EmeraldPaid,
    paidContainer = EmeraldPaidContainer,
    onPaidContainer = OnEmeraldPaidContainer,
    udhaar = CrimsonUdhaar,
    udhaarContainer = CrimsonUdhaarContainer,
    onUdhaarContainer = OnCrimsonUdhaarContainer,
    process = AmberProcess,
    processContainer = AmberProcessContainer,
    onProcessContainer = OnAmberProcessContainer,
    heroStart = CivicIndigo,
    heroEnd = CivicIndigoDeep
)

private val DarkLedgerColors = LedgerColors(
    paid = Color(0xFF4ADE80),
    paidContainer = Color(0xFF064E3B),
    onPaidContainer = Color(0xFFD1FAE5),
    udhaar = Color(0xFFFCA5A5),
    udhaarContainer = Color(0xFF7F1D1D),
    onUdhaarContainer = Color(0xFFFEE2E2),
    process = Color(0xFFFCD34D),
    processContainer = Color(0xFF78350F),
    onProcessContainer = Color(0xFFFEF3C7),
    heroStart = Color(0xFF1E3A8A),
    heroEnd = Color(0xFF0F1E4E)
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkIndigoPrimary,
    onPrimary = Color(0xFF0D1B4C),
    primaryContainer = DarkIndigoContainer,
    onPrimaryContainer = Color(0xFFE0E7FF),
    secondary = DarkSaffronSecondary,
    onSecondary = Color(0xFF431407),
    secondaryContainer = DarkSaffronContainer,
    onSecondaryContainer = Color(0xFFFFEDD5),
    tertiary = Color(0xFF6EE7B7),
    background = DarkSlateBackground,
    onBackground = DarkInkPrimary,
    surface = DarkSlateSurface,
    onSurface = DarkInkPrimary,
    surfaceVariant = DarkSlateSurfaceVariant,
    onSurfaceVariant = DarkInkSecondary,
    outline = DarkOutline,
    error = Color(0xFFFCA5A5),
    errorContainer = Color(0xFF7F1D1D),
    onErrorContainer = Color(0xFFFEE2E2)
)

private val LightColorScheme = lightColorScheme(
    primary = CivicIndigo,
    onPrimary = Color.White,
    primaryContainer = CivicIndigoContainer,
    onPrimaryContainer = OnCivicIndigoContainer,
    secondary = WarmSaffron,
    onSecondary = Color.White,
    secondaryContainer = WarmSaffronContainer,
    onSecondaryContainer = OnWarmSaffronContainer,
    tertiary = EmeraldPaid,
    onTertiary = Color.White,
    tertiaryContainer = EmeraldPaidContainer,
    onTertiaryContainer = OnEmeraldPaidContainer,
    background = IvoryBackground,
    onBackground = InkPrimary,
    surface = IvorySurface,
    onSurface = InkPrimary,
    surfaceVariant = IvorySurfaceVariant,
    onSurfaceVariant = InkSecondary,
    outline = SlateOutline,
    error = CrimsonUdhaar,
    onError = Color.White,
    errorContainer = CrimsonUdhaarContainer,
    onErrorContainer = OnCrimsonUdhaarContainer
)

val JanSewaShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun JanSewaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    val ledgerColors = if (darkTheme) DarkLedgerColors else LightLedgerColors

    CompositionLocalProvider(LocalLedgerColors provides ledgerColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = JanSewaShapes,
            content = content
        )
    }
}

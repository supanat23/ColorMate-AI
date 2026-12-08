package com.example.ui.theme

import androidx.compose.ui.graphics.Color
import com.example.model.ColorVisionProfile

// Shared neutral surfaces (high luminance separation across all color vision profiles)
val CreamBackground = Color(0xFFF6F7F9)
val PureWhiteSurface = Color(0xFFFFFFFF)
val SoftNeutralSurface = Color(0xFFE7EBF0)
val HighContrastInk = Color(0xFF090D16)
val MutedInk = Color(0xFF334155)
val OutlineSubtle = Color(0xFF64748B)
val OutlineStrong = Color(0xFF1E293B)

// Dark mode shared neutral surfaces — Midnight Navy aesthetic with stepped luminance contrast
val DarkBackground = Color(0xFF060D1A)
val DarkSurface = Color(0xFF0F1A30)
val DarkSurfaceVariant = Color(0xFF152440)
val DarkNavDock = Color(0xFF0A1324)
val DarkText = Color(0xFFFFFFFF)
val DarkMutedText = Color(0xFF9EB0CF)
val DarkOutline = Color(0xFF283D63)
val DarkOutlineStrong = Color(0xFF476699)

// Legacy aliases kept for compatibility
val SkyBlueContainer = Color(0xFFE4F3FC)
val OnSkyBlueContainer = Color(0xFF0B3654)
val MintGreenContainer = Color(0xFFE4F6EE)
val OnMintGreenContainer = Color(0xFF0B3B27)
val WarningAmber = Color(0xFF92400E)
val WarningAmberContainer = Color(0xFFFEF3C7)
val SuccessGreen = Color(0xFF065F46)
val SuccessContainerLight = Color(0xFFDCFAE6)

data class AdaptiveSemanticColors(
    val primary: Color,
    val onPrimary: Color,
    val primaryContainer: Color,
    val onPrimaryContainer: Color,
    val secondary: Color,
    val onSecondary: Color,
    val secondaryContainer: Color,
    val onSecondaryContainer: Color,
    val tertiary: Color,
    val onTertiary: Color,
    val tertiaryContainer: Color,
    val onTertiaryContainer: Color,
    val success: Color,
    val successContainer: Color,
    val onSuccessContainer: Color,
    val warning: Color,
    val warningContainer: Color,
    val onWarningContainer: Color,
    val error: Color,
    val errorContainer: Color,
    val onErrorContainer: Color,
    val paletteSummaryTh: String
)

data class MidnightUiPalette(
    val ctaGradientStart: Color,
    val ctaGradientEnd: Color,
    val ctaContentColor: Color,
    val ctaSubtextColor: Color,
    val ctaCircleColor: Color,
    val ctaSparkColor: Color,
    val cobaltTileStart: Color,
    val cobaltTileEnd: Color,
    val cobaltTileBorder: Color,
    val cobaltIconBg: Color,
    val copperTileStart: Color,
    val copperTileEnd: Color,
    val copperTileBorder: Color,
    val copperIconBg: Color,
    val slateTileStart: Color,
    val slateTileEnd: Color,
    val slateTileBorder: Color,
    val slateIconBg: Color,
    val navActivePill: Color,
    val navDockColor: Color,
    val voiceOnBg: Color,
    val voiceOnBorder: Color
)

fun midnightUiPaletteFor(profile: ColorVisionProfile): MidnightUiPalette = when (profile) {
    ColorVisionProfile.TRITAN -> MidnightUiPalette(
        ctaGradientStart = Color(0xFFFFF1F3),
        ctaGradientEnd = Color(0xFFFFDCE2),
        ctaContentColor = Color(0xFF280512),
        ctaSubtextColor = Color(0xFF5D2136),
        ctaCircleColor = Color(0xFFBE123C),
        ctaSparkColor = Color(0xFF2DD4BF),
        cobaltTileStart = Color(0xFF6B0F2B),
        cobaltTileEnd = Color(0xFF9F1239),
        cobaltTileBorder = Color(0xFFFB7185).copy(alpha = 0.45f),
        cobaltIconBg = Color(0xFF4C0519),
        copperTileStart = Color(0xFF0D4F4B),
        copperTileEnd = Color(0xFF116963),
        copperTileBorder = Color(0xFF5EEAD4).copy(alpha = 0.45f),
        copperIconBg = Color(0xFF063633),
        slateTileStart = Color(0xFF131D31),
        slateTileEnd = Color(0xFF1B2945),
        slateTileBorder = Color(0xFF334B75),
        slateIconBg = Color(0xFF0C1526),
        navActivePill = Color(0xFFBE123C),
        navDockColor = DarkNavDock,
        voiceOnBg = Color(0xFF0F4E4A),
        voiceOnBorder = Color(0xFF2DD4BF)
    )
    ColorVisionProfile.ACHROMATOPSIA -> MidnightUiPalette(
        ctaGradientStart = Color(0xFFFFFFFF),
        ctaGradientEnd = Color(0xFFE5E7EB),
        ctaContentColor = Color(0xFF090D16),
        ctaSubtextColor = Color(0xFF374151),
        ctaCircleColor = Color(0xFF1F2937),
        ctaSparkColor = Color(0xFF6B7280),
        cobaltTileStart = Color(0xFF222834),
        cobaltTileEnd = Color(0xFF323A4A),
        cobaltTileBorder = Color(0xFF9CA3AF).copy(alpha = 0.55f),
        cobaltIconBg = Color(0xFF11151C),
        copperTileStart = Color(0xFF343A46),
        copperTileEnd = Color(0xFF474F5E),
        copperTileBorder = Color(0xFFD1D5DB).copy(alpha = 0.55f),
        copperIconBg = Color(0xFF1B1F27),
        slateTileStart = Color(0xFF141820),
        slateTileEnd = Color(0xFF1E2430),
        slateTileBorder = Color(0xFF4B5563),
        slateIconBg = Color(0xFF0B0E14),
        navActivePill = Color(0xFF374151),
        navDockColor = Color(0xFF0B0E15),
        voiceOnBg = Color(0xFF2E3440),
        voiceOnBorder = Color(0xFFD1D5DB)
    )
    else -> MidnightUiPalette(
        ctaGradientStart = Color(0xFFF1F6FF),
        ctaGradientEnd = Color(0xFFD9E8FF),
        ctaContentColor = Color(0xFF091326),
        ctaSubtextColor = Color(0xFF334766),
        ctaCircleColor = Color(0xFF1A56DB),
        ctaSparkColor = Color(0xFFFBBF24),
        cobaltTileStart = Color(0xFF103078),
        cobaltTileEnd = Color(0xFF1849B2),
        cobaltTileBorder = Color(0xFF4F80EB).copy(alpha = 0.45f),
        cobaltIconBg = Color(0xFF0B2259),
        copperTileStart = Color(0xFF5A250B),
        copperTileEnd = Color(0xFF7D3612),
        copperTileBorder = Color(0xFFD97736).copy(alpha = 0.55f),
        copperIconBg = Color(0xFF3E1907),
        slateTileStart = Color(0xFF101C33),
        slateTileEnd = Color(0xFF172847),
        slateTileBorder = Color(0xFF314870),
        slateIconBg = Color(0xFF0B1426),
        navActivePill = Color(0xFF1D4ED8),
        navDockColor = DarkNavDock,
        voiceOnBg = Color(0xFF5E290C),
        voiceOnBorder = Color(0xFFD97736)
    )
}

fun adaptiveSemanticColorsFor(
    profile: ColorVisionProfile,
    darkTheme: Boolean
): AdaptiveSemanticColors {
    return when (profile) {
        // General: Luminance-stepped Deep Navy + Sky Blue + Mint Green
        ColorVisionProfile.NONE -> if (darkTheme) {
            AdaptiveSemanticColors(
                primary = Color(0xFFF0F7FF),
                onPrimary = Color(0xFF041428),
                primaryContainer = Color(0xFF102B4E),
                onPrimaryContainer = Color(0xFFFFFFFF),
                secondary = Color(0xFF7DD3FC),
                onSecondary = Color(0xFF041E30),
                secondaryContainer = Color(0xFF1B3654),
                onSecondaryContainer = Color(0xFFE0F2FE),
                tertiary = Color(0xFF6EE7B7),
                onTertiary = Color(0xFF04261B),
                tertiaryContainer = Color(0xFF143A2F),
                onTertiaryContainer = Color(0xFFD1FAE5),
                success = Color(0xFF6EE7B7),
                successContainer = Color(0xFF0B3B27),
                onSuccessContainer = Color(0xFFECFDF5),
                warning = Color(0xFFFCD34D),
                warningContainer = Color(0xFF451A03),
                onWarningContainer = Color(0xFFFEF3C7),
                error = Color(0xFFFCA5A5),
                errorContainer = Color(0xFF7F1D1D),
                onErrorContainer = Color(0xFFFEF2F2),
                paletteSummaryTh = "โทนมาตรฐาน (เน้นต่างแสง Luminance): น้ำเงินเข้ม – ฟ้า – เขียวมินต์"
            )
        } else {
            AdaptiveSemanticColors(
                primary = Color(0xFF0B1F3B),
                onPrimary = Color(0xFFFFFFFF),
                primaryContainer = Color(0xFFD0E2F8),
                onPrimaryContainer = Color(0xFF061529),
                secondary = Color(0xFF155E8E),
                onSecondary = Color(0xFFFFFFFF),
                secondaryContainer = Color(0xFFE4F2FC),
                onSecondaryContainer = Color(0xFF082E49),
                tertiary = Color(0xFF146C48),
                onTertiary = Color(0xFFFFFFFF),
                tertiaryContainer = Color(0xFFECF9F2),
                onTertiaryContainer = Color(0xFF073321),
                success = Color(0xFF065F46),
                successContainer = Color(0xFFDCFAE6),
                onSuccessContainer = Color(0xFF043A2B),
                warning = Color(0xFF92400E),
                warningContainer = Color(0xFFFEF3C7),
                onWarningContainer = Color(0xFF451A03),
                error = Color(0xFF991B1B),
                errorContainer = Color(0xFFFEE4E2),
                onErrorContainer = Color(0xFF5C1111),
                paletteSummaryTh = "โทนมาตรฐาน (เน้นต่างแสง Luminance): น้ำเงินเข้ม – ฟ้า – เขียวมินต์"
            )
        }

        // Protanopia (Red-blind): Deep Cobalt + Bright Azure + High-Luminance Gold/Amber
        ColorVisionProfile.PROTAN -> if (darkTheme) {
            AdaptiveSemanticColors(
                primary = Color(0xFFE0F2FE),
                onPrimary = Color(0xFF031B38),
                primaryContainer = Color(0xFF0D3B7A),
                onPrimaryContainer = Color(0xFFFFFFFF),
                secondary = Color(0xFF38BDF8),
                onSecondary = Color(0xFF042449),
                secondaryContainer = Color(0xFF123254),
                onSecondaryContainer = Color(0xFFE0F2FE),
                tertiary = Color(0xFFFACC15),
                onTertiary = Color(0xFF2E1502),
                tertiaryContainer = Color(0xFF422006),
                onTertiaryContainer = Color(0xFFFEF9C3),
                success = Color(0xFF7DD3FC),
                successContainer = Color(0xFF0C4A6E),
                onSuccessContainer = Color(0xFFF0F9FF),
                warning = Color(0xFFFDE047),
                warningContainer = Color(0xFF422006),
                onWarningContainer = Color(0xFFFEFCE8),
                error = Color(0xFFFACC15),
                errorContainer = Color(0xFF5C2D09),
                onErrorContainer = Color(0xFFFEF9C3),
                paletteSummaryTh = "ปรับสีเพื่อ Protanopia (เน้นต่างแสง Luminance): น้ำเงินโคบอลต์เข้ม – ฟ้า – ทองสว่าง"
            )
        } else {
            AdaptiveSemanticColors(
                primary = Color(0xFF092A5C),
                onPrimary = Color(0xFFFFFFFF),
                primaryContainer = Color(0xFFCCE3FF),
                onPrimaryContainer = Color(0xFF041A3B),
                secondary = Color(0xFF0369A1),
                onSecondary = Color(0xFFFFFFFF),
                secondaryContainer = Color(0xFFE2F2FE),
                onSecondaryContainer = Color(0xFF083A58),
                tertiary = Color(0xFF854D0E),
                onTertiary = Color(0xFFFFFFFF),
                tertiaryContainer = Color(0xFFFEF9C3),
                onTertiaryContainer = Color(0xFF381904),
                success = Color(0xFF0369A1),
                successContainer = Color(0xFFE0F2FE),
                onSuccessContainer = Color(0xFF083A58),
                warning = Color(0xFF854D0E),
                warningContainer = Color(0xFFFEF9C3),
                onWarningContainer = Color(0xFF381904),
                error = Color(0xFF713F12),
                errorContainer = Color(0xFFFEF08A),
                onErrorContainer = Color(0xFF381904),
                paletteSummaryTh = "ปรับสีเพื่อ Protanopia (เน้นต่างแสง Luminance): น้ำเงินโคบอลต์เข้ม – ฟ้า – ทอง"
            )
        }

        // Deuteranopia (Green-blind): Deep Sapphire + Azure + High-Luminance Ochre-Gold
        ColorVisionProfile.DEUTAN -> if (darkTheme) {
            AdaptiveSemanticColors(
                primary = Color(0xFFEFF6FF),
                onPrimary = Color(0xFF061638),
                primaryContainer = Color(0xFF102A63),
                onPrimaryContainer = Color(0xFFFFFFFF),
                secondary = Color(0xFF60A5FA),
                onSecondary = Color(0xFF081F4D),
                secondaryContainer = Color(0xFF172D56),
                onSecondaryContainer = Color(0xFFEFF6FF),
                tertiary = Color(0xFFFBBF24),
                onTertiary = Color(0xFF2E1202),
                tertiaryContainer = Color(0xFF451A03),
                onTertiaryContainer = Color(0xFFFEF3C7),
                success = Color(0xFF93C5FD),
                successContainer = Color(0xFF1E3A8A),
                onSuccessContainer = Color(0xFFEFF6FF),
                warning = Color(0xFFFCD34D),
                warningContainer = Color(0xFF451A03),
                onWarningContainer = Color(0xFFFEF3C7),
                error = Color(0xFFF59E0B),
                errorContainer = Color(0xFF78350F),
                onErrorContainer = Color(0xFFFEF3C7),
                paletteSummaryTh = "ปรับสีเพื่อ Deuteranopia (เน้นต่างแสง Luminance): น้ำเงินแซฟไฟร์เข้ม – ฟ้าใส – เหลืองอำพัน"
            )
        } else {
            AdaptiveSemanticColors(
                primary = Color(0xFF0C2050),
                onPrimary = Color(0xFFFFFFFF),
                primaryContainer = Color(0xFFD4E4FF),
                onPrimaryContainer = Color(0xFF061336),
                secondary = Color(0xFF145B96),
                onSecondary = Color(0xFFFFFFFF),
                secondaryContainer = Color(0xFFE4F2FE),
                onSecondaryContainer = Color(0xFF09304E),
                tertiary = Color(0xFF92400E),
                onTertiary = Color(0xFFFFFFFF),
                tertiaryContainer = Color(0xFFFEF3C7),
                onTertiaryContainer = Color(0xFF451A03),
                success = Color(0xFF1D4ED8),
                successContainer = Color(0xFFDBEAFE),
                onSuccessContainer = Color(0xFF112661),
                warning = Color(0xFF92400E),
                warningContainer = Color(0xFFFEF3C7),
                onWarningContainer = Color(0xFF451A03),
                error = Color(0xFF78350F),
                errorContainer = Color(0xFFFDE68A),
                onErrorContainer = Color(0xFF381604),
                paletteSummaryTh = "ปรับสีเพื่อ Deuteranopia (เน้นต่างแสง Luminance): น้ำเงินแซฟไฟร์เข้ม – ฟ้าใส – เหลืองอำพัน"
            )
        }

        // Tritanopia (Blue-Yellow blind): Deep Burgundy + Rose + Crisp Cyan-Teal with stepped luminance
        ColorVisionProfile.TRITAN -> if (darkTheme) {
            AdaptiveSemanticColors(
                primary = Color(0xFFFFE4E6),
                onPrimary = Color(0xFF3B0413),
                primaryContainer = Color(0xFF881337),
                onPrimaryContainer = Color(0xFFFFFFFF),
                secondary = Color(0xFFFB7185),
                onSecondary = Color(0xFF3B0413),
                secondaryContainer = Color(0xFF4C0519),
                onSecondaryContainer = Color(0xFFFFE4E6),
                tertiary = Color(0xFF5EEAD4),
                onTertiary = Color(0xFF042F2E),
                tertiaryContainer = Color(0xFF115E59),
                onTertiaryContainer = Color(0xFFCCFBF1),
                success = Color(0xFF5EEAD4),
                successContainer = Color(0xFF115E59),
                onSuccessContainer = Color(0xFFF0FDFA),
                warning = Color(0xFFFDA4AF),
                warningContainer = Color(0xFF881337),
                onWarningContainer = Color(0xFFFFF1F2),
                error = Color(0xFFFB7185),
                errorContainer = Color(0xFF6B0F2B),
                onErrorContainer = Color(0xFFFFE4E6),
                paletteSummaryTh = "ปรับสีเพื่อ Tritanopia (เน้นต่างแสง Luminance): แดงคริมสันเข้ม – โรส – เทอร์ควอยซ์"
            )
        } else {
            AdaptiveSemanticColors(
                primary = Color(0xFF6D0D2B),
                onPrimary = Color(0xFFFFFFFF),
                primaryContainer = Color(0xFFFFDCE0),
                onPrimaryContainer = Color(0xFF3B0413),
                secondary = Color(0xFFA81037),
                onSecondary = Color(0xFFFFFFFF),
                secondaryContainer = Color(0xFFFFEEF0),
                onSecondaryContainer = Color(0xFF6D0D2B),
                tertiary = Color(0xFF0F6B64),
                onTertiary = Color(0xFFFFFFFF),
                tertiaryContainer = Color(0xFFD6FAF5),
                onTertiaryContainer = Color(0xFF0A433F),
                success = Color(0xFF0F6B64),
                successContainer = Color(0xFFCCFBF1),
                onSuccessContainer = Color(0xFF0A433F),
                warning = Color(0xFF881337),
                warningContainer = Color(0xFFFFE4E6),
                onWarningContainer = Color(0xFF3B0413),
                error = Color(0xFF6D0D2B),
                errorContainer = Color(0xFFFECDD3),
                onErrorContainer = Color(0xFF3B0413),
                paletteSummaryTh = "ปรับสีเพื่อ Tritanopia (เน้นต่างแสง Luminance): แดงคริมสันเข้ม – โรส – เทอร์ควอยซ์"
            )
        }

        // Achromatopsia (Complete color blindness): Pure Luminance-Stepped Monochrome (Black/Slate/Silver/White)
        ColorVisionProfile.ACHROMATOPSIA -> if (darkTheme) {
            AdaptiveSemanticColors(
                primary = Color(0xFFFFFFFF),
                onPrimary = Color(0xFF050505),
                primaryContainer = Color(0xFF333942),
                onPrimaryContainer = Color(0xFFFFFFFF),
                secondary = Color(0xFFD1D5DB),
                onSecondary = Color(0xFF0A0A0A),
                secondaryContainer = Color(0xFF1F242D),
                onSecondaryContainer = Color(0xFFF3F4F6),
                tertiary = Color(0xFF9CA3AF),
                onTertiary = Color(0xFF050505),
                tertiaryContainer = Color(0xFF272B33),
                onTertiaryContainer = Color(0xFFF9FAFB),
                success = Color(0xFFF3F4F6),
                successContainer = Color(0xFF374151),
                onSuccessContainer = Color(0xFFFFFFFF),
                warning = Color(0xFFE5E7EB),
                warningContainer = Color(0xFF27272A),
                onWarningContainer = Color(0xFFFFFFFF),
                error = Color(0xFFFFFFFF),
                errorContainer = Color(0xFF3F3F46),
                onErrorContainer = Color(0xFFFFFFFF),
                paletteSummaryTh = "ปรับสีเพื่อ Achromatopsia (เน้นความต่างของแสง Luminance สูงสุด): ขาว – เทา – ดำ แยกชั้นสว่างชัดเจน"
            )
        } else {
            AdaptiveSemanticColors(
                primary = Color(0xFF090B0F),
                onPrimary = Color(0xFFFFFFFF),
                primaryContainer = Color(0xFFD9DEE6),
                onPrimaryContainer = Color(0xFF090B0F),
                secondary = Color(0xFF2C333E),
                onSecondary = Color(0xFFFFFFFF),
                secondaryContainer = Color(0xFFEDF0F5),
                onSecondaryContainer = Color(0xFF11141B),
                tertiary = Color(0xFF4B5563),
                onTertiary = Color(0xFFFFFFFF),
                tertiaryContainer = Color(0xFFE2E6EC),
                onTertiaryContainer = Color(0xFF111827),
                success = Color(0xFF181C24),
                successContainer = Color(0xFFDFE4EC),
                onSuccessContainer = Color(0xFF090B0F),
                warning = Color(0xFF1F2937),
                warningContainer = Color(0xFFE5E7EB),
                onWarningContainer = Color(0xFF050505),
                error = Color(0xFF050505),
                errorContainer = Color(0xFFD1D5DB),
                onErrorContainer = Color(0xFF050505),
                paletteSummaryTh = "ปรับสีเพื่อ Achromatopsia (เน้นความต่างของแสง Luminance สูงสุด): ขาว – เทา – ดำ แยกชั้นสว่างชัดเจน"
            )
        }
    }
}

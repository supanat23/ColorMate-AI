package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.AppLanguage
import com.example.ui.components.ColorAddGraphicSymbol
import com.example.ui.components.FitSingleLineText
import com.example.ui.components.LanguageSegmentedRow
import com.example.ui.theme.ColorMateAtmosphericBackdrop
import com.example.ui.theme.LocalAdaptiveColors
import com.example.ui.theme.LocalAdaptiveWindowLayout
import com.example.ui.theme.LocalMidnightUiPalette
import com.example.ui.theme.PureWhiteSurface

@Composable
fun SplashScreen(
    appLanguage: AppLanguage = AppLanguage.THAI,
    onSelectLanguage: (AppLanguage) -> Unit = {},
    onNavigateToHome: () -> Unit
) {
    val scaleAnim = remember { Animatable(0.9f) }
    val alphaAnim = remember { Animatable(0f) }
    val adaptiveWindow = LocalAdaptiveWindowLayout.current
    val midnight = LocalMidnightUiPalette.current

    // Smooth entrance only — stays on this welcome screen until the user explicitly taps the CTA button.
    LaunchedEffect(Unit) {
        alphaAnim.animateTo(1f, animationSpec = tween(durationMillis = 280))
        scaleAnim.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMedium
            )
        )
    }

    val backgroundColor = MaterialTheme.colorScheme.background

    val brandHeroContent: @Composable () -> Unit = {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .alpha(alphaAnim.value)
                .scale(scaleAnim.value)
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Visibility,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(16.dp)
                    )
                    FitSingleLineText(
                        text = appLanguage.pickPrimary(
                            "ผู้ช่วยเพื่อการมองเห็นสีที่เข้าถึงได้",
                            "Accessible Color Vision & Ripeness Aid"
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                        minFontSize = 10.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            LanguageSegmentedRow(
                selectedLanguage = appLanguage,
                onSelectLanguage = onSelectLanguage,
                compact = true
            )

            Spacer(modifier = Modifier.height(14.dp))

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(if (adaptiveWindow.isTwoColumnLandscapeOrTablet) 168.dp else 148.dp)
                    .clip(CircleShape)
                    .background(midnight.cobaltIconBg.copy(alpha = 0.55f))
                    .border(
                        width = 1.5.dp,
                        color = midnight.cobaltTileBorder,
                        shape = CircleShape
                    )
            ) {
                Surface(
                    shape = CircleShape,
                    color = PureWhiteSurface,
                    shadowElevation = 10.dp,
                    border = BorderStroke(2.dp, midnight.cobaltTileBorder),
                    modifier = Modifier.size(if (adaptiveWindow.isTwoColumnLandscapeOrTablet) 144.dp else 128.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_splash_emblem),
                        contentDescription = "โลโก้ ColorMate AI สัญลักษณ์การมองเห็นสีและ AI",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FitSingleLineText(
                    text = "ColorMate AI",
                    style = MaterialTheme.typography.displaySmall,
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    minFontSize = 22.sp,
                    modifier = Modifier.weight(1f, fill = false)
                )
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = midnight.ctaSparkColor,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Surface(
                shape = RoundedCornerShape(50),
                color = midnight.cobaltTileStart,
                border = BorderStroke(1.dp, midnight.cobaltTileBorder)
            ) {
                FitSingleLineText(
                    text = "Every Color Has a Meaning",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    minFontSize = 10.sp,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = appLanguage.pick(
                    "วิเคราะห์สีจากกล้อง พร้อมสัญลักษณ์ ColorADD ตรวจความสุกผลไม้ และเสียงอ่านไทย–อังกฤษ",
                    "Smart camera color analysis with ColorADD symbols, fruit ripeness check, and Thai & English voice"
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 12.dp)
            )
        }
    }

    val highlightsCard: @Composable () -> Unit = {
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f)
            ),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                WelcomeFeatureRow(
                    icon = Icons.Rounded.CameraAlt,
                    title = appLanguage.pickPrimary(
                        "สแกนสีแม่นยำ & ตรวจความสุกผลไม้",
                        "Color Scan & Fruit Ripeness"
                    ),
                    subtitle = appLanguage.pick(
                        "ตรวจจับสีจริง ล็อกจุด และบอกความสุกผลไม้ตามสี",
                        "Live pixel sampling, target lock, and fruit ripeness by color"
                    )
                )

                HorizontalDivider(
                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = midnight.ctaGradientStart,
                        border = BorderStroke(1.dp, midnight.cobaltTileBorder),
                        modifier = Modifier.padding(vertical = 2.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ColorAddGraphicSymbol(colorKey = "red", size = 16.dp)
                            ColorAddGraphicSymbol(colorKey = "yellow", size = 16.dp)
                            ColorAddGraphicSymbol(colorKey = "blue", size = 16.dp)
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        FitSingleLineText(
                            text = appLanguage.pickPrimary(
                                "สัญลักษณ์สากล ColorADD",
                                "Universal ColorADD Symbols"
                            ),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold,
                            minFontSize = 11.sp
                        )
                        Text(
                            text = appLanguage.pick(
                                "บอกเฉดสีด้วยรูปทรงเรขาคณิต เข้าใจได้แม้ไม่เห็นสี",
                                "Geometric color codes readable without color vision"
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                HorizontalDivider(
                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.22f)
                )

                WelcomeFeatureRow(
                    icon = Icons.AutoMirrored.Rounded.VolumeUp,
                    title = appLanguage.pickPrimary(
                        "ปรับโทนภาพ & เสียงอ่านไทย–อังกฤษ",
                        "Vision Aid & Thai–English Voice"
                    ),
                    subtitle = appLanguage.pick(
                        "รองรับ Protan, Deutan, Tritan และขาว-ดำ พร้อมเสียงไทย/อังกฤษ",
                        "Supports Protan, Deutan, Tritan, Mono & Thai/English voice"
                    )
                )
            }
        }
    }

    val startCtaBlock: @Composable () -> Unit = {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Button(
                onClick = onNavigateToHome,
                shape = RoundedCornerShape(22.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = midnight.ctaGradientEnd,
                    contentColor = midnight.ctaContentColor
                ),
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 14.dp),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 58.dp)
                    .testTag("splash_continue_button")
            ) {
                FitSingleLineText(
                    text = appLanguage.pickPrimary("เริ่มต้นใช้งาน", "Get Started"),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    minFontSize = 13.sp,
                    modifier = Modifier.weight(1f, fill = false)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(22.dp)
                )
            }

            FitSingleLineText(
                text = appLanguage.pickPrimary(
                    "กดปุ่มด้านบนเพื่อเข้าสู่หน้าหลักและตั้งค่าการมองเห็นสี",
                    "Tap above to continue and configure your color profile"
                ),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                minFontSize = 9.sp,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundColor)
    ) {
        ColorMateAtmosphericBackdrop()

        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val orbitCenter = Offset(w * 0.5f, h * 0.24f)
            drawCircle(
                color = midnight.cobaltTileBorder.copy(alpha = 0.28f),
                radius = w * 0.34f,
                center = orbitCenter,
                style = Stroke(width = 1.8.dp.toPx())
            )
            drawCircle(
                color = midnight.cobaltTileBorder.copy(alpha = 0.14f),
                radius = w * 0.48f,
                center = orbitCenter,
                style = Stroke(width = 1.2.dp.toPx())
            )
        }

        if (adaptiveWindow.isTwoColumnLandscapeOrTablet) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .safeDrawingPadding()
                    .padding(horizontal = 32.dp, vertical = 20.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    modifier = Modifier
                        .widthIn(max = 1040.dp)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(32.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState()),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        brandHeroContent()
                    }
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState()),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        highlightsCard()
                        startCtaBlock()
                    }
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .safeDrawingPadding()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 560.dp)
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    brandHeroContent()
                    Spacer(modifier = Modifier.height(20.dp))
                    highlightsCard()
                }

                Spacer(modifier = Modifier.height(14.dp))

                Box(modifier = Modifier.widthIn(max = 560.dp)) {
                    startCtaBlock()
                }
            }
        }
    }
}

@Composable
private fun WelcomeFeatureRow(
    icon: ImageVector,
    title: String,
    subtitle: String
) {
    val midnight = LocalMidnightUiPalette.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(
            shape = CircleShape,
            color = midnight.cobaltIconBg,
            border = BorderStroke(1.dp, midnight.cobaltTileBorder),
            modifier = Modifier.size(40.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            FitSingleLineText(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
                minFontSize = 11.sp
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

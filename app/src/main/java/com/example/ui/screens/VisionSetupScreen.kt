package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Contrast
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppLanguage
import com.example.model.ColorVisionProfile
import com.example.ui.components.FitSingleLineText
import com.example.ui.theme.ColorMateTheme
import com.example.ui.theme.LocalAdaptiveColors
import com.example.ui.theme.LocalAdaptiveWindowLayout
import com.example.ui.theme.adaptiveSemanticColorsFor

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VisionSetupScreen(
    initialProfile: ColorVisionProfile = ColorVisionProfile.NONE,
    initialThemeOverride: ColorVisionProfile? = null,
    appLanguage: AppLanguage = AppLanguage.THAI,
    onComplete: (selectedProfile: ColorVisionProfile, themeOverride: ColorVisionProfile?) -> Unit
) {
    var selectedProfile by remember { mutableStateOf(initialProfile) }
    var selectedThemeOverride by remember {
        mutableStateOf(initialThemeOverride ?: ColorVisionProfile.NONE)
    }

    val previewThemeProfile = if (selectedProfile == ColorVisionProfile.NONE) {
        selectedThemeOverride
    } else {
        selectedProfile
    }
    val darkTheme = isSystemInDarkTheme()

    // Apply live preview theme across the entire onboarding screen as the user taps options
    ColorMateTheme(
        visionProfile = previewThemeProfile,
        darkTheme = darkTheme,
        userFontScale = 1.0f
    ) {
        val adaptiveColors = LocalAdaptiveColors.current
        val adaptiveWindow = LocalAdaptiveWindowLayout.current

        val orderedProfiles = listOf(
            ColorVisionProfile.NONE,
            ColorVisionProfile.PROTAN,
            ColorVisionProfile.DEUTAN,
            ColorVisionProfile.TRITAN,
            ColorVisionProfile.ACHROMATOPSIA
        )

        val themeOptions = listOf(
            ColorVisionProfile.NONE to "ธีมมาตรฐาน",
            ColorVisionProfile.PROTAN to "ธีม Protan (น้ำเงิน–ทอง)",
            ColorVisionProfile.DEUTAN to "ธีม Deutan (แซฟไฟร์–อำพัน)",
            ColorVisionProfile.TRITAN to "ธีม Tritan (คริมสัน–เทอร์ควอยซ์)",
            ColorVisionProfile.ACHROMATOPSIA to "ธีมขาว–เทา–ดำ"
        )

        val headerBlock: @Composable () -> Unit = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Visibility,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    FitSingleLineText(
                        text = appLanguage.pickPrimary("เลือกการมองเห็นสีของคุณ", "Select Your Color Vision"),
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.ExtraBold,
                        minFontSize = 15.sp
                    )
                    Text(
                        text = appLanguage.pick(
                            "ตั้งค่าเริ่มต้นก่อนเข้าสู่ ColorMate AI (เปลี่ยนได้ภายหลัง)",
                            "Initial setup (can be changed anytime in Settings)"
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        val activeThemePreviewCard: @Composable () -> Unit = {
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.secondaryContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        listOf(
                            adaptiveColors.primary,
                            adaptiveColors.secondary,
                            adaptiveColors.tertiary
                        ).forEach { swatch ->
                            Box(
                                modifier = Modifier
                                    .size(16.dp)
                                    .clip(CircleShape)
                                    .background(swatch)
                                    .border(1.5.dp, MaterialTheme.colorScheme.surface, CircleShape)
                            )
                        }
                    }
                    Text(
                        text = adaptiveColors.paletteSummaryTh,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        val profileRadioCards: @Composable () -> Unit = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                orderedProfiles.forEach { profile ->
                    val isSelected = selectedProfile == profile
                    val profileColors = adaptiveSemanticColorsFor(profile, darkTheme)
                    val titleText = if (profile == ColorVisionProfile.NONE) {
                        appLanguage.pickPrimary(
                            "ทั่วไป / ไม่ตาบอดสี (สายตาปกติ)",
                            "General / Normal Color Vision"
                        )
                    } else {
                        appLanguage.pickPrimary(profile.titleTh, profile.titleEn)
                    }
                    val descText = if (profile == ColorVisionProfile.NONE) {
                        appLanguage.pick(
                            "มองเห็นสีปกติ — เลือกใช้ธีมมาตรฐานหรือธีมสีอื่นได้",
                            "Normal color vision — use standard or custom theme palettes."
                        )
                    } else {
                        appLanguage.pick(profile.descriptionTh, profile.descriptionEn)
                    }

                    Card(
                        onClick = { selectedProfile = profile },
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surface
                            }
                        ),
                        border = BorderStroke(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.outline
                            }
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("onboarding_profile_${profile.id}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            RadioButton(
                                selected = isSelected,
                                onClick = { selectedProfile = profile }
                            )
                            Icon(
                                imageVector = when (profile) {
                                    ColorVisionProfile.NONE -> Icons.Rounded.CheckCircle
                                    ColorVisionProfile.ACHROMATOPSIA -> Icons.Rounded.Contrast
                                    else -> Icons.Rounded.Visibility
                                },
                                contentDescription = null,
                                tint = if (isSelected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                modifier = Modifier.size(22.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                FitSingleLineText(
                                    text = titleText,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) {
                                        MaterialTheme.colorScheme.onPrimaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    },
                                    minFontSize = 11.sp
                                )
                                Text(
                                    text = descText,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (isSelected) {
                                        MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                listOf(profileColors.primary, profileColors.tertiary).forEach { dot ->
                                    Box(
                                        modifier = Modifier
                                            .size(12.dp)
                                            .clip(CircleShape)
                                            .background(dot)
                                            .border(1.dp, MaterialTheme.colorScheme.surface, CircleShape)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        val customThemeCard: @Composable () -> Unit = {
            AnimatedVisibility(visible = selectedProfile == ColorVisionProfile.NONE) {
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer
                    ),
                    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Palette,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Column {
                                Text(
                                    text = "เลือกธีมสีแอป (สำหรับสายตาปกติ)",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                                Text(
                                    text = "เลือกใช้ธีมมาตรฐาน หรือทดลองธีมสีของตาบอดสีชนิดอื่นได้ทันที",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.88f)
                                )
                            }
                        }

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            themeOptions.forEach { (themeProf, label) ->
                                val swatch = adaptiveSemanticColorsFor(themeProf, darkTheme)
                                FilterChip(
                                    selected = selectedThemeOverride == themeProf,
                                    onClick = { selectedThemeOverride = themeProf },
                                    leadingIcon = {
                                        Box(
                                            modifier = Modifier
                                                .size(12.dp)
                                                .clip(CircleShape)
                                                .background(swatch.primary)
                                                .border(1.dp, MaterialTheme.colorScheme.surface, CircleShape)
                                        )
                                    },
                                    label = {
                                        FitSingleLineText(
                                            text = label,
                                            style = MaterialTheme.typography.labelLarge,
                                            minFontSize = 10.sp
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                    ),
                                    modifier = Modifier
                                        .heightIn(min = 42.dp)
                                        .testTag("onboarding_theme_${themeProf.id}")
                                )
                            }
                        }
                    }
                }
            }
        }

        val confirmButton: @Composable () -> Unit = {
            Button(
                onClick = {
                    val overrideToSave = if (selectedProfile == ColorVisionProfile.NONE) {
                        selectedThemeOverride
                    } else {
                        null
                    }
                    onComplete(selectedProfile, overrideToSave)
                },
                shape = MaterialTheme.shapes.large,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 58.dp)
                    .testTag("onboarding_confirm_button")
            ) {
                FitSingleLineText(
                    text = appLanguage.pickPrimary("เข้าสู่แอป ColorMate AI", "Enter ColorMate AI"),
                    style = MaterialTheme.typography.titleLarge,
                    minFontSize = 13.sp,
                    modifier = Modifier.weight(1f, fill = false)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = null
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .safeDrawingPadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            if (adaptiveWindow.isTwoColumnLandscapeOrTablet) {
                Row(
                    modifier = Modifier
                        .widthIn(max = 1120.dp)
                        .fillMaxSize()
                        .padding(horizontal = 28.dp, vertical = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .weight(0.9f)
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        headerBlock()
                        activeThemePreviewCard()
                        customThemeCard()
                        Spacer(modifier = Modifier.weight(1f, fill = true))
                        confirmButton()
                    }
                    Column(
                        modifier = Modifier
                            .weight(1.1f)
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        profileRadioCards()
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .widthIn(max = 680.dp)
                        .fillMaxSize()
                        .padding(horizontal = 20.dp, vertical = 16.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        headerBlock()
                        activeThemePreviewCard()
                        profileRadioCards()
                        customThemeCard()
                        Spacer(modifier = Modifier.height(4.dp))
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    confirmButton()
                }
            }
        }
    }
}

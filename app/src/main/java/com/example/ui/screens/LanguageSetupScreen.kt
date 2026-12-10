package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppLanguage
import com.example.ui.components.FitSingleLineText
import com.example.ui.components.LanguageCircularFlagBadge
import com.example.ui.theme.ColorMateAtmosphericBackdrop
import com.example.ui.theme.LocalAdaptiveWindowLayout
import com.example.ui.theme.LocalMidnightUiPalette

@Composable
fun LanguageSetupScreen(
    initialLanguage: AppLanguage = AppLanguage.systemDefault(),
    systemDefaultLanguage: AppLanguage = AppLanguage.systemDefault(),
    onConfirmLanguage: (AppLanguage) -> Unit
) {
    var selectedLanguage by remember(initialLanguage) { mutableStateOf(initialLanguage) }
    val adaptiveWindow = LocalAdaptiveWindowLayout.current
    val midnight = LocalMidnightUiPalette.current

    val headerBlock: @Composable () -> Unit = {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = midnight.cobaltTileStart,
                border = BorderStroke(1.dp, midnight.cobaltTileBorder)
            ) {
                FitSingleLineText(
                    text = selectedLanguage.pickPrimary(
                        "ตั้งค่าเริ่มต้น • เลือกภาษาของแอป",
                        "First Launch • Choose App Language"
                    ),
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                    minFontSize = 10.sp,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = midnight.cobaltIconBg,
                    border = BorderStroke(1.dp, midnight.cobaltTileBorder),
                    modifier = Modifier.size(52.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Translate,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    FitSingleLineText(
                        text = selectedLanguage.pickPrimary(
                            "เลือกภาษาที่ต้องการใช้งาน",
                            "Select Your Language"
                        ),
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        minFontSize = 15.sp
                    )
                    Text(
                        text = selectedLanguage.pick(
                            "เลือกตามภาษาเริ่มต้นของโทรศัพท์ให้แล้ว และปรับเปลี่ยนได้ตลอดในหน้าตั้งค่า",
                            "Pre-selected to match your phone's default language. Change anytime in Settings."
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }

    val languageOptionsBlock: @Composable () -> Unit = {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AppLanguage.entries.forEach { option ->
                val isSelected = selectedLanguage == option
                val isSystemDefault = systemDefaultLanguage == option
                val titleText = when (option) {
                    AppLanguage.THAI -> "ไทย (TH)"
                    AppLanguage.ENGLISH -> "English (EN)"
                }
                val subtitleText = when (option) {
                    AppLanguage.THAI -> "เมนู คำอธิบายสี สัญลักษณ์ ColorADD และเสียงอ่านภาษาไทย"
                    AppLanguage.ENGLISH -> "Menus, ColorADD guidance, and English voice readout"
                }

                Card(
                    onClick = { selectedLanguage = option },
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) {
                            midnight.cobaltTileStart
                        } else {
                            MaterialTheme.colorScheme.surface.copy(alpha = 0.94f)
                        }
                    ),
                    border = BorderStroke(
                        width = if (isSelected) 2.dp else 1.dp,
                        color = if (isSelected) {
                            midnight.ctaGradientEnd
                        } else {
                            MaterialTheme.colorScheme.outline
                        }
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 84.dp)
                        .semantics {
                            role = Role.RadioButton
                            selected = isSelected
                        }
                        .testTag("language_setup_option_${option.id}")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        LanguageCircularFlagBadge(
                            language = option,
                            modifier = Modifier.size(38.dp)
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                FitSingleLineText(
                                    text = titleText,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    minFontSize = 13.sp,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                if (isSystemDefault) {
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = if (isSelected) {
                                            midnight.ctaGradientEnd.copy(alpha = 0.22f)
                                        } else {
                                            MaterialTheme.colorScheme.secondaryContainer
                                        },
                                        border = BorderStroke(
                                            width = 1.dp,
                                            color = midnight.ctaGradientEnd.copy(alpha = 0.65f)
                                        )
                                    ) {
                                        FitSingleLineText(
                                            text = selectedLanguage.pickPrimary(
                                                "ภาษาเริ่มต้นของเครื่อง",
                                                "Phone Default"
                                            ),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (isSelected) {
                                                midnight.ctaGradientEnd
                                            } else {
                                                MaterialTheme.colorScheme.onSecondaryContainer
                                            },
                                            fontWeight = FontWeight.SemiBold,
                                            minFontSize = 9.sp,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                            }
                            Text(
                                text = subtitleText,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (isSelected) {
                                    Color(0xFFE2E8F0)
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                        }
                        Icon(
                            imageVector = if (isSelected) {
                                Icons.Rounded.CheckCircle
                            } else {
                                Icons.Rounded.RadioButtonUnchecked
                            },
                            contentDescription = null,
                            tint = if (isSelected) {
                                midnight.ctaGradientEnd
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = midnight.slateTileStart,
                border = BorderStroke(1.dp, midnight.slateTileBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = selectedLanguage.pick(
                        "หมายเหตุ: หลังจากเข้าสู่แอปแล้ว คุณสามารถเปลี่ยนภาษาได้ทุกเมื่อที่เมนู \"ตั้งค่า > ภาษาและเสียงอ่าน\"",
                        "Tip: Once inside the app, you can switch language anytime under Settings > Language & Voice."
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                )
            }
        }
    }

    val confirmButtonBlock: @Composable () -> Unit = {
        Button(
            onClick = { onConfirmLanguage(selectedLanguage) },
            shape = RoundedCornerShape(20.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = midnight.ctaGradientEnd,
                contentColor = midnight.ctaContentColor
            ),
            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .testTag("language_setup_continue_button")
        ) {
            FitSingleLineText(
                text = selectedLanguage.pickPrimary("ถัดไป", "Continue"),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                minFontSize = 13.sp,
                modifier = Modifier.weight(1f, fill = false)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        ColorMateAtmosphericBackdrop()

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
                    horizontalArrangement = Arrangement.spacedBy(28.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier
                            .weight(0.95f)
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.Center
                    ) {
                        headerBlock()
                    }
                    Column(
                        modifier = Modifier
                            .weight(1.05f)
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(18.dp, Alignment.CenterVertically)
                    ) {
                        languageOptionsBlock()
                        confirmButtonBlock()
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
                    verticalArrangement = Arrangement.Center
                ) {
                    headerBlock()
                    Spacer(modifier = Modifier.height(22.dp))
                    languageOptionsBlock()
                }
                Spacer(modifier = Modifier.height(14.dp))
                Box(modifier = Modifier.widthIn(max = 560.dp)) {
                    confirmButtonBlock()
                }
            }
        }
    }
}

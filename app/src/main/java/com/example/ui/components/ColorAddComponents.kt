package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt
import com.example.color.OfficialSymbolAssetStatus
import com.example.color.PixelColorAnalyzer
import com.example.model.AppLanguage
import com.example.model.ColorAddMapping
import com.example.ui.theme.MonoFontFamily

/**
 * Renders the geometric ColorADD® symbol on a crisp high-contrast white backing tile
 * matching the official ColorADD chart:
 * - Red: top-left triangle
 * - Yellow: diagonal bar (/)
 * - Blue: bottom-right triangle
 * - Light tones: symbol framed inside a white-filled dark-bordered rounded square
 * - Dark tones: inverted white symbol inside a solid black rounded square
 */
@Composable
fun ColorAddGraphicSymbol(
    colorKey: String,
    contentDescription: String? = null,
    size: Dp = 32.dp,
    modifier: Modifier = Modifier
) {
    val cornerDp = (size * 0.22f).coerceAtLeast(5.dp)
    val semanticsModifier = if (contentDescription != null) {
        modifier.semantics { this.contentDescription = contentDescription }
    } else {
        modifier
    }

    Surface(
        shape = RoundedCornerShape(cornerDp),
        color = Color.White,
        border = BorderStroke(1.dp, Color(0xFFCBD5E1)),
        modifier = semanticsModifier.size(size)
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .padding((size * 0.11f).coerceAtLeast(2.dp))
        ) {
            drawColorAddGlyph(colorKey = colorKey)
        }
    }
}

private enum class GlyphFrameMode {
    NONE,
    LIGHT_OUTLINE,
    DARK_FILLED
}

private fun DrawScope.drawColorAddGlyph(colorKey: String) {
    val inkDark = Color(0xFF0B0F17)
    val inkWhite = Color.White
    val w = size.width
    val h = size.height
    val s = minOf(w, h)
    val ox = (w - s) / 2f
    val oy = (h - s) / 2f

    when (colorKey) {
        "black" -> {
            drawRoundRect(
                color = inkDark,
                topLeft = Offset(ox, oy),
                size = Size(s, s),
                cornerRadius = CornerRadius(s * 0.16f, s * 0.16f)
            )
            return
        }
        "white" -> {
            val strokeW = (s * 0.09f).coerceAtLeast(1.5f)
            val half = strokeW / 2f
            drawRoundRect(
                color = inkWhite,
                topLeft = Offset(ox + half, oy + half),
                size = Size(s - strokeW, s - strokeW),
                cornerRadius = CornerRadius(s * 0.16f, s * 0.16f)
            )
            drawRoundRect(
                color = inkDark,
                topLeft = Offset(ox + half, oy + half),
                size = Size(s - strokeW, s - strokeW),
                cornerRadius = CornerRadius(s * 0.16f, s * 0.16f),
                style = Stroke(width = strokeW)
            )
            return
        }
        "light_grey", "grey" -> {
            val strokeW = (s * 0.085f).coerceAtLeast(1.5f)
            val half = strokeW / 2f
            drawRoundRect(
                color = inkWhite,
                topLeft = Offset(ox + half, oy + half),
                size = Size(s - strokeW, s - strokeW),
                cornerRadius = CornerRadius(s * 0.16f, s * 0.16f)
            )
            drawRoundRect(
                color = inkDark,
                topLeft = Offset(ox + half, oy + half),
                size = Size(s - strokeW, s - strokeW),
                cornerRadius = CornerRadius(s * 0.16f, s * 0.16f),
                style = Stroke(width = strokeW)
            )
            val innerRatio = if (colorKey == "grey") 0.50f else 0.44f
            val innerSize = s * innerRatio
            val innerOffset = (s - innerSize) / 2f
            drawRoundRect(
                color = inkDark,
                topLeft = Offset(ox + innerOffset, oy + innerOffset),
                size = Size(innerSize, innerSize),
                cornerRadius = CornerRadius(innerSize * 0.2f, innerSize * 0.2f)
            )
            return
        }
        "dark_grey" -> {
            drawRoundRect(
                color = inkDark,
                topLeft = Offset(ox, oy),
                size = Size(s, s),
                cornerRadius = CornerRadius(s * 0.16f, s * 0.16f)
            )
            val innerSize = s * 0.44f
            val innerOffset = (s - innerSize) / 2f
            drawRoundRect(
                color = inkWhite,
                topLeft = Offset(ox + innerOffset, oy + innerOffset),
                size = Size(innerSize, innerSize),
                cornerRadius = CornerRadius(innerSize * 0.2f, innerSize * 0.2f)
            )
            return
        }
    }

    val (frameMode, baseKey) = when {
        colorKey == "pink" -> GlyphFrameMode.LIGHT_OUTLINE to "red"
        colorKey.startsWith("light_") -> GlyphFrameMode.LIGHT_OUTLINE to colorKey.removePrefix("light_")
        colorKey.startsWith("dark_") -> GlyphFrameMode.DARK_FILLED to colorKey.removePrefix("dark_")
        else -> GlyphFrameMode.NONE to colorKey
    }

    when (frameMode) {
        GlyphFrameMode.NONE -> Unit
        GlyphFrameMode.LIGHT_OUTLINE -> {
            val strokeW = (s * 0.085f).coerceAtLeast(1.5f)
            val half = strokeW / 2f
            drawRoundRect(
                color = inkWhite,
                topLeft = Offset(ox + half, oy + half),
                size = Size(s - strokeW, s - strokeW),
                cornerRadius = CornerRadius(s * 0.16f, s * 0.16f)
            )
            drawRoundRect(
                color = inkDark,
                topLeft = Offset(ox + half, oy + half),
                size = Size(s - strokeW, s - strokeW),
                cornerRadius = CornerRadius(s * 0.16f, s * 0.16f),
                style = Stroke(width = strokeW)
            )
        }
        GlyphFrameMode.DARK_FILLED -> {
            drawRoundRect(
                color = inkDark,
                topLeft = Offset(ox, oy),
                size = Size(s, s),
                cornerRadius = CornerRadius(s * 0.16f, s * 0.16f)
            )
        }
    }

    val glyphColor = if (frameMode == GlyphFrameMode.DARK_FILLED) inkWhite else inkDark
    val inset = when (frameMode) {
        GlyphFrameMode.NONE -> s * 0.04f
        GlyphFrameMode.LIGHT_OUTLINE -> s * 0.19f
        GlyphFrameMode.DARK_FILLED -> s * 0.18f
    }
    val gx = ox + inset
    val gy = oy + inset
    val gs = (s - inset * 2f).coerceAtLeast(1f)

    val hasRed = baseKey in setOf("red", "orange", "purple", "brown")
    val hasYellow = baseKey in setOf("yellow", "orange", "green", "brown")
    val hasBlue = baseKey in setOf("blue", "green", "purple", "brown")

    val cornerStroke = Stroke(width = (gs * 0.07f).coerceAtLeast(1f), join = StrokeJoin.Round)

    if (hasRed) {
        val redPath = Path().apply {
            moveTo(gx + gs * 0.08f, gy + gs * 0.08f)
            lineTo(gx + gs * 0.70f, gy + gs * 0.08f)
            lineTo(gx + gs * 0.08f, gy + gs * 0.70f)
            close()
        }
        drawPath(path = redPath, color = glyphColor)
        drawPath(path = redPath, color = glyphColor, style = cornerStroke)
    }

    if (hasYellow) {
        drawLine(
            color = glyphColor,
            start = Offset(gx + gs * 0.14f, gy + gs * 0.86f),
            end = Offset(gx + gs * 0.86f, gy + gs * 0.14f),
            strokeWidth = (gs * 0.14f).coerceAtLeast(1.8f),
            cap = StrokeCap.Round
        )
    }

    if (hasBlue) {
        val bluePath = Path().apply {
            moveTo(gx + gs * 0.92f, gy + gs * 0.30f)
            lineTo(gx + gs * 0.92f, gy + gs * 0.92f)
            lineTo(gx + gs * 0.30f, gy + gs * 0.92f)
            close()
        }
        drawPath(path = bluePath, color = glyphColor)
        drawPath(path = bluePath, color = glyphColor, style = cornerStroke)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ColorAddSymbolSection(
    mapping: ColorAddMapping,
    assetStatus: OfficialSymbolAssetStatus,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    appLanguage: AppLanguage = AppLanguage.THAI
) {
    var showGuideDialog by remember { mutableStateOf(false) }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(if (compact) 14.dp else 18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.VerifiedUser,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    FitSingleLineText(
                        text = appLanguage.pickPrimary("ระบบสัญลักษณ์ ColorADD®", "ColorADD® Symbol System"),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        minFontSize = 11.5.sp,
                        modifier = Modifier.weight(1f)
                    )
                }
                TextButton(
                    onClick = { showGuideDialog = true },
                    modifier = Modifier.testTag("coloradd_license_info_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Info,
                        contentDescription = appLanguage.pickPrimary("ข้อมูลชุดสัญลักษณ์ ColorADD", "ColorADD pack info"),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    FitSingleLineText(
                        text = appLanguage.pickPrimary("ข้อมูลเพิ่มเติม", "More Info"),
                        style = MaterialTheme.typography.labelLarge,
                        minFontSize = 10.sp
                    )
                }
            }

            when (assetStatus) {
                is OfficialSymbolAssetStatus.Installed -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = Color.White,
                            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
                        ) {
                            Image(
                                bitmap = assetStatus.bitmap.asImageBitmap(),
                                contentDescription = "ColorADD ${mapping.baseColorEn}",
                                modifier = Modifier
                                    .size(84.dp)
                                    .padding(10.dp),
                                contentScale = ContentScale.Fit
                            )
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.tertiary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = appLanguage.pickPrimary("ชุดสัญลักษณ์ที่ได้รับอนุญาต", "Licensed Symbol Pack"),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.tertiary
                                )
                            }
                            Text(
                                text = mapping.formulaExpression,
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${appLanguage.pickPrimary("ไฟล์", "File")}: ${assetStatus.assetFileName}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                is OfficialSymbolAssetStatus.MissingOfficialPack -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        ColorAddGraphicSymbol(
                            colorKey = mapping.colorKey,
                            contentDescription = "ColorADD ${mapping.baseColorEn}",
                            size = 80.dp,
                            modifier = Modifier.testTag("coloradd_graphic_${mapping.colorKey}")
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            FitSingleLineText(
                                text = appLanguage.pickPrimary(mapping.baseColorTh, mapping.baseColorEn),
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold,
                                minFontSize = 13.sp
                            )
                            FitSingleLineText(
                                text = mapping.formulaExpression,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary,
                                minFontSize = 11.5.sp
                            )
                            appLanguage.pickSecondaryOrNull(mapping.baseColorTh, mapping.baseColorEn)?.let { sub ->
                                FitSingleLineText(
                                    text = sub,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    minFontSize = 9.5.sp
                                )
                            }
                        }
                    }
                }
            }

            // Standard ColorADD Composition Formula Badges
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = appLanguage.pickPrimary(
                        "สูตรมาตรฐาน ColorADD: ${mapping.formulaExpression}",
                        "ColorADD Formula: ${mapping.formulaExpression}"
                    ),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val chips = if (appLanguage == AppLanguage.ENGLISH) {
                        listOf(mapping.baseColorEn, mapping.formulaExpression)
                    } else {
                        mapping.formulaComponentsTh
                    }
                    chips.forEach { component ->
                        AssistChip(
                            onClick = {},
                            label = {
                                Text(
                                    text = component,
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        )
                    }
                }
            }

            if (!compact) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (appLanguage != AppLanguage.ENGLISH) {
                            Text(
                                text = mapping.descriptionTh,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                        if (appLanguage != AppLanguage.THAI) {
                            Text(
                                text = mapping.descriptionEn,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f)
                            )
                        }
                    }
                }
            }
        }
    }

    if (showGuideDialog) {
        ColorAddLicenseGuideDialog(
            appLanguage = appLanguage,
            onDismiss = { showGuideDialog = false }
        )
    }
}

@Composable
fun ColorAddLicenseGuideDialog(
    appLanguage: AppLanguage = AppLanguage.THAI,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = appLanguage.pickPrimary(
                    "การติดตั้งชุดไฟล์สัญลักษณ์ ColorADD®",
                    "Installing Official ColorADD® Symbol Assets"
                ),
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = appLanguage.pickPrimary(
                        "ColorADD® เป็นระบบสัญลักษณ์สากลที่มีลิขสิทธิ์และเครื่องหมายการค้าจดทะเบียนโดย Miguel Neiva (ColorADD.Social) ColorSense AI จึงแยกโฟลเดอร์จัดเก็บไฟล์ไว้โดยเฉพาะ",
                        "ColorADD® is a registered universal color symbol system by Miguel Neiva (ColorADD.Social). Official symbol assets are kept in a dedicated folder."
                    ),
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = appLanguage.pickPrimary(
                        "ขั้นตอนสำหรับผู้พัฒนา / องค์กรที่ได้รับอนุญาต:",
                        "Steps for licensed developers / organizations:"
                    ),
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = appLanguage.pickPrimary(
                        "1. นำไฟล์ภาพสัญลักษณ์มาตรฐาน (.png หรือ .webp) เช่น coloradd_red.png, coloradd_yellow.png, coloradd_blue.png ไปวางไว้ใน:\napp/src/main/assets/coloradd_official/",
                        "1. Place licensed symbol files (.png or .webp) such as coloradd_red.png, coloradd_yellow.png into:\napp/src/main/assets/coloradd_official/"
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    fontFamily = MonoFontFamily
                )
                Text(
                    text = appLanguage.pickPrimary(
                        "2. เมื่อ Build แอปใหม่ ColorSense AI จะตรวจพบไฟล์และแสดงสัญลักษณ์ต้นฉบับให้อัตโนมัติทันที",
                        "2. Rebuild the app and ColorSense AI will automatically load the licensed symbols."
                    ),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(appLanguage.pickPrimary("เข้าใจแล้ว", "Got it"))
            }
        }
    )
}

@Composable
fun ColorSwatchBadge(
    rgbInt: Int,
    hexCode: String,
    sizeDp: Int = 56,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(sizeDp.dp)
            .clip(CircleShape)
            .background(Color(rgbInt))
            .border(2.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
    )
}

@Composable
fun ScreenTopBar(
    titleTh: String,
    subtitleEn: String? = null,
    onBack: (() -> Unit)? = null,
    trailingContent: (@Composable () -> Unit)? = null
) {
    Surface(
        color = Color(0xFF071020),
        tonalElevation = 0.dp
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    if (onBack != null) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            IconButton(
                                onClick = onBack,
                                modifier = Modifier
                                    .size(44.dp)
                                    .testTag("top_bar_back_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "ย้อนกลับ",
                                    tint = Color.White
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        FitSingleLineText(
                            text = titleTh,
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            minFontSize = 14.5.sp
                        )
                        if (!subtitleEn.isNullOrBlank()) {
                            FitSingleLineText(
                                text = subtitleEn,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                minFontSize = 10.sp
                            )
                        }
                    }
                }
                if (trailingContent != null) {
                    trailingContent()
                }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
        }
    }
}

/**
 * Draws a high-luminance-contrast crosshair that dynamically flips between crisp white and
 * near-black based on the sampled surface luminance, paired with an opposing halo border so
 * users with any type of color vision deficiency (including complete achromatopsia) can see it clearly.
 */
fun DrawScope.drawAdaptiveContrastCrosshair(
    center: Offset,
    sampledRgbInt: Int,
    showAimBox: Boolean = false,
    ringRadius: Float = 24f
) {
    val contrast = PixelColorAnalyzer.computeCrosshairContrastPalette(sampledRgbInt)
    val primary = Color(contrast.primaryColorInt)
    val halo = Color(contrast.haloColorInt)

    if (showAimBox) {
        val boxSize = minOf(size.width, size.height) * 0.34f
        val topLeft = Offset(center.x - boxSize / 2f, center.y - boxSize / 2f)
        drawRect(
            color = halo.copy(alpha = 0.85f),
            topLeft = topLeft,
            size = Size(boxSize, boxSize),
            style = Stroke(width = 7f)
        )
        drawRect(
            color = primary.copy(alpha = 0.96f),
            topLeft = topLeft,
            size = Size(boxSize, boxSize),
            style = Stroke(width = 3.5f)
        )
    }

    val innerGap = ringRadius * 0.65f
    val outerArm = ringRadius * 1.75f
    val arms = listOf(
        Offset(center.x - outerArm, center.y) to Offset(center.x - innerGap, center.y),
        Offset(center.x + innerGap, center.y) to Offset(center.x + outerArm, center.y),
        Offset(center.x, center.y - outerArm) to Offset(center.x, center.y - innerGap),
        Offset(center.x, center.y + innerGap) to Offset(center.x, center.y + outerArm)
    )
    arms.forEach { (start, end) ->
        drawLine(
            color = halo.copy(alpha = 0.9f),
            start = start,
            end = end,
            strokeWidth = 7f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = primary,
            start = start,
            end = end,
            strokeWidth = 3.5f,
            cap = StrokeCap.Round
        )
    }

    drawCircle(
        color = halo.copy(alpha = 0.9f),
        radius = ringRadius,
        center = center,
        style = Stroke(width = 7f)
    )
    drawCircle(
        color = primary,
        radius = ringRadius,
        center = center,
        style = Stroke(width = 3.5f)
    )
    drawCircle(
        color = Color(sampledRgbInt),
        radius = 8f,
        center = center
    )
    drawCircle(
        color = primary.copy(alpha = 0.85f),
        radius = 8f,
        center = center,
        style = Stroke(width = 2f)
    )
}

/**
 * Renders a captured or picked bitmap at its exact natural aspect ratio so normalized
 * coordinates (normX, normY) map 1:1 to image pixels, with tap & drag crosshair selection
 * and a live magnified loupe while dragging so the user's finger never blocks the target.
 */
@Composable
fun InteractivePhotoCrosshairBox(
    bitmap: android.graphics.Bitmap,
    normX: Float,
    normY: Float,
    sampledRgbInt: Int,
    enabled: Boolean = true,
    isLocked: Boolean = false,
    colorFilter: ColorFilter? = null,
    contentDescription: String,
    maxHeight: Dp = 440.dp,
    primaryLabel: String? = null,
    secondaryNormX: Float? = null,
    secondaryNormY: Float? = null,
    secondaryRgbInt: Int? = null,
    secondaryLabel: String? = null,
    activePointIsSecondary: Boolean = false,
    modifier: Modifier = Modifier,
    onSelectPoint: (Float, Float) -> Unit
) {
    val imageBitmap: ImageBitmap = remember(bitmap) { bitmap.asImageBitmap() }
    val bmpW = bitmap.width.coerceAtLeast(1)
    val bmpH = bitmap.height.coerceAtLeast(1)
    val trueAspect = bmpW.toFloat() / bmpH.toFloat()

    var imageBoxSize by remember { mutableStateOf(IntSize.Zero) }
    var isDragging by remember { mutableStateOf(false) }
    val currentOnSelectPoint by rememberUpdatedState(onSelectPoint)

    fun emitNormalizedOffset(offset: Offset) {
        if (imageBoxSize.width > 0 && imageBoxSize.height > 0) {
            val nx = (offset.x / imageBoxSize.width.toFloat()).coerceIn(0.01f, 0.99f)
            val ny = (offset.y / imageBoxSize.height.toFloat()).coerceIn(0.01f, 0.99f)
            currentOnSelectPoint(nx, ny)
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .background(Color(0xFF0B1320)),
        contentAlignment = Alignment.Center
    ) {
        val maxW = maxWidth
        val boundedMaxH = minOf(maxHeight, maxHeight)
        val widthDrivenHeight = maxW / trueAspect
        val (fitW, fitH) = if (widthDrivenHeight <= boundedMaxH) {
            maxW to widthDrivenHeight
        } else {
            (boundedMaxH * trueAspect) to boundedMaxH
        }

        Box(
            modifier = Modifier
                .size(width = fitW, height = fitH)
                .onSizeChanged { imageBoxSize = it }
                .pointerInput(enabled, isLocked, bitmap) {
                    if (enabled && !isLocked) {
                        detectTapGestures { offset ->
                            emitNormalizedOffset(offset)
                        }
                    }
                }
                .pointerInput(enabled, isLocked, bitmap) {
                    if (enabled && !isLocked) {
                        detectDragGestures(
                            onDragStart = { startOffset ->
                                isDragging = true
                                emitNormalizedOffset(startOffset)
                            },
                            onDrag = { change, _ ->
                                change.consume()
                                emitNormalizedOffset(change.position)
                            },
                            onDragEnd = { isDragging = false },
                            onDragCancel = { isDragging = false }
                        )
                    }
                }
        ) {
            Image(
                bitmap = imageBitmap,
                contentDescription = contentDescription,
                contentScale = ContentScale.FillBounds,
                colorFilter = colorFilter,
                modifier = Modifier.fillMaxSize()
            )

            Canvas(modifier = Modifier.fillMaxSize()) {
                val tx = normX * size.width
                val ty = normY * size.height

                if (secondaryNormX != null && secondaryNormY != null && secondaryRgbInt != null) {
                    val sx = secondaryNormX * size.width
                    val sy = secondaryNormY * size.height
                    drawLine(
                        color = Color.White.copy(alpha = 0.85f),
                        start = Offset(tx, ty),
                        end = Offset(sx, sy),
                        strokeWidth = 3f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)
                    )
                    drawAdaptiveContrastCrosshair(
                        center = Offset(sx, sy),
                        sampledRgbInt = secondaryRgbInt,
                        showAimBox = false,
                        ringRadius = if (activePointIsSecondary) 26f else 22f
                    )
                }

                drawAdaptiveContrastCrosshair(
                    center = Offset(tx, ty),
                    sampledRgbInt = sampledRgbInt,
                    showAimBox = false,
                    ringRadius = if (!activePointIsSecondary) 26f else 22f
                )

                val loupeNormX = if (activePointIsSecondary && secondaryNormX != null) secondaryNormX else normX
                val loupeNormY = if (activePointIsSecondary && secondaryNormY != null) secondaryNormY else normY
                val loupeRgb = if (activePointIsSecondary && secondaryRgbInt != null) secondaryRgbInt else sampledRgbInt
                val activeCenterX = loupeNormX * size.width
                val activeCenterY = loupeNormY * size.height

                if (isDragging && size.width > 120f && size.height > 120f) {
                    val loupeR = 44.dp.toPx().coerceAtMost(minOf(size.width, size.height) * 0.24f)
                    val offsetDist = 78.dp.toPx()
                    val loupeY = if (activeCenterY > size.height * 0.45f) {
                        (activeCenterY - offsetDist).coerceAtLeast(loupeR + 8f)
                    } else {
                        (activeCenterY + offsetDist).coerceAtMost(size.height - loupeR - 8f)
                    }
                    val loupeX = activeCenterX.coerceIn(loupeR + 8f, size.width - loupeR - 8f)
                    val loupeCenter = Offset(loupeX, loupeY)

                    val cropSide = (minOf(imageBitmap.width, imageBitmap.height) * 0.20f)
                        .roundToInt()
                        .coerceIn(6, minOf(imageBitmap.width, imageBitmap.height))
                    val pxX = (loupeNormX * (imageBitmap.width - 1)).roundToInt()
                    val pxY = (loupeNormY * (imageBitmap.height - 1)).roundToInt()
                    val srcX = (pxX - cropSide / 2).coerceIn(0, (imageBitmap.width - cropSide).coerceAtLeast(0))
                    val srcY = (pxY - cropSide / 2).coerceIn(0, (imageBitmap.height - cropSide).coerceAtLeast(0))

                    val loupePath = Path().apply {
                        addOval(
                            androidx.compose.ui.geometry.Rect(
                                left = loupeCenter.x - loupeR,
                                top = loupeCenter.y - loupeR,
                                right = loupeCenter.x + loupeR,
                                bottom = loupeCenter.y + loupeR
                            )
                        )
                    }
                    clipPath(loupePath) {
                        drawImage(
                            image = imageBitmap,
                            srcOffset = IntOffset(srcX, srcY),
                            srcSize = IntSize(cropSide, cropSide),
                            dstOffset = IntOffset(
                                (loupeCenter.x - loupeR).roundToInt(),
                                (loupeCenter.y - loupeR).roundToInt()
                            ),
                            dstSize = IntSize((loupeR * 2f).roundToInt(), (loupeR * 2f).roundToInt()),
                            colorFilter = colorFilter
                        )
                        drawAdaptiveContrastCrosshair(
                            center = loupeCenter,
                            sampledRgbInt = loupeRgb,
                            showAimBox = false,
                            ringRadius = 14f
                        )
                    }
                    drawCircle(
                        color = Color.Black,
                        radius = loupeR,
                        center = loupeCenter,
                        style = Stroke(width = 6f)
                    )
                    drawCircle(
                        color = Color.White,
                        radius = loupeR,
                        center = loupeCenter,
                        style = Stroke(width = 2.5f)
                    )
                }
            }

            if (primaryLabel != null && secondaryNormX != null && secondaryNormY != null) {
                Surface(
                    shape = CircleShape,
                    color = if (!activePointIsSecondary) MaterialTheme.colorScheme.primary else Color.Black.copy(alpha = 0.78f),
                    contentColor = if (!activePointIsSecondary) MaterialTheme.colorScheme.onPrimary else Color.White,
                    border = BorderStroke(1.5.dp, Color.White),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                ) {
                    Text(
                        text = "$primaryLabel: ${(normX * 100).roundToInt()}%, ${(normY * 100).roundToInt()}%",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }

                if (secondaryLabel != null) {
                    Surface(
                        shape = CircleShape,
                        color = if (activePointIsSecondary) MaterialTheme.colorScheme.secondary else Color.Black.copy(alpha = 0.78f),
                        contentColor = if (activePointIsSecondary) MaterialTheme.colorScheme.onSecondary else Color.White,
                        border = BorderStroke(1.5.dp, Color.White),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                    ) {
                        Text(
                            text = "$secondaryLabel: ${(secondaryNormX * 100).roundToInt()}%, ${(secondaryNormY * 100).roundToInt()}%",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }
        }
    }
}

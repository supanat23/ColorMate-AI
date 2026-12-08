package com.example.ui.screens

import android.graphics.BitmapFactory
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.history.ScanHistoryEntity
import com.example.model.AppLanguage
import com.example.model.ColorFamily
import com.example.ui.components.ColorAddGraphicSymbol
import com.example.ui.components.ColorSwatchBadge
import com.example.ui.components.FitSingleLineText
import com.example.ui.components.ScreenTopBar
import com.example.ui.theme.ColorMateAtmosphericBackdrop
import com.example.ui.theme.LocalAdaptiveColors
import com.example.ui.theme.LocalAdaptiveWindowLayout
import com.example.ui.theme.LocalMidnightUiPalette
import com.example.ui.theme.MonoFontFamily
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.launch

private enum class HistoryFilterMode {
    ALL,
    FAVORITES,
    FRUITS
}

@Composable
fun ScanHistoryScreen(
    historyEntries: List<ScanHistoryEntity>,
    appLanguage: AppLanguage = AppLanguage.THAI,
    onToggleFavorite: (Long, Boolean) -> Unit = { _, _ -> },
    onSpeakEntry: (ScanHistoryEntity) -> Unit,
    onDeleteEntry: (Long) -> Unit,
    onClearAll: () -> Unit,
    onOpenScan: () -> Unit,
    onBack: () -> Unit
) {
    var showClearDialog by remember { mutableStateOf(false) }
    var expandedId by remember { mutableStateOf<Long?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var filterMode by remember { mutableStateOf(HistoryFilterMode.ALL) }
    var selectedColorFilter by remember { mutableStateOf<ColorFamily?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val clipboard = LocalClipboardManager.current
    val adaptiveWindow = LocalAdaptiveWindowLayout.current
    val midnight = LocalMidnightUiPalette.current

    val availableColorFamilies = remember(historyEntries) {
        historyEntries.map { it.colorFamily }.distinct()
    }

    val filteredEntries = remember(historyEntries, searchQuery, filterMode, selectedColorFilter) {
        val q = searchQuery.trim().lowercase()
        historyEntries.filter { entry ->
            val passesMode = when (filterMode) {
                HistoryFilterMode.ALL -> true
                HistoryFilterMode.FAVORITES -> entry.isFavorite
                HistoryFilterMode.FRUITS -> entry.fruitId != null
            }
            val passesColor = selectedColorFilter == null || entry.colorFamily == selectedColorFilter
            val passesQuery = q.isEmpty() ||
                entry.colorNameTh.lowercase().contains(q) ||
                entry.colorNameEn.lowercase().contains(q) ||
                entry.objectNameTh.lowercase().contains(q) ||
                entry.objectNameEn.lowercase().contains(q) ||
                entry.hexCode.lowercase().contains(q) ||
                entry.fruitNameTh.orEmpty().lowercase().contains(q) ||
                entry.fruitNameEn.orEmpty().lowercase().contains(q) ||
                entry.ripenessSummaryTh.orEmpty().lowercase().contains(q)
            passesMode && passesColor && passesQuery
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        ColorMateAtmosphericBackdrop()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ScreenTopBar(
                titleTh = appLanguage.pickPrimary("ประวัติการตรวจจับสี", "Scan History"),
                subtitleEn = if (historyEntries.isNotEmpty()) {
                    appLanguage.pick(
                        "บันทึกไว้ ${historyEntries.size} รายการ",
                        "${historyEntries.size} saved results"
                    )
                } else {
                    null
                },
                onBack = onBack,
                trailingContent = {
                    if (historyEntries.isNotEmpty()) {
                        IconButton(
                            onClick = { showClearDialog = true },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("history_clear_all_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteSweep,
                                contentDescription = appLanguage.pick("ล้างประวัติทั้งหมด", "Clear all history"),
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            )

            if (historyEntries.isEmpty()) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 520.dp)
                        .fillMaxSize()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Surface(
                        shape = CircleShape,
                        color = midnight.cobaltIconBg,
                        border = BorderStroke(1.5.dp, midnight.cobaltTileBorder),
                        modifier = Modifier.size(84.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.History,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(40.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = appLanguage.pick(
                            "ยังไม่มีประวัติการตรวจจับสี",
                            "No Saved Scans Yet"
                        ),
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = appLanguage.pick(
                            "เมื่อสแกนและวิเคราะห์สีจากกล้องหรือแกลเลอรี ผลลัพธ์จะถูกบันทึกไว้ในเครื่องให้อัตโนมัติเพื่อย้อนดูภายหลังได้",
                            "Colors and fruit ripeness you analyze from the camera or gallery are saved locally here for quick review."
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    Button(
                        onClick = onOpenScan,
                        shape = MaterialTheme.shapes.large,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = midnight.ctaGradientEnd,
                            contentColor = midnight.ctaContentColor
                        ),
                        modifier = Modifier
                            .heightIn(min = 54.dp)
                            .testTag("history_empty_scan_button")
                    ) {
                        Icon(Icons.Rounded.CameraAlt, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        FitSingleLineText(
                            text = appLanguage.pick("เริ่มสแกนสีเลย", "Scan a Color Now"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            minFontSize = 12.sp
                        )
                    }
                }
            } else {
                // Search & Filter Controls
                Column(
                    modifier = Modifier
                        .widthIn(max = adaptiveWindow.contentMaxWidth)
                        .fillMaxWidth()
                        .padding(
                            horizontal = if (adaptiveWindow.isMediumOrExpanded) 20.dp else 16.dp,
                            vertical = 8.dp
                        ),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        singleLine = true,
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = null
                            )
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(
                                    onClick = { searchQuery = "" },
                                    modifier = Modifier.testTag("history_search_clear")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = appLanguage.pick("ล้างคำค้นหา", "Clear search")
                                    )
                                }
                            }
                        },
                        placeholder = {
                            FitSingleLineText(
                                text = appLanguage.pick(
                                    "ค้นหาสี ผลไม้ หรือรหัส HEX...",
                                    "Search color, fruit, or HEX..."
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                minFontSize = 10.sp
                            )
                        },
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("history_search_field")
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FilterChip(
                            selected = filterMode == HistoryFilterMode.ALL && selectedColorFilter == null,
                            onClick = {
                                filterMode = HistoryFilterMode.ALL
                                selectedColorFilter = null
                            },
                            label = {
                                FitSingleLineText(
                                    text = appLanguage.pick("ทั้งหมด (${historyEntries.size})", "All (${historyEntries.size})"),
                                    style = MaterialTheme.typography.labelMedium,
                                    minFontSize = 9.5.sp
                                )
                            },
                            modifier = Modifier
                                .heightIn(min = 38.dp)
                                .testTag("history_filter_all")
                        )

                        FilterChip(
                            selected = filterMode == HistoryFilterMode.FAVORITES,
                            onClick = {
                                filterMode = if (filterMode == HistoryFilterMode.FAVORITES) {
                                    HistoryFilterMode.ALL
                                } else {
                                    HistoryFilterMode.FAVORITES
                                }
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Star,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            label = {
                                FitSingleLineText(
                                    text = appLanguage.pick("รายการโปรด", "Favorites"),
                                    style = MaterialTheme.typography.labelMedium,
                                    minFontSize = 9.5.sp
                                )
                            },
                            modifier = Modifier
                                .heightIn(min = 38.dp)
                                .testTag("history_filter_favorites")
                        )

                        FilterChip(
                            selected = filterMode == HistoryFilterMode.FRUITS,
                            onClick = {
                                filterMode = if (filterMode == HistoryFilterMode.FRUITS) {
                                    HistoryFilterMode.ALL
                                } else {
                                    HistoryFilterMode.FRUITS
                                }
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Eco,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            label = {
                                FitSingleLineText(
                                    text = appLanguage.pick("ผลไม้", "Fruits"),
                                    style = MaterialTheme.typography.labelMedium,
                                    minFontSize = 9.5.sp
                                )
                            },
                            modifier = Modifier
                                .heightIn(min = 38.dp)
                                .testTag("history_filter_fruits")
                        )

                        availableColorFamilies.forEach { family ->
                            val isChosen = selectedColorFilter == family
                            FilterChip(
                                selected = isChosen,
                                onClick = {
                                    selectedColorFilter = if (isChosen) null else family
                                },
                                label = {
                                    FitSingleLineText(
                                        text = appLanguage.pick(family.labelTh, family.labelEn),
                                        style = MaterialTheme.typography.labelMedium,
                                        minFontSize = 9.5.sp
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.secondary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onSecondary
                                ),
                                modifier = Modifier
                                    .heightIn(min = 38.dp)
                                    .testTag("history_filter_color_${family.name.lowercase()}")
                            )
                        }
                    }
                }

                if (filteredEntries.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .widthIn(max = 520.dp)
                            .fillMaxSize()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = appLanguage.pick(
                                "ไม่พบรายการที่ตรงกับคำค้นหาหรือตัวกรอง",
                                "No matching scan records found"
                            ),
                            style = MaterialTheme.typography.titleMedium,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedButton(
                            onClick = {
                                searchQuery = ""
                                filterMode = HistoryFilterMode.ALL
                                selectedColorFilter = null
                            },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("history_reset_filters_button")
                        ) {
                            Text(appLanguage.pick("ล้างตัวกรอง", "Reset Filters"))
                        }
                    }
                } else if (adaptiveWindow.isMediumOrExpanded) {
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 340.dp),
                        modifier = Modifier
                            .widthIn(max = adaptiveWindow.contentMaxWidth)
                            .fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        gridItems(filteredEntries, key = { it.id }) { entry ->
                            val isExpanded = expandedId == entry.id
                            ScanHistoryItemCard(
                                entry = entry,
                                appLanguage = appLanguage,
                                expanded = isExpanded,
                                onToggleExpand = {
                                    expandedId = if (isExpanded) null else entry.id
                                },
                                onToggleFavorite = {
                                    onToggleFavorite(entry.id, !entry.isFavorite)
                                },
                                onSpeak = { onSpeakEntry(entry) },
                                onCopyHex = {
                                    clipboard.setText(AnnotatedString(entry.hexCode))
                                    scope.launch {
                                        snackbarHostState.showSnackbar(
                                            appLanguage.pick(
                                                "คัดลอกรหัสสี ${entry.hexCode} แล้ว",
                                                "Copied ${entry.hexCode}"
                                            )
                                        )
                                    }
                                },
                                onDelete = { onDeleteEntry(entry.id) }
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .widthIn(max = 640.dp)
                            .fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(filteredEntries, key = { it.id }) { entry ->
                            val isExpanded = expandedId == entry.id
                            ScanHistoryItemCard(
                                entry = entry,
                                appLanguage = appLanguage,
                                expanded = isExpanded,
                                onToggleExpand = {
                                    expandedId = if (isExpanded) null else entry.id
                                },
                                onToggleFavorite = {
                                    onToggleFavorite(entry.id, !entry.isFavorite)
                                },
                                onSpeak = { onSpeakEntry(entry) },
                                onCopyHex = {
                                    clipboard.setText(AnnotatedString(entry.hexCode))
                                    scope.launch {
                                        snackbarHostState.showSnackbar(
                                            appLanguage.pick(
                                                "คัดลอกรหัสสี ${entry.hexCode} แล้ว",
                                                "Copied ${entry.hexCode}"
                                            )
                                        )
                                    }
                                },
                                onDelete = { onDeleteEntry(entry.id) }
                            )
                        }
                    }
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(16.dp)
        )
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            title = {
                Text(
                    appLanguage.pick("ล้างประวัติทั้งหมด?", "Clear All Scan History?")
                )
            },
            text = {
                Text(
                    appLanguage.pick(
                        "รายการตรวจจับสีทั้งหมดที่บันทึกไว้ในเครื่องจะถูกลบออกถาวร",
                        "All locally saved color detection records will be permanently removed."
                    )
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showClearDialog = false
                        onClearAll()
                    },
                    modifier = Modifier.testTag("history_clear_confirm_button")
                ) {
                    Text(
                        appLanguage.pick("ลบทั้งหมด", "Clear All"),
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text(appLanguage.pick("ยกเลิก", "Cancel"))
                }
            }
        )
    }
}

@Composable
private fun ScanHistoryItemCard(
    entry: ScanHistoryEntity,
    appLanguage: AppLanguage,
    expanded: Boolean,
    onToggleExpand: () -> Unit,
    onToggleFavorite: () -> Unit,
    onSpeak: () -> Unit,
    onCopyHex: () -> Unit,
    onDelete: () -> Unit
) {
    val adaptiveColors = LocalAdaptiveColors.current
    val formattedDate = remember(entry.timestampMillis, appLanguage) {
        val locale = if (appLanguage == AppLanguage.ENGLISH) Locale.US else Locale.forLanguageTag("th-TH")
        SimpleDateFormat("d MMM HH:mm", locale).format(Date(entry.timestampMillis))
    }
    val thumbnailBitmap = remember(entry.thumbnailPath) {
        entry.thumbnailPath?.let { path ->
            runCatching {
                val file = File(path)
                if (file.exists()) BitmapFactory.decodeFile(file.absolutePath) else null
            }.getOrNull()
        }
    }

    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = if (entry.isFavorite) 1.5.dp else 1.dp,
            color = if (entry.isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("history_item_card_${entry.id}")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Surface(
                onClick = onToggleExpand,
                color = Color.Transparent,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 64.dp)
                    .testTag("history_item_header_${entry.id}")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (thumbnailBitmap != null) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .testTag("history_thumbnail_${entry.id}")
                        ) {
                            Image(
                                bitmap = thumbnailBitmap.asImageBitmap(),
                                contentDescription = appLanguage.pick(entry.colorNameTh, entry.colorNameEn),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(10.dp))
                                    .border(1.5.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(10.dp))
                            )
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(2.dp)
                            ) {
                                ColorSwatchBadge(
                                    rgbInt = entry.rgbInt,
                                    hexCode = entry.hexCode,
                                    sizeDp = 16
                                )
                            }
                        }
                    } else {
                        ColorSwatchBadge(
                            rgbInt = entry.rgbInt,
                            hexCode = entry.hexCode,
                            sizeDp = 42
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        FitSingleLineText(
                            text = appLanguage.pick(entry.colorNameTh, entry.colorNameEn),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            minFontSize = 12.sp
                        )
                        FitSingleLineText(
                            text = "${appLanguage.pick(entry.objectNameTh, entry.objectNameEn)} • ${entry.hexCode} • $formattedDate",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            minFontSize = 9.5.sp
                        )
                        val ripenessSummary = appLanguage.pick(
                            entry.ripenessSummaryTh.orEmpty(),
                            entry.ripenessSummaryEn.orEmpty()
                        )
                        if (ripenessSummary.isNotBlank()) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = adaptiveColors.successContainer
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Eco,
                                        contentDescription = null,
                                        tint = adaptiveColors.onSuccessContainer,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    FitSingleLineText(
                                        text = ripenessSummary,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = adaptiveColors.onSuccessContainer,
                                        fontWeight = FontWeight.SemiBold,
                                        minFontSize = 9.sp
                                    )
                                }
                            }
                        }
                    }

                    IconButton(
                        onClick = onToggleFavorite,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("history_favorite_${entry.id}")
                    ) {
                        Icon(
                            imageVector = if (entry.isFavorite) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                            contentDescription = appLanguage.pick(
                                if (entry.isFavorite) "เอาออกจากรายการโปรด" else "เพิ่มในรายการโปรด",
                                if (entry.isFavorite) "Remove favorite" else "Add favorite"
                            ),
                            tint = if (entry.isFavorite) {
                                Color(0xFFF59E0B)
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    }

                    ColorAddGraphicSymbol(
                        colorKey = entry.colorAddKey,
                        contentDescription = "ColorADD ${entry.colorNameEn}",
                        size = 30.dp
                    )

                    Icon(
                        imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                        contentDescription = if (expanded) "ย่อ" else "ขยาย",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }

            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 14.dp, end = 14.dp, bottom = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))

                    Text(
                        text = "${appLanguage.pick("โทนสี", "Shade")}: ${appLanguage.pick(entry.shadeDescriptionTh, entry.shadeDescriptionEn)} • ${entry.rgbText}",
                        style = MaterialTheme.typography.bodySmall,
                        fontFamily = MonoFontFamily,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Text(
                        text = "${appLanguage.pick("สูตร ColorADD®", "ColorADD® Formula")}: ${entry.colorAddFormula}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )

                    Text(
                        text = appLanguage.pick(entry.colorAddDescriptionTh, entry.colorAddDescriptionEn),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    val ripenessAdvice = appLanguage.pick(
                        entry.ripenessAdviceTh.orEmpty(),
                        entry.ripenessAdviceEn.orEmpty()
                    )
                    if (ripenessAdvice.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = adaptiveColors.successContainer.copy(alpha = 0.7f)
                        ) {
                            Text(
                                text = ripenessAdvice,
                                style = MaterialTheme.typography.bodySmall,
                                color = adaptiveColors.onSuccessContainer,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }

                    val warningMsg = appLanguage.pick(
                        entry.confusionWarningTh.orEmpty(),
                        entry.confusionWarningEn.orEmpty()
                    )
                    if (warningMsg.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = adaptiveColors.warningContainer
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.WarningAmber,
                                    contentDescription = null,
                                    tint = adaptiveColors.warning,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = warningMsg,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = adaptiveColors.onWarningContainer
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = onSpeak,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = LocalMidnightUiPalette.current.navActivePill,
                                contentColor = Color.White
                            ),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("history_speak_${entry.id}")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            FitSingleLineText(
                                text = appLanguage.pick("ฟังเสียง", "Speak"),
                                style = MaterialTheme.typography.labelLarge,
                                minFontSize = 10.sp
                            )
                        }

                        OutlinedButton(
                            onClick = onCopyHex,
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("history_copy_${entry.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ContentCopy,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            FitSingleLineText(
                                text = "Hex",
                                style = MaterialTheme.typography.labelLarge,
                                minFontSize = 10.sp
                            )
                        }

                        OutlinedButton(
                            onClick = onDelete,
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("history_delete_${entry.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = appLanguage.pick("ลบรายการ", "Delete"),
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

package com.example.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.ui.theme.LocalAdaptiveColors
import com.example.ui.theme.LocalMidnightUiPalette
import com.example.ui.theme.MonoFontFamily
import com.example.viewmodel.UpdateCheckUiState

@Composable
fun AppUpdateSection(
    savedGithubRepo: String,
    updateState: UpdateCheckUiState,
    onCheckLatestUpdate: (String) -> Unit,
    onSaveGithubRepo: (String) -> Unit,
    onDismissUpdateDialog: () -> Unit
) {
    val context = LocalContext.current
    val adaptiveColors = LocalAdaptiveColors.current
    val midnight = LocalMidnightUiPalette.current
    var repoText by remember(savedGithubRepo) { mutableStateOf(savedGithubRepo) }

    LaunchedEffect(savedGithubRepo) {
        if (savedGithubRepo.isNotBlank() && repoText.isBlank()) {
            repoText = savedGithubRepo
        }
    }

    val openDownloadUrl: (String) -> Unit = { url ->
        runCatching {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }

    val currentCommitShort = BuildConfig.BUILD_COMMIT_SHA.take(7)
    val currentVersionText = if (currentCommitShort.isNotBlank()) {
        "v${BuildConfig.VERSION_NAME} ($currentCommitShort)"
    } else {
        "v${BuildConfig.VERSION_NAME} (Local Build)"
    }

    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.SystemUpdate,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Column(modifier = Modifier.weight(1f)) {
                    FitSingleLineText(
                        text = "อัปเดตแอป (GitHub Releases)",
                        style = MaterialTheme.typography.titleMedium,
                        minFontSize = 11.5.sp
                    )
                    FitSingleLineText(
                        text = "เวอร์ชันปัจจุบัน: $currentVersionText",
                        style = MaterialTheme.typography.bodySmall,
                        fontFamily = MonoFontFamily,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        minFontSize = 9.5.sp
                    )
                }
            }

            OutlinedTextField(
                value = repoText,
                onValueChange = {
                    repoText = it
                    onSaveGithubRepo(it)
                },
                label = { Text("GitHub Repository (owner/repo)") },
                placeholder = { Text("เช่น username/colorsense-ai") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("settings_github_repo_input")
            )

            Button(
                onClick = { onCheckLatestUpdate(repoText) },
                enabled = updateState !is UpdateCheckUiState.Checking,
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = midnight.navActivePill,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("settings_check_update_button")
            ) {
                if (updateState is UpdateCheckUiState.Checking) {
                    CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    FitSingleLineText(
                        text = "กำลังเช็กเวอร์ชันล่าสุด...",
                        style = MaterialTheme.typography.labelLarge,
                        minFontSize = 10.5.sp
                    )
                } else {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    FitSingleLineText(
                        text = "เช็กเวอร์ชันล่าสุด",
                        style = MaterialTheme.typography.labelLarge,
                        minFontSize = 11.sp
                    )
                }
            }

            when (updateState) {
                is UpdateCheckUiState.UpdateAvailable -> {
                    val release = updateState.release
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "พบเวอร์ชันล่าสุด: ${release.displayVersionLabel}",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "ต้องการดาวน์โหลดไฟล์ APK เพื่ออัปเดตเป็นเวอร์ชันนี้ไหม?",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = "หมายเหตุ: หากติดตั้งแล้วขึ้น \"แพ็กเกจขัดแย้งกับแพ็กเกจที่มีอยู่\" ให้ลบแอปเวอร์ชันเดิมออกก่อนแล้วติดตั้งใหม่ 1 ครั้ง",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = { openDownloadUrl(release.preferredOpenUrl) },
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = midnight.ctaGradientEnd,
                                        contentColor = midnight.ctaContentColor
                                    ),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("inline_update_now_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Download,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    FitSingleLineText(
                                        text = "อัปเดตเลย",
                                        style = MaterialTheme.typography.labelLarge,
                                        minFontSize = 10.5.sp,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                }
                                OutlinedButton(
                                    onClick = { openDownloadUrl(release.releasePageUrl) },
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) {
                                    FitSingleLineText(
                                        text = "ดูหน้า Release",
                                        style = MaterialTheme.typography.labelLarge,
                                        minFontSize = 10.sp
                                    )
                                }
                            }
                        }
                    }
                }

                is UpdateCheckUiState.UpToDate -> {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = adaptiveColors.successContainer,
                        border = BorderStroke(1.dp, adaptiveColors.success.copy(alpha = 0.5f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = adaptiveColors.success,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "คุณใช้เวอร์ชันล่าสุดอยู่แล้ว (${updateState.release.displayVersionLabel})",
                                style = MaterialTheme.typography.bodyMedium,
                                color = adaptiveColors.onSuccessContainer,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                is UpdateCheckUiState.Error -> {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.errorContainer
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ErrorOutline,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = updateState.messageTh,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                    }
                }

                UpdateCheckUiState.Idle, UpdateCheckUiState.Checking -> Unit
            }
        }
    }

    if (updateState is UpdateCheckUiState.UpdateAvailable && updateState.showPromptDialog) {
        val release = updateState.release
        AlertDialog(
            onDismissRequest = onDismissUpdateDialog,
            icon = {
                Icon(
                    imageVector = Icons.Rounded.SystemUpdate,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            },
            title = {
                Text("พบเวอร์ชันล่าสุดแล้ว")
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "${release.title} (${release.displayVersionLabel})",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    if (release.notes.isNotBlank()) {
                        Text(
                            text = release.notes.take(180),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = "ต้องการเปิดลิงก์ดาวน์โหลดไฟล์ APK เพื่ออัปเดตเลยไหม?",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "หากระบบแจ้ง \"แพ็กเกจขัดแย้งกับแพ็กเกจที่มีอยู่\" แสดงว่าแอปเดิมในเครื่องคนละลายเซ็นกัน ให้ถอนการติดตั้งแอปเดิมก่อนแล้วติดตั้งไฟล์ใหม่",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDismissUpdateDialog()
                        openDownloadUrl(release.preferredOpenUrl)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = midnight.ctaGradientEnd,
                        contentColor = midnight.ctaContentColor
                    ),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("update_confirm_button")
                ) {
                    Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("อัปเดตเลย")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = onDismissUpdateDialog,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("update_dismiss_button")
                ) {
                    Text("ไว้ทีหลัง")
                }
            }
        )
    }
}

package com.example.data.history

import android.graphics.Bitmap
import com.example.model.ColorAnalysisResult
import com.example.model.ColorVisionProfile
import java.io.File
import java.io.FileOutputStream
import kotlin.math.min
import kotlin.math.roundToInt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class ScanHistoryRepository(
    private val dao: ScanHistoryDao,
    private val thumbnailDir: File? = null
) {
    val historyFlow: Flow<List<ScanHistoryEntity>> = dao.getAllHistory()

    suspend fun saveScanResult(
        result: ColorAnalysisResult,
        visionProfile: ColorVisionProfile,
        timestampMillis: Long = System.currentTimeMillis(),
        sourceBitmap: Bitmap? = null,
        normX: Float = 0.5f,
        normY: Float = 0.5f
    ): Long {
        val savedThumbPath = if (sourceBitmap != null && thumbnailDir != null) {
            withContext(Dispatchers.IO) {
                writeTargetThumbnail(sourceBitmap, normX, normY, timestampMillis, thumbnailDir)
            }
        } else {
            null
        }
        val entity = ScanHistoryEntity.fromResult(
            result = result,
            visionProfile = visionProfile,
            timestampMillis = timestampMillis,
            thumbnailPath = savedThumbPath,
            isFavorite = false
        )
        return dao.insertHistory(entity)
    }

    suspend fun insertEntity(entry: ScanHistoryEntity): Long = dao.insertHistory(entry)

    suspend fun setFavorite(id: Long, isFavorite: Boolean) = dao.setFavorite(id, isFavorite)

    suspend fun deleteEntry(id: Long) {
        val existing = dao.getById(id)
        dao.deleteById(id)
        existing?.thumbnailPath?.let { path ->
            withContext(Dispatchers.IO) {
                runCatching { File(path).delete() }
            }
        }
    }

    suspend fun clearHistory() {
        dao.clearAll()
        thumbnailDir?.let { dir ->
            withContext(Dispatchers.IO) {
                runCatching {
                    dir.listFiles()?.forEach { file ->
                        if (file.isFile) file.delete()
                    }
                }
            }
        }
    }

    private fun writeTargetThumbnail(
        source: Bitmap,
        normX: Float,
        normY: Float,
        timestampMillis: Long,
        dir: File
    ): String? {
        return runCatching {
            if (!dir.exists()) dir.mkdirs()
            val w = source.width.coerceAtLeast(1)
            val h = source.height.coerceAtLeast(1)
            val cropSide = (min(w, h) * 0.45f).roundToInt().coerceIn(24, min(w, h))
            val centerX = (normX.coerceIn(0f, 1f) * (w - 1)).roundToInt()
            val centerY = (normY.coerceIn(0f, 1f) * (h - 1)).roundToInt()
            val left = (centerX - cropSide / 2).coerceIn(0, (w - cropSide).coerceAtLeast(0))
            val top = (centerY - cropSide / 2).coerceIn(0, (h - cropSide).coerceAtLeast(0))

            val cropped = Bitmap.createBitmap(source, left, top, cropSide, cropSide)
            val scaled = if (cropSide != 160) {
                Bitmap.createScaledBitmap(cropped, 160, 160, true)
            } else {
                cropped
            }
            val file = File(dir, "thumb_${timestampMillis}_${System.nanoTime()}.jpg")
            FileOutputStream(file).use { out ->
                scaled.compress(Bitmap.CompressFormat.JPEG, 82, out)
            }
            if (scaled !== cropped) cropped.recycle()
            if (scaled !== source) scaled.recycle()
            file.absolutePath
        }.getOrNull()
    }
}

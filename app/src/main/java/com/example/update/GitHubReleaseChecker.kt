package com.example.update

import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

data class GitHubReleaseInfo(
    val tagName: String,
    val title: String,
    val notes: String,
    val releasePageUrl: String,
    val apkDownloadUrl: String?,
    val commitSha: String?,
    val publishedAt: String
) {
    val preferredOpenUrl: String
        get() = apkDownloadUrl ?: releasePageUrl

    val displayVersionLabel: String
        get() {
            val shortSha = commitSha?.take(7)
            return when {
                tagName.equals("latest", ignoreCase = true) && !shortSha.isNullOrBlank() ->
                    "ล่าสุด ($shortSha)"
                !shortSha.isNullOrBlank() -> "$tagName ($shortSha)"
                else -> tagName.ifBlank { "latest" }
            }
        }
}

sealed interface ReleaseCheckOutcome {
    data class UpToDate(val release: GitHubReleaseInfo) : ReleaseCheckOutcome
    data class UpdateAvailable(val release: GitHubReleaseInfo) : ReleaseCheckOutcome
    data class Error(val messageTh: String) : ReleaseCheckOutcome
}

interface ReleaseLookupService {
    suspend fun checkLatestRelease(
        repoInput: String,
        currentVersionName: String,
        currentCommitSha: String
    ): ReleaseCheckOutcome
}

class GitHubReleaseChecker : ReleaseLookupService {

    override suspend fun checkLatestRelease(
        repoInput: String,
        currentVersionName: String,
        currentCommitSha: String
    ): ReleaseCheckOutcome = withContext(Dispatchers.IO) {
        val slug = normalizeRepoSlug(repoInput)
            ?: return@withContext ReleaseCheckOutcome.Error(
                "กรุณาระบุชื่อ GitHub Repository ในรูปแบบ owner/repo (เช่น username/colorsense-ai)"
            )

        try {
            val latestResponse = fetchJson("https://api.github.com/repos/$slug/releases/latest")
            val releaseJson = when {
                latestResponse.code in 200..299 -> JSONObject(latestResponse.body)
                latestResponse.code == 404 -> {
                    val listResponse = fetchJson("https://api.github.com/repos/$slug/releases?per_page=1")
                    if (listResponse.code in 200..299) {
                        val array = JSONArray(listResponse.body)
                        if (array.length() == 0) {
                            return@withContext ReleaseCheckOutcome.Error(
                                "ยังไม่พบ Release ใน $slug กรุณารอให้ GitHub Actions บิลด์ไฟล์ APK เสร็จก่อน"
                            )
                        }
                        array.getJSONObject(0)
                    } else if (listResponse.code == 404) {
                        return@withContext ReleaseCheckOutcome.Error(
                            "ไม่พบ Repository \"$slug\" หรือเป็น Private Repo"
                        )
                    } else {
                        return@withContext mapHttpError(listResponse.code, slug)
                    }
                }
                else -> return@withContext mapHttpError(latestResponse.code, slug)
            }

            val releaseInfo = parseReleaseJson(releaseJson)
            if (isReleaseNewer(releaseInfo, currentVersionName, currentCommitSha)) {
                ReleaseCheckOutcome.UpdateAvailable(releaseInfo)
            } else {
                ReleaseCheckOutcome.UpToDate(releaseInfo)
            }
        } catch (e: IOException) {
            ReleaseCheckOutcome.Error(
                "ไม่สามารถเชื่อมต่อ GitHub ได้ กรุณาตรวจสอบการเชื่อมต่ออินเทอร์เน็ตแล้วลองใหม่"
            )
        } catch (e: Exception) {
            ReleaseCheckOutcome.Error(
                "ไม่สามารถอ่านข้อมูลเวอร์ชันจาก GitHub ได้ (${e.localizedMessage ?: "ไม่ทราบสาเหตุ"})"
            )
        }
    }

    private fun mapHttpError(code: Int, slug: String): ReleaseCheckOutcome.Error {
        return when (code) {
            403, 429 -> ReleaseCheckOutcome.Error(
                "GitHub API ถูกจำกัดคำขอชั่วคราว กรุณารอสักครู่แล้วลองใหม่อีกครั้ง"
            )
            404 -> ReleaseCheckOutcome.Error(
                "ไม่พบ Release สำหรับ $slug กรุณาตรวจสอบชื่อ Repo"
            )
            else -> ReleaseCheckOutcome.Error(
                "ตรวจสอบอัปเดตไม่สำเร็จ (HTTP $code)"
            )
        }
    }

    private data class HttpResponse(val code: Int, val body: String)

    private fun fetchJson(urlString: String): HttpResponse {
        val conn = (URL(urlString).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 8_000
            readTimeout = 8_000
            setRequestProperty("Accept", "application/vnd.github+json")
            setRequestProperty("User-Agent", "ColorSense-AI-Android")
        }
        return try {
            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val body = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
            HttpResponse(code = code, body = body)
        } finally {
            conn.disconnect()
        }
    }

    companion object {
        private val COMMIT_IN_BODY_REGEX = Regex("""\b([0-9a-fA-F]{7,40})\b""")
        private val HEX_SHA_REGEX = Regex("""^[0-9a-fA-F]{7,40}$""")
        private val SEMVER_REGEX = Regex("""^v?(\d+(?:\.\d+)*)$""", RegexOption.IGNORE_CASE)

        fun normalizeRepoSlug(raw: String): String? {
            val trimmed = raw.trim()
            if (trimmed.isBlank()) return null

            val withoutPrefix = trimmed
                .removePrefix("https://github.com/")
                .removePrefix("http://github.com/")
                .removePrefix("github.com/")
                .trim('/')

            val parts = withoutPrefix.split('/').filter { it.isNotBlank() }
            if (parts.size < 2) return null

            val owner = parts[0].trim()
            val repo = parts[1].removeSuffix(".git").trim()
            if (owner.isBlank() || repo.isBlank()) return null
            if (!owner.matches(Regex("""[A-Za-z0-9_.-]+"""))) return null
            if (!repo.matches(Regex("""[A-Za-z0-9_.-]+"""))) return null
            return "$owner/$repo"
        }

        internal fun parseReleaseJson(json: JSONObject): GitHubReleaseInfo {
            val tagName = json.optString("tag_name", "").trim()
            val title = json.optString("name", "").trim().ifBlank { tagName.ifBlank { "Latest Release" } }
            val body = json.optString("body", "").trim()
            val htmlUrl = json.optString("html_url", "").trim()
            val publishedAt = json.optString("published_at", "").trim()
            val targetCommitish = json.optString("target_commitish", "").trim()

            var apkUrl: String? = null
            val assets = json.optJSONArray("assets")
            if (assets != null) {
                for (i in 0 until assets.length()) {
                    val asset = assets.optJSONObject(i) ?: continue
                    val name = asset.optString("name", "")
                    val downloadUrl = asset.optString("browser_download_url", "").trim()
                    if (name.endsWith(".apk", ignoreCase = true) && downloadUrl.isNotBlank()) {
                        apkUrl = downloadUrl
                        break
                    }
                }
            }

            val commitFromTarget = targetCommitish.takeIf { HEX_SHA_REGEX.matches(it) }
            val commitFromBody = COMMIT_IN_BODY_REGEX.find(body)?.groupValues?.getOrNull(1)
            val resolvedCommit = commitFromBody ?: commitFromTarget

            return GitHubReleaseInfo(
                tagName = tagName,
                title = title,
                notes = body,
                releasePageUrl = htmlUrl,
                apkDownloadUrl = apkUrl,
                commitSha = resolvedCommit,
                publishedAt = publishedAt
            )
        }

        internal fun isReleaseNewer(
            release: GitHubReleaseInfo,
            currentVersionName: String,
            currentCommitSha: String
        ): Boolean {
            val semverCmp = compareSemanticVersions(release.tagName, currentVersionName)
            if (semverCmp != null) {
                if (semverCmp > 0) return true
                if (semverCmp < 0) return false
            }

            val remoteCommit = release.commitSha?.trim().orEmpty()
            val localCommit = currentCommitSha.trim()
            if (remoteCommit.isNotBlank()) {
                if (localCommit.isBlank()) return true
                val sameCommit = remoteCommit.startsWith(localCommit, ignoreCase = true) ||
                    localCommit.startsWith(remoteCommit, ignoreCase = true)
                return !sameCommit
            }

            return localCommit.isBlank()
        }

        internal fun compareSemanticVersions(remoteTag: String, currentVersion: String): Int? {
            val remoteMatch = SEMVER_REGEX.matchEntire(remoteTag.trim()) ?: return null
            val localMatch = SEMVER_REGEX.matchEntire(currentVersion.trim()) ?: return null
            val rParts = remoteMatch.groupValues[1].split('.').map { it.toIntOrNull() ?: 0 }
            val lParts = localMatch.groupValues[1].split('.').map { it.toIntOrNull() ?: 0 }
            val maxLen = maxOf(rParts.size, lParts.size)
            for (i in 0 until maxLen) {
                val r = rParts.getOrElse(i) { 0 }
                val l = lParts.getOrElse(i) { 0 }
                if (r != l) return r.compareTo(l)
            }
            return 0
        }
    }
}

package com.example.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

class SplitApkException : Exception(
    "این نسخه به‌صورت چندتکه (Split APK) نصب شده و فایل APK تکی کامل ندارد."
)

object ApkExporter {

    private const val APK_MIME_TYPE = "application/vnd.android.package-archive"
    private const val SHARED_DIR_NAME = "shared_apk"

    fun isSplitInstall(context: Context): Boolean {
        val splits = context.applicationInfo.splitSourceDirs
        return !splits.isNullOrEmpty()
    }

    fun defaultFileName(): String {
        val safeVersion = BuildConfig.VERSION_NAME.replace(Regex("[^0-9A-Za-z._-]"), "_")
        return "Yadavari-$safeVersion.apk"
    }

    suspend fun copyInstalledApkToUri(context: Context, destinationUri: Uri): Long =
        withContext(Dispatchers.IO) {
            if (isSplitInstall(context)) throw SplitApkException()
            val sourceApk = resolveInstalledApk(context)
            val outputStream = context.contentResolver.openOutputStream(destinationUri)
                ?: error("Unable to open destination stream")
            outputStream.use { out ->
                sourceApk.inputStream().use { input ->
                    input.copyTo(out)
                }
            }
        }

    suspend fun createShareApkIntent(
        context: Context,
        fileName: String = defaultFileName()
    ): Intent = withContext(Dispatchers.IO) {
        if (isSplitInstall(context)) throw SplitApkException()
        val sourceApk = resolveInstalledApk(context)
        val shareDir = File(context.cacheDir, SHARED_DIR_NAME).apply {
            if (exists()) {
                listFiles()?.forEach { it.delete() }
            } else {
                mkdirs()
            }
        }
        val exportedFile = File(shareDir, fileName)
        sourceApk.inputStream().use { input ->
            exportedFile.outputStream().use { output ->
                input.copyTo(output)
            }
        }
        val contentUri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            exportedFile
        )
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = APK_MIME_TYPE
            putExtra(Intent.EXTRA_STREAM, contentUri)
            putExtra(Intent.EXTRA_SUBJECT, "نرم‌افزار یادآوری (نسخه ${BuildConfig.VERSION_NAME})")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        Intent.createChooser(sendIntent, "ارسال فایل APK یادآوری")
    }

    private fun resolveInstalledApk(context: Context): File {
        val sourcePath = context.applicationInfo.sourceDir
        val apkFile = File(sourcePath)
        require(apkFile.exists() && apkFile.canRead() && apkFile.length() > 0L) {
            "Installed APK is not accessible"
        }
        return apkFile
    }
}

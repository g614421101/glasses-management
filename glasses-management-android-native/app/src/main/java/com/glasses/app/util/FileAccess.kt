package com.glasses.app.util

import android.content.ContentResolver
import android.net.Uri
import android.provider.OpenableColumns
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalContext
import com.glasses.app.data.repository.DownloadPayload

/** 从系统文件选择器返回的 Uri 读取文本/二进制内容。 */
fun ContentResolver.readBytes(uri: Uri): ByteArray? {
    return runCatching { openInputStream(uri)?.use { it.readBytes() } }.getOrNull()
}

/** 读取文件名（不含路径），失败时回退到默认名。 */
fun ContentResolver.queryDisplayName(uri: Uri, fallback: String = "data.json"): String {
    return runCatching {
        query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) cursor.getString(0) else null
        }
    }.getOrNull()?.takeIf { it.isNotBlank() } ?: fallback
}

/**
 * 通过 SAF 保存导出文件（如 JSON 备份，无需存储权限）。
 */
class DownloadSaver internal constructor(
    val launch: (payload: DownloadPayload) -> Unit
)

@Composable
fun rememberDownloadSaver(
    onMessage: (String) -> Unit = {}
): DownloadSaver {
    val context = LocalContext.current
    var pendingPayload by remember { mutableStateOf<DownloadPayload?>(null) }

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("*/*")
    ) { uri ->
        val payload = pendingPayload
        pendingPayload = null
        if (uri == null || payload == null) return@rememberLauncherForActivityResult
        val written = runCatching {
            context.contentResolver.openOutputStream(uri)?.use { it.write(payload.bytes) }
                ?: throw IllegalStateException("无法写入文件")
        }
        written.onSuccess {
            onMessage("已保存 ${payload.fileName}")
        }.onFailure {
            onMessage("保存失败：${it.message ?: "未知错误"}")
        }
    }

    return remember {
        DownloadSaver { payload ->
            pendingPayload = payload
            launcher.launch(sanitizeFileName(payload.fileName))
        }
    }
}

/** 去掉文件系统不允许的字符，避免 SAF 创建文档失败。 */
internal fun sanitizeFileName(name: String): String {
    return name.replace(Regex("[\\\\/:*?\"<>|\\r\\n]"), "_").trim().ifBlank { "export.bin" }
}

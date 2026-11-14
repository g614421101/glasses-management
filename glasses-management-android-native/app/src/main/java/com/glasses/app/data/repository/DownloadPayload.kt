package com.glasses.app.data.repository

import okhttp3.ResponseBody
import retrofit2.Response
import java.net.URLDecoder

/**
 * 打印 / 导出接口返回的二进制内容。
 *
 * 后端通过 `Content-Disposition` 带出文件名（中文名经过 URL 编码），
 * 这里统一解析，便于客户端以正确的文件名保存或分享。
 */
data class DownloadPayload(
    val fileName: String,
    val mimeType: String,
    val bytes: ByteArray
) {
    // data class 含 ByteArray，重写 equals/hashCode 避免按引用比较
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is DownloadPayload) return false
        return fileName == other.fileName && mimeType == other.mimeType && bytes.contentEquals(other.bytes)
    }

    override fun hashCode(): Int {
        var result = fileName.hashCode()
        result = 31 * result + mimeType.hashCode()
        result = 31 * result + bytes.contentHashCode()
        return result
    }
}

/** 把 Retrofit 的二进制响应转换为 [DownloadPayload]，非 2xx 或空响应体时抛出异常。 */
fun Response<ResponseBody>.toDownloadPayload(defaultFileName: String, defaultMime: String): DownloadPayload {
    if (!isSuccessful) {
        throw IllegalStateException(if (code() == 404) "文件不存在或记录已被删除" else "文件获取失败（HTTP ${code()}）")
    }
    val body = body() ?: throw IllegalStateException("服务器未返回文件内容")
    val mime = headers()["Content-Type"]?.substringBefore(';')?.trim()
        ?.takeIf { it.isNotBlank() } ?: defaultMime
    val fileName = headers()["Content-Disposition"]?.let(::parseContentDispositionFileName) ?: defaultFileName
    return DownloadPayload(fileName = fileName, mimeType = mime, bytes = body.bytes())
}

/**
 * 解析 `Content-Disposition` 中的文件名，兼容：
 * - `attachment; filename=xxx.xlsx`
 * - `attachment; filename="xxx.xlsx"`
 * - `attachment; filename*=UTF-8''%E4%B8%AD%E6%96%87.xlsx`
 */
internal fun parseContentDispositionFileName(disposition: String): String? {
    val starIndex = disposition.indexOf("filename*=", ignoreCase = true)
    if (starIndex >= 0) {
        val raw = disposition.substring(starIndex + "filename*=".length).substringBefore(';').trim()
        val encoded = raw.substringAfter("''", raw)
        return decodeFileName(encoded)
    }
    val index = disposition.indexOf("filename=", ignoreCase = true)
    if (index < 0) return null
    val raw = disposition.substring(index + "filename=".length)
        .substringBefore(';')
        .trim()
        .trim('"')
    return decodeFileName(raw)
}

private fun decodeFileName(raw: String): String? {
    if (raw.isBlank()) return null
    return try {
        URLDecoder.decode(raw, "UTF-8").ifBlank { null }
    } catch (e: Exception) {
        raw.ifBlank { null }
    }
}

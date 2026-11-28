package com.glasses.app.data.model

/**
 * 对应后端 ImportResultDTO（/api/data/import）。
 */
data class ImportResult(
    val sysUserInserted: Int = 0,
    val sysUserSkipped: Int = 0,
    val customerInserted: Int = 0,
    val customerSkipped: Int = 0,
    val optometryInserted: Int = 0,
    val optometrySkipped: Int = 0,
    val salesInserted: Int = 0,
    val salesSkipped: Int = 0,
    val mode: String? = null
)

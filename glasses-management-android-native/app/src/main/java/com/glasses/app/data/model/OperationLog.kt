package com.glasses.app.data.model

/**
 * 操作日志（后端 operation_log 表，物理保留、不参与软删除）。
 * admin 可见全部，其他角色仅可见自己的记录（由后端 OperationLogService 做数据隔离）。
 */
data class OperationLog(
    val id: Long? = null,
    val operatorId: Long? = null,
    val operatorName: String? = null,
    val module: String? = null,
    /** ADD / UPDATE / DELETE / OTHER */
    val action: String? = null,
    val method: String? = null,
    val uri: String? = null,
    val description: String? = null,
    val params: String? = null,
    val status: Int? = null,
    val message: String? = null,
    val costMs: Long? = null,
    val ip: String? = null,
    val createTime: String? = null
)

data class OperationLogPage(
    val records: List<OperationLog> = emptyList(),
    val total: Long = 0,
    val size: Int = 10,
    val current: Int = 1,
    val pages: Int = 1
)

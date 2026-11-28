package com.glasses.app.data.api

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import retrofit2.Response

/**
 * 全局会话事件（例如 HTTP 401 登录失效 / 被管理员踢下线），
 * 由 [AuthInterceptor] 发射，[com.glasses.app.MainActivity] 订阅并自动回到登录页。
 */
object SessionEventBus {
    private val _unauthorizedEvents = MutableSharedFlow<String>(extraBufferCapacity = 1)
    val unauthorizedEvents: SharedFlow<String> = _unauthorizedEvents.asSharedFlow()

    fun notifyUnauthorized(message: String = "登录已失效，请重新登录") {
        _unauthorizedEvents.tryEmit(message)
    }
}

private val errorGson = Gson()

/**
 * 统一提取后端 Result.msg：
 * - HTTP 2xx 但业务 code != 200 时从 body() 读取；
 * - HTTP 401/403/500 等非 2xx 时从 errorBody() 解析 JSON 的 msg 字段，避免丢失后端提示。
 */
fun <T> Response<ApiResult<T>>.extractErrorMessage(fallback: String): String {
    body()?.msg?.takeIf { it.isNotBlank() }?.let { return it }
    val rawError = runCatching { errorBody()?.string() }.getOrNull()
    if (!rawError.isNullOrBlank()) {
        runCatching {
            val type = object : TypeToken<ApiResult<Any>>() {}.type
            val parsed: ApiResult<Any>? = errorGson.fromJson(rawError, type)
            parsed?.msg?.takeIf { it.isNotBlank() }?.let { return it }
        }
    }
    return when (code()) {
        401 -> "登录已失效，请重新登录"
        403 -> "无权限执行此操作"
        else -> fallback
    }
}

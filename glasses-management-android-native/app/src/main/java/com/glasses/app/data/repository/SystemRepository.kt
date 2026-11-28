package com.glasses.app.data.repository

import com.glasses.app.data.api.ApiService
import com.glasses.app.data.api.extractErrorMessage
import com.glasses.app.data.model.ImportResult
import com.glasses.app.data.model.OperationLogPage
import com.glasses.app.data.model.RecycleBinData
import com.glasses.app.data.model.SysUser
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SystemRepository @Inject constructor(
    private val apiService: ApiService
) {
    // User management
    suspend fun getUsers(includeDeleted: Boolean = false): Result<List<SysUser>> {
        return try {
            val response = apiService.getSysUserList(includeDeleted)
            if (response.isSuccessful && response.body()?.code == 200) {
                Result.success(response.body()!!.data ?: emptyList())
            } else Result.failure(Exception(response.extractErrorMessage("获取用户列表失败")))
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun disableUser(id: Long): Result<Boolean> {
        return try {
            val response = apiService.disableUser(id)
            if (response.isSuccessful && response.body()?.code == 200) Result.success(true)
            else Result.failure(Exception(response.extractErrorMessage("禁用失败")))
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun enableUser(id: Long): Result<Boolean> {
        return try {
            val response = apiService.enableUser(id)
            if (response.isSuccessful && response.body()?.code == 200) Result.success(true)
            else Result.failure(Exception(response.extractErrorMessage("启用失败")))
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun deleteUser(id: Long): Result<Boolean> {
        return try {
            val response = apiService.deleteUser(id)
            if (response.isSuccessful && response.body()?.code == 200) Result.success(true)
            else Result.failure(Exception(response.extractErrorMessage("删除失败")))
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun restoreUser(id: Long): Result<Boolean> {
        return try {
            val response = apiService.restoreUser(id)
            if (response.isSuccessful && response.body()?.code == 200) Result.success(true)
            else Result.failure(Exception(response.extractErrorMessage("恢复失败")))
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun purgeUser(id: Long): Result<Boolean> {
        return try {
            val response = apiService.purgeUser(id)
            if (response.isSuccessful && response.body()?.code == 200) Result.success(true)
            else Result.failure(Exception(response.extractErrorMessage("彻底删除失败")))
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun resetPassword(id: Long): Result<String> {
        return try {
            val response = apiService.resetPassword(id)
            if (response.isSuccessful && response.body()?.code == 200) {
                Result.success(response.body()!!.data ?: "密码已重置")
            } else Result.failure(Exception(response.extractErrorMessage("重置密码失败")))
        } catch (e: Exception) { Result.failure(e) }
    }

    // Recycle bin
    suspend fun getRecycleBin(type: String = "all"): Result<RecycleBinData> {
        return try {
            val response = apiService.getRecycleBin(type)
            if (response.isSuccessful && response.body()?.code == 200) {
                Result.success(response.body()!!.data ?: RecycleBinData())
            } else Result.failure(Exception(response.extractErrorMessage("获取回收站失败")))
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun restore(type: String, id: Long): Result<Boolean> {
        return try {
            val response = apiService.restoreFromRecycleBin(type, id)
            if (response.isSuccessful && response.body()?.code == 200) Result.success(true)
            else Result.failure(Exception(response.extractErrorMessage("恢复失败")))
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun purge(type: String, id: Long): Result<Boolean> {
        return try {
            val response = apiService.purgeFromRecycleBin(type, id)
            if (response.isSuccessful && response.body()?.code == 200) Result.success(true)
            else Result.failure(Exception(response.extractErrorMessage("彻底删除失败")))
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun emptyRecycleBin(): Result<Map<String, Int>> {
        return try {
            val response = apiService.emptyRecycleBin()
            if (response.isSuccessful && response.body()?.code == 200) {
                Result.success(response.body()!!.data ?: emptyMap())
            } else Result.failure(Exception(response.extractErrorMessage("清空失败")))
        } catch (e: Exception) { Result.failure(e) }
    }

    /** 清理回收站中已超过保留期的数据（后端默认 30 天）。 */
    suspend fun purgeExpired(): Result<Map<String, Int>> {
        return try {
            val response = apiService.purgeExpiredRecycleBin()
            if (response.isSuccessful && response.body()?.code == 200) {
                Result.success(response.body()?.data ?: emptyMap())
            } else Result.failure(Exception(response.extractErrorMessage("清理过期数据失败")))
        } catch (e: Exception) { Result.failure(e) }
    }

    // Operation logs
    suspend fun getOperationLogs(
        operatorName: String? = null,
        action: String? = null,
        startTime: String? = null,
        endTime: String? = null,
        page: Int = 1,
        size: Int = 10
    ): Result<OperationLogPage> {
        return try {
            val response = apiService.getOperationLogPage(operatorName, action, startTime, endTime, page, size)
            if (response.isSuccessful && response.body()?.code == 200) {
                Result.success(response.body()?.data ?: OperationLogPage())
            } else Result.failure(Exception(response.extractErrorMessage("获取操作日志失败")))
        } catch (e: Exception) { Result.failure(e) }
    }

    /** 手动清理近期操作日志（仅 admin），返回清理条数与保留天数。 */
    suspend fun cleanupOperationLogs(): Result<Map<String, Any>> {
        return try {
            val response = apiService.cleanupOperationLogs()
            if (response.isSuccessful && response.body()?.code == 200) {
                Result.success(response.body()?.data ?: emptyMap())
            } else Result.failure(Exception(response.extractErrorMessage("清理操作日志失败")))
        } catch (e: Exception) { Result.failure(e) }
    }

    // Data management
    /** 导出全部数据 JSON，返回文件名 + 字节内容，由界面层交给系统文件保存器。 */
    suspend fun exportAllData(): Result<DownloadPayload> {
        return try {
            val stamp = java.text.SimpleDateFormat("yyyyMMdd_HHmmss", java.util.Locale.US).format(java.util.Date())
            Result.success(
                apiService.exportAllData()
                    .toDownloadPayload("视光数据_$stamp.json", "application/json")
            )
        } catch (e: Exception) { Result.failure(e) }
    }

    /** 用系统文件选择器读取到的字节内容导入数据。 */
    suspend fun importData(bytes: ByteArray, fileName: String, mode: String): Result<ImportResult> {
        return try {
            val filePart = MultipartBody.Part.createFormData(
                "file",
                fileName,
                bytes.toRequestBody("application/json".toMediaTypeOrNull())
            )
            val modePart = mode.toRequestBody("text/plain".toMediaTypeOrNull())
            val response = apiService.importData(filePart, modePart)
            if (response.isSuccessful && response.body()?.code == 200) {
                Result.success(response.body()?.data ?: ImportResult(mode = mode))
            } else Result.failure(Exception(response.extractErrorMessage("导入失败")))
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun resetData(): Result<String> {
        return try {
            val response = apiService.resetData()
            if (response.isSuccessful && response.body()?.code == 200) {
                Result.success(response.body()!!.data ?: "数据已重置")
            } else Result.failure(Exception(response.extractErrorMessage("重置失败")))
        } catch (e: Exception) { Result.failure(e) }
    }

    // Profile
    suspend fun updateProfile(username: String, phone: String, realName: String): Result<Map<String, Any>> {
        return try {
            val body = mapOf("username" to username, "phone" to phone, "realName" to realName)
            val response = apiService.updateProfile(body)
            if (response.isSuccessful && response.body()?.code == 200) {
                Result.success(response.body()!!.data ?: emptyMap())
            } else Result.failure(Exception(response.extractErrorMessage("更新失败")))
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun changePassword(oldPassword: String, newPassword: String, confirmPassword: String): Result<Boolean> {
        return try {
            val body = mapOf("oldPassword" to oldPassword, "newPassword" to newPassword, "confirmPassword" to confirmPassword)
            val response = apiService.changePassword(body)
            if (response.isSuccessful && response.body()?.code == 200) Result.success(true)
            else Result.failure(Exception(response.extractErrorMessage("修改密码失败")))
        } catch (e: Exception) { Result.failure(e) }
    }
}

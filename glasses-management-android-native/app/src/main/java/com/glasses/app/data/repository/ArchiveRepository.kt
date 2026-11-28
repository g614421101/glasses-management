package com.glasses.app.data.repository

import com.glasses.app.data.api.ApiService
import com.glasses.app.data.api.extractErrorMessage
import com.glasses.app.data.model.OptometryRecord
import com.glasses.app.data.model.SalesRecord
import com.glasses.app.data.model.TimelineItem
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ArchiveRepository @Inject constructor(
    private val apiService: ApiService
) {
    suspend fun getTimeline(customerId: Long): Result<List<TimelineItem>> {
        return try {
            val response = apiService.getArchiveTimeline(customerId)
            if (response.isSuccessful && response.body()?.code == 200) {
                Result.success(response.body()!!.data ?: emptyList())
            } else {
                Result.failure(Exception(response.extractErrorMessage("获取档案失败")))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun addOptometry(record: OptometryRecord): Result<Boolean> {
        return try {
            val response = apiService.addOptometry(record)
            if (response.isSuccessful && response.body()?.code == 200) {
                Result.success(true)
            } else {
                Result.failure(Exception(response.extractErrorMessage("添加验光记录失败")))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateOptometry(record: OptometryRecord): Result<Boolean> {
        return try {
            val response = apiService.updateOptometry(record)
            if (response.isSuccessful && response.body()?.code == 200) {
                Result.success(true)
            } else {
                Result.failure(Exception(response.extractErrorMessage("更新验光记录失败")))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteOptometry(id: Long): Result<Boolean> {
        return try {
            val response = apiService.deleteOptometry(id)
            if (response.isSuccessful && response.body()?.code == 200) {
                Result.success(true)
            } else {
                Result.failure(Exception(response.extractErrorMessage("删除验光记录失败")))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun addSales(record: SalesRecord): Result<Boolean> {
        return try {
            val response = apiService.addSales(record)
            if (response.isSuccessful && response.body()?.code == 200) {
                Result.success(true)
            } else {
                Result.failure(Exception(response.extractErrorMessage("添加销售记录失败")))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateSales(record: SalesRecord): Result<Boolean> {
        return try {
            val response = apiService.updateSales(record)
            if (response.isSuccessful && response.body()?.code == 200) {
                Result.success(true)
            } else {
                Result.failure(Exception(response.extractErrorMessage("更新销售记录失败")))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteSales(id: Long): Result<Boolean> {
        return try {
            val response = apiService.deleteSales(id)
            if (response.isSuccessful && response.body()?.code == 200) {
                Result.success(true)
            } else {
                Result.failure(Exception(response.extractErrorMessage("删除销售记录失败")))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

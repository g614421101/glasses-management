package com.glasses.app.data.repository

import com.glasses.app.data.api.ApiService
import com.glasses.app.data.model.SalesStatsResponse
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class StatsRepository @Inject constructor(
    private val apiService: ApiService
) {
    suspend fun getStats(
        startDate: String? = null,
        endDate: String? = null,
        page: Int = 1,
        size: Int = 10,
        showAll: Boolean = false
    ): Result<SalesStatsResponse> {
        return try {
            val response = apiService.getSalesStats(startDate, endDate, page, size, showAll)
            if (response.isSuccessful && response.body()?.code == 200) {
                Result.success(response.body()!!.data!!)
            } else {
                Result.failure(Exception(response.body()?.msg ?: "获取统计数据失败"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /** 导出营业额流水 Excel（与统计页筛选条件保持一致）。 */
    suspend fun exportRevenue(
        startDate: String? = null,
        endDate: String? = null,
        showAll: Boolean = false
    ): Result<DownloadPayload> {
        return try {
            val suffix = if (showAll) "全部" else "${startDate}_至_${endDate}"
            Result.success(
                apiService.exportRevenueExcel(startDate, endDate, showAll)
                    .toDownloadPayload("营业额流水_$suffix.xlsx", ArchiveRepository.EXCEL_MIME)
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

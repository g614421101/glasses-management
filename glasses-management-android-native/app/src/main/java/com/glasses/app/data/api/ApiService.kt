package com.glasses.app.data.api

import com.glasses.app.data.model.Customer
import com.glasses.app.data.model.CustomerPageResponse
import com.glasses.app.data.model.LoginRequest
import com.glasses.app.data.model.OperationLogPage
import com.glasses.app.data.model.OptometryRecord
import com.glasses.app.data.model.RegisterRequest
import com.glasses.app.data.model.SalesRecord
import com.glasses.app.data.model.RecycleBinData
import com.glasses.app.data.model.SalesStatsResponse
import com.glasses.app.data.model.SysUser
import com.glasses.app.data.model.TimelineItem
import com.glasses.app.data.model.User
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {

    @POST("/api/auth/login")
    suspend fun login(@Body request: LoginRequest): Response<ApiResult<Map<String, Any>>>

    @POST("/api/auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<ApiResult<String>>

    @GET("/api/auth/info")
    suspend fun getUserInfo(): Response<ApiResult<User>>

    @GET("/api/system/lan-info")
    suspend fun getLanInfo(): Response<ApiResult<Map<String, Any>>>

    /** 首次初始化状态（免认证）：未初始化时登录页提示先创建管理员。 */
    @GET("/api/system/setup-status")
    suspend fun getSetupStatus(): Response<ApiResult<Map<String, Any>>>

    /** 首次初始化：创建管理员（免认证，仅未初始化时可用，需要邀请码）。 */
    @POST("/api/system/setup")
    suspend fun setupSystem(@Body body: Map<String, String>): Response<ApiResult<String>>

    @GET("/api/customer/page")
    suspend fun getCustomerPage(
        @Query("keyword") keyword: String? = null,
        @Query("current") current: Int = 1,
        @Query("size") size: Int = 10
    ): Response<ApiResult<CustomerPageResponse>>

    @POST("/api/customer/add")
    suspend fun addCustomer(@Body customer: Customer): Response<ApiResult<Any>>

    @PUT("/api/customer/update")
    suspend fun updateCustomer(@Body customer: Customer): Response<ApiResult<Boolean>>

    @DELETE("/api/customer/{id}")
    suspend fun deleteCustomer(@Path("id") id: Long): Response<ApiResult<Boolean>>

    @GET("/api/customer/{id}")
    suspend fun getCustomer(@Path("id") id: Long): Response<ApiResult<Customer>>

    /** 批量软删除顾客（级联删除其验光/配镜记录），返回实际删除条数。 */
    @POST("/api/customer/batch-delete")
    suspend fun batchDeleteCustomers(@Body ids: List<Long>): Response<ApiResult<Int>>

    // Archive
    @GET("/api/archive/{customerId}")
    suspend fun getArchiveTimeline(@Path("customerId") customerId: Long): Response<ApiResult<List<TimelineItem>>>

    // Optometry
    @POST("/api/optometry/add")
    suspend fun addOptometry(@Body record: OptometryRecord): Response<ApiResult<Boolean>>

    @PUT("/api/optometry/update")
    suspend fun updateOptometry(@Body record: OptometryRecord): Response<ApiResult<Boolean>>

    @DELETE("/api/optometry/{id}")
    suspend fun deleteOptometry(@Path("id") id: Long): Response<ApiResult<Boolean>>

    // Sales
    @POST("/api/sales/add")
    suspend fun addSales(@Body record: SalesRecord): Response<ApiResult<Boolean>>

    @PUT("/api/sales/update")
    suspend fun updateSales(@Body record: SalesRecord): Response<ApiResult<Boolean>>

    @DELETE("/api/sales/{id}")
    suspend fun deleteSales(@Path("id") id: Long): Response<ApiResult<Boolean>>

    // Stats
    @GET("/api/sales/stats")
    suspend fun getSalesStats(
        @Query("startDate") startDate: String? = null,
        @Query("endDate") endDate: String? = null,
        @Query("current") current: Int = 1,
        @Query("size") size: Int = 10,
        @Query("showAll") showAll: Boolean = false
    ): Response<ApiResult<SalesStatsResponse>>

    // Print
    @GET("/api/print/prescription/{recordId}")
    suspend fun getPrescriptionPdf(@Path("recordId") recordId: Long): Response<ResponseBody>

    @GET("/api/print/export/customer/{customerId}")
    suspend fun exportCustomerExcel(@Path("customerId") customerId: Long): Response<ResponseBody>

    @GET("/api/print/export/revenue")
    suspend fun exportRevenueExcel(
        @Query("startDate") startDate: String? = null,
        @Query("endDate") endDate: String? = null,
        @Query("showAll") showAll: Boolean = false
    ): Response<ResponseBody>

    // User management
    @GET("/api/sys-user/list")
    suspend fun getSysUserList(@Query("includeDeleted") includeDeleted: Boolean = false): Response<ApiResult<List<SysUser>>>

    @POST("/api/sys-user/disable/{id}")
    suspend fun disableUser(@Path("id") id: Long): Response<ApiResult<Boolean>>

    @POST("/api/sys-user/enable/{id}")
    suspend fun enableUser(@Path("id") id: Long): Response<ApiResult<Boolean>>

    @DELETE("/api/sys-user/{id}")
    suspend fun deleteUser(@Path("id") id: Long): Response<ApiResult<Boolean>>

    @POST("/api/sys-user/restore/{id}")
    suspend fun restoreUser(@Path("id") id: Long): Response<ApiResult<Boolean>>

    @DELETE("/api/sys-user/purge/{id}")
    suspend fun purgeUser(@Path("id") id: Long): Response<ApiResult<Boolean>>

    @POST("/api/sys-user/reset-password/{id}")
    suspend fun resetPassword(@Path("id") id: Long): Response<ApiResult<String>>

    // Recycle bin
    @GET("/api/recycle-bin")
    suspend fun getRecycleBin(@Query("type") type: String = "all"): Response<ApiResult<RecycleBinData>>

    @POST("/api/recycle-bin/restore/{type}/{id}")
    suspend fun restoreFromRecycleBin(@Path("type") type: String, @Path("id") id: Long): Response<ApiResult<Boolean>>

    @DELETE("/api/recycle-bin/purge/{type}/{id}")
    suspend fun purgeFromRecycleBin(@Path("type") type: String, @Path("id") id: Long): Response<ApiResult<Boolean>>

    @DELETE("/api/recycle-bin/purge-expired")
    suspend fun purgeExpiredRecycleBin(): Response<ApiResult<Map<String, Int>>>

    @DELETE("/api/recycle-bin/empty")
    suspend fun emptyRecycleBin(): Response<ApiResult<Map<String, Int>>>

    // Operation logs
    @GET("/api/operation-log/page")
    suspend fun getOperationLogPage(
        @Query("operatorName") operatorName: String? = null,
        @Query("action") action: String? = null,
        @Query("startTime") startTime: String? = null,
        @Query("endTime") endTime: String? = null,
        @Query("current") current: Int = 1,
        @Query("size") size: Int = 10
    ): Response<ApiResult<OperationLogPage>>

    @POST("/api/operation-log/cleanup")
    suspend fun cleanupOperationLogs(): Response<ApiResult<Map<String, Any>>>

    // Data management
    @GET("/api/data/export")
    suspend fun exportAllData(): Response<ResponseBody>

    @Multipart
    @POST("/api/data/import")
    suspend fun importData(@Part file: okhttp3.MultipartBody.Part, @Part("mode") mode: okhttp3.RequestBody): Response<ApiResult<Map<String, Any>>>

    @POST("/api/data/reset")
    suspend fun resetData(): Response<ApiResult<String>>

    // Profile
    @PUT("/api/auth/profile")
    suspend fun updateProfile(@Body body: Map<String, String>): Response<ApiResult<Map<String, Any>>>

    @POST("/api/auth/change-password")
    suspend fun changePassword(@Body body: Map<String, String>): Response<ApiResult<Boolean>>
}

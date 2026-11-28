package com.glasses.app.data.repository

import com.glasses.app.data.api.ApiService
import com.glasses.app.data.api.extractErrorMessage
import com.glasses.app.data.model.Customer
import com.glasses.app.data.model.CustomerPageResponse
import com.google.gson.Gson
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 新增顾客时手机号已存在（后端返回 code=409 且 data 为已存在顾客）。
 */
class CustomerPhoneConflictException(
    override val message: String,
    val existingCustomer: Customer
) : Exception(message)

@Singleton
class CustomerRepository @Inject constructor(
    private val apiService: ApiService
) {
    private val gson = Gson()

    suspend fun getCustomers(keyword: String? = null, page: Int = 1, size: Int = 10): Result<CustomerPageResponse> {
        return try {
            val response = apiService.getCustomerPage(keyword, page, size)
            if (response.isSuccessful && response.body()?.code == 200) {
                Result.success(response.body()!!.data!!)
            } else {
                Result.failure(Exception(response.extractErrorMessage("获取顾客列表失败")))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun addCustomer(customer: Customer): Result<Any> {
        return try {
            val response = apiService.addCustomer(customer)
            val body = response.body()
            if (response.isSuccessful && body?.code == 200) {
                Result.success(body.data ?: "添加成功")
            } else if (response.isSuccessful && body?.code == 409 && body.data != null) {
                val existing = runCatching {
                    gson.fromJson(gson.toJsonTree(body.data), Customer::class.java)
                }.getOrNull()
                if (existing != null) {
                    Result.failure(CustomerPhoneConflictException(body.msg.ifBlank { "该手机号已存在" }, existing))
                } else {
                    Result.failure(Exception(response.extractErrorMessage("该手机号已存在")))
                }
            } else {
                Result.failure(Exception(response.extractErrorMessage("添加顾客失败")))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateCustomer(customer: Customer): Result<Boolean> {
        return try {
            val response = apiService.updateCustomer(customer)
            if (response.isSuccessful && response.body()?.code == 200) {
                Result.success(true)
            } else {
                Result.failure(Exception(response.extractErrorMessage("更新顾客失败")))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteCustomer(id: Long): Result<Boolean> {
        return try {
            val response = apiService.deleteCustomer(id)
            if (response.isSuccessful && response.body()?.code == 200) {
                Result.success(true)
            } else {
                Result.failure(Exception(response.extractErrorMessage("删除顾客失败")))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /** 批量软删除顾客（级联删除其验光/配镜记录），返回后端实际删除条数。 */
    suspend fun batchDeleteCustomers(ids: List<Long>): Result<Int> {
        return try {
            val response = apiService.batchDeleteCustomers(ids)
            if (response.isSuccessful && response.body()?.code == 200) {
                Result.success(response.body()?.data ?: 0)
            } else {
                Result.failure(Exception(response.extractErrorMessage("批量删除失败")))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getCustomer(id: Long): Result<Customer> {
        return try {
            val response = apiService.getCustomer(id)
            if (response.isSuccessful && response.body()?.code == 200) {
                Result.success(response.body()!!.data!!)
            } else {
                Result.failure(Exception(response.extractErrorMessage("获取顾客详情失败")))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

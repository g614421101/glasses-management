package com.glasses.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.glasses.app.data.model.Customer
import com.glasses.app.data.repository.CustomerPhoneConflictException
import com.glasses.app.data.repository.CustomerRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CustomerUiState(
    val customers: List<Customer> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val searchKeyword: String = "",
    val currentPage: Int = 1,
    val totalPages: Int = 1,
    val totalRecords: Long = 0,
    val pageSize: Int = 10,
    val showAddDialog: Boolean = false,
    val showEditDialog: Boolean = false,
    val editingCustomer: Customer? = null,
    val showDeleteConfirm: Boolean = false,
    val deletingCustomer: Customer? = null,
    /** 新增顾客触发 409 手机号冲突时保存后端返回的已有顾客 */
    val conflictCustomer: Customer? = null,
    // 批量删除（对齐后端 /api/customer/batch-delete）
    val selectionMode: Boolean = false,
    val selectedIds: Set<Long> = emptySet(),
    val showBatchDeleteConfirm: Boolean = false,
    val message: String? = null
)

@HiltViewModel
class CustomerViewModel @Inject constructor(
    private val customerRepository: CustomerRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CustomerUiState())
    val uiState: StateFlow<CustomerUiState> = _uiState

    init {
        loadCustomers()
    }

    fun loadCustomers(page: Int = 1) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            val result = customerRepository.getCustomers(
                keyword = _uiState.value.searchKeyword.ifBlank { null },
                page = page,
                size = _uiState.value.pageSize
            )
            result.fold(
                onSuccess = { data ->
                    _uiState.value = _uiState.value.copy(
                        customers = data.records,
                        isLoading = false,
                        currentPage = data.current,
                        totalPages = data.pages,
                        totalRecords = data.total
                    )
                },
                onFailure = { e ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = e.message
                    )
                }
            )
        }
    }

    fun onSearchChange(keyword: String) {
        _uiState.value = _uiState.value.copy(searchKeyword = keyword)
    }

    fun onSearch() {
        loadCustomers(1)
    }

    fun onNextPage() {
        val next = _uiState.value.currentPage + 1
        if (next <= _uiState.value.totalPages) {
            loadCustomers(next)
        }
    }

    fun onPrevPage() {
        val prev = _uiState.value.currentPage - 1
        if (prev >= 1) {
            loadCustomers(prev)
        }
    }

    fun showAddDialog() {
        _uiState.value = _uiState.value.copy(showAddDialog = true)
    }

    fun hideAddDialog() {
        _uiState.value = _uiState.value.copy(showAddDialog = false)
    }

    fun addCustomer(customer: Customer) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            val result = customerRepository.addCustomer(customer)
            result.fold(
                onSuccess = {
                    _uiState.value = _uiState.value.copy(showAddDialog = false, isLoading = false)
                    loadCustomers()
                },
                onFailure = { e ->
                    if (e is CustomerPhoneConflictException) {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            conflictCustomer = e.existingCustomer
                        )
                    } else {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            error = e.message
                        )
                    }
                }
            )
        }
    }

    fun showEditDialog(customer: Customer) {
        _uiState.value = _uiState.value.copy(showEditDialog = true, editingCustomer = customer)
    }

    fun hideEditDialog() {
        _uiState.value = _uiState.value.copy(showEditDialog = false, editingCustomer = null)
    }

    fun updateCustomer(customer: Customer) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            val result = customerRepository.updateCustomer(customer)
            result.fold(
                onSuccess = {
                    _uiState.value = _uiState.value.copy(showEditDialog = false, editingCustomer = null, isLoading = false)
                    loadCustomers(_uiState.value.currentPage)
                },
                onFailure = { e ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = e.message
                    )
                }
            )
        }
    }

    fun showDeleteConfirm(customer: Customer) {
        _uiState.value = _uiState.value.copy(showDeleteConfirm = true, deletingCustomer = customer)
    }

    fun hideDeleteConfirm() {
        _uiState.value = _uiState.value.copy(showDeleteConfirm = false, deletingCustomer = null)
    }

    fun deleteCustomer() {
        val customer = _uiState.value.deletingCustomer ?: return
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            val result = customerRepository.deleteCustomer(customer.id!!)
            result.fold(
                onSuccess = {
                    _uiState.value = _uiState.value.copy(showDeleteConfirm = false, deletingCustomer = null, isLoading = false)
                    loadCustomers(_uiState.value.currentPage)
                },
                onFailure = { e ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = e.message
                    )
                }
            )
        }
    }

    fun dismissConflictDialog() {
        _uiState.value = _uiState.value.copy(conflictCustomer = null)
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }

    fun clearMessage() {
        _uiState.value = _uiState.value.copy(message = null)
    }

    fun refresh() {
        loadCustomers(_uiState.value.currentPage)
    }

    // ── 批量删除 ──

    fun enterSelectionMode() {
        _uiState.value = _uiState.value.copy(selectionMode = true, selectedIds = emptySet())
    }

    fun exitSelectionMode() {
        _uiState.value = _uiState.value.copy(selectionMode = false, selectedIds = emptySet())
    }

    fun toggleSelected(id: Long) {
        val selected = _uiState.value.selectedIds
        _uiState.value = _uiState.value.copy(
            selectedIds = if (selected.contains(id)) selected - id else selected + id
        )
    }

    fun toggleSelectAll() {
        val allIds = _uiState.value.customers.mapNotNull { it.id }.toSet()
        val selected = _uiState.value.selectedIds
        _uiState.value = _uiState.value.copy(
            selectedIds = if (selected.containsAll(allIds) && allIds.isNotEmpty()) emptySet() else allIds
        )
    }

    fun showBatchDeleteConfirm() {
        if (_uiState.value.selectedIds.isEmpty()) {
            _uiState.value = _uiState.value.copy(message = "请先选择要删除的顾客")
            return
        }
        _uiState.value = _uiState.value.copy(showBatchDeleteConfirm = true)
    }

    fun hideBatchDeleteConfirm() {
        _uiState.value = _uiState.value.copy(showBatchDeleteConfirm = false)
    }

    fun batchDeleteCustomers() {
        val ids = _uiState.value.selectedIds.toList()
        if (ids.isEmpty()) return
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, showBatchDeleteConfirm = false)
            customerRepository.batchDeleteCustomers(ids).fold(
                onSuccess = { count ->
                    val remainingPage = if (_uiState.value.customers.size <= ids.size &&
                        _uiState.value.currentPage > 1
                    ) _uiState.value.currentPage - 1 else _uiState.value.currentPage
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        selectionMode = false,
                        selectedIds = emptySet(),
                        message = "已删除 $count 位顾客，可在回收站恢复"
                    )
                    loadCustomers(remainingPage)
                },
                onFailure = { e ->
                    _uiState.value = _uiState.value.copy(isLoading = false, error = e.message)
                }
            )
        }
    }
}

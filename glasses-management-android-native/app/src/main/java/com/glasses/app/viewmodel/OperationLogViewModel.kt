package com.glasses.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.glasses.app.data.model.OperationLog
import com.glasses.app.data.repository.SystemRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class OperationLogUiState(
    val logs: List<OperationLog> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val message: String? = null,
    val operatorName: String = "",
    /** ADD / UPDATE / DELETE / OTHER，null 表示不过滤 */
    val action: String? = null,
    val startDate: String? = null,
    val endDate: String? = null,
    val currentPage: Int = 1,
    val totalPages: Int = 1,
    val totalRecords: Long = 0,
    val pageSize: Int = 10,
    val showCleanupConfirm: Boolean = false
)

@HiltViewModel
class OperationLogViewModel @Inject constructor(
    private val systemRepository: SystemRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(OperationLogUiState())
    val uiState: StateFlow<OperationLogUiState> = _uiState

    init {
        loadLogs(1)
    }

    fun loadLogs(page: Int = 1) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            val s = _uiState.value
            systemRepository.getOperationLogs(
                operatorName = s.operatorName.trim().ifBlank { null },
                action = s.action,
                startTime = s.startDate?.takeIf { it.isNotBlank() }?.let { "$it 00:00:00" },
                endTime = s.endDate?.takeIf { it.isNotBlank() }?.let { "$it 23:59:59" },
                page = page,
                size = s.pageSize
            ).fold(
                onSuccess = { data ->
                    _uiState.value = _uiState.value.copy(
                        logs = data.records,
                        isLoading = false,
                        currentPage = data.current,
                        totalPages = data.pages.coerceAtLeast(1),
                        totalRecords = data.total
                    )
                },
                onFailure = { e ->
                    _uiState.value = _uiState.value.copy(isLoading = false, error = e.message)
                }
            )
        }
    }

    fun onOperatorNameChange(value: String) {
        _uiState.value = _uiState.value.copy(operatorName = value)
    }

    fun onActionChange(value: String?) {
        _uiState.value = _uiState.value.copy(action = value)
    }

    fun onStartDateChange(value: String) {
        _uiState.value = _uiState.value.copy(startDate = value)
    }

    fun onEndDateChange(value: String) {
        _uiState.value = _uiState.value.copy(endDate = value)
    }

    fun search() {
        loadLogs(1)
    }

    fun resetFilters() {
        _uiState.value = _uiState.value.copy(
            operatorName = "",
            action = null,
            startDate = null,
            endDate = null
        )
        loadLogs(1)
    }

    fun onNextPage() {
        if (_uiState.value.currentPage < _uiState.value.totalPages) {
            loadLogs(_uiState.value.currentPage + 1)
        }
    }

    fun onPrevPage() {
        if (_uiState.value.currentPage > 1) {
            loadLogs(_uiState.value.currentPage - 1)
        }
    }

    fun refresh() {
        loadLogs(_uiState.value.currentPage)
    }

    fun showCleanupConfirm() { _uiState.value = _uiState.value.copy(showCleanupConfirm = true) }
    fun hideCleanupConfirm() { _uiState.value = _uiState.value.copy(showCleanupConfirm = false) }

    /** 清理近期日志（仅 admin，后端按配置的保留天数执行）。 */
    fun cleanup() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(showCleanupConfirm = false, isLoading = true)
            systemRepository.cleanupOperationLogs().fold(
                onSuccess = { result ->
                    val days = (result["days"] as? Number)?.toInt() ?: 0
                    val count = (result["count"] as? Number)?.toInt() ?: 0
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        message = "已清理最近 $days 天内的 $count 条日志"
                    )
                    loadLogs(1)
                },
                onFailure = { e ->
                    _uiState.value = _uiState.value.copy(isLoading = false, error = e.message)
                }
            )
        }
    }

    fun clearError() { _uiState.value = _uiState.value.copy(error = null) }
    fun clearMessage() { _uiState.value = _uiState.value.copy(message = null) }
}

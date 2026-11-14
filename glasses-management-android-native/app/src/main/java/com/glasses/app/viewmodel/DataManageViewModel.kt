package com.glasses.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.glasses.app.data.repository.DownloadPayload
import com.glasses.app.data.repository.SystemRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DataManageUiState(
    val isLoading: Boolean = false,
    val message: String? = null,
    val error: String? = null,
    val importMode: String = "merge",
    val showResetConfirm: Boolean = false,
    /** 导出结果，界面层收到后交给系统文件保存器 */
    val downloadPayload: DownloadPayload? = null
)

@HiltViewModel
class DataManageViewModel @Inject constructor(
    private val systemRepository: SystemRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(DataManageUiState())
    val uiState: StateFlow<DataManageUiState> = _uiState

    fun exportData() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            systemRepository.exportAllData().fold(
                onSuccess = { payload ->
                    _uiState.value = _uiState.value.copy(isLoading = false, downloadPayload = payload)
                },
                onFailure = { _uiState.value = _uiState.value.copy(isLoading = false, error = it.message) }
            )
        }
    }

    fun clearDownloadPayload() {
        _uiState.value = _uiState.value.copy(downloadPayload = null)
    }

    fun setImportMode(mode: String) { _uiState.value = _uiState.value.copy(importMode = mode) }

    /** 导入系统文件选择器读取到的数据文件。 */
    fun importData(bytes: ByteArray?, fileName: String) {
        if (bytes == null || bytes.isEmpty()) {
            _uiState.value = _uiState.value.copy(message = "未读取到文件内容，请重新选择")
            return
        }
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            systemRepository.importData(bytes, fileName, _uiState.value.importMode).fold(
                onSuccess = { result ->
                    val summary = result.entries
                        .filter { it.value is Number }
                        .joinToString("，") { "${it.key} ${it.value}" }
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        message = if (summary.isBlank()) "导入成功" else "导入成功：$summary"
                    )
                },
                onFailure = { _uiState.value = _uiState.value.copy(isLoading = false, error = it.message) }
            )
        }
    }

    fun showResetConfirm() { _uiState.value = _uiState.value.copy(showResetConfirm = true) }
    fun hideResetConfirm() { _uiState.value = _uiState.value.copy(showResetConfirm = false) }

    fun resetData() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, showResetConfirm = false, error = null)
            systemRepository.resetData().fold(
                onSuccess = { _uiState.value = _uiState.value.copy(isLoading = false, message = it) },
                onFailure = { _uiState.value = _uiState.value.copy(isLoading = false, error = it.message) }
            )
        }
    }

    fun clearMessage() { _uiState.value = _uiState.value.copy(message = null, error = null) }

    fun showMessage(text: String) { _uiState.value = _uiState.value.copy(message = text) }
}

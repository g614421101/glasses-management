package com.glasses.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.glasses.app.data.model.ImportResult
import com.glasses.app.data.repository.DownloadPayload
import com.glasses.app.data.repository.SystemRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PendingImportFile(
    val bytes: ByteArray,
    val fileName: String
)

data class DataManageUiState(
    val isLoading: Boolean = false,
    val message: String? = null,
    val error: String? = null,
    val importMode: String = "merge",
    val showResetConfirm: Boolean = false,
    /** 替换模式选定文件后先弹出二次确认 */
    val pendingReplaceFile: PendingImportFile? = null,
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

    /**
     * 导入系统文件选择器读取到的数据文件。
     * 替换模式会清空现有业务数据，需先二次确认后再执行上传。
     */
    fun onImportFileSelected(bytes: ByteArray?, fileName: String) {
        if (bytes == null || bytes.isEmpty()) {
            _uiState.value = _uiState.value.copy(message = "未读取到文件内容，请重新选择")
            return
        }
        if (_uiState.value.importMode == "replace") {
            _uiState.value = _uiState.value.copy(pendingReplaceFile = PendingImportFile(bytes, fileName))
        } else {
            executeImport(bytes, fileName, "merge")
        }
    }

    fun cancelReplaceImport() {
        _uiState.value = _uiState.value.copy(pendingReplaceFile = null)
    }

    fun confirmReplaceImport() {
        val pending = _uiState.value.pendingReplaceFile ?: return
        _uiState.value = _uiState.value.copy(pendingReplaceFile = null)
        executeImport(pending.bytes, pending.fileName, "replace")
    }

    private fun executeImport(bytes: ByteArray, fileName: String, mode: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            systemRepository.importData(bytes, fileName, mode).fold(
                onSuccess = { result ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        message = formatImportSummary(result, mode)
                    )
                },
                onFailure = { _uiState.value = _uiState.value.copy(isLoading = false, error = it.message) }
            )
        }
    }

    private fun formatImportSummary(r: ImportResult, fallbackMode: String): String {
        val actualMode = r.mode ?: fallbackMode
        return if (actualMode == "replace") {
            "全量替换完成：用户 ${r.sysUserInserted}，顾客 ${r.customerInserted}，验光 ${r.optometryInserted}，配镜 ${r.salesInserted}"
        } else {
            "合并导入完成：用户 +${r.sysUserInserted}(跳过${r.sysUserSkipped})，" +
                "顾客 +${r.customerInserted}(跳过${r.customerSkipped})，" +
                "验光 +${r.optometryInserted}(跳过${r.optometrySkipped})，" +
                "配镜 +${r.salesInserted}(跳过${r.salesSkipped})"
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

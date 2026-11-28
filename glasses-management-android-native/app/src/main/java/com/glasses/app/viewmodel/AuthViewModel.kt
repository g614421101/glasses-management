package com.glasses.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.glasses.app.data.model.User
import com.glasses.app.data.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AuthUiState(
    val isLoading: Boolean = false,
    val isLoggedIn: Boolean = false,
    val error: String? = null,
    val user: User? = null,
    val mustChangePassword: Boolean = false,
    /** 登录后若后端要求修改默认/临时密码，触发一次跳转到个人资料页 */
    val shouldRedirectToProfile: Boolean = false,
    /** null=未知（未查询），true=后端已初始化管理员，false=需先初始化 */
    val systemInitialized: Boolean? = null,
    val setupSuccess: Boolean = false,
    val setupAdminUsername: String = ""
)

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState

    val token: StateFlow<String?> = authRepository.token
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val username: StateFlow<String?> = authRepository.username
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val role: StateFlow<String?> = authRepository.role
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val mustChangePassword: StateFlow<Boolean> = authRepository.mustChangePassword
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    fun login(username: String, password: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            val result = authRepository.login(username, password)
            result.fold(
                onSuccess = { data ->
                    val mustChange = data["mustChangePassword"] as? Boolean ?: false
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        isLoggedIn = true,
                        mustChangePassword = mustChange,
                        shouldRedirectToProfile = mustChange,
                        setupSuccess = false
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

    fun register(
        inviteCode: String,
        username: String,
        phone: String,
        password: String,
        confirmPassword: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            val result = authRepository.register(inviteCode, username, phone, password, confirmPassword)
            result.fold(
                onSuccess = {
                    _uiState.value = _uiState.value.copy(isLoading = false)
                    onSuccess()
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

    fun logout() {
        viewModelScope.launch {
            authRepository.logout()
            _uiState.value = AuthUiState()
        }
    }

    /** 收到全局 HTTP 401 时清理本地登录态并提示重新登录。 */
    fun handleUnauthorized(message: String) {
        viewModelScope.launch {
            authRepository.logout()
            _uiState.value = AuthUiState(error = message)
        }
    }

    fun consumeProfileRedirect() {
        if (_uiState.value.shouldRedirectToProfile) {
            _uiState.value = _uiState.value.copy(shouldRedirectToProfile = false)
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }

    /** 登录页检查后端是否已初始化管理员（未初始化时提示先到电脑端创建）。 */
    fun checkSetupStatus() {
        viewModelScope.launch {
            authRepository.isSystemInitialized().onSuccess { initialized ->
                _uiState.value = _uiState.value.copy(systemInitialized = initialized)
            }
        }
    }

    /** 在本机完成首次初始化（创建管理员），成功后回到登录表单。 */
    fun setupSystem(
        inviteCode: String,
        username: String,
        password: String,
        confirmPassword: String,
        onSuccess: (String) -> Unit
    ) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            authRepository.setupSystem(inviteCode, username, password, confirmPassword).fold(
                onSuccess = {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        systemInitialized = true,
                        setupSuccess = true,
                        setupAdminUsername = username
                    )
                    onSuccess(username)
                },
                onFailure = { e ->
                    _uiState.value = _uiState.value.copy(isLoading = false, error = e.message)
                }
            )
        }
    }

    fun clearSetupSuccess() {
        _uiState.value = _uiState.value.copy(setupSuccess = false)
    }

    /**
     * 启动时恢复登录态：本地有 token 时向后端校验，避免每次打开 App 都要重新登录。
     */
    fun restoreSession() {
        viewModelScope.launch {
            val cachedToken = authRepository.token.first()
            if (cachedToken.isNullOrBlank()) return@launch
            // 确保拦截器在首个请求前已带上 token（AuthRepository 内部的 DataStore 订阅是异步的）
            com.glasses.app.data.api.AuthInterceptor.token = cachedToken
            authRepository.getUserInfo().onSuccess { user ->
                _uiState.value = _uiState.value.copy(
                    isLoggedIn = true,
                    user = user,
                    mustChangePassword = user.mustChangePassword == true
                )
            }.onFailure {
                // token 失效或后端不可达：保持登录页，由用户手动登录
                if (it.message?.contains("401") == true ||
                    it.message?.contains("未登录") == true ||
                    it.message?.contains("请先登录") == true ||
                    it.message?.contains("已失效") == true
                ) {
                    authRepository.logout()
                }
            }
        }
    }

    /** 校验本地 token 是否仍然有效。 */
    suspend fun verifyToken(): Boolean {
        val result = authRepository.getUserInfo()
        return result.isSuccess
    }
}

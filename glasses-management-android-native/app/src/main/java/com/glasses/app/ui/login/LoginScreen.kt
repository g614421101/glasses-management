package com.glasses.app.ui.login

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.interaction.MutableInteractionSource
import com.glasses.app.theme.*
import com.glasses.app.ui.common.bounceClick
import com.glasses.app.ui.splash.ErrorAlert
import com.glasses.app.ui.splash.GlassCard
import com.glasses.app.ui.splash.GlassesLogo
import com.glasses.app.ui.splash.GradientBackground

@Composable
fun LoginScreen(
    isLoading: Boolean,
    error: String?,
    systemInitialized: Boolean? = null,
    setupSuccess: Boolean = false,
    setupAdminUsername: String = "",
    onCheckSetupStatus: () -> Unit = {},
    onSetupSystem: (inviteCode: String, username: String, password: String, confirmPassword: String) -> Unit =
        { _, _, _, _ -> },
    onLogin: (String, String) -> Unit,
    onNavigateToRegister: () -> Unit,
    onClearError: () -> Unit,
    modifier: Modifier = Modifier
) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var showSetupDialog by remember { mutableStateOf(false) }
    val scrollState = rememberScrollState()

    LaunchedEffect(Unit) { onCheckSetupStatus() }

    // 初始化成功后自动回填管理员账号，用户只需输入密码
    LaunchedEffect(setupSuccess, setupAdminUsername) {
        if (setupSuccess && setupAdminUsername.isNotBlank()) {
            username = setupAdminUsername
            password = ""
            showSetupDialog = false
        }
    }

    GradientBackground {
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(28.dp)
                .verticalScroll(scrollState),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Spacer(modifier = Modifier.height(40.dp))

            // Logo & Title
            GlassesLogo()
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = "视光档案管理系统",
                fontSize = 28.sp,
                fontWeight = FontWeight.ExtraBold,
                color = TextPrimary,
                letterSpacing = 0.5.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "登录您的账号以开始使用",
                fontSize = 14.sp,
                color = TextSecondary
            )

            Spacer(modifier = Modifier.height(36.dp))

            // Login Box
            GlassCard {
                Text(
                    text = "账号登录",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(20.dp))

                // Username field
                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it; onClearError() },
                    label = { Text("用户名 / 手机号", color = TextSecondary) },
                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = TextSecondary) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedBorderColor = Primary,
                        unfocusedBorderColor = BorderColor,
                        focusedLabelColor = Primary,
                        unfocusedLabelColor = TextSecondary,
                        cursorColor = Primary,
                        focusedLeadingIconColor = Primary,
                        unfocusedLeadingIconColor = TextSecondary
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Password field
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it; onClearError() },
                    label = { Text("密码", color = TextSecondary) },
                    leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = TextSecondary) },
                    trailingIcon = {
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(
                                imageVector = if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = null,
                                tint = TextSecondary
                            )
                        }
                    },
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedBorderColor = Primary,
                        unfocusedBorderColor = BorderColor,
                        focusedLabelColor = Primary,
                        unfocusedLabelColor = TextSecondary,
                        cursorColor = Primary,
                        focusedLeadingIconColor = Primary,
                        unfocusedLeadingIconColor = TextSecondary
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                if (error != null) {
                    Spacer(modifier = Modifier.height(16.dp))
                    ErrorAlert(message = error)
                }

                if (systemInitialized == false) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFFFFF7ED),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFF59E0B).copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                "系统尚未初始化",
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFB45309),
                                fontSize = 14.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                "后端还没有管理员账号，可以在本机直接初始化，也可以到电脑端登录页完成。",
                                color = Color(0xFF92400E),
                                fontSize = 12.sp
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            val setupInteractionSource = remember { MutableInteractionSource() }
                            OutlinedButton(
                                onClick = { onClearError(); showSetupDialog = true },
                                shape = RoundedCornerShape(10.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFF59E0B)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFB45309)),
                                interactionSource = setupInteractionSource,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .bounceClick(setupInteractionSource)
                            ) {
                                Text("立即初始化管理员", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                if (setupSuccess) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFFECFDF5),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF10B981).copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                "初始化成功",
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF047857),
                                fontSize = 14.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                "管理员账号「$setupAdminUsername」已创建，请使用初始密码登录；登录后可在「个人资料」中随时修改密码。",
                                color = Color(0xFF065F46),
                                fontSize = 12.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(28.dp))

                // Login Button
                val enabled = !isLoading && username.isNotBlank() && password.isNotBlank()
                val loginInteractionSource = remember { MutableInteractionSource() }
                val loginButtonShape = RoundedCornerShape(14.dp)
                val loginGradient = if (enabled) {
                    Brush.linearGradient(colors = listOf(Primary, SkyBlue))
                } else {
                    Brush.linearGradient(colors = listOf(Primary.copy(alpha = 0.3f), SkyBlue.copy(alpha = 0.3f)))
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .clip(loginButtonShape)
                        .background(brush = loginGradient)
                        .border(1.dp, Color.White.copy(alpha = 0.3f), loginButtonShape)
                        .bounceClick(loginInteractionSource)
                        .clickable(
                            enabled = enabled,
                            interactionSource = loginInteractionSource,
                            indication = null,
                            onClick = { onLogin(username.trim(), password) }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                        }
                        Text(
                            text = "登录",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (enabled) Color.White else Color.White.copy(alpha = 0.6f)
                        )
                        if (!isLoading) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                tint = if (enabled) Color.White else Color.White.copy(alpha = 0.6f),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            val registerRedirectInteractionSource = remember { MutableInteractionSource() }
            TextButton(
                onClick = onNavigateToRegister,
                interactionSource = registerRedirectInteractionSource,
                colors = ButtonDefaults.textButtonColors(contentColor = Primary),
                modifier = Modifier.bounceClick(registerRedirectInteractionSource)
            ) {
                Text(
                    "没有账号？使用邀请码注册",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                )
            }

            Spacer(modifier = Modifier.height(40.dp))
        }
    }

    if (showSetupDialog) {
        SystemSetupDialog(
            isLoading = isLoading,
            error = error,
            onDismiss = { showSetupDialog = false },
            onConfirm = { invite, user, pwd, confirm ->
                onSetupSystem(invite, user, pwd, confirm)
            }
        )
    }
}

/**
 * 系统首次初始化（创建管理员）表单。邀请码由后端 `app.invite-code` 配置。
 */
@Composable
private fun SystemSetupDialog(
    isLoading: Boolean,
    error: String?,
    onDismiss: () -> Unit,
    onConfirm: (inviteCode: String, username: String, password: String, confirmPassword: String) -> Unit
) {
    var inviteCode by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = TextPrimary,
        unfocusedTextColor = TextPrimary,
        focusedBorderColor = Primary,
        unfocusedBorderColor = BorderColor,
        focusedLabelColor = Primary,
        unfocusedLabelColor = TextSecondary,
        cursorColor = Primary
    )

    val valid = inviteCode.isNotBlank() &&
        username.trim().length in 3..30 &&
        password.length >= 6 &&
        password == confirmPassword

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        shape = RoundedCornerShape(24.dp),
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Person, null, tint = Primary, modifier = Modifier.size(24.dp))
                Spacer(Modifier.width(8.dp))
                Text("系统初始化", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 20.sp)
            }
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    "首次使用需要创建管理员账号，邀请码见后端 application-local.yml 的 app.invite-code 配置。",
                    color = TextSecondary,
                    fontSize = 12.sp
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = inviteCode,
                    onValueChange = { inviteCode = it },
                    label = { Text("邀请码") },
                    singleLine = true,
                    colors = fieldColors,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it },
                    label = { Text("管理员账号（3-30 位）") },
                    singleLine = true,
                    colors = fieldColors,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("初始密码（至少 6 位）") },
                    singleLine = true,
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    trailingIcon = {
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(
                                imageVector = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                contentDescription = null,
                                tint = TextSecondary
                            )
                        }
                    },
                    colors = fieldColors,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = confirmPassword,
                    onValueChange = { confirmPassword = it },
                    label = { Text("确认密码") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    colors = fieldColors,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                if (password.isNotEmpty() && confirmPassword.isNotEmpty() && password != confirmPassword) {
                    Spacer(Modifier.height(6.dp))
                    Text("两次输入的密码不一致", color = Error, fontSize = 12.sp)
                }
                if (!error.isNullOrBlank()) {
                    Spacer(Modifier.height(6.dp))
                    Text(error, color = Error, fontSize = 12.sp)
                }
            }
        },
        confirmButton = {
            val confirmInteractionSource = remember { MutableInteractionSource() }
            Button(
                onClick = { onConfirm(inviteCode.trim(), username.trim(), password, confirmPassword) },
                enabled = valid && !isLoading,
                interactionSource = confirmInteractionSource,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Primary),
                modifier = if (valid && !isLoading) Modifier.bounceClick(confirmInteractionSource) else Modifier
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                        color = Color.White
                    )
                    Spacer(Modifier.width(8.dp))
                }
                Text("创建管理员", color = Color.White, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            val cancelInteractionSource = remember { MutableInteractionSource() }
            TextButton(
                onClick = onDismiss,
                interactionSource = cancelInteractionSource,
                modifier = Modifier.bounceClick(cancelInteractionSource)
            ) { Text("取消", color = TextSecondary, fontWeight = FontWeight.SemiBold) }
        }
    )
}

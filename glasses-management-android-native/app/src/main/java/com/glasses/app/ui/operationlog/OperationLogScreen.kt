package com.glasses.app.ui.operationlog

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.glasses.app.data.model.OperationLog
import com.glasses.app.theme.*
import com.glasses.app.ui.common.AppDatePickerField
import com.glasses.app.ui.common.bounceClick
import com.glasses.app.ui.common.staggeredEntrance
import com.glasses.app.viewmodel.OperationLogViewModel

private data class ActionOption(val value: String?, val label: String, val color: Color)

private val actionOptions = listOf(
    ActionOption(null, "全部", TextSecondary),
    ActionOption("ADD", "新增", Primary),
    ActionOption("UPDATE", "修改", Color(0xFFF59E0B)),
    ActionOption("DELETE", "删除", Error),
    ActionOption("OTHER", "其他", TextSecondary)
)

private fun actionLabel(action: String?): String = when (action) {
    "ADD" -> "新增"
    "UPDATE" -> "修改"
    "DELETE" -> "删除"
    "OTHER" -> "其他"
    else -> action ?: "-"
}

private fun actionColor(action: String?): Color = when (action) {
    "ADD" -> Primary
    "UPDATE" -> Color(0xFFF59E0B)
    "DELETE" -> Error
    else -> TextSecondary
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OperationLogScreen(
    onBack: () -> Unit,
    isAdmin: Boolean,
    viewModel: OperationLogViewModel = hiltViewModel(),
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsState()

    Scaffold(
        containerColor = Background,
        topBar = {
            TopAppBar(
                title = { Text("操作日志", fontWeight = FontWeight.Bold, color = TextPrimary) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.White,
                    titleContentColor = TextPrimary,
                    navigationIconContentColor = TextSecondary,
                    actionIconContentColor = TextSecondary
                ),
                navigationIcon = {
                    val backInteractionSource = remember { MutableInteractionSource() }
                    IconButton(
                        onClick = onBack,
                        interactionSource = backInteractionSource,
                        modifier = Modifier.bounceClick(backInteractionSource)
                    ) { Icon(Icons.Default.ArrowBack, "返回") }
                },
                actions = {
                    if (isAdmin) {
                        val cleanupInteractionSource = remember { MutableInteractionSource() }
                        IconButton(
                            onClick = { viewModel.showCleanupConfirm() },
                            interactionSource = cleanupInteractionSource,
                            modifier = Modifier.bounceClick(cleanupInteractionSource)
                        ) { Icon(Icons.Default.DeleteSweep, "清理近期日志", tint = Error) }
                    }
                    val refreshInteractionSource = remember { MutableInteractionSource() }
                    IconButton(
                        onClick = { viewModel.refresh() },
                        interactionSource = refreshInteractionSource,
                        modifier = Modifier.bounceClick(refreshInteractionSource)
                    ) { Icon(Icons.Default.Refresh, "刷新") }
                },
                modifier = Modifier.shadow(4.dp, spotColor = CardShadow)
            )
        }
    ) { padding ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // ── 筛选条件 ──
            Surface(color = Color.White, shadowElevation = 2.dp) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                    if (isAdmin) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(
                                value = state.operatorName,
                                onValueChange = viewModel::onOperatorNameChange,
                                placeholder = { Text("操作人", color = TextTertiary) },
                                leadingIcon = { Icon(Icons.Default.Person, null, tint = Primary) },
                                singleLine = true,
                                shape = RoundedCornerShape(20.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = TextPrimary,
                                    unfocusedTextColor = TextPrimary,
                                    focusedBorderColor = Primary,
                                    unfocusedBorderColor = BorderColor,
                                    focusedContainerColor = Color.White,
                                    unfocusedContainerColor = Color.White
                                ),
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(Modifier.width(8.dp))
                            val searchInteractionSource = remember { MutableInteractionSource() }
                            IconButton(
                                onClick = { viewModel.search() },
                                interactionSource = searchInteractionSource,
                                modifier = Modifier
                                    .size(44.dp)
                                    .background(PrimaryLight, CircleShape)
                                    .bounceClick(searchInteractionSource)
                            ) { Icon(Icons.Default.Search, "查询", tint = Primary, modifier = Modifier.size(20.dp)) }
                        }

                        Spacer(Modifier.height(8.dp))
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.horizontalScroll(rememberScrollState())
                    ) {
                        actionOptions.forEach { option ->
                            FilterChip(
                                selected = state.action == option.value,
                                onClick = {
                                    viewModel.onActionChange(option.value)
                                    viewModel.search()
                                },
                                label = { Text(option.label, fontSize = 12.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = PrimaryLight,
                                    selectedLabelColor = Primary,
                                    labelColor = TextSecondary,
                                    containerColor = Color.White
                                )
                            )
                        }
                    }

                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AppDatePickerField(
                            label = "开始日期",
                            date = state.startDate,
                            onDateSelected = viewModel::onStartDateChange,
                            placeholder = "不限",
                            onCleared = { viewModel.onStartDateChange("") },
                            modifier = Modifier.weight(1f)
                        )
                        AppDatePickerField(
                            label = "结束日期",
                            date = state.endDate,
                            onDateSelected = viewModel::onEndDateChange,
                            placeholder = "不限",
                            onCleared = { viewModel.onEndDateChange("") },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "共 ${state.totalRecords} 条日志",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                        Row {
                            val resetInteractionSource = remember { MutableInteractionSource() }
                            TextButton(
                                onClick = { viewModel.resetFilters() },
                                interactionSource = resetInteractionSource,
                                modifier = Modifier.bounceClick(resetInteractionSource)
                            ) { Text("重置", color = TextSecondary) }
                            val applyInteractionSource = remember { MutableInteractionSource() }
                            TextButton(
                                onClick = { viewModel.search() },
                                interactionSource = applyInteractionSource,
                                modifier = Modifier.bounceClick(applyInteractionSource)
                            ) { Text("查询", color = Primary, fontWeight = FontWeight.Bold) }
                        }
                    }
                }
            }

            when {
                state.isLoading && state.logs.isEmpty() -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = Primary)
                    }
                }
                state.logs.isEmpty() -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("暂无操作日志", color = TextSecondary)
                    }
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        itemsIndexed(state.logs, key = { _, log -> log.id ?: log.hashCode().toLong() }) { index, log ->
                            OperationLogCard(log = log, index = index)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val prevInteractionSource = remember { MutableInteractionSource() }
                        TextButton(
                            onClick = { viewModel.onPrevPage() },
                            enabled = state.currentPage > 1,
                            interactionSource = prevInteractionSource,
                            modifier = Modifier.bounceClick(prevInteractionSource)
                        ) {
                            Text("上一页", color = if (state.currentPage > 1) Primary else TextSecondary.copy(alpha = 0.5f))
                        }
                        Text(
                            text = "${state.currentPage} / ${state.totalPages}",
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                        val nextInteractionSource = remember { MutableInteractionSource() }
                        TextButton(
                            onClick = { viewModel.onNextPage() },
                            enabled = state.currentPage < state.totalPages,
                            interactionSource = nextInteractionSource,
                            modifier = Modifier.bounceClick(nextInteractionSource)
                        ) {
                            Text("下一页", color = if (state.currentPage < state.totalPages) Primary else TextSecondary.copy(alpha = 0.5f))
                        }
                    }
                }
            }
        }

        if (state.error != null) {
            Snackbar(
                modifier = Modifier.padding(16.dp),
                action = {
                    val closeInteractionSource = remember { MutableInteractionSource() }
                    TextButton(
                        onClick = { viewModel.clearError() },
                        interactionSource = closeInteractionSource,
                        modifier = Modifier.bounceClick(closeInteractionSource)
                    ) { Text("关闭", color = Primary) }
                },
                containerColor = Color.White,
                contentColor = TextPrimary
            ) { Text(state.error!!) }
        }

        if (state.message != null) {
            Snackbar(
                modifier = Modifier.padding(16.dp),
                action = {
                    val closeInteractionSource = remember { MutableInteractionSource() }
                    TextButton(
                        onClick = { viewModel.clearMessage() },
                        interactionSource = closeInteractionSource,
                        modifier = Modifier.bounceClick(closeInteractionSource)
                    ) { Text("关闭", color = Primary) }
                },
                containerColor = Color.White,
                contentColor = TextPrimary
            ) { Text(state.message!!) }
        }
    }

    if (state.showCleanupConfirm) {
        AlertDialog(
            onDismissRequest = { viewModel.hideCleanupConfirm() },
            containerColor = Color.White,
            shape = RoundedCornerShape(24.dp),
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Warning, null, tint = Error, modifier = Modifier.size(24.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("清理操作日志", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                }
            },
            text = {
                Text(
                    "将永久删除最近保留期内的操作日志（更早的历史记录保留），此操作不可恢复，确认继续吗？",
                    color = TextSecondary
                )
            },
            confirmButton = {
                val confirmInteractionSource = remember { MutableInteractionSource() }
                Button(
                    onClick = { viewModel.cleanup() },
                    interactionSource = confirmInteractionSource,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Error),
                    modifier = Modifier.bounceClick(confirmInteractionSource)
                ) { Text("确认清理", color = Color.White, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                val cancelInteractionSource = remember { MutableInteractionSource() }
                TextButton(
                    onClick = { viewModel.hideCleanupConfirm() },
                    interactionSource = cancelInteractionSource,
                    modifier = Modifier.bounceClick(cancelInteractionSource)
                ) { Text("取消", color = TextSecondary, fontWeight = FontWeight.SemiBold) }
            }
        )
    }
}

@Composable
private fun OperationLogCard(log: OperationLog, index: Int) {
    val statusOk = log.status == 200
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .staggeredEntrance(index = index)
            .shadow(6.dp, RoundedCornerShape(16.dp), spotColor = CardShadow),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, BorderColor)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = log.description?.takeIf { it.isNotBlank() } ?: "操作记录",
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    fontSize = 15.sp,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .background(actionColor(log.action).copy(alpha = 0.12f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        actionLabel(log.action),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = actionColor(log.action)
                    )
                }
            }

            Spacer(Modifier.height(8.dp))
            Text(
                text = "🕐 ${log.createTime ?: "-"}   👤 ${log.operatorName ?: "anonymous"}   📦 ${log.module ?: "-"}",
                fontSize = 12.sp,
                color = TextSecondary
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "🔗 ${log.method ?: "-"} ${log.uri ?: "-"}",
                fontSize = 12.sp,
                color = TextSecondary
            )
            if (!log.params.isNullOrBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "📄 ${log.params}",
                    fontSize = 11.sp,
                    color = TextTertiary,
                    maxLines = 2
                )
            }
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .background(
                            if (statusOk) Color(0xFFECFDF5) else Color(0xFFFEF2F2),
                            RoundedCornerShape(6.dp)
                        )
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "${log.status ?: "-"}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (statusOk) Color(0xFF059669) else Error
                    )
                }
                Spacer(Modifier.width(8.dp))
                Text(
                    text = buildString {
                        if (!log.message.isNullOrBlank() && log.message != "success") append(log.message).append(" · ")
                        append("⏱ ${log.costMs ?: 0}ms")
                        if (!log.ip.isNullOrBlank()) append(" · 🌐 ${log.ip}")
                    },
                    fontSize = 11.sp,
                    color = TextTertiary
                )
            }
        }
    }
}

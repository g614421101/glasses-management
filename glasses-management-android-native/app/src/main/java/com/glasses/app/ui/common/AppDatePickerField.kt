package com.glasses.app.ui.common

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.glasses.app.theme.*
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter

/**
 * 通用日期选择输入框（只读输入框 + 自绘月历弹窗）。
 * 统计页与操作日志页共用，避免各页面各写一套日历。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppDatePickerField(
    label: String,
    date: String?,
    onDateSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "请选择日期",
    onCleared: (() -> Unit)? = null
) {
    var showDialog by remember { mutableStateOf(false) }
    val display = date?.takeIf { it.isNotBlank() } ?: placeholder

    Box(modifier = modifier.bounceClick { showDialog = true }) {
        OutlinedTextField(
            value = display,
            onValueChange = {},
            enabled = false,
            label = { Text(label) },
            trailingIcon = {
                if (!date.isNullOrBlank() && onCleared != null) {
                    IconButton(onClick = onCleared) {
                        Icon(Icons.Default.Clear, contentDescription = "清除日期", tint = TextTertiary)
                    }
                } else {
                    Icon(Icons.Default.DateRange, contentDescription = "选择日期", tint = Primary)
                }
            },
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary,
                disabledTextColor = if (date.isNullOrBlank()) TextTertiary else TextPrimary,
                focusedBorderColor = Primary,
                unfocusedBorderColor = BorderColor,
                disabledBorderColor = BorderColor,
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                disabledContainerColor = Color.White,
                focusedLabelColor = Primary,
                unfocusedLabelColor = TextSecondary,
                disabledLabelColor = TextSecondary,
                disabledTrailingIconColor = Primary
            ),
            modifier = Modifier.fillMaxWidth()
        )
    }

    if (showDialog) {
        val initialDate = remember(date) {
            date?.let {
                runCatching { LocalDate.parse(it, DateTimeFormatter.ISO_LOCAL_DATE) }.getOrNull()
            } ?: LocalDate.now()
        }
        var currentMonth by remember { mutableStateOf(YearMonth.from(initialDate)) }
        var selectedDate by remember { mutableStateOf(initialDate) }

        AlertDialog(
            onDismissRequest = { showDialog = false },
            containerColor = Color.White,
            shape = RoundedCornerShape(20.dp),
            title = null,
            text = {
                Column {
                    // ── 年月导航 ──
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val prevInteractionSource = remember { MutableInteractionSource() }
                        IconButton(
                            onClick = { currentMonth = currentMonth.minusMonths(1) },
                            interactionSource = prevInteractionSource,
                            modifier = Modifier.bounceClick(prevInteractionSource)
                        ) { Icon(Icons.Default.ChevronLeft, "上月", tint = Primary) }

                        Text(
                            "${currentMonth.year}年${currentMonth.monthValue}月",
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary,
                            fontSize = 17.sp
                        )

                        val nextInteractionSource = remember { MutableInteractionSource() }
                        IconButton(
                            onClick = { currentMonth = currentMonth.plusMonths(1) },
                            interactionSource = nextInteractionSource,
                            modifier = Modifier.bounceClick(nextInteractionSource)
                        ) { Icon(Icons.Default.ChevronRight, "下月", tint = Primary) }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // ── 星期标题 ──
                    val weekdays = listOf("日", "一", "二", "三", "四", "五", "六")
                    Row(modifier = Modifier.fillMaxWidth()) {
                        weekdays.forEach { day ->
                            Text(
                                text = day,
                                modifier = Modifier.weight(1f),
                                textAlign = TextAlign.Center,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (day == "日" || day == "六") Error else TextSecondary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    HorizontalDivider(color = BorderColor, thickness = 0.5.dp)
                    Spacer(modifier = Modifier.height(6.dp))

                    // ── 日期网格 ──
                    val firstDay = currentMonth.atDay(1)
                    val daysInMonth = currentMonth.lengthOfMonth()
                    val startDayOfWeek = firstDay.dayOfWeek.value % 7 // 0=周日
                    val today = LocalDate.now()

                    val totalCells = startDayOfWeek + daysInMonth
                    val rows = (totalCells + 6) / 7

                    for (row in 0 until rows) {
                        Row(modifier = Modifier.fillMaxWidth()) {
                            for (col in 0..6) {
                                val cellIndex = row * 7 + col
                                if (cellIndex < startDayOfWeek || cellIndex >= startDayOfWeek + daysInMonth) {
                                    Spacer(modifier = Modifier.weight(1f))
                                } else {
                                    val day = cellIndex - startDayOfWeek + 1
                                    val cellDate = currentMonth.atDay(day)
                                    val isSelected = cellDate == selectedDate
                                    val isToday = cellDate == today

                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(2.dp)
                                            .clip(CircleShape)
                                            .background(
                                                when {
                                                    isSelected -> Primary
                                                    isToday -> PrimaryLight
                                                    else -> Color.Transparent
                                                }
                                            )
                                            .clickable { selectedDate = cellDate }
                                            .padding(vertical = 6.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "$day",
                                            fontSize = 14.sp,
                                            fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.Normal,
                                            color = when {
                                                isSelected -> Color.White
                                                isToday -> Primary
                                                else -> TextPrimary
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                val confirmInteractionSource = remember { MutableInteractionSource() }
                Button(
                    onClick = {
                        onDateSelected(selectedDate.format(DateTimeFormatter.ISO_LOCAL_DATE))
                        showDialog = false
                    },
                    interactionSource = confirmInteractionSource,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Primary),
                    modifier = Modifier.bounceClick(confirmInteractionSource)
                ) { Text("确定", color = Color.White, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                val cancelInteractionSource = remember { MutableInteractionSource() }
                TextButton(
                    onClick = { showDialog = false },
                    interactionSource = cancelInteractionSource,
                    modifier = Modifier.bounceClick(cancelInteractionSource)
                ) { Text("取消", color = TextSecondary) }
            }
        )
    }
}

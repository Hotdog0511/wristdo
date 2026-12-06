package com.Hottdog.wristdo.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.Hottdog.wristdo.ui.theme.*
import java.util.Calendar

@Composable
fun CalendarView(selectedDate: Long?, onDateSelected: (Long) -> Unit, modifier: Modifier = Modifier) {
    val today = remember { System.currentTimeMillis() }
    val initCal = remember(selectedDate) { Calendar.getInstance().apply { timeInMillis = selectedDate ?: today } }
    var displayYear by remember { mutableIntStateOf(initCal.get(Calendar.YEAR)) }
    var displayMonth by remember { mutableIntStateOf(initCal.get(Calendar.MONTH)) }

    Column(modifier = modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth().height(36.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(32.dp).clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {
                val cal = Calendar.getInstance().apply { clear(); set(displayYear, displayMonth, 1); add(Calendar.MONTH, -1) }
                displayYear = cal.get(Calendar.YEAR); displayMonth = cal.get(Calendar.MONTH)
            }, contentAlignment = Alignment.Center) { Icon(Icons.Filled.KeyboardArrowLeft, "上个月", tint = PrimaryText, modifier = Modifier.size(20.dp)) }
            
            Text("${displayYear}年${displayMonth + 1}月", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = AccentImportant, textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
            
            Box(Modifier.size(32.dp).clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {
                val cal = Calendar.getInstance().apply { clear(); set(displayYear, displayMonth, 1); add(Calendar.MONTH, 1) }
                displayYear = cal.get(Calendar.YEAR); displayMonth = cal.get(Calendar.MONTH)
            }, contentAlignment = Alignment.Center) { Icon(Icons.Filled.KeyboardArrowRight, "下个月", tint = PrimaryText, modifier = Modifier.size(20.dp)) }
        }

        Row(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
            listOf("日", "一", "二", "三", "四", "五", "六").forEach { d ->
                Text(d, fontSize = 12.sp, color = SecondaryText, textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
            }
        }

        val grid = remember(displayYear, displayMonth) { buildMonthGrid(displayYear, displayMonth) }
        grid.chunked(7).forEach { week ->
            Row(Modifier.fillMaxWidth().height(44.dp)) {
                week.forEach { dayMillis ->
                    Box(Modifier.weight(1f).fillMaxHeight().padding(2.dp), contentAlignment = Alignment.Center) {
                        if (dayMillis != null) {
                            val isSelected = selectedDate != null && isSameDay(dayMillis, selectedDate)
                            val isToday = isSameDay(dayMillis, today)
                            val cal = Calendar.getInstance().apply { timeInMillis = dayMillis }
                            val dayNum = cal.get(Calendar.DAY_OF_MONTH)
                            val lunarText = getLunarText(displayYear, displayMonth + 1, dayNum)

                            Column(
                                Modifier.size(40.dp)
                                    .background(color = if (isSelected) AppleRed else Color.Transparent, shape = CircleShape)
                                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { onDateSelected(dayMillis) },
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    dayNum.toString(), fontSize = 15.sp, 
                                    fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.Normal, 
                                    color = if (isSelected) Color.White else if (isToday) AppleRed else PrimaryText 
                                )
                                Text(lunarText, fontSize = 9.sp, color = if (isSelected) Color.White.copy(alpha=0.9f) else SecondaryText)
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun buildMonthGrid(year: Int, month: Int): List<Long?> {
    val cal = Calendar.getInstance().apply { clear(); set(year, month, 1) }
    val offset = when (cal.get(Calendar.DAY_OF_WEEK)) {
        Calendar.SUNDAY -> 0; Calendar.MONDAY -> 1; Calendar.TUESDAY -> 2
        Calendar.WEDNESDAY -> 3; Calendar.THURSDAY -> 4; Calendar.FRIDAY -> 5; else -> 6
    }
    val daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
    val grid = mutableListOf<Long?>()
    repeat(offset) { grid.add(null) }
    for (day in 1..daysInMonth) {
        cal.set(year, month, day, 0, 0, 0); cal.set(Calendar.MILLISECOND, 0)
        grid.add(cal.timeInMillis)
    }
    while (grid.size % 7 != 0) grid.add(null)
    return grid
}

fun startOfDay(millis: Long): Long {
    val cal = Calendar.getInstance().apply { timeInMillis = millis }
    cal.set(Calendar.HOUR_OF_DAY, 0); cal.set(Calendar.MINUTE, 0)
    cal.set(Calendar.SECOND, 0); cal.set(Calendar.MILLISECOND, 0)
    return cal.timeInMillis
}

fun isSameDay(a: Long, b: Long): Boolean = startOfDay(a) == startOfDay(b)

private fun getLunarText(year: Int, month: Int, day: Int): String {
    return try {
        val cal = android.icu.util.ChineseCalendar()
        val gregorian = Calendar.getInstance().apply { clear(); set(year, month - 1, day) }
        cal.timeInMillis = gregorian.timeInMillis
        val lunarDay = cal.get(android.icu.util.ChineseCalendar.DAY_OF_MONTH)
        val isLeap = cal.get(android.icu.util.ChineseCalendar.IS_LEAP_MONTH) == 1
        val dayNames = arrayOf("初一", "初二", "初三", "初四", "初五", "初六", "初七", "初八", "初九", "初十", "十一", "十二", "十三", "十四", "十五", "十六", "十七", "十八", "十九", "二十", "廿一", "廿二", "廿三", "廿四", "廿五", "廿六", "廿七", "廿八", "廿九", "三十")
        val monthNames = arrayOf("正月", "二月", "三月", "四月", "五月", "六月", "七月", "八月", "九月", "十月", "冬月", "腊月")
        val lunarMonth = cal.get(android.icu.util.ChineseCalendar.MONTH)
        if (lunarDay == 1) (if (isLeap) "闰" else "") + monthNames[lunarMonth] else dayNames[lunarDay - 1]
    } catch (e: Exception) {
        ""
    }
}

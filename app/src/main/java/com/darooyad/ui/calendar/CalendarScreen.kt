package com.darooyad.ui.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.darooyad.data.model.DoseLog
import com.darooyad.data.repository.MedicineRepository
import com.darooyad.ui.theme.SuccessGreen
import com.darooyad.ui.theme.WarningAmber
import com.darooyad.ui.theme.DangerRed
import com.darooyad.util.CalendarCell
import com.darooyad.util.JalaliCalendar
import com.darooyad.util.JalaliConverter
import com.darooyad.util.JalaliDate
import com.darooyad.util.TimeUtil
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(
    repository: MedicineRepository,
    modifier: Modifier = Modifier
) {
    val today = remember { JalaliConverter.today() }
    var currentMonth by remember { mutableStateOf(JalaliDate(today.year, today.month, 1)) }
    var selectedDate by remember { mutableStateOf(today) }
    val doses by repository.getDosesForDate(selectedDate).collectAsState(initial = emptyList())

    // Fetch all month doses for day coloring
    val monthStart = currentMonth
    val monthEnd = JalaliDate(
        currentMonth.year, currentMonth.month,
        JalaliConverter.monthLength(currentMonth.year, currentMonth.month)
    )
    val monthDoses by repository.getDosesForRange(monthStart, monthEnd).collectAsState(initial = emptyList())

    val grid = remember(currentMonth.year, currentMonth.month) {
        JalaliCalendar.monthGrid(currentMonth.year, currentMonth.month, today)
    }

    // Build a map of dateKey -> adherence status color
    val dayStatusMap = remember(monthDoses) {
        monthDoses.groupBy { it.dateKey }.mapValues { (_, logs) ->
            val total = logs.size
            val taken = logs.count { it.status == DoseLog.DoseStatus.TAKEN }
            when {
                total == 0 -> null
                taken == total -> "all_taken"
                taken > 0 -> "partial"
                else -> "all_missed"
            }
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            LargeTopAppBar(
                title = {
                    Text(
                        "تقویم شمسی",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                },
                colors = TopAppBarDefaults.largeTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            // Month navigation
            MonthNavigator(currentMonth = currentMonth, onPrev = {
                currentMonth = JalaliCalendar.addMonths(currentMonth, -1)
            }, onNext = {
                currentMonth = JalaliCalendar.addMonths(currentMonth, 1)
            })

            Spacer(Modifier.height(12.dp))

            // Weekday headers
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                JalaliConverter.weekDaysShort.forEach { day ->
                    Text(
                        text = day,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Spacer(Modifier.height(4.dp))

            // Calendar grid
            CalendarGrid(
                grid = grid,
                dayStatusMap = dayStatusMap,
                selectedDate = selectedDate,
                onDayClick = { date -> if (date != null) selectedDate = date }
            )

            Spacer(Modifier.height(20.dp))

            // Selected day header
            Text(
                text = JalaliConverter.formatLong(selectedDate),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            // Selected day dose details
            if (doses.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "دارویی برای این روز ثبت نشده",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                val groupedDoses = doses.sortedBy { it.scheduledTime }
                    .groupBy { TimeUtil.bucketLabel(doseTimeOfDay(it)) }

                groupedDoses.forEach { (bucket, bucketDoses) ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "${TimeUtil.bucketIcon(doseTimeOfDay(bucketDoses.first()))} $bucket",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    bucketDoses.forEach { dose ->
                        val statusText = when (dose.status) {
                            DoseLog.DoseStatus.TAKEN -> "✅ مصرف شد"
                            DoseLog.DoseStatus.MISSED -> "❌ مصرف نشد"
                            DoseLog.DoseStatus.SNOOZED -> "⏰ تعویق یافت"
                            DoseLog.DoseStatus.PENDING -> "⏳ در انتظار"
                        }
                        val statusColor = when (dose.status) {
                            DoseLog.DoseStatus.TAKEN -> SuccessGreen
                            DoseLog.DoseStatus.MISSED -> DangerRed
                            DoseLog.DoseStatus.SNOOZED -> WarningAmber
                            DoseLog.DoseStatus.PENDING -> MaterialTheme.colorScheme.onSurfaceVariant
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp, horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = " ${JalaliConverter.toPersianDigits(doseTimeOfDay(dose))}",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Spacer(Modifier.weight(1f))
                            Text(
                                text = statusText,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = statusColor
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(40.dp))
        }
    }
}

@Composable
private fun MonthNavigator(
    currentMonth: JalaliDate,
    onPrev: () -> Unit,
    onNext: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onPrev) {
            Icon(
                Icons.Rounded.ChevronRight,
                contentDescription = "ماه قبل",
                modifier = Modifier.size(32.dp)
            )
        }
        Spacer(Modifier.width(16.dp))
        Text(
            text = "${JalaliConverter.months[currentMonth.month - 1]} ${JalaliConverter.toPersianDigits(currentMonth.year.toString())}",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(Modifier.width(16.dp))
        IconButton(onClick = onNext) {
            Icon(
                Icons.Rounded.ChevronLeft,
                contentDescription = "ماه بعد",
                modifier = Modifier.size(32.dp)
            )
        }
    }
}

@Composable
private fun CalendarGrid(
    grid: List<CalendarCell?>,
    dayStatusMap: Map<String, String?>,
    selectedDate: JalaliDate,
    onDayClick: (JalaliDate?) -> Unit
) {
    // Show 6 rows (42 cells) using a simple Column of Rows
    grid.chunked(7).forEach { rowCells ->
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 2.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            rowCells.forEach { cell ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .aspectRatio(1f)
                        .clip(CircleShape)
                        .then(
                            if (cell != null) Modifier.clickable { onDayClick(cell.date) }
                            else Modifier
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (cell != null && cell.isCurrentMonth) {
                        val isSelected = cell.date == selectedDate
                        val bg = when {
                            cell.isToday -> MaterialTheme.colorScheme.primary
                            isSelected -> MaterialTheme.colorScheme.primaryContainer
                            else -> Color.Transparent
                        }
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(bg, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            // Status indicator dot
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = JalaliConverter.toPersianDigits(cell.day.toString()),
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = when {
                                        cell.isToday -> MaterialTheme.colorScheme.onPrimary
                                        isSelected -> MaterialTheme.colorScheme.onPrimaryContainer
                                        else -> MaterialTheme.colorScheme.onSurface
                                    }
                                )
                                // Small status dot
                                val statusColor = when (dayStatusMap[cell.date.toKey()]) {
                                    "all_taken" -> SuccessGreen
                                    "partial" -> WarningAmber
                                    "all_missed" -> DangerRed
                                    else -> null
                                }
                                if (statusColor != null) {
                                    Box(
                                        modifier = Modifier
                                            .padding(top = 1.dp)
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(statusColor)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun doseTimeOfDay(dose: DoseLog): String {
    val cal = Calendar.getInstance().apply { timeInMillis = dose.scheduledTime }
    val h = cal.get(Calendar.HOUR_OF_DAY)
    val m = cal.get(Calendar.MINUTE)
    return "%02d:%02d".format(h, m)
}

package com.darooyad.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.darooyad.data.model.DoseLog
import com.darooyad.data.repository.MedicineRepository
import com.darooyad.ui.components.DoseCard
import com.darooyad.ui.components.EmptyState
import com.darooyad.ui.components.doseTimeLabel
import com.darooyad.ui.theme.SuccessGreen
import com.darooyad.ui.theme.WarningAmber
import com.darooyad.util.JalaliConverter
import com.darooyad.util.JalaliDate
import com.darooyad.util.TimeUtil
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    repository: MedicineRepository,
    onAddMedicine: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    val medicines by repository.getAllActive().collectAsState(initial = emptyList())
    val today = remember { JalaliConverter.today() }
    val todayKey = remember { today.toKey() }
    val doses by repository.getDosesForDate(today).collectAsState(initial = emptyList())

    // Ensure today's dose logs exist
    LaunchedEffect(medicines) {
        repository.ensureTodayDoses(medicines)
    }

    // Group doses by time bucket
    val grouped = remember(doses) {
        doses
            .sortedBy { it.scheduledTime }
            .groupBy { TimeUtil.bucketLabel(doseTimeLabel(it)) }
    }

    val totalDoses = doses.size
    val takenDoses = doses.count { it.status == DoseLog.DoseStatus.TAKEN }
    val progress = if (totalDoses > 0) takenDoses.toFloat() / totalDoses else 0f

    // Auto-miss logic
    LaunchedEffect(doses) {
        val now = System.currentTimeMillis()
        doses.filter { it.status == DoseLog.DoseStatus.PENDING && it.scheduledTime < now - 30 * 60 * 1000 }
            .forEach { repository.markDoseMissed(it.id) }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            LargeTopAppBar(
                title = {
                    Column {
                        Text(
                            "سلام! 😊",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            JalaliConverter.formatLong(today),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                colors = TopAppBarDefaults.largeTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddMedicine,
                shape = CircleShape,
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "افزودن دارو")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            // Progress card
            ProgressCard(taken = takenDoses, total = totalDoses, progress = progress)

            Spacer(Modifier.height(20.dp))

            if (grouped.isEmpty()) {
                EmptyState(
                    title = "امروز دارویی ندارید",
                    subtitle = "با دکمه + داروی جدید اضافه کنید"
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    grouped.forEach { (bucket, bucketDoses) ->
                        item {
                            TimeBucketHeader(
                                icon = TimeUtil.bucketIcon(doseTimeLabel(bucketDoses.first())),
                                label = bucket
                            )
                        }
                        items(bucketDoses, key = { it.id }) { dose ->
                            val med = medicines.find { it.id == dose.medicineId }
                            if (med != null) {
                                DoseCard(
                                    medicine = med,
                                    dose = dose,
                                    onTake = {
                                        scope.launch {
                                            if (dose.status == DoseLog.DoseStatus.MISSED) {
                                                repository.markDoseTaken(dose.id)
                                            } else {
                                                repository.markDoseTaken(dose.id)
                                            }
                                        }
                                    }
                                )
                            }
                        }
                        item { Spacer(Modifier.height(8.dp)) }
                    }
                    item { Spacer(Modifier.height(80.dp)) }
                }
            }
        }
    }
}

@Composable
private fun ProgressCard(taken: Int, total: Int, progress: Float) {
    val persianTaken = JalaliConverter.toPersianDigits(taken.toString())
    val persianTotal = JalaliConverter.toPersianDigits(total.toString())

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Circular progress indicator
            val trackColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.15f)
            Box(contentAlignment = Alignment.Center) {
                androidx.compose.foundation.Canvas(
                    modifier = Modifier.size(64.dp)
                ) {
                    val strokeWidth = 6.dp.toPx()
                    val r = size.minDimension / 2 - strokeWidth / 2
                    // Background circle
                    drawCircle(
                        color = trackColor,
                        radius = r,
                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = strokeWidth)
                    )
                    // Progress arc
                    drawArc(
                        color = SuccessGreen,
                        startAngle = -90f,
                        sweepAngle = 360f * progress,
                        useCenter = false,
                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = strokeWidth)
                    )
                }
                Text(
                    text = "${(progress * 100).toInt()}%",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = SuccessGreen
                )
            }

            Spacer(Modifier.width(16.dp))

            Column {
                Text(
                    text = "وضعیت امروز",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "$persianTaken از $persianTotal دارو مصرف شد",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun TimeBucketHeader(icon: String, label: String) {
    Row(
        modifier = Modifier.padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = icon, style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.width(8.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
    Spacer(Modifier.height(4.dp))
}

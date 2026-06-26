package com.darooyad.ui.medications

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.darooyad.data.model.Medicine
import com.darooyad.data.repository.MedicineRepository
import com.darooyad.ui.components.BigPrimaryButton
import com.darooyad.ui.components.BigSecondaryButton
import com.darooyad.ui.theme.medColor
import com.darooyad.util.JalaliConverter
import kotlinx.coroutines.launch

private val PRESET_TIMES = listOf(
    "07:00", "08:00", "09:00", "10:00", "11:00", "12:00",
    "13:00", "14:00", "16:00", "18:00", "20:00", "21:00", "22:00"
)

private val WEEK_DAYS = listOf("شنبه", "یکشنبه", "دوشنبه", "سه‌شنبه", "چهارشنبه", "پنج‌شنبه", "جمعه")

private val PRESET_COLORS = listOf(0, 1, 2, 3, 4, 5, 6, 7) // indices into medColor

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddMedicineScreen(
    repository: MedicineRepository,
    medicineId: Long,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()

    var name by remember { mutableStateOf("") }
    var dosage by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var selectedTimes by remember { mutableStateListOf<String>() }
    var frequency by remember { mutableIntStateOf(0) } // 0=daily, 1=specific days, 2=as needed
    var selectedDays by remember { mutableStateListOf<Int>() }
    var selectedColor by remember { mutableIntStateOf(0) }

    val isEditing = medicineId > 0

    // Load existing data if editing
    LaunchedEffect(medicineId) {
        if (medicineId > 0) {
            val med = repository.getById(medicineId)
            if (med != null) {
                name = med.name
                dosage = med.dosage
                notes = med.notes
                selectedTimes.clear()
                selectedTimes.addAll(med.times)
                frequency = when (med.frequency) {
                    Medicine.Frequency.DAILY -> 0
                    Medicine.Frequency.SPECIFIC_DAYS -> 1
                    Medicine.Frequency.AS_NEEDED -> 2
                }
                selectedDays.clear()
                selectedDays.addAll(med.daysOfWeek)
                selectedColor = med.pillIcon
            }
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        if (isEditing) "ویرایش دارو" else "افزودن دارو",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleLarge
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Rounded.ArrowBack, contentDescription = "بازگشت")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Step 1: Name
            SectionHeader(title = "نام و مقدار دارو")
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("نام دارو", style = MaterialTheme.typography.bodyMedium) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                textStyle = MaterialTheme.typography.bodyLarge
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = dosage,
                onValueChange = { dosage = it },
                label = { Text("مقدار مصرف (مثلاً ۱ قرص ۵۰۰ میلی‌گرم)", style = MaterialTheme.typography.bodyMedium) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                textStyle = MaterialTheme.typography.bodyLarge
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("توضیحات (اختیاری)", style = MaterialTheme.typography.bodyMedium) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                textStyle = MaterialTheme.typography.bodyLarge,
                minLines = 2
            )

            // Step 2: Color picker
            SectionHeader(title = "رنگ دارو")
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                PRESET_COLORS.forEach { idx ->
                    val c = medColor(idx)
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(c)
                            .then(
                                if (idx == selectedColor) Modifier.border(
                                    4.dp,
                                    MaterialTheme.colorScheme.onSurface,
                                    CircleShape
                                ) else Modifier
                            )
                            .clickable { selectedColor = idx },
                        contentAlignment = Alignment.Center
                    ) {
                        if (idx == selectedColor) {
                            Icon(Icons.Rounded.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(24.dp))
                        }
                    }
                }
            }

            // Step 3: Frequency
            SectionHeader(title = "فرکانس مصرف")
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                listOf("روزانه", "روزهای خاص", "در صورت نیاز").forEachIndexed { index, label ->
                    SegmentedButton(
                        selected = frequency == index,
                        onClick = { frequency = index },
                        shape = SegmentedButtonDefaults.itemShape(index, 3)
                    ) {
                        Text(label, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }

            // Days of week picker (only for SPECIFIC_DAYS)
            if (frequency == 1) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    WEEK_DAYS.forEachIndexed { idx, day ->
                        val isSelected = selectedDays.contains(idx + 1)
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                if (isSelected) selectedDays.remove(idx + 1)
                                else selectedDays.add(idx + 1)
                            },
                            label = { Text(day, style = MaterialTheme.typography.labelMedium) },
                            shape = RoundedCornerShape(14.dp)
                        )
                    }
                }
            }

            // Step 4: Time picker
            if (frequency != 2) {
                SectionHeader(title = "ساعت‌های مصرف")
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    PRESET_TIMES.chunked(4).forEach { row ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            row.forEach { time ->
                                val isSelected = selectedTimes.contains(time)
                                val timeLabel = JalaliConverter.toPersianDigits(time)
                                OutlinedButton(
                                    onClick = {
                                        if (isSelected) selectedTimes.remove(time)
                                        else selectedTimes.add(time)
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.weight(1f),
                                    colors = if (isSelected) ButtonDefaults.outlinedButtonColors(
                                        containerColor = MaterialTheme.colorScheme.primaryContainer
                                    ) else ButtonDefaults.outlinedButtonColors()
                                ) {
                                    Text(
                                        timeLabel,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // Save / Cancel buttons
            BigPrimaryButton(
                text = "ذخیره",
                onClick = {
                    if (name.isNotBlank() && dosage.isNotBlank()) {
                        scope.launch {
                            val med = Medicine(
                                id = if (isEditing) medicineId else 0,
                                name = name.trim(),
                                dosage = dosage.trim(),
                                times = selectedTimes,
                                frequency = when (frequency) {
                                    0 -> Medicine.Frequency.DAILY
                                    1 -> Medicine.Frequency.SPECIFIC_DAYS
                                    else -> Medicine.Frequency.AS_NEEDED
                                },
                                daysOfWeek = selectedDays,
                                notes = notes.trim(),
                                pillIcon = selectedColor,
                                isActive = true
                            )
                            if (isEditing) repository.update(med) else repository.insert(med)
                            onBack()
                        }
                    }
                }
            )
            Spacer(Modifier.height(8.dp))
            BigSecondaryButton(
                text = "انصراف",
                onClick = onBack
            )

            Spacer(Modifier.height(40.dp))
        }
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary
    )
    Spacer(Modifier.height(8.dp))
}

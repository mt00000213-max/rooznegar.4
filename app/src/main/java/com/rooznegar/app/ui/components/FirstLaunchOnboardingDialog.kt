package com.rooznegar.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.rooznegar.app.calendar.PrayerTimesCalculator
import com.rooznegar.app.calendar.TripleCalendar
import com.rooznegar.app.model.AppSettings

@Composable
fun FirstLaunchOnboardingDialog(
    settings: AppSettings,
    onComplete: (AppSettings) -> Unit
) {
    var name by remember { mutableStateOf(settings.userName) }
    var cityId by remember { mutableStateOf(settings.prayerCityId) }
    var cityQuery by remember { mutableStateOf("") }
    var showCityList by remember { mutableStateOf(false) }
    var primaryCal by remember { mutableStateOf(settings.primaryCalendar) }
    var gender by remember { mutableStateOf(settings.userGender) }
    var cycleLenText by remember { mutableStateOf(settings.cycleLengthDays.toString()) }
    var cycleDayText by remember { mutableStateOf("") }

    val selectedCity = remember(cityId) { PrayerTimesCalculator.cityById(cityId) }
    val filteredCities = remember(cityQuery) {
        val q = cityQuery.trim()
        if (q.isEmpty()) PrayerTimesCalculator.cities.take(12)
        else PrayerTimesCalculator.cities.filter { it.nameFa.contains(q) }.take(20)
    }

    Dialog(
        onDismissRequest = { },
        properties = DialogProperties(usePlatformDefaultWidth = false, dismissOnBackPress = false, dismissOnClickOutside = false)
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.primary),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Check, null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(22.dp))
                        }
                        Column {
                            Text("به روزنگار خوش آمدید", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            Text("در چند ثانیه برنامه را برای خودتان آماده کنید.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }

                    // Name
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("نام یا لقب شما", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                            Text("برای سلام‌های روزانه مثل «صبح به‌خیر!» در سربرگ امروز.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            OutlinedTextField(
                                value = name,
                                onValueChange = { name = it },
                                placeholder = { Text("مثلاً: علی، زهرا...") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    // City with search
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("شهر محل سکونت", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                            Text("برای محاسبه دقیق اوقات شرعی و زمان‌بندی سحر و شب.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            OutlinedTextField(
                                value = cityQuery,
                                onValueChange = {
                                    cityQuery = it
                                    showCityList = true
                                },
                                leadingIcon = { Icon(Icons.Default.Search, null, modifier = Modifier.size(18.dp)) },
                                label = { Text("جستجوی شهر (انتخاب فعلی: ${selectedCity.nameFa})") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            AnimatedVisibility(visible = showCityList || cityQuery.isNotBlank()) {
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    filteredCities.forEach { city ->
                                        val sel = city.id == cityId
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = if (sel) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                                            modifier = Modifier.fillMaxWidth().clickable {
                                                cityId = city.id
                                                cityQuery = ""
                                                showCityList = false
                                            }
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(city.nameFa, fontSize = 12.5.sp, fontWeight = if (sel) FontWeight.Bold else FontWeight.Normal)
                                                if (sel) Icon(Icons.Default.Check, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Primary Calendar
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("تقویم اصلی شما", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                            Text("عدد این تقویم در بالای خانه‌های تقویم درشت‌تر نمایش داده می‌شود.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("JALALI" to "شمسی", "HIJRI" to "قمری", "GREGORIAN" to "میلادی").forEach { (k, lbl) ->
                                    FilterChip(
                                        selected = primaryCal == k,
                                        onClick = { primaryCal = k },
                                        label = { Text(lbl, fontSize = 12.sp) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }

                    // Gender & optional women cycle
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("تنظیم پیش‌فرض تقویم بانوان", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("FEMALE" to "خانم", "MALE" to "آقا").forEach { (k, lbl) ->
                                    FilterChip(
                                        selected = gender == k,
                                        onClick = { gender = k },
                                        label = { Text(lbl, fontSize = 12.sp) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                            AnimatedVisibility(visible = gender == "FEMALE") {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(
                                        value = cycleLenText,
                                        onValueChange = { cycleLenText = it.filter(Char::isDigit).take(2) },
                                        label = { Text("طول دوره (روز)") },
                                        placeholder = { Text("۲۸ یا ۳۰") },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        singleLine = true,
                                        modifier = Modifier.weight(1f)
                                    )
                                    OutlinedTextField(
                                        value = cycleDayText,
                                        onValueChange = { cycleDayText = it.filter(Char::isDigit).take(2) },
                                        label = { Text("چندم ماه عادت می‌شوید؟") },
                                        placeholder = { Text("اختیاری") },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        singleLine = true,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }

                    Text(
                        "خیالتان راحت باشد؛ همه این موارد را هر زمان خواستید از داخل تنظیمات تغییر می‌دهید.",
                        fontSize = 11.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    TextButton(
                        onClick = { onComplete(settings.copy(hasSeenOnboarding = true)) },
                        modifier = Modifier.weight(0.4f)
                    ) {
                        Text("بعداً")
                    }
                    Button(
                        onClick = {
                            val isFemale = gender == "FEMALE"
                            val len = cycleLenText.toIntOrNull()?.coerceIn(20, 45) ?: settings.cycleLengthDays
                            val dayOfMonth = cycleDayText.toIntOrNull()?.coerceIn(1, 31)
                            val startKey = if (isFemale && dayOfMonth != null) {
                                val t = TripleCalendar.todayJalali()
                                val maxD = TripleCalendar.jalaliMonthLength(t.year, t.month)
                                t.copy(day = dayOfMonth.coerceAtMost(maxD)).toKey()
                            } else settings.cycleStartDateKey
                            onComplete(
                                settings.copy(
                                    userName = name.trim(),
                                    prayerCityId = cityId,
                                    primaryCalendar = primaryCal,
                                    userGender = gender,
                                    womenCycleEnabled = isFemale,
                                    cycleLengthDays = len,
                                    cycleStartDateKey = startKey,
                                    hasSeenOnboarding = true
                                )
                            )
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(0.6f).height(48.dp)
                    ) {
                        Text("شروع استفاده", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

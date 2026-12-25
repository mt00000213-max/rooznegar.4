package com.rooznegar.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.rooznegar.app.calendar.TripleCalendar

private data class TourStep(
    val tabIndex: Int,
    val title: String,
    val badge: String,
    val summary: String,
    val tips: List<Pair<String, String>>,
    val icon: ImageVector,
    val accent: Color
)

private val TOUR_STEPS = listOf(
    TourStep(
        tabIndex = 0,
        title = "خوش آمدی به روزنگار",
        badge = "آشنایی سریع",
        summary = "یک دفتر برنامه روزانه، تقویم سه‌گانه و محاسبه نفس کاملاً آفلاین که همه‌چیزت را مرتب نگه می‌دارد.",
        tips = listOf(
            "نوار ۷ روزه بالا" to "امروز همیشه وسط است؛ با لمس روزهای قبل می‌توانی آن‌ها را حتی بعد از بسته شدن ویرایش کنی.",
            "جستجو و تنظیمات" to "آیکون ذره‌بین تمام کارها، یادداشت‌ها و مناسبت‌ها را می‌گردد و چرخ‌دنده ظاهر و پشتیبان را باز می‌کند."
        ),
        icon = Icons.Default.Today,
        accent = Color(0xFF0F766E)
    ),
    TourStep(
        tabIndex = 0,
        title = "اوقات شرعی و بستن روز",
        badge = "صفحه امروز",
        summary = "زمان‌های دقیق روزت و جمع‌بندی پایان شب در یک نگاه در دسترست است.",
        tips = listOf(
            "نوار اوقات شرعی" to "صبح، طلوع، ظهر، غروب، مغرب و نیمه‌شب شرعی را نشان می‌دهد؛ با فلش کنارش شهر و اعلان اذان را عوض کن.",
            "دکمه «بستن و ثبت امروز»" to "کارنامه روزت را ثبت می‌کند و کارهای انجام‌نشده همین امروز را خودکار به «کارهای عقب‌افتاده» می‌برد."
        ),
        icon = Icons.Default.Schedule,
        accent = Color(0xFF0369A1)
    ),
    TourStep(
        tabIndex = 0,
        title = "کارهای عقب‌افتاده و محافظ زنجیره",
        badge = "مدیریت هوشمند",
        summary = "هیچ کار مهمی گم نمی‌شود و هیچ روز بیماری رکوردت را نمی‌سوزاند.",
        tips = listOf(
            "تعیین تکلیف گروهی" to "چند کار عقب‌افتاده را تیک بزن و یکجا «انجام شد»، «انجام نشد» یا به امروز/فردا/تاریخ دلخواه منتقل کن.",
            "دکمه «استراحت»" to "روی کارهای تکرارشونده بزن تا آن روز رکورد (زنجیره) انجام کارت محفوظ بماند."
        ),
        icon = Icons.Default.DoneAll,
        accent = Color(0xFFB45309)
    ),
    TourStep(
        tabIndex = 1,
        title = "تقویم سه‌گانه و مناسبت‌ها",
        badge = "صفحه تقویم",
        summary = "تاریخ شمسی، میلادی و قمری با نمایش تمیز مناسبت‌ها و دفترچه یادداشت‌ها.",
        tips = listOf(
            "ورق زدن ماه‌ها" to "انگشتت را روی تقویم به چپ یا راست بکش؛ روزهای تعطیل رسمی با رنگ قرمز مشخص می‌شوند.",
            "کشوی مناسبت‌ها" to "بالای کارهای هر روز یک کشوی جمع‌وجور برای مناسبت‌هاست؛ مناسبت‌های جهانی و انقلاب از تنظیمات فعال می‌شوند."
        ),
        icon = Icons.Default.CalendarMonth,
        accent = Color(0xFF4338CA)
    ),
    TourStep(
        tabIndex = 2,
        title = "خودنگار: مشارطه، مراقبه، محاسبه",
        badge = "رشد فردی",
        summary = "ساده و بدون شلوغی؛ صبح عهد ببند، طول روز حواست باشد و شب در چند ثانیه جمع‌بندی کن.",
        tips = listOf(
            "ثبت سریع در محاسبه" to "هر عهد فقط دکمه‌های اصلی خودش را نشان می‌دهد؛ بخش یادداشت علت و جبران (معاتبه) داخل کشوی کوچک «جزئیات» است.",
            "مدل‌های عهد" to "بله/خیر، تعدادی یا زمانی، تَرکی (با شمارنده لغزش) و کیفی ۱ تا ۵."
        ),
        icon = Icons.Default.SelfImprovement,
        accent = Color(0xFF7C3AED)
    ),
    TourStep(
        tabIndex = 3,
        title = "آمار، ویجت‌ها و پشتیبان‌گیری",
        badge = "گزارش و امنیت",
        summary = "پیشرفتت را شفاف ببین و خیالت از بابت اطلاعاتت راحت باشد.",
        tips = listOf(
            "۳ مدل ویجت صفحه اصلی" to "از منوی ویجت‌های گوشی می‌توانی ویجت کامل کارها، ویجت خلاصه درصد، یا ویجت اوقات شرعی را بگذاری.",
            "پشتیبان‌گیری در تنظیمات" to "هر وقت خواستی یک فایل پشتیبان بگیر و روی هر گوشی دیگری دوباره بازیابی کن."
        ),
        icon = Icons.Default.BarChart,
        accent = Color(0xFF15803D)
    )
)

@Composable
fun OnboardingTourDialog(
    onSwitchTab: (Int) -> Unit,
    onFinish: () -> Unit
) {
    var stepIndex by remember { mutableIntStateOf(0) }
    val step = TOUR_STEPS[stepIndex]

    LaunchedEffect(stepIndex) {
        onSwitchTab(step.tabIndex)
    }

    Dialog(
        onDismissRequest = onFinish,
        properties = DialogProperties(usePlatformDefaultWidth = false, dismissOnClickOutside = false)
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 22.dp),
                contentAlignment = Alignment.BottomCenter
            ) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, step.accent.copy(alpha = 0.35f)),
                    tonalElevation = 10.dp,
                    shadowElevation = 14.dp
                ) {
                    Column(modifier = Modifier.fillMaxWidth().padding(18.dp)) {
                        // Top bar: badge + skip
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(step.accent.copy(alpha = 0.12f))
                                    .padding(horizontal = 10.dp, vertical = 3.dp)
                            ) {
                                Text(step.badge, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = step.accent)
                            }
                            TextButton(onClick = onFinish, contentPadding = PaddingValues(horizontal = 6.dp)) {
                                Text("بستن راهنما", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(step.accent.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(step.icon, contentDescription = null, tint = step.accent, modifier = Modifier.size(24.dp))
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(step.title, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(step.summary, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, lineHeight = 18.sp)
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            step.tips.forEach { (head, desc) ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                                        Text(head, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = step.accent)
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(desc, fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurface, lineHeight = 17.sp)
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                                TOUR_STEPS.indices.forEach { idx ->
                                    Box(
                                        modifier = Modifier
                                            .height(6.dp)
                                            .width(if (idx == stepIndex) 18.dp else 6.dp)
                                            .clip(RoundedCornerShape(3.dp))
                                            .background(if (idx == stepIndex) step.accent else MaterialTheme.colorScheme.outline)
                                    )
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    "${TripleCalendar.toPersianDigits(stepIndex + 1)}/${TripleCalendar.toPersianDigits(TOUR_STEPS.size)}",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (stepIndex > 0) {
                                    OutlinedButton(
                                        onClick = { stepIndex -= 1 },
                                        shape = RoundedCornerShape(12.dp),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                    ) { Text("قبلی", fontSize = 12.sp) }
                                }
                                Button(
                                    onClick = {
                                        if (stepIndex < TOUR_STEPS.lastIndex) stepIndex += 1 else onFinish()
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = step.accent),
                                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp)
                                ) {
                                    Text(if (stepIndex < TOUR_STEPS.lastIndex) "بعدی" else "شروع", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

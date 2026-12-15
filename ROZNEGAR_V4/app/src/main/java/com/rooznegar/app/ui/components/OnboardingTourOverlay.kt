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
    val subtitle: String,
    val points: List<String>,
    val icon: ImageVector
)

private val TOUR_STEPS = listOf(
    TourStep(
        tabIndex = 0,
        title = "خوش آمدی به روزنگار!",
        subtitle = "صفحه «امروز» — مدیریت کارهای روزانه و جمع‌بندی روز",
        points = listOf(
            "در بالای صفحه تاریخ شمسی، میلادی و قمری و مناسبت‌های امروز را می‌بینی.",
            "با دکمه «بستن و ثبت امروز» کارنامه و آمار روزت نهایی می‌شود (و هر وقت بخواهی قابل بازگشایی است).",
            "آیکون ذره‌بین بالای صفحه جستجوی سراسری بین تمام کارها، یادداشت‌ها و مناسبت‌ها را باز می‌کند."
        ),
        icon = Icons.Default.Today
    ),
    TourStep(
        tabIndex = 0,
        title = "امکانات هوشمند صفحه امروز",
        subtitle = "کار عمیق، کارهای عقب‌افتاده و محافظ زنجیره",
        points = listOf(
            "در بخش «کار عمیق» می‌توانی زمان‌سنج تمرکز بگذاری و دقیقه‌اش در آمار ثبت شود.",
            "کارهای انجام‌نشده روزهای قبل (حتی کارهای تکرارشونده) با ۳ گزینه «انجام شد»، «انجام نشد» و «انتقال» و انتخاب گروهی در کشوی عقب‌افتاده جمع می‌شوند.",
            "برای کارهای تکرارشونده دکمه «استراحت» وجود دارد تا در روزهای بیماری یا عذر، رکورد زنجیره‌ات نسوزد."
        ),
        icon = Icons.Default.Timer
    ),
    TourStep(
        tabIndex = 1,
        title = "صفحه «تقویم» سه‌گانه و دفترچه‌ها",
        subtitle = "برنامه‌ریزی آینده، مناسبت‌ها و یادداشت‌ها",
        points = listOf(
            "با کشیدن انگشت به چپ یا راست بین ماه‌ها جابه‌جا شو؛ روزهای تعطیل رسمی با رنگ قرمز مشخص شده‌اند.",
            "با زدن هر روز، یک کشوی کوچک و بسته برای «مناسبت‌های رسمی» بالای لیست کارهای آن روز قرار دارد.",
            "از آیکون دفترچه در بالا می‌توانی یادداشت‌های رنگی و از دکمه + کار یا پروژه جدید بسازی."
        ),
        icon = Icons.Default.CalendarMonth
    ),
    TourStep(
        tabIndex = 2,
        title = "صفحه «خودنگار» — مراقبت از عهدها",
        subtitle = "مشارطه صبح، مراقبه طول روز و محاسبه شب",
        points = listOf(
            "در تب «مشارطه» عهدهای اخلاقی یا عبادی خودت را (بله/خیر، تعدادی، تَرکی یا کیفی) تعریف و مرور کن.",
            "در «مراقبه» یادداشت‌های کوتاه طول روز را ثبت کن و در «محاسبه» پایان روز را ببند؛ اگر روزی به حد کف نرسیدی می‌توانی جبران (معاتبه) برای فردا بگذاری."
        ),
        icon = Icons.Default.SelfImprovement
    ),
    TourStep(
        tabIndex = 3,
        title = "صفحه «آمار» و «تنظیمات»",
        subtitle = "رصد پیشرفت، پشتیبان‌گیری و شخصی‌سازی",
        points = listOf(
            "در بخش «آمار» نمودار پیشرفت کارها، نمازها، حال‌وهوا، کار عمیق و عهدهای خودنگار را در بازه‌های مختلف ببین.",
            "از تنظیمات (چرخ‌دنده بالای صفحه امروز) می‌توانی تم رنگی، گردی گوشه کارت‌ها، اعلان‌ها و پشتیبان‌گیری/بازیابی فایل را مدیریت کنی یا همین راهنما را دوباره ببینی."
        ),
        icon = Icons.Default.BarChart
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
                    .padding(horizontal = 16.dp, vertical = 24.dp),
                contentAlignment = Alignment.BottomCenter
            ) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                    tonalElevation = 10.dp,
                    shadowElevation = 12.dp
                ) {
                    Column(modifier = Modifier.fillMaxWidth().padding(18.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(step.icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
                                }
                                Column {
                                    Text(step.title, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                    Text(step.subtitle, fontSize = 11.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Medium)
                                }
                            }
                            TextButton(onClick = onFinish, contentPadding = PaddingValues(horizontal = 6.dp)) {
                                Text("رد کردن", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                            step.points.forEach { pt ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .padding(top = 6.dp)
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.primary)
                                    )
                                    Text(pt, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface, lineHeight = 20.sp)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
                                TOUR_STEPS.indices.forEach { idx ->
                                    Box(
                                        modifier = Modifier
                                            .height(6.dp)
                                            .width(if (idx == stepIndex) 18.dp else 6.dp)
                                            .clip(RoundedCornerShape(3.dp))
                                            .background(if (idx == stepIndex) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline)
                                    )
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    "${TripleCalendar.toPersianDigits(stepIndex + 1)} از ${TripleCalendar.toPersianDigits(TOUR_STEPS.size)}",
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
                                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp)
                                ) {
                                    Text(if (stepIndex < TOUR_STEPS.lastIndex) "بعدی" else "شروع کار با برنامه", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

package com.rooznegar.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

val CURRENT_WHATS_NEW_ITEMS = listOf(
    "اضافه شدن ۱۵ فونت فارسی جدید (دوران، ابار، ری، نیان، آن، کارا، توده، پارسا، منشور، هستی، آی‌بی‌ام پلکس، ایران‌نازلی، بی نازلی، نور نازلی و میرعماد) با فونت پیش‌فرض دوران برای نصب اول",
    "ادغام پوسته‌ها و پالت‌ها در ۲ بخش مستقل: حالت نمایش (روشن/تاریک/سیستم) و ۴۸ پالت رنگی کاملاً متنوع (۹۶ ترکیب)",
    "اصلاح کامل حالت تاریک روی همه ۴۸ پالت رنگی با حفظ مستقلِ گرما (گرم / متعادل / سرد)",
    "بهبود سرعت و روانی اسکرول صفحه امروز و رفع گیر لحظه‌ای عکس سربرگ",
    "نقشه حرارتی ۶ ماهه (۱۸۲ روز) با اسکرول افقی نرم در بخش آمار",
    "پنجره کامل ساخت عهد هنگام افزودن اعمال شب به مشارطه، دکمه ثابت «ثبت و بستن» و تب پیش‌فرض اعمال و اذکار",
    "متن کامل سه‌آیه‌ای آیت‌الکرسی بدون بریدگی با دکمه روشن/خاموش ترجمه",
    "رفع مشکلات دفترچه یادداشت (فاصله امن دکمه‌ها، اسکرول خودکار با کیبورد و ترکیب متن + چک‌لیست)"
)

@Composable
fun WhatsNewDialog(
    versionName: String,
    items: List<String> = CURRENT_WHATS_NEW_ITEMS,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth(0.92f)
                    .widthIn(max = 460.dp)
                    .heightIn(max = 560.dp),
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 6.dp,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp)
                        )
                        Column {
                            Text(
                                "تازه‌های این نسخه",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "نسخه $versionName",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    HorizontalDivider(thickness = 0.6.dp, color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))

                    Column(
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items.forEachIndexed { idx, line ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Text(
                                    "•",
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                )
                                Text(
                                    line,
                                    style = MaterialTheme.typography.bodyMedium,
                                    lineHeight = 22.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    Button(
                        onClick = onDismiss,
                        modifier = Modifier.fillMaxWidth().height(46.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("متوجه شدم", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                }
            }
        }
    }
}

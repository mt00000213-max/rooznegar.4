package com.rooznegar.app.widget

import android.appwidget.AppWidgetManager
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rooznegar.app.data.TaskRepository
import com.rooznegar.app.ui.theme.RoozNegarTheme
import com.rooznegar.app.model.ThemeMode
import androidx.compose.foundation.isSystemInDarkTheme

class WidgetConfigActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val appWidgetId = intent?.extras?.getInt(
            AppWidgetManager.EXTRA_APPWIDGET_ID,
            AppWidgetManager.INVALID_APPWIDGET_ID
        ) ?: AppWidgetManager.INVALID_APPWIDGET_ID

        setResult(RESULT_CANCELED)
        val initial = WidgetConfigStore.load(this, appWidgetId)
        val settings = TaskRepository(this).settings.value

        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                RoozNegarTheme(
                    palette = settings.themePalette,
                    darkMode = when (settings.themeMode) { ThemeMode.LIGHT -> false; ThemeMode.DARK -> true; ThemeMode.SYSTEM -> isSystemInDarkTheme() },
                    fontScale = settings.fontScale,
                    fontStyle = settings.fontStyle
                ) {
                    var cfg by remember { mutableStateOf(initial) }
                    val bgSwatches = listOf(
                        "#FAF6F0" to "کاغذ گرم",
                        "#FFFFFF" to "سفید",
                        "#1E1A17" to "تیره گرم",
                        "#101820" to "سرمه‌ای شب",
                        "#EEF4F0" to "سبز ملایم",
                        "#F9EFEA" to "آجری لطیف"
                    )
                    val accentSwatches = listOf(
                        "#B65C40" to "آجری",
                        "#2D6A5F" to "سبز",
                        "#3E5C80" to "آبی",
                        "#8B5E83" to "بنفش",
                        "#B47B2A" to "کهربایی",
                        "#2C2A28" to "ذغالی"
                    )
                    val textSwatches = listOf(
                        "#221C17" to "تیره",
                        "#F5EFE8" to "روشن",
                        "#4B4037" to "قهوه‌ای ملایم"
                    )

                    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                        Column(
                            modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing).padding(18.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(
                                modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Text("شخصی‌سازی ویجت روزنگار", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)

                                // Live mini preview
                                val prevBg = Color(cfg.bgColorWithAlpha())
                                val prevAccent = Color(cfg.accentColor())
                                val prevText = Color(cfg.textColor())
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = prevBg,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                            Text("روزنگار — پیش‌نمایش زنده", color = prevAccent, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                            Box(modifier = Modifier.size(18.dp).clip(CircleShape).background(prevAccent.copy(alpha = 0.2f)))
                                        }
                                        Text("نمونه وظیفه امروز", color = prevText, fontSize = 12.5.sp, fontWeight = FontWeight.Medium)
                                        if (cfg.showSubtitle) {
                                            Text("زیرنویس تاریخ و آمار نمایش داده می‌شود", color = prevText.copy(alpha = 0.72f), fontSize = 10.5.sp)
                                        }
                                    }
                                }

                                Text("رنگ پس‌زمینه ویجت", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    bgSwatches.forEach { (hex, lbl) ->
                                        val sel = cfg.bgColorHex.equals(hex, ignoreCase = true)
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            modifier = Modifier.clickable {
                                                val autoText = if (hex == "#1E1A17" || hex == "#101820") "#F5EFE8" else "#221C17"
                                                cfg = cfg.copy(bgColorHex = hex, textColorHex = autoText)
                                            }
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(34.dp)
                                                    .clip(CircleShape)
                                                    .background(Color(android.graphics.Color.parseColor(hex)))
                                                    .border(if (sel) 2.5.dp else 0.8.dp, if (sel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline, CircleShape),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                if (sel) Icon(Icons.Default.Check, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                                            }
                                            Text(lbl, fontSize = 9.sp)
                                        }
                                    }
                                }

                                Text("شفافیت پس‌زمینه (${(cfg.bgAlpha * 100).toInt()}٪)", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                Slider(
                                    value = cfg.bgAlpha,
                                    onValueChange = { cfg = cfg.copy(bgAlpha = it.coerceIn(0.25f, 1.0f)) },
                                    valueRange = 0.25f..1.0f
                                )

                                Text("رنگ تاکیدی (تینت)", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    accentSwatches.forEach { (hex, lbl) ->
                                        val sel = cfg.accentColorHex.equals(hex, ignoreCase = true)
                                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable { cfg = cfg.copy(accentColorHex = hex) }) {
                                            Box(
                                                modifier = Modifier
                                                    .size(34.dp)
                                                    .clip(CircleShape)
                                                    .background(Color(android.graphics.Color.parseColor(hex)))
                                                    .border(if (sel) 2.5.dp else 0.dp, MaterialTheme.colorScheme.onSurface, CircleShape),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                if (sel) Icon(Icons.Default.Check, null, tint = Color.White, modifier = Modifier.size(16.dp))
                                            }
                                            Text(lbl, fontSize = 9.sp)
                                        }
                                    }
                                }

                                Text("رنگ متن", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    textSwatches.forEach { (hex, lbl) ->
                                        FilterChip(
                                            selected = cfg.textColorHex.equals(hex, ignoreCase = true),
                                            onClick = { cfg = cfg.copy(textColorHex = hex) },
                                            label = { Text(lbl, fontSize = 11.sp) }
                                        )
                                    }
                                }

                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Text("نمایش جزئیات و زیرنویس در ویجت", fontSize = 12.5.sp)
                                    Switch(checked = cfg.showSubtitle, onCheckedChange = { cfg = cfg.copy(showSubtitle = it) })
                                }
                            }

                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                TextButton(onClick = { finish() }, modifier = Modifier.weight(0.4f)) { Text("انصراف") }
                                Button(
                                    onClick = {
                                        WidgetConfigStore.save(this@WidgetConfigActivity, appWidgetId, cfg)
                                        RoozNegarWidgetProvider.refreshAll(this@WidgetConfigActivity)
                                        if (appWidgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
                                            val resultValue = Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
                                            setResult(RESULT_OK, resultValue)
                                        }
                                        finish()
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.weight(0.6f).height(46.dp)
                                ) { Text("اعمال و ذخیره", fontWeight = FontWeight.Bold) }
                            }
                        }
                    }
                }
            }
        }
    }
}

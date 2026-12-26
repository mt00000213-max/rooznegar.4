package com.rooznegar.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.zIndex
import com.rooznegar.app.R
import java.io.File
import java.io.FileOutputStream
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import android.graphics.Matrix
import androidx.compose.material.icons.filled.RotateRight
import androidx.compose.material.icons.filled.Flip
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Add
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import kotlin.math.max
import androidx.compose.ui.unit.IntSize
import kotlin.math.roundToInt
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import android.app.TimePickerDialog
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.rooznegar.app.calendar.PrayerTimesCalculator
import com.rooznegar.app.calendar.TripleCalendar
import com.rooznegar.app.model.AppSettings
import com.rooznegar.app.model.AppFontStyle
import com.rooznegar.app.model.AppVisualPreset
import com.rooznegar.app.model.LayoutDensity
import com.rooznegar.app.model.SurfaceWarmth
import com.rooznegar.app.model.ThemeMode
import com.rooznegar.app.model.AppThemePalette
import com.rooznegar.app.model.CardVisualStyle
import com.rooznegar.app.ui.theme.fontFamilyForStyle
import com.rooznegar.app.notifications.NotificationScheduler

@Composable
fun SettingsDialog(
    settings: AppSettings,
    onUpdateSettings: (AppSettings) -> Unit,
    onAddQuote: (String) -> Unit,
    onRemoveQuote: (String) -> Unit,
    onTestNotification: () -> Unit,
    onExportBackup: () -> Unit,
    onImportBackup: () -> Unit,
    onStartTour: () -> Unit,
    onOpenPrayerSettings: () -> Unit,
    initialTab: Int = 0,
    onDismiss: () -> Unit
) {
    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab.coerceIn(0, 2)) }
    var newQuote by remember { mutableStateOf("") }
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    var editingTimeTarget by remember { mutableStateOf<Pair<String, Int>?>(null) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth(0.94f)
                    .heightIn(min = 480.dp, max = 680.dp)
                    .pointerInput(Unit) { detectTapGestures(onTap = { focusManager.clearFocus(); keyboardController?.hide() }) },
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 6.dp
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("تنظیمات روزنگار", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            Text("نسخه ۱۲.۰ • دنج، مدرن و لوکس", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        IconButton(onClick = onDismiss, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Default.Close, contentDescription = "بستن")
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            listOf("ظاهر", "اعلان و جملات", "ابزار و امنیت").forEachIndexed { idx, title ->
                                val active = selectedTab == idx
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (active) MaterialTheme.colorScheme.surface else Color.Transparent)
                                        .clickable { selectedTab = idx }
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = title,
                                        fontSize = 12.sp,
                                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                        color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        when (selectedTab) {
                            0 -> {
                                // Primary Calendar selector & quick theme toggle row (always visible)
                                Text("تقویم اصلی برنامه", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf("JALALI" to "شمسی", "HIJRI" to "قمری", "GREGORIAN" to "میلادی").forEach { (code, label) ->
                                        FilterChip(
                                            selected = settings.primaryCalendar == code,
                                            onClick = { onUpdateSettings(settings.copy(primaryCalendar = code)) },
                                            label = { Text(label, fontSize = 12.sp) }
                                        )
                                    }
                                }

                                CollapsibleSettingGroup(
                                    title = "پوسته‌های آماده یک‌لمسی",
                                    summary = "${settings.visualPreset.labelFa} (۱۸ پوسته)",
                                    initiallyExpanded = false
                                ) {
                                AppVisualPreset.entries.chunked(2).forEach { rowPresets ->
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        rowPresets.forEach { pr ->
                                            val sel = settings.visualPreset == pr
                                            Surface(
                                                onClick = {
                                                    val next = when (pr) {
                                                        AppVisualPreset.WARM_PAPER -> settings.copy(visualPreset = pr, themePalette = AppThemePalette.TERRACOTTA, themeMode = ThemeMode.LIGHT, darkMode = false, surfaceWarmth = SurfaceWarmth.WARM, cardStyle = CardVisualStyle.ELEVATED, cardCornerDp = 20, headerBgPreset = "MOUNTAINS")
                                                        AppVisualPreset.SAGE_CALM -> settings.copy(visualPreset = pr, themePalette = AppThemePalette.SAGE, themeMode = ThemeMode.LIGHT, darkMode = false, surfaceWarmth = SurfaceWarmth.WARM, cardStyle = CardVisualStyle.ELEVATED, cardCornerDp = 20, headerBgPreset = "SAGE")
                                                        AppVisualPreset.NAVY_GOLD -> settings.copy(visualPreset = pr, themePalette = AppThemePalette.NAVY_GOLD, themeMode = ThemeMode.LIGHT, darkMode = false, surfaceWarmth = SurfaceWarmth.NEUTRAL, cardStyle = CardVisualStyle.ELEVATED, cardCornerDp = 18, headerBgPreset = "ARCH")
                                                        AppVisualPreset.ESPRESSO_AMBER -> settings.copy(visualPreset = pr, themePalette = AppThemePalette.AMBER, themeMode = ThemeMode.DARK, darkMode = true, surfaceWarmth = SurfaceWarmth.WARM, cardStyle = CardVisualStyle.ELEVATED, cardCornerDp = 20, headerBgPreset = "AMBER")
                                                        AppVisualPreset.DUSTY_ROSE -> settings.copy(visualPreset = pr, themePalette = AppThemePalette.DUSTY_ROSE, themeMode = ThemeMode.LIGHT, darkMode = false, surfaceWarmth = SurfaceWarmth.WARM, cardStyle = CardVisualStyle.ELEVATED, cardCornerDp = 22, headerBgPreset = "TWILIGHT")
                                                        AppVisualPreset.LAVENDER_MIST -> settings.copy(visualPreset = pr, themePalette = AppThemePalette.LAVENDER, themeMode = ThemeMode.LIGHT, darkMode = false, surfaceWarmth = SurfaceWarmth.NEUTRAL, cardStyle = CardVisualStyle.ELEVATED, cardCornerDp = 20, headerBgPreset = "TWILIGHT")
                                                        AppVisualPreset.FOREST_MOSS -> settings.copy(visualPreset = pr, themePalette = AppThemePalette.FOREST, themeMode = ThemeMode.DARK, darkMode = true, surfaceWarmth = SurfaceWarmth.WARM, cardStyle = CardVisualStyle.ELEVATED, cardCornerDp = 18, headerBgPreset = "SAGE")
                                                        AppVisualPreset.SLATE_BLUE -> settings.copy(visualPreset = pr, themePalette = AppThemePalette.SLATE_BLUE, themeMode = ThemeMode.LIGHT, darkMode = false, surfaceWarmth = SurfaceWarmth.COOL, cardStyle = CardVisualStyle.ELEVATED, cardCornerDp = 18, headerBgPreset = "TWILIGHT")
                                                        AppVisualPreset.MONOCHROME_SOFT -> settings.copy(visualPreset = pr, themePalette = AppThemePalette.CHARCOAL, themeMode = ThemeMode.LIGHT, darkMode = false, surfaceWarmth = SurfaceWarmth.COOL, cardStyle = CardVisualStyle.ELEVATED, cardCornerDp = 20, headerBgPreset = "NONE")
                                                        AppVisualPreset.EMERALD_LIGHT -> settings.copy(visualPreset = pr, themePalette = AppThemePalette.EMERALD, themeMode = ThemeMode.LIGHT, darkMode = false, surfaceWarmth = SurfaceWarmth.COOL, cardStyle = CardVisualStyle.ELEVATED, cardCornerDp = 18, headerBgPreset = "SAGE")
                                                        AppVisualPreset.EMERALD_NIGHT -> settings.copy(visualPreset = pr, themePalette = AppThemePalette.EMERALD, themeMode = ThemeMode.DARK, darkMode = true, surfaceWarmth = SurfaceWarmth.COOL, cardStyle = CardVisualStyle.ELEVATED, cardCornerDp = 18, headerBgPreset = "SAGE")
                                                        AppVisualPreset.OCEAN_BREEZE -> settings.copy(visualPreset = pr, themePalette = AppThemePalette.OCEAN, themeMode = ThemeMode.LIGHT, darkMode = false, surfaceWarmth = SurfaceWarmth.COOL, cardStyle = CardVisualStyle.ELEVATED, cardCornerDp = 20, headerBgPreset = "TWILIGHT")
                                                        AppVisualPreset.MIDNIGHT_INDIGO -> settings.copy(visualPreset = pr, themePalette = AppThemePalette.INDIGO, themeMode = ThemeMode.DARK, darkMode = true, surfaceWarmth = SurfaceWarmth.COOL, cardStyle = CardVisualStyle.ELEVATED, cardCornerDp = 18, headerBgPreset = "TWILIGHT")
                                                        AppVisualPreset.ROYAL_VIOLET -> settings.copy(visualPreset = pr, themePalette = AppThemePalette.VIOLET, themeMode = ThemeMode.LIGHT, darkMode = false, surfaceWarmth = SurfaceWarmth.NEUTRAL, cardStyle = CardVisualStyle.ELEVATED, cardCornerDp = 20, headerBgPreset = "ARCH")
                                                        AppVisualPreset.CORAL_ROSE -> settings.copy(visualPreset = pr, themePalette = AppThemePalette.ROSE, themeMode = ThemeMode.LIGHT, darkMode = false, surfaceWarmth = SurfaceWarmth.WARM, cardStyle = CardVisualStyle.ELEVATED, cardCornerDp = 22, headerBgPreset = "AMBER")
                                                        AppVisualPreset.OLIVE_MATTE -> settings.copy(visualPreset = pr, themePalette = AppThemePalette.MATTE_SAGE, themeMode = ThemeMode.LIGHT, darkMode = false, surfaceWarmth = SurfaceWarmth.WARM, cardStyle = CardVisualStyle.ELEVATED, cardCornerDp = 16, headerBgPreset = "MOUNTAINS")
                                                        AppVisualPreset.PETROL_DARK -> settings.copy(visualPreset = pr, themePalette = AppThemePalette.PETROL, themeMode = ThemeMode.DARK, darkMode = true, surfaceWarmth = SurfaceWarmth.COOL, cardStyle = CardVisualStyle.ELEVATED, cardCornerDp = 18, headerBgPreset = "TWILIGHT")
                                                        AppVisualPreset.CHARCOAL_DARK -> settings.copy(visualPreset = pr, themePalette = AppThemePalette.CHARCOAL, themeMode = ThemeMode.DARK, darkMode = true, surfaceWarmth = SurfaceWarmth.NEUTRAL, cardStyle = CardVisualStyle.ELEVATED, cardCornerDp = 18, headerBgPreset = "NONE")
                                                    }
                                                    onUpdateSettings(next)
                                                },
                                                shape = RoundedCornerShape(14.dp),
                                                color = if (sel) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                                border = if (sel) BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary) else null,
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp)) {
                                                    Text(pr.labelFa, fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = if (sel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                    Text(pr.descFa, fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                }
                                            }
                                        }
                                        if (rowPresets.size == 1) Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                                }

                                // Surface warmth & layout density
                                Text("دمای پس‌زمینه", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    SurfaceWarmth.entries.forEach { sw ->
                                        FilterChip(
                                            selected = settings.surfaceWarmth == sw,
                                            onClick = { onUpdateSettings(settings.copy(surfaceWarmth = sw)) },
                                            label = { Text(sw.labelFa, fontSize = 11.sp) }
                                        )
                                    }
                                }
                                Text("تراکم چیدمان", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    LayoutDensity.entries.forEach { ld ->
                                        FilterChip(
                                            selected = settings.layoutDensity == ld,
                                            onClick = { onUpdateSettings(settings.copy(layoutDensity = ld, compactMode = ld == LayoutDensity.COMPACT)) },
                                            label = { Text(ld.labelFa, fontSize = 11.sp) }
                                        )
                                    }
                                }

                                // Header background photo selector (5 built-in + custom gallery!)
                                val settingsCtx = LocalContext.current
                                var pendingCropBitmap by remember { mutableStateOf<Bitmap?>(null) }
                                val galleryLauncher = rememberLauncherForActivityResult(
                                    contract = ActivityResultContracts.GetContent()
                                ) { uri ->
                                    if (uri != null) {
                                        try {
                                            settingsCtx.contentResolver.openInputStream(uri)?.use { inp ->
                                                val bmp = BitmapFactory.decodeStream(inp)
                                                if (bmp != null) {
                                                    val maxSide = 1800
                                                    val largest = max(bmp.width, bmp.height)
                                                    val scaled = if (largest > maxSide) {
                                                        val s = maxSide.toFloat() / largest
                                                        Bitmap.createScaledBitmap(bmp, (bmp.width * s).toInt().coerceAtLeast(1), (bmp.height * s).toInt().coerceAtLeast(1), true)
                                                    } else bmp
                                                    pendingCropBitmap = scaled
                                                }
                                            }
                                        } catch (_: Exception) {}
                                    }
                                }
                                pendingCropBitmap?.let { cropBmp ->
                                    HeaderImageCropDialog(
                                        source = cropBmp,
                                        onCancel = { pendingCropBitmap = null },
                                        onConfirm = { cropped ->
                                            try {
                                                val outFile = File(settingsCtx.filesDir, "header_bg.jpg")
                                                FileOutputStream(outFile).use { os ->
                                                    cropped.compress(Bitmap.CompressFormat.JPEG, 86, os)
                                                }
                                                onUpdateSettings(settings.copy(headerBgPreset = "CUSTOM"))
                                            } catch (_: Exception) {}
                                            pendingCropBitmap = null
                                        }
                                    )
                                }

                                HorizontalDivider(thickness = 0.6.dp, color = MaterialTheme.colorScheme.outline.copy(alpha = 0.55f))
                                var showPresetsDialog by remember { mutableStateOf(false) }
                                val bgOptions = remember {
                                    listOf(
                                        Triple("NONE", "بدون عکس", 0),
                                        Triple("N1", "یاد شهید آوینی", R.drawable.header_bg_n1),
                                        Triple("N2", "شهید (مرمر)", R.drawable.header_bg_n2),
                                        Triple("N3", "زادگاه و دلتنگی", R.drawable.header_bg_n3),
                                        Triple("N4", "کاشی فیروزه‌ای", R.drawable.header_bg_n4),
                                        Triple("N5", "لا راحة فی الدنیا", R.drawable.header_bg_n5),
                                        Triple("N6", "انا فتحنا", R.drawable.header_bg_n6),
                                        Triple("N7", "الله ولی التوفیق", R.drawable.header_bg_n7),
                                        Triple("N8", "نقاشی انار", R.drawable.header_bg_n8),
                                        Triple("N9", "انار و فرش", R.drawable.header_bg_n9),
                                        Triple("N10", "دشت شقایق", R.drawable.header_bg_n10),
                                        Triple("U1", "ایستگاه برفی", R.drawable.header_bg_u1),
                                        Triple("U2", "جاده تنها", R.drawable.header_bg_u2),
                                        Triple("U3", "گل صخره", R.drawable.header_bg_u3),
                                        Triple("U4", "ساحل مه", R.drawable.header_bg_u4),
                                        Triple("U5", "نیمکت درخت", R.drawable.header_bg_u5),
                                        Triple("U6", "تک‌درخت ابری", R.drawable.header_bg_u6),
                                        Triple("U7", "دره مه‌آلود", R.drawable.header_bg_u7),
                                        Triple("A1", "مسیر جنگل", R.drawable.header_bg_a1),
                                        Triple("A2", "دریاچه مه", R.drawable.header_bg_a2),
                                        Triple("A3", "درخت دشت", R.drawable.header_bg_a3),
                                        Triple("A4", "کوهستان مه", R.drawable.header_bg_a4),
                                        Triple("A5", "پنجره باران", R.drawable.header_bg_a5),
                                        Triple("A6", "ساحل آرام", R.drawable.header_bg_a6),
                                        Triple("A7", "کوچه فانوس", R.drawable.header_bg_a7),
                                        Triple("A8", "دشت گندم", R.drawable.header_bg_a8),
                                        Triple("A9", "نیمکت دره", R.drawable.header_bg_a9),
                                        Triple("A10", "هلال شب", R.drawable.header_bg_a10),
                                        Triple("MOUNTAINS", "کوهستان", R.drawable.header_bg_mountains),
                                        Triple("SAGE", "مریم‌گلی", R.drawable.header_bg_sage),
                                        Triple("TWILIGHT", "شفق", R.drawable.header_bg_twilight),
                                        Triple("ARCH", "طاق ایرانی", R.drawable.header_bg_arch),
                                        Triple("AMBER", "کهربایی", R.drawable.header_bg_amber)
                                    )
                                }
                                val currentBgLabel = when (settings.headerBgPreset) {
                                    "CUSTOM" -> "عکس انتخابی از گالری"
                                    else -> bgOptions.firstOrNull { it.first == settings.headerBgPreset }?.second ?: "بدون عکس"
                                }
                                CollapsibleSettingGroup(
                                    title = "تصویر پس‌زمینه سربرگ امروز",
                                    summary = currentBgLabel
                                ) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(
                                        onClick = { galleryLauncher.launch("image/*") },
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("گالری", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                    }
                                    Button(
                                        onClick = { showPresetsDialog = true },
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Default.Collections, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("طرح‌های آماده", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                                if (settings.headerBgPreset != "NONE") {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("تیرگی لایه روی عکس (برای خوانایی متن)", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        TextButton(onClick = { onUpdateSettings(settings.copy(headerBgPreset = "NONE")) }) {
                                            Text("حذف تصویر", fontSize = 11.sp, color = Color(0xFFC25B4A))
                                        }
                                    }
                                    Slider(
                                        value = settings.headerBgScrimAlpha,
                                        onValueChange = { onUpdateSettings(settings.copy(headerBgScrimAlpha = it.coerceIn(0.15f, 0.78f))) },
                                        valueRange = 0.15f..0.78f
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                                        listOf("AUTO" to "خودکار", "LIGHT_TEXT" to "متن روشن", "DARK_TEXT" to "متن تیره").forEach { (mode, lbl) ->
                                            FilterChip(
                                                selected = settings.headerTextContrastMode == mode,
                                                onClick = { onUpdateSettings(settings.copy(headerTextContrastMode = mode)) },
                                                label = { Text(lbl, fontSize = 10.5.sp) },
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                    }
                                }
                                if (showPresetsDialog) {
                                    PresetsGalleryDialog(
                                        options = bgOptions,
                                        selectedKey = settings.headerBgPreset,
                                        onSelect = { key ->
                                            onUpdateSettings(settings.copy(headerBgPreset = key, headerBgAnimation = "OFF"))
                                            showPresetsDialog = false
                                        },
                                        onDismiss = { showPresetsDialog = false }
                                    )
                                }

                                Text("حالت روشنایی", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    ThemeMode.entries.forEach { tm ->
                                        FilterChip(
                                            selected = settings.themeMode == tm,
                                            onClick = { onUpdateSettings(settings.copy(themeMode = tm, darkMode = tm == ThemeMode.DARK)) },
                                            label = { Text(tm.labelFa, fontSize = 11.sp) }
                                        )
                                    }
                                }

                                HorizontalDivider()

                                Text("شخصی‌سازی صفحه امروز", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                OutlinedTextField(
                                    value = settings.userName,
                                    onValueChange = { onUpdateSettings(settings.copy(userName = it)) },
                                    label = { Text("نام یا لقب من (برای سلام امروز)") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                OutlinedTextField(
                                    value = settings.dailyMotto,
                                    onValueChange = { onUpdateSettings(settings.copy(dailyMotto = it)) },
                                    label = { Text("شعار کوتاه دلخواه (اختیاری)") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Text("صفحه شروع برنامه", fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    listOf(0 to "امروز", 2 to "خودنگار", 1 to "تقویم", 3 to "آمار").forEach { (tabId, lbl) ->
                                        FilterChip(
                                            selected = settings.startTab == tabId,
                                            onClick = { onUpdateSettings(settings.copy(startTab = tabId)) },
                                            label = { Text(lbl, fontSize = 11.sp) }
                                        )
                                    }
                                }
                                } // end header image accordion

                                val activeLayoutSummary = remember(settings.todaySectionOrder, settings.savedTodayLayouts) {
                                    val def = com.rooznegar.app.model.DEFAULT_TODAY_SECTION_ORDER
                                    val match = settings.savedTodayLayouts.firstOrNull {
                                        it.order == settings.todaySectionOrder &&
                                        it.showSevenDayStrip == settings.showSevenDayStrip &&
                                        it.showDailyPrayersRow == settings.showDailyPrayersRow &&
                                        it.showPrayerTimesBar == settings.showPrayerTimesBar &&
                                        it.showDeepWorkCard == settings.showDeepWorkCard &&
                                        it.showSleepCard == settings.showSleepCard &&
                                        it.showProjectsCard == settings.showProjectsCard &&
                                        it.showMoodRow == settings.showMoodRow
                                    }
                                    match?.name ?: if (settings.todaySectionOrder == def) "پیش‌فرض" else "چینش سفارشی"
                                }
                                var showSaveLayoutDialog by remember { mutableStateOf(false) }
                                var newLayoutName by remember { mutableStateOf("") }

                                CollapsibleSettingGroup(
                                    title = "چینش و ترتیب بخش‌های صفحه امروز",
                                    summary = activeLayoutSummary
                                ) {
                                    Text("نوار تقویم هفتگی", fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        listOf(
                                            "SHORT_TOP" to "نام کوتاه بالا",
                                            "VERTICAL_SIDE" to "عمودی کنار روز",
                                            "SINGLE_LETTER" to "تک‌حرفی"
                                        ).forEach { (code, lbl) ->
                                            FilterChip(
                                                selected = settings.weekStripStyle == code,
                                                onClick = { onUpdateSettings(settings.copy(weekStripStyle = code)) },
                                                label = { Text(lbl, fontSize = 10.5.sp) }
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text("چینش‌های ذخیره‌شده", fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                                    Text("حالت پیش‌فرض ثابت است؛ چینش دلخواهتان را بسازید و نام‌گذاری کنید.", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Row(
                                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        val isFactoryDefault = settings.todaySectionOrder == com.rooznegar.app.model.DEFAULT_TODAY_SECTION_ORDER &&
                                            settings.showSevenDayStrip && settings.showDailyPrayersRow &&
                                            settings.showPrayerTimesBar && settings.showDeepWorkCard &&
                                            settings.showSleepCard && settings.showProjectsCard && settings.showMoodRow
                                        FilterChip(
                                            selected = isFactoryDefault,
                                            onClick = {
                                                onUpdateSettings(
                                                    settings.copy(
                                                        todaySectionOrder = com.rooznegar.app.model.DEFAULT_TODAY_SECTION_ORDER,
                                                        showSevenDayStrip = true,
                                                        showDailyPrayersRow = true,
                                                        showPrayerTimesBar = true,
                                                        showDeepWorkCard = true,
                                                        showSleepCard = true,
                                                        showProjectsCard = true,
                                                        showMoodRow = true
                                                    )
                                                )
                                            },
                                            label = { Text("پیش‌فرض", fontSize = 11.sp) }
                                        )
                                        settings.savedTodayLayouts.forEach { layout ->
                                            val isCur = layout.order == settings.todaySectionOrder &&
                                                layout.showSevenDayStrip == settings.showSevenDayStrip &&
                                                layout.showDailyPrayersRow == settings.showDailyPrayersRow &&
                                                layout.showPrayerTimesBar == settings.showPrayerTimesBar &&
                                                layout.showDeepWorkCard == settings.showDeepWorkCard &&
                                                layout.showSleepCard == settings.showSleepCard &&
                                                layout.showProjectsCard == settings.showProjectsCard &&
                                                layout.showMoodRow == settings.showMoodRow
                                            InputChip(
                                                selected = isCur,
                                                onClick = {
                                                    onUpdateSettings(
                                                        settings.copy(
                                                            todaySectionOrder = layout.order,
                                                            showSevenDayStrip = layout.showSevenDayStrip,
                                                            showDailyPrayersRow = layout.showDailyPrayersRow,
                                                            showPrayerTimesBar = layout.showPrayerTimesBar,
                                                            showDeepWorkCard = layout.showDeepWorkCard,
                                                            showSleepCard = layout.showSleepCard,
                                                            showProjectsCard = layout.showProjectsCard,
                                                            showMoodRow = layout.showMoodRow
                                                        )
                                                    )
                                                },
                                                label = { Text(layout.name, fontSize = 11.sp) },
                                                trailingIcon = {
                                                    Icon(
                                                        Icons.Default.Close,
                                                        contentDescription = "حذف چینش",
                                                        modifier = Modifier.size(14.dp).clickable {
                                                            onUpdateSettings(settings.copy(savedTodayLayouts = settings.savedTodayLayouts.filterNot { it.id == layout.id }))
                                                        }
                                                    )
                                                }
                                            )
                                        }
                                        AssistChip(
                                            onClick = { newLayoutName = ""; showSaveLayoutDialog = true },
                                            label = { Text("ذخیره چینش فعلی", fontSize = 11.sp) },
                                            leadingIcon = { Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(14.dp)) }
                                        )
                                    }

                                    if (showSaveLayoutDialog) {
                                        AlertDialog(
                                            onDismissRequest = { showSaveLayoutDialog = false },
                                            title = { Text("ذخیره چینش جدید", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) },
                                            text = {
                                                OutlinedTextField(
                                                    value = newLayoutName,
                                                    onValueChange = { newLayoutName = it },
                                                    label = { Text("نام چینش (مثلاً کاری یا سبک)") },
                                                    singleLine = true,
                                                    modifier = Modifier.fillMaxWidth()
                                                )
                                            },
                                            confirmButton = {
                                                Button(
                                                    enabled = newLayoutName.trim().isNotEmpty(),
                                                    onClick = {
                                                        val entry = com.rooznegar.app.model.SavedTodayLayout(
                                                            id = java.util.UUID.randomUUID().toString(),
                                                            name = newLayoutName.trim(),
                                                            order = settings.todaySectionOrder,
                                                            showSevenDayStrip = settings.showSevenDayStrip,
                                                            showDailyPrayersRow = settings.showDailyPrayersRow,
                                                            showPrayerTimesBar = settings.showPrayerTimesBar,
                                                            showDeepWorkCard = settings.showDeepWorkCard,
                                                            showSleepCard = settings.showSleepCard,
                                                            showProjectsCard = settings.showProjectsCard,
                                                            showMoodRow = settings.showMoodRow
                                                        )
                                                        onUpdateSettings(settings.copy(savedTodayLayouts = settings.savedTodayLayouts + entry))
                                                        showSaveLayoutDialog = false
                                                    }
                                                ) { Text("ذخیره") }
                                            },
                                            dismissButton = {
                                                TextButton(onClick = { showSaveLayoutDialog = false }) { Text("انصراف") }
                                            }
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text("با دکمه‌های ↑ ↓ به‌صورت آنی جابه‌جا کنید.", fontSize = 10.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                val localOrder = remember {
                                    val base = settings.todaySectionOrder.filter { it in com.rooznegar.app.model.DEFAULT_TODAY_SECTION_ORDER }.toMutableList()
                                    com.rooznegar.app.model.DEFAULT_TODAY_SECTION_ORDER.forEach { if (it !in base) base.add(it) }
                                    mutableStateListOf(*base.toTypedArray())
                                }
                                // Keep synced only when settings reset externally
                                LaunchedEffect(settings.todaySectionOrder) {
                                    val normalized = settings.todaySectionOrder.filter { it in com.rooznegar.app.model.DEFAULT_TODAY_SECTION_ORDER }.toMutableList()
                                    com.rooznegar.app.model.DEFAULT_TODAY_SECTION_ORDER.forEach { if (it !in normalized) normalized.add(it) }
                                    if (normalized != localOrder.toList()) {
                                        localOrder.clear()
                                        localOrder.addAll(normalized)
                                    }
                                }

                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                                    border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
                                ) {
                                    Column(modifier = Modifier.fillMaxWidth()) {
                                        localOrder.forEachIndexed { idx, key ->
                                            if (idx > 0) {
                                                HorizontalDivider(thickness = 0.6.dp, color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
                                            }
                                            Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                                        IconButton(
                                                            enabled = idx > 0,
                                                            onClick = {
                                                                val moved = localOrder.removeAt(idx)
                                                                localOrder.add(idx - 1, moved)
                                                                onUpdateSettings(settings.copy(todaySectionOrder = localOrder.toList()))
                                                            },
                                                            modifier = Modifier.size(30.dp)
                                                        ) {
                                                            Icon(Icons.Default.KeyboardArrowUp, contentDescription = "بالا", modifier = Modifier.size(18.dp))
                                                        }
                                                        IconButton(
                                                            enabled = idx < localOrder.lastIndex,
                                                            onClick = {
                                                                val moved = localOrder.removeAt(idx)
                                                                localOrder.add(idx + 1, moved)
                                                                onUpdateSettings(settings.copy(todaySectionOrder = localOrder.toList()))
                                                            },
                                                            modifier = Modifier.size(30.dp)
                                                        ) {
                                                            Icon(Icons.Default.KeyboardArrowDown, contentDescription = "پایین", modifier = Modifier.size(18.dp))
                                                        }
                                                        Spacer(modifier = Modifier.width(4.dp))
                                                        Text(
                                                            when (key) {
                                                                "seven_day" -> "نوار تقویم ۷روزه"
                                                                "prayers" -> "نماز و اوقات شرعی"
                                                                "deep_work" -> "کارت کار عمیق"
                                                                "sleep" -> "کارت خواب و استراحت"
                                                                "projects" -> "کارت پروژه‌های فعال"
                                                                else -> "ردیف حال روزانه"
                                                            },
                                                            fontWeight = FontWeight.SemiBold,
                                                            fontSize = 13.sp
                                                        )
                                                    }
                                                    when (key) {
                                                        "seven_day" -> Switch(checked = settings.showSevenDayStrip, onCheckedChange = { onUpdateSettings(settings.copy(showSevenDayStrip = it)) })
                                                        "deep_work" -> Switch(checked = settings.showDeepWorkCard, onCheckedChange = { onUpdateSettings(settings.copy(showDeepWorkCard = it)) })
                                                        "sleep" -> Switch(checked = settings.showSleepCard, onCheckedChange = { onUpdateSettings(settings.copy(showSleepCard = it)) })
                                                        "projects" -> Switch(checked = settings.showProjectsCard, onCheckedChange = { onUpdateSettings(settings.copy(showProjectsCard = it)) })
                                                        "mood" -> Switch(checked = settings.showMoodRow, onCheckedChange = { onUpdateSettings(settings.copy(showMoodRow = it)) })
                                                        else -> Spacer(modifier = Modifier.width(4.dp))
                                                    }
                                                }
                                                if (key == "prayers") {
                                                    Spacer(modifier = Modifier.height(2.dp))
                                                    SettingSwitchRow("ردیف نمازهای پنج‌گانه", "ثبت سریع یک‌لمسی نماز", settings.showDailyPrayersRow) { onUpdateSettings(settings.copy(showDailyPrayersRow = it)) }
                                                    SettingSwitchRow("نوار اوقات شرعی", "نمایش ۶ زمان شرعی و شمارش معکوس", settings.showPrayerTimesBar) { onUpdateSettings(settings.copy(showPrayerTimesBar = it)) }
                                                }
                                            }
                                        }
                                    }
                                }

                                } // end today order accordion

                                CollapsibleSettingGroup(
                                    title = "پالت رنگی",
                                    summary = settings.themePalette.labelFa,
                                    swatchColor = Color(settings.themePalette.primaryHex)
                                ) {
                                AppThemePalette.entries.chunked(4).forEach { rowPalettes ->
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        rowPalettes.forEach { pal ->
                                            val selected = settings.themePalette == pal
                                            Column(
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                modifier = Modifier.weight(1f).clickable { onUpdateSettings(settings.copy(themePalette = pal)) }
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(34.dp)
                                                        .clip(CircleShape)
                                                        .background(Color(pal.primaryHex))
                                                        .border(if (selected) 3.dp else 0.dp, MaterialTheme.colorScheme.onSurface, CircleShape)
                                                )
                                                Spacer(modifier = Modifier.height(4.dp))
                                                Text(pal.labelFa, fontSize = 10.sp)
                                            }
                                        }
                                    }
                                }

                                } // end palette accordion

                                SettingSwitchRow(
                                    title = "حالت تاریک (Dark Mode)",
                                    subtitle = "پس‌زمینه تیره و آرامش‌بخش برای شب",
                                    checked = settings.darkMode,
                                    onCheckedChange = { onUpdateSettings(settings.copy(darkMode = it)) }
                                )
                                HorizontalDivider(thickness = 0.6.dp, color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))

                                SettingSwitchRow(
                                    title = "گرادیان رنگی سربرگ امروز",
                                    subtitle = "ترکیب دو رنگ لطیف در کارت بالای صفحه امروز",
                                    checked = settings.headerGradient,
                                    onCheckedChange = { onUpdateSettings(settings.copy(headerGradient = it)) }
                                )
                                HorizontalDivider(thickness = 0.6.dp, color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))

                                SettingSwitchRow(
                                    title = "حالت نمایش فشرده",
                                    subtitle = "نمایش تعداد بیشتر کار در یک صفحه",
                                    checked = settings.compactMode,
                                    onCheckedChange = { onUpdateSettings(settings.copy(compactMode = it)) }
                                )
                                HorizontalDivider(thickness = 0.6.dp, color = MaterialTheme.colorScheme.outline.copy(alpha = 0.55f))

                                CollapsibleSettingGroup(
                                    title = "سبک کارت‌ها و انحنای گوشه‌ها",
                                    summary = "${settings.cardStyle.labelFa} • ${TripleCalendar.toPersianDigits(settings.cardCornerDp)} dp"
                                ) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    CardVisualStyle.entries.forEach { st ->
                                        FilterChip(
                                            selected = settings.cardStyle == st,
                                            onClick = { onUpdateSettings(settings.copy(cardStyle = st)) },
                                            label = { Text(st.labelFa, fontSize = 10.sp) }
                                        )
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("انحنای گوشه کارت‌ها و پیام‌ها", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                    Text("${TripleCalendar.toPersianDigits(settings.cardCornerDp)} dp", fontSize = 11.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                                }
                                Slider(
                                    value = settings.cardCornerDp.toFloat(),
                                    onValueChange = { onUpdateSettings(settings.copy(cardCornerDp = it.toInt())) },
                                    valueRange = 4f..28f,
                                    steps = 5
                                )
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    listOf(8 to "تیز", 14 to "ملایم", 18 to "متعادل", 24 to "گرد").forEach { (dpVal, label) ->
                                        FilterChip(
                                            selected = settings.cardCornerDp == dpVal,
                                            onClick = { onUpdateSettings(settings.copy(cardCornerDp = dpVal)) },
                                            label = { Text(label, fontSize = 11.sp) }
                                        )
                                    }
                                }

                                } // end card style accordion

                                CollapsibleSettingGroup(
                                    title = "سبک فونت و تایپوگرافی",
                                    summary = settings.fontStyle.labelFa
                                ) {
                                AppFontStyle.entries.chunked(2).forEach { rowFonts ->
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        rowFonts.forEach { fs ->
                                            val sel = settings.fontStyle == fs
                                            Surface(
                                                onClick = { onUpdateSettings(settings.copy(fontStyle = fs)) },
                                                shape = RoundedCornerShape(12.dp),
                                                color = if (sel) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                                                border = if (sel) BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary) else null,
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                                                    Text(fs.labelFa, fontFamily = fontFamilyForStyle(fs), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = if (sel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface)
                                                    Text(fs.descFa, fontFamily = fontFamilyForStyle(fs), fontSize = 9.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                }
                                            }
                                        }
                                    }
                                }

                                } // end font style accordion

                                HorizontalDivider(thickness = 0.6.dp, color = MaterialTheme.colorScheme.outline.copy(alpha = 0.55f))
                                Text("اندازه متن", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf(0.9f to "کوچک", 1.0f to "متعادل", 1.12f to "بزرگ").forEach { (sc, label) ->
                                        FilterChip(
                                            selected = kotlin.math.abs(settings.fontScale - sc) < 0.03f,
                                            onClick = { onUpdateSettings(settings.copy(fontScale = sc)) },
                                            label = { Text(label, fontSize = 11.sp) }
                                        )
                                    }
                                }
                                HorizontalDivider(thickness = 0.6.dp, color = MaterialTheme.colorScheme.outline.copy(alpha = 0.55f))
                                var showResetConfirm by remember { mutableStateOf(false) }
                                OutlinedButton(
                                    onClick = { showResetConfirm = true },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, Color(0xFFC25B4A).copy(alpha = 0.6f))
                                ) {
                                    Icon(Icons.Default.RestartAlt, contentDescription = null, tint = Color(0xFFC25B4A), modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("بازگشت تنظیمات به حالت پیش‌فرض", color = Color(0xFFC25B4A), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                }
                                if (showResetConfirm) {
                                    AlertDialog(
                                        onDismissRequest = { showResetConfirm = false },
                                        title = { Text("بازنشانی تنظیمات", fontWeight = FontWeight.Bold) },
                                        text = { Text("همه تنظیمات ظاهری، فونت، سربرگ و چیدمان به حالت پیش‌فرض برمی‌گردند. کارها، یادداشت‌ها و سابقه‌های شما حذف نمی‌شوند.") },
                                        confirmButton = {
                                            TextButton(onClick = {
                                                onUpdateSettings(AppSettings())
                                                showResetConfirm = false
                                            }) { Text("بازگرداندن", color = Color(0xFFC25B4A), fontWeight = FontWeight.Bold) }
                                        },
                                        dismissButton = {
                                            TextButton(onClick = { showResetConfirm = false }) { Text("انصراف") }
                                        }
                                    )
                                }
                            }

                            1 -> {
                                SettingSwitchRow(
                                    title = "اعلان وظایف",
                                    subtitle = "ارسال یادآور برای کارهای زمان‌دار",
                                    checked = settings.taskNotificationsEnabled,
                                    onCheckedChange = { onUpdateSettings(settings.copy(taskNotificationsEnabled = it)) }
                                )

                                OutlinedButton(
                                    onClick = onTestNotification,
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(Icons.Default.NotificationsActive, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("ارسال اعلان امتحانی")
                                }

                                HorizontalDivider()

                                val city = PrayerTimesCalculator.cityById(settings.prayerCityId)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("اوقات شرعی و اعلان اذان", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                        Text(
                                            "افق ${city.nameFa} • ${if (settings.prayerNotifEnabled) "فعال" else "غیرفعال"}",
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    OutlinedButton(
                                        onClick = { onDismiss(); onOpenPrayerSettings() },
                                        shape = RoundedCornerShape(10.dp),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                    ) { Text("تنظیم", fontSize = 12.sp) }
                                }

                                HorizontalDivider()

                                SettingSwitchRow(
                                    title = "یادآور شبانه بررسی روز",
                                    subtitle = "چند دقیقه وقت بذار و امروز رو بررسی کن",
                                    checked = settings.dailyReviewNotifEnabled,
                                    onCheckedChange = { onUpdateSettings(settings.copy(dailyReviewNotifEnabled = it)) }
                                )
                                if (settings.dailyReviewNotifEnabled) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("ساعت ارسال:", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        OutlinedButton(
                                            onClick = { editingTimeTarget = "DAILY_REVIEW" to 0 },
                                            shape = RoundedCornerShape(10.dp)
                                        ) {
                                            Text(
                                                TripleCalendar.toPersianDigits("%02d:%02d".format(settings.dailyReviewNotifHour, settings.dailyReviewNotifMinute)),
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }

                                HorizontalDivider()

                                SettingSwitchRow(
                                    title = "بسته جملات معنوی",
                                    subtitle = "ارسال جملات شهدا و بزرگان با ذکر سند",
                                    checked = settings.spiritualPackEnabled,
                                    onCheckedChange = { onUpdateSettings(settings.copy(spiritualPackEnabled = it)) }
                                )

                                if (settings.spiritualPackEnabled) {
                                    Text("تعداد جمله در روز:", fontSize = 12.sp, fontWeight = FontWeight.Medium)
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        (1..5).forEach { count ->
                                            FilterChip(
                                                selected = settings.spiritualDailyCount == count,
                                                onClick = { onUpdateSettings(settings.copy(spiritualDailyCount = count)) },
                                                label = { Text("${TripleCalendar.toPersianDigits(count)}", fontSize = 11.sp) }
                                            )
                                        }
                                    }

                                    val count = settings.spiritualDailyCount.coerceIn(1, 5)
                                    val defaults = NotificationScheduler.defaultSpiritualTimes(count)
                                    Text("ساعت ارسال (اختیاری؛ در صورت تغییر ندادن خودکار تقسیم می‌شود):", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        for (i in 0 until count) {
                                            val customStr = settings.spiritualTimes.getOrNull(i)
                                            val (h, m) = customStr?.let { NotificationScheduler.parseTime(it) } ?: defaults[i]
                                            val label = TripleCalendar.toPersianDigits("%02d:%02d".format(h, m))
                                            AssistChip(
                                                onClick = { editingTimeTarget = "SPIRITUAL" to i },
                                                label = { Text(label, fontSize = 11.sp) }
                                            )
                                        }
                                    }
                                }

                                HorizontalDivider()

                                SettingSwitchRow(
                                    title = "اعلان جملات شخصی",
                                    subtitle = "${TripleCalendar.toPersianDigits(settings.customQuotes.size)} جمله شخصی ثبت شده",
                                    checked = settings.motivationalEnabled,
                                    onCheckedChange = { onUpdateSettings(settings.copy(motivationalEnabled = it)) }
                                )

                                if (settings.motivationalEnabled) {
                                    Text("ساعت‌های ارسال روزانه:", fontSize = 12.sp, fontWeight = FontWeight.Medium)
                                    val mTimes = settings.motivationalTimes.ifEmpty { listOf("08:00") }
                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        mTimes.chunked(3).forEachIndexed { rowIdx, chunk ->
                                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                chunk.forEachIndexed { colIdx, tStr ->
                                                    val realIdx = rowIdx * 3 + colIdx
                                                    InputChip(
                                                        selected = true,
                                                        onClick = { editingTimeTarget = "MOTIVATIONAL" to realIdx },
                                                        label = { Text(TripleCalendar.toPersianDigits(tStr), fontSize = 11.sp) },
                                                        trailingIcon = if (mTimes.size > 1) {
                                                            {
                                                                Icon(
                                                                    Icons.Default.Close,
                                                                    contentDescription = "حذف ساعت",
                                                                    modifier = Modifier.size(14.dp).clickable {
                                                                        val updated = mTimes.toMutableList().apply { removeAt(realIdx) }
                                                                        onUpdateSettings(settings.copy(motivationalTimes = updated))
                                                                    }
                                                                )
                                                            }
                                                        } else null
                                                    )
                                                }
                                            }
                                        }
                                        TextButton(
                                            onClick = { editingTimeTarget = "MOTIVATIONAL_ADD" to -1 },
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                                        ) {
                                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("افزودن ساعت جدید", fontSize = 12.sp)
                                        }
                                    }

                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        FilterChip(
                                            selected = !settings.motivationalOnlyCustom,
                                            onClick = { onUpdateSettings(settings.copy(motivationalOnlyCustom = false)) },
                                            label = { Text("جملات من + پیش‌فرض", fontSize = 11.sp) }
                                        )
                                        FilterChip(
                                            selected = settings.motivationalOnlyCustom,
                                            onClick = { onUpdateSettings(settings.copy(motivationalOnlyCustom = true)) },
                                            label = { Text("فقط جملات من", fontSize = 11.sp) }
                                        )
                                    }

                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        FilterChip(
                                            selected = !settings.motivationalSequential,
                                            onClick = { onUpdateSettings(settings.copy(motivationalSequential = false)) },
                                            label = { Text("ارسال تصادفی", fontSize = 11.sp) }
                                        )
                                        FilterChip(
                                            selected = settings.motivationalSequential,
                                            onClick = { onUpdateSettings(settings.copy(motivationalSequential = true)) },
                                            label = { Text("ارسال به ترتیب", fontSize = 11.sp) }
                                        )
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        OutlinedTextField(
                                            value = newQuote,
                                            onValueChange = { newQuote = it },
                                            label = { Text("افزودن جمله شخصی") },
                                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                                            keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus(); keyboardController?.hide() }),
                                            singleLine = true,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Button(
                                            onClick = {
                                                if (newQuote.isNotBlank()) { onAddQuote(newQuote); newQuote = "" }
                                            },
                                            shape = RoundedCornerShape(12.dp)
                                        ) { Text("ثبت") }
                                    }

                                    settings.customQuotes.forEach { q ->
                                        Card(
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = RoundedCornerShape(10.dp),
                                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(q, fontSize = 12.sp, maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                                                IconButton(onClick = { onRemoveQuote(q) }, modifier = Modifier.size(26.dp)) {
                                                    Icon(Icons.Default.Delete, contentDescription = "حذف", tint = Color(0xFFEF4444), modifier = Modifier.size(16.dp))
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            2 -> {
                                SettingSwitchRow(
                                    title = "صدای تیک انجام کار",
                                    subtitle = "پخش صدای لطیف هنگام تیک زدن کارها",
                                    checked = settings.tickSoundEnabled,
                                    onCheckedChange = { onUpdateSettings(settings.copy(tickSoundEnabled = it)) }
                                )

                                HorizontalDivider()

                                Text("تنظیم دقیق تقویم قمری (روز)", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    listOf(-2, -1, 0, 1, 2).forEach { off ->
                                        FilterChip(
                                            selected = settings.hijriOffsetDays == off,
                                            onClick = { onUpdateSettings(settings.copy(hijriOffsetDays = off)) },
                                            label = {
                                                val txt = if (off > 0) "+${TripleCalendar.toPersianDigits(off)}" else TripleCalendar.toPersianDigits(off)
                                                Text(txt, fontSize = 12.sp)
                                            }
                                        )
                                    }
                                }

                                HorizontalDivider()

                                Text("سالنماهای مناسبت‌های تقویم", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                Text(
                                    "سالنمای رسمی همیشه فعال است؛ سایر سالنماها در همان کشوی مناسبت‌ها اضافه می‌شوند.",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                SettingSwitchRow(
                                    title = "سالنمای مناسبت‌های جهانی",
                                    subtitle = "روزهای جهانی مانند آب، محیط زیست، کتاب و...",
                                    checked = settings.showGlobalOccasions,
                                    onCheckedChange = { onUpdateSettings(settings.copy(showGlobalOccasions = it)) }
                                )
                                SettingSwitchRow(
                                    title = "سالنمای انقلاب اسلامی ایران",
                                    subtitle = "رویدادهای تاریخی انقلاب، دهه فجر و...",
                                    checked = settings.showRevolutionOccasions,
                                    onCheckedChange = { onUpdateSettings(settings.copy(showRevolutionOccasions = it)) }
                                )

                                HorizontalDivider()

                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
                                ) {
                                    Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
                                        Text("پشتیبان‌گیری و بازیابی", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            "تمام کارها، نمازها، پروژه‌ها و عهدهای خودنگار را در یک فایل ذخیره یا بازیابی کنید.",
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            OutlinedButton(
                                                onClick = onExportBackup,
                                                modifier = Modifier.weight(1f),
                                                shape = RoundedCornerShape(10.dp)
                                            ) { Text("ذخیره پشتیبان", fontSize = 12.sp) }
                                            Button(
                                                onClick = onImportBackup,
                                                modifier = Modifier.weight(1f),
                                                shape = RoundedCornerShape(10.dp)
                                            ) { Text("بازیابی فایل", fontSize = 12.sp) }
                                        }
                                    }
                                }

                                HorizontalDivider()
                                Text("امنیت و قفل برنامه", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                SettingSwitchRow(
                                    title = "قفل برنامه",
                                    subtitle = "محافظت از برنامه یا بخش‌های خصوصی",
                                    checked = settings.appLockEnabled,
                                    onCheckedChange = { onUpdateSettings(settings.copy(appLockEnabled = it)) }
                                )
                                if (settings.appLockEnabled) {
                                    var pinDraft by remember(settings.appLockPin) { mutableStateOf(settings.appLockPin) }
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                        OutlinedTextField(
                                            value = pinDraft,
                                            onValueChange = { if (it.length <= 4 && it.all { ch -> ch.isDigit() }) pinDraft = it },
                                            label = { Text("رمز ۴ رقمی") },
                                            singleLine = true,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Button(
                                            onClick = { if (pinDraft.length == 4) onUpdateSettings(settings.copy(appLockPin = pinDraft)) },
                                            enabled = pinDraft.length == 4,
                                            shape = RoundedCornerShape(10.dp)
                                        ) { Text("ثبت رمز") }
                                    }
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        FilterChip(
                                            selected = settings.appLockScope == "ALL",
                                            onClick = { onUpdateSettings(settings.copy(appLockScope = "ALL")) },
                                            label = { Text("کل برنامه", fontSize = 11.sp) }
                                        )
                                        FilterChip(
                                            selected = settings.appLockScope == "PRIVATE",
                                            onClick = { onUpdateSettings(settings.copy(appLockScope = "PRIVATE")) },
                                            label = { Text("فقط یادداشت و خودنگار", fontSize = 11.sp) }
                                        )
                                    }
                                    SettingSwitchRow(
                                        title = "باز کردن با قفل / اثر انگشت گوشی",
                                        subtitle = "استفاده از احراز هویت سیستم اندروید",
                                        checked = settings.useDeviceCredential,
                                        onCheckedChange = { onUpdateSettings(settings.copy(useDeviceCredential = it)) }
                                    )
                                }

                                val daysSinceBackup = if (settings.lastBackupAt > 0L) ((System.currentTimeMillis() - settings.lastBackupAt) / 86_400_000L).toInt() else -1
                                if (daysSinceBackup == -1 || daysSinceBackup >= 14) {
                                    Surface(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(12.dp),
                                        color = Color(0xFFD99A4E).copy(alpha = 0.14f)
                                    ) {
                                        Text(
                                            if (daysSinceBackup == -1) "پیشنهاد: برای امنیت اطلاعاتت یک فایل پشتیبان (بکاپ) ذخیره کن."
                                            else "بیش از ${TripleCalendar.toPersianDigits(daysSinceBackup)} روز از آخرین بکاپ گذشته است.",
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.padding(10.dp)
                                        )
                                    }
                                }

                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.22f))
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("تور راهنمای برنامه", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                            Text("مرور گام‌به‌گام بخش‌های روزنگار", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                        Button(
                                            onClick = { onDismiss(); onStartTour() },
                                            shape = RoundedCornerShape(10.dp),
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                        ) { Text("شروع راهنما", fontSize = 12.sp) }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = onDismiss,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    ) { Text("بستن") }
                }
            }
        }
    }

    if (editingTimeTarget != null) {
        val context = LocalContext.current
        val (mode, idx) = editingTimeTarget!!
        val initialPair = when (mode) {
            "SPIRITUAL" -> {
                val count = settings.spiritualDailyCount.coerceIn(1, 5)
                val defs = NotificationScheduler.defaultSpiritualTimes(count)
                settings.spiritualTimes.getOrNull(idx)?.let { NotificationScheduler.parseTime(it) } ?: defs.getOrElse(idx) { 9 to 0 }
            }
            "MOTIVATIONAL" -> {
                settings.motivationalTimes.getOrNull(idx)?.let { NotificationScheduler.parseTime(it) } ?: (8 to 0)
            }
            "DAILY_REVIEW" -> settings.dailyReviewNotifHour to settings.dailyReviewNotifMinute
            else -> 12 to 0
        }
        LaunchedEffect(editingTimeTarget) {
            val dlg = TimePickerDialog(
                context,
                { _, pickedHour, pickedMin ->
                    val formatted = "%02d:%02d".format(pickedHour, pickedMin)
                    when (mode) {
                        "SPIRITUAL" -> {
                            val count = settings.spiritualDailyCount.coerceIn(1, 5)
                            val defs = NotificationScheduler.defaultSpiritualTimes(count)
                            val list = MutableList(count) { i ->
                                settings.spiritualTimes.getOrNull(i) ?: "%02d:%02d".format(defs[i].first, defs[i].second)
                            }
                            if (idx in list.indices) list[idx] = formatted
                            onUpdateSettings(settings.copy(spiritualTimes = list))
                        }
                        "MOTIVATIONAL" -> {
                            val list = settings.motivationalTimes.ifEmpty { listOf("08:00") }.toMutableList()
                            if (idx in list.indices) list[idx] = formatted
                            onUpdateSettings(settings.copy(motivationalTimes = list))
                        }
                        "MOTIVATIONAL_ADD" -> {
                            val list = (settings.motivationalTimes + formatted).distinct()
                            onUpdateSettings(settings.copy(motivationalTimes = list))
                        }
                        "DAILY_REVIEW" -> {
                            onUpdateSettings(settings.copy(dailyReviewNotifHour = pickedHour, dailyReviewNotifMinute = pickedMin))
                        }
                    }
                    editingTimeTarget = null
                },
                initialPair.first,
                initialPair.second,
                true
            )
            dlg.setOnDismissListener { editingTimeTarget = null }
            dlg.show()
        }
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            Text(subtitle, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun HeaderImageCropDialog(
    source: Bitmap,
    onCancel: () -> Unit,
    onConfirm: (Bitmap) -> Unit
) {
    val imgBitmap = remember(source) { source.asImageBitmap() }
    var zoom by remember { mutableFloatStateOf(1f) }
    var offsetX by remember { mutableFloatStateOf(0f) }
    var offsetY by remember { mutableFloatStateOf(0f) }
    var rotate90Count by remember { mutableIntStateOf(0) }
    var fineAngle by remember { mutableFloatStateOf(0f) }
    var flipH by remember { mutableStateOf(false) }
    var flipV by remember { mutableStateOf(false) }
    var boxSize by remember { mutableStateOf(IntSize.Zero) }
    val totalRotation = (rotate90Count * 90f) + fineAngle

    // Base cover scale so the image always fills the fixed header frame
    val baseScale = if (boxSize.width > 0 && boxSize.height > 0) {
        max(
            boxSize.width.toFloat() / source.width.toFloat(),
            boxSize.height.toFloat() / source.height.toFloat()
        )
    } else 1f
    val totalScale = baseScale * zoom
    val scaledW = source.width * totalScale
    val scaledH = source.height * totalScale
    val maxOffX = ((scaledW - boxSize.width) / 2f).coerceAtLeast(0f)
    val maxOffY = ((scaledH - boxSize.height) / 2f).coerceAtLeast(0f)

    Dialog(
        onDismissRequest = onCancel,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Surface(
                modifier = Modifier.fillMaxWidth(0.94f),
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 6.dp
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("برش و تنظیم کادر سربرگ", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text(
                        "عکس را با انگشت جابه‌جا یا زوم کنید تا قسمت دلخواه داخل کادر قرار بگیرد.",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    val density = LocalDensity.current
                    val clampedX = offsetX.coerceIn(-maxOffX, maxOffX)
                    val clampedY = offsetY.coerceIn(-maxOffY, maxOffY)

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(2.0f)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0xFF14110E))
                            .border(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.85f), RoundedCornerShape(16.dp))
                            .onSizeChanged { boxSize = it }
                            .pointerInput(boxSize, baseScale) {
                                detectTransformGestures { _, pan, gestureZoom, _ ->
                                    val nz = (zoom * gestureZoom).coerceIn(1f, 3.5f)
                                    val ns = baseScale * nz
                                    val mx = ((source.width * ns - boxSize.width) / 2f).coerceAtLeast(0f)
                                    val my = ((source.height * ns - boxSize.height) / 2f).coerceAtLeast(0f)
                                    zoom = nz
                                    offsetX = (offsetX + pan.x).coerceIn(-mx, mx)
                                    offsetY = (offsetY + pan.y).coerceIn(-my, my)
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        if (boxSize.width > 0 && boxSize.height > 0) {
                            Image(
                                bitmap = imgBitmap,
                                contentDescription = "پیش‌نمایش برش",
                                contentScale = ContentScale.FillBounds,
                                modifier = Modifier
                                    .requiredSize(
                                        width = with(density) { scaledW.toDp() },
                                        height = with(density) { scaledH.toDp() }
                                    )
                                    .offset { IntOffset(clampedX.roundToInt(), clampedY.roundToInt()) }
                                    .graphicsLayer {
                                        rotationZ = totalRotation
                                        scaleX = if (flipH) -1f else 1f
                                        scaleY = if (flipV) -1f else 1f
                                    }
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("بزرگ‌نمایی", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Slider(
                            value = zoom,
                            onValueChange = { nz ->
                                zoom = nz.coerceIn(1f, 3.5f)
                                val ns = baseScale * zoom
                                val mx = ((source.width * ns - boxSize.width) / 2f).coerceAtLeast(0f)
                                val my = ((source.height * ns - boxSize.height) / 2f).coerceAtLeast(0f)
                                offsetX = offsetX.coerceIn(-mx, mx)
                                offsetY = offsetY.coerceIn(-my, my)
                            },
                            valueRange = 1f..3.5f,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("چرخش دقیق", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Slider(
                            value = fineAngle,
                            onValueChange = { fineAngle = it },
                            valueRange = -45f..45f,
                            modifier = Modifier.weight(1f)
                        )
                        Text("${TripleCalendar.toPersianDigits(fineAngle.roundToInt())}°", fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        OutlinedButton(
                            onClick = { rotate90Count = (rotate90Count + 1) % 4 },
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.RotateRight, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(3.dp))
                            Text("۹۰°", fontSize = 11.sp)
                        }
                        FilterChip(
                            selected = flipH,
                            onClick = { flipH = !flipH },
                            label = { Text("آینه افقی", fontSize = 10.5.sp) },
                            modifier = Modifier.weight(1f)
                        )
                        FilterChip(
                            selected = flipV,
                            onClick = { flipV = !flipV },
                            label = { Text("آینه عمودی", fontSize = 10.5.sp) },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(onClick = { zoom = 1f; offsetX = 0f; offsetY = 0f; rotate90Count = 0; fineAngle = 0f; flipH = false; flipV = false }) {
                            Text("بازنشانی", fontSize = 12.sp)
                        }
                        Spacer(modifier = Modifier.weight(1f))
                        OutlinedButton(onClick = onCancel, shape = RoundedCornerShape(12.dp)) {
                            Text("انصراف", fontSize = 12.sp)
                        }
                        Button(
                            shape = RoundedCornerShape(12.dp),
                            onClick = {
                                val cropped = try {
                                    if (boxSize.width > 0 && boxSize.height > 0 && totalScale > 0f) {
                                        val cx = source.width / 2f - offsetX.coerceIn(-maxOffX, maxOffX) / totalScale
                                        val cy = source.height / 2f - offsetY.coerceIn(-maxOffY, maxOffY) / totalScale
                                        val cropW = (boxSize.width / totalScale).toInt().coerceIn(1, source.width)
                                        val cropH = (boxSize.height / totalScale).toInt().coerceIn(1, source.height)
                                        val left = (cx - cropW / 2f).toInt().coerceIn(0, source.width - cropW)
                                        val top = (cy - cropH / 2f).toInt().coerceIn(0, source.height - cropH)
                                        val raw = Bitmap.createBitmap(source, left, top, cropW, cropH)
                                        val transformed = if (totalRotation != 0f || flipH || flipV) {
                                            val m = Matrix().apply {
                                                postScale(if (flipH) -1f else 1f, if (flipV) -1f else 1f, raw.width / 2f, raw.height / 2f)
                                                postRotate(totalRotation, raw.width / 2f, raw.height / 2f)
                                            }
                                            Bitmap.createBitmap(raw, 0, 0, raw.width, raw.height, m, true)
                                        } else raw
                                        Bitmap.createScaledBitmap(transformed, 960, 480, true)
                                    } else source
                                } catch (_: Exception) {
                                    source
                                }
                                onConfirm(cropped)
                            }
                        ) {
                            Text("برش و ذخیره", fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}


@Composable
private fun PresetsGalleryDialog(
    options: List<Triple<String, String, Int>>,
    selectedKey: String,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth().heightIn(max = 580.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("طرح‌های آماده سربرگ", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    IconButton(onClick = onDismiss, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "بستن")
                    }
                }
                HorizontalDivider(thickness = 0.6.dp, color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                Column(
                    modifier = Modifier.fillMaxWidth().weight(1f, fill = false).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    options.chunked(2).forEach { pair ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            pair.forEach { (key, label, resId) ->
                                val sel = selectedKey == key
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { onSelect(key) }
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .aspectRatio(2f)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(MaterialTheme.colorScheme.surfaceVariant)
                                            .border(
                                                width = if (sel) 2.5.dp else 0.7.dp,
                                                color = if (sel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                                shape = RoundedCornerShape(12.dp)
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (resId != 0) {
                                            Image(
                                                painter = painterResource(resId),
                                                contentDescription = label,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                        } else {
                                            Icon(Icons.Default.Block, contentDescription = null, modifier = Modifier.size(22.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        label,
                                        fontSize = 11.sp,
                                        fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium,
                                        color = if (sel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1
                                    )
                                }
                            }
                            if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}


@Composable
private fun CollapsibleSettingGroup(
    title: String,
    summary: String,
    swatchColor: Color? = null,
    initiallyExpanded: Boolean = false,
    content: @Composable ColumnScope.() -> Unit
) {
    var expanded by remember { mutableStateOf(initiallyExpanded) }
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.28f),
        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded }
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(title, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (swatchColor != null) {
                            Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(swatchColor))
                        }
                        Text(summary, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                    }
                }
                Icon(
                    imageVector = if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = if (expanded) "بستن" else "باز کردن",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(start = 12.dp, end = 12.dp, bottom = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    content = content
                )
            }
        }
    }
}

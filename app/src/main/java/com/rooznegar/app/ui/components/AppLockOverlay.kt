package com.rooznegar.app.ui.components

import android.app.Activity
import android.app.KeyguardManager
import android.content.Context
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backspace
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rooznegar.app.calendar.TripleCalendar

@Composable
fun AppLockOverlay(
    pin: String,
    useDeviceCredential: Boolean,
    title: String = "روزنگار قفل است",
    onUnlocked: () -> Unit
) {
    val context = LocalContext.current
    var entered by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val credLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            onUnlocked()
        }
    }

    val launchDeviceCredential: () -> Unit = {
        val km = context.getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager
        @Suppress("DEPRECATION")
        val intent = km?.createConfirmDeviceCredentialIntent("باز کردن روزنگار", "برای ورود هویت خود را تأیید کنید")
        if (intent != null) credLauncher.launch(intent)
    }

    LaunchedEffect(Unit) {
        if (useDeviceCredential && pin.isBlank()) {
            launchDeviceCredential()
        }
    }

    LaunchedEffect(entered) {
        if (entered.length == 4 && pin.length == 4) {
            if (entered == pin) {
                errorMsg = null
                onUnlocked()
            } else {
                errorMsg = "رمز اشتباه است"
                entered = ""
            }
        }
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(
                modifier = Modifier.fillMaxSize().padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.Lock,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(30.dp)
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    if (errorMsg != null) errorMsg!! else "برای ادامه رمز ۴ رقمی خود را وارد کنید",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (errorMsg != null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (pin.length == 4) {
                    Spacer(modifier = Modifier.height(24.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        for (i in 0 until 4) {
                            val filled = i < entered.length
                            Box(
                                modifier = Modifier
                                    .size(16.dp)
                                    .clip(CircleShape)
                                    .background(if (filled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant)
                                    .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(28.dp))
                    val rows = listOf(
                        listOf("1", "2", "3"),
                        listOf("4", "5", "6"),
                        listOf("7", "8", "9"),
                        listOf("", "0", "DEL")
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        rows.forEach { r ->
                            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                                r.forEach { key ->
                                    if (key.isEmpty()) {
                                        Spacer(modifier = Modifier.size(66.dp))
                                    } else {
                                        Surface(
                                            modifier = Modifier
                                                .size(66.dp)
                                                .clip(CircleShape)
                                                .clickable {
                                                    errorMsg = null
                                                    if (key == "DEL") {
                                                        if (entered.isNotEmpty()) entered = entered.dropLast(1)
                                                    } else if (entered.length < 4) {
                                                        entered += key
                                                    }
                                                },
                                            shape = CircleShape,
                                            color = MaterialTheme.colorScheme.surface,
                                            tonalElevation = 1.dp
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                if (key == "DEL") {
                                                    Icon(Icons.Default.Backspace, contentDescription = "پاک کردن", modifier = Modifier.size(22.dp))
                                                } else {
                                                    Text(TripleCalendar.toPersianDigits(key), fontSize = 22.sp, fontWeight = FontWeight.SemiBold)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if (useDeviceCredential) {
                    Spacer(modifier = Modifier.height(24.dp))
                    OutlinedButton(
                        onClick = launchDeviceCredential,
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Default.Security, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("باز کردن با قفل / اثر انگشت گوشی")
                    }
                }
            }
        }
    }
}

package com.amjtok.app

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Ink = Color(0xFF08090D)
private val Panel = Color(0xFF151821)
private val Lilac = Color(0xFFB7A6FF)
private val White = Color(0xFFF6F5FA)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { AMJTOKScreen(
            onOverlay = { openOverlay() },
            onPermission = { openOverlayPermission() }
        ) }
    }

    private fun openOverlayPermission() {
        if (!Settings.canDrawOverlays(this)) {
            startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
        }
    }

    private fun openOverlay() {
        if (Settings.canDrawOverlays(this)) {
            startService(Intent(this, FloatingWindowService::class.java))
        } else openOverlayPermission()
    }
}

@Composable
private fun AMJTOKScreen(onOverlay: () -> Unit, onPermission: () -> Unit) {
    var link by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("الصق رابط فيديو تملكه أو لديك إذن بتنزيله") }
    val clipboard = LocalClipboardManager.current
    MaterialTheme(colorScheme = darkColorScheme(
        background = Ink, surface = Panel, primary = Lilac,
        onBackground = White, onSurface = White
    )) {
        Surface(Modifier.fillMaxSize(), color = Ink) {
            Column(
                Modifier.fillMaxSize().padding(horizontal = 24.dp, vertical = 30.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(Modifier.height(24.dp))
                Box(
                    Modifier.size(82.dp).background(Panel, RoundedCornerShape(26.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("A", color = Lilac, fontSize = 43.sp, fontWeight = FontWeight.Black)
                }
                Spacer(Modifier.height(18.dp))
                Text("AMJTOK", color = White, fontSize = 30.sp, fontWeight = FontWeight.Bold, letterSpacing = 3.sp)
                Text("رابطك، بواجهة بسيطة", color = Color.LightGray, fontSize = 13.sp)
                Spacer(Modifier.height(38.dp))
                Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(24.dp)) {
                    Column(Modifier.padding(20.dp)) {
                        Text("إضافة رابط", color = White, fontWeight = FontWeight.SemiBold, fontSize = 18.sp)
                        Spacer(Modifier.height(14.dp))
                        OutlinedTextField(
                            value = link, onValueChange = { link = it },
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = { Text("https://www.tiktok.com/...") },
                            leadingIcon = { Icon(Icons.Default.Link, null, tint = Lilac) },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = White, unfocusedTextColor = White,
                                focusedBorderColor = Lilac, unfocusedBorderColor = Color.Gray,
                                cursorColor = Lilac
                            )
                        )
                        Spacer(Modifier.height(10.dp))
                        OutlinedButton(onClick = {
                            clipboard.getText()?.text?.let { link = it }
                        }, modifier = Modifier.fillMaxWidth()) {
                            Icon(Icons.Default.ContentPaste, null)
                            Spacer(Modifier.width(8.dp))
                            Text("لصق الرابط")
                        }
                        Spacer(Modifier.height(8.dp))
                        Button(
                            onClick = {
                                message = if (LinkTools.isTikTokLink(link)) {
                                    "الرابط صحيح مبدئياً. تنزيل الملفات يحتاج مصدر تنزيل مصرح به."
                                } else "تأكد من إدخال رابط TikTok صحيح."
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = Lilac, contentColor = Ink)
                        ) { Text("فحص الرابط", fontWeight = FontWeight.Bold) }
                        Spacer(Modifier.height(12.dp))
                        Text(message, color = Color.LightGray, fontSize = 12.sp)
                    }
                }
                Spacer(Modifier.height(22.dp))
                Button(
                    onClick = onOverlay,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Panel, contentColor = White)
                ) {
                    Icon(Icons.Default.Widgets, null, tint = Lilac)
                    Spacer(Modifier.width(8.dp))
                    Text("فتح النافذة العائمة")
                }
                TextButton(onClick = onPermission) {
                    Icon(Icons.Default.OpenInNew, null, tint = Lilac)
                    Spacer(Modifier.width(6.dp))
                    Text("تفعيل إذن الظهور فوق التطبيقات", color = Lilac)
                }
                Spacer(Modifier.weight(1f))
                Text("AMJTOK  •  الإصدار 1.0.0", color = Color.Gray, fontSize = 11.sp)
            }
        }
    }
}

object LinkTools {
    fun isTikTokLink(raw: String): Boolean {
        val uri = runCatching { Uri.parse(raw.trim()) }.getOrNull() ?: return false
        val host = uri.host?.lowercase() ?: return false
        return uri.scheme in listOf("http", "https") &&
            (host == "tiktok.com" || host.endsWith(".tiktok.com"))
    }
}

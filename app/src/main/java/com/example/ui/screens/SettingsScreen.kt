package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bluetooth
import android.content.Intent
import android.net.Uri
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.LaptopChromebook
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.BuildConfig
import com.example.ui.components.PixoGlassCard
import com.example.ui.components.PixoGradientButton
import com.example.ui.components.SectionHeader
import com.example.ui.theme.PixoThemeId
import com.example.data.DEFAULT_GITHUB_OWNER
import com.example.data.DEFAULT_GITHUB_REPO
import com.example.viewmodel.PixoViewModel

@Composable
fun SettingsScreen(
    viewModel: PixoViewModel,
    contentPadding: PaddingValues
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val sha256 by viewModel.apkSha256.collectAsStateWithLifecycle()
    val apkSizeMb by viewModel.apkSizeMb.collectAsStateWithLifecycle()
    val keystoreReady by viewModel.keystoreReady.collectAsStateWithLifecycle()
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current

    var activeTab by remember { mutableIntStateOf(0) }
    var editableUrl by remember(settings.directDownloadUrl) { mutableStateOf(settings.directDownloadUrl) }
    var githubOwner by remember { mutableStateOf(DEFAULT_GITHUB_OWNER) }
    var githubRepo by remember { mutableStateOf(DEFAULT_GITHUB_REPO) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
        ) {
            TabRow(selectedTabIndex = activeTab) {
                Tab(
                    selected = activeTab == 0,
                    onClick = { activeTab = 0 },
                    text = { Text("المظهر") },
                    icon = { Icon(Icons.Rounded.Palette, contentDescription = null, modifier = Modifier.size(18.dp)) }
                )
                Tab(
                    selected = activeTab == 1,
                    onClick = { activeTab = 1 },
                    text = { Text("الأمان والتنبيهات") },
                    icon = { Icon(Icons.Rounded.Security, contentDescription = null, modifier = Modifier.size(18.dp)) }
                )
                Tab(
                    selected = activeTab == 2,
                    onClick = { activeTab = 2 },
                    text = { Text("التوزيع والحفظ") },
                    icon = { Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp)) }
                )
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                when (activeTab) {
                    0 -> {
                        item {
                            SectionHeader(
                                title = "السمات اللونية (6 سمات)",
                                subtitle = "تبديل فوري للمظهر الداخلي بأسلوب سينمائي حديث"
                            )
                        }
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                PixoThemeId.entries.chunked(2).forEach { pair ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        pair.forEach { theme ->
                                            val selected = settings.themeId == theme
                                            Surface(
                                                shape = RoundedCornerShape(16.dp),
                                                color = theme.previewBg,
                                                border = BorderStroke(
                                                    width = if (selected) 2.5.dp else 1.dp,
                                                    color = if (selected) theme.previewAccent else MaterialTheme.colorScheme.outlineVariant
                                                ),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .heightIn(min = 84.dp)
                                                    .clickable { viewModel.setTheme(theme) }
                                                    .testTag("theme_card_${theme.name.lowercase()}")
                                            ) {
                                                Column(
                                                    modifier = Modifier.padding(12.dp),
                                                    verticalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.SpaceBetween,
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                                            Box(
                                                                modifier = Modifier
                                                                    .size(14.dp)
                                                                    .clip(CircleShape)
                                                                    .background(theme.previewAccent)
                                                            )
                                                            Box(
                                                                modifier = Modifier
                                                                    .size(14.dp)
                                                                    .clip(CircleShape)
                                                                    .background(theme.previewSecondary)
                                                            )
                                                        }
                                                        if (selected) {
                                                            Icon(
                                                                Icons.Rounded.CheckCircle,
                                                                contentDescription = "مفعلة",
                                                                tint = theme.previewAccent,
                                                                modifier = Modifier.size(18.dp)
                                                            )
                                                        }
                                                    }
                                                    Spacer(modifier = Modifier.height(8.dp))
                                                    Text(
                                                        text = theme.titleAr,
                                                        style = MaterialTheme.typography.labelLarge,
                                                        color = if (theme.isDark) Color.White else Color(0xFF0F172A)
                                                    )
                                                    Text(
                                                        text = theme.subtitleAr,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = if (theme.isDark) Color(0xFFCBD5E1) else Color(0xFF475569),
                                                        maxLines = 1
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        item {
                            PixoGlassCard {
                                Text("الخط العربي وحجم القراءة", style = MaterialTheme.typography.titleSmall)
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    FilterChip(
                                        selected = !settings.useCairoForBody,
                                        onClick = { viewModel.setUseCairoBody(false) },
                                        label = { Text("IBM Plex Sans Arabic") },
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    )
                                    FilterChip(
                                        selected = settings.useCairoForBody,
                                        onClick = { viewModel.setUseCairoBody(true) },
                                        label = { Text("Cairo") },
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("مقياس الخط", style = MaterialTheme.typography.labelMedium)
                                    Text("${(settings.fontScale * 100).toInt()}%", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                                }
                                Slider(
                                    value = settings.fontScale,
                                    onValueChange = viewModel::setFontScale,
                                    valueRange = 0.85f..1.25f
                                )
                            }
                        }
                    }

                    1 -> {
                        item {
                            PixoGlassCard(highlighted = true) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Rounded.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                    Text("التشفير المحلي والخصوصية", style = MaterialTheme.typography.titleMedium)
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("تشفير المشاريع AES-256-GCM", style = MaterialTheme.typography.titleSmall)
                                        Text(
                                            if (keystoreReady) "مفاتيح Android Keystore المعزولة جاهزة ونشطة" else "تعذر الوصول إلى Keystore",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Switch(
                                        checked = settings.encryptLocalProjects,
                                        onCheckedChange = viewModel::setEncryptLocal
                                    )
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = Color(0xFF10B981), modifier = Modifier.size(16.dp))
                                            Text("allowBackup=\"false\" مفعّل", style = MaterialTheme.typography.labelLarge)
                                        }
                                        Text("لا يُرسل أي مشروع أو وسائط إلى سحابة أو Google Drive.", style = MaterialTheme.typography.bodySmall)
                                        Text("Firebase AI Logic محمي بـ App Check (بدون تسجيل دخول أو مفاتيح مكشوفة).", style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }
                        }
                        item {
                            PixoGlassCard {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Rounded.Notifications, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                        Column {
                                            Text("التنبيهات المحلية", style = MaterialTheme.typography.titleSmall)
                                            Text("إشعارات إتمام التوليد والتصدير داخل التطبيق", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                    Switch(
                                        checked = settings.localNotificationsEnabled,
                                        onCheckedChange = viewModel::setNotifications
                                    )
                                }
                            }
                        }
                    }

                    2 -> {
                        item {
                            PixoGlassCard(highlighted = true) {
                                Text("حزمة التثبيت والتوزيع المباشر", style = MaterialTheme.typography.titleMedium)
                                Spacer(modifier = Modifier.height(6.dp))
                                Text("الملف: Pixo_GI.apk", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                                Text("معرّف الحزمة: ${BuildConfig.APPLICATION_ID}", style = MaterialTheme.typography.bodySmall)
                                Text(
                                    "الإصدار: ${BuildConfig.VERSION_NAME} (versionCode: ${BuildConfig.VERSION_CODE}) • الحجم الحالي: ${"%.1f".format(apkSizeMb)} ميجابايت",
                                    style = MaterialTheme.typography.bodySmall
                                )
                                Text("التوقيع: APK Signature Scheme v2", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Spacer(modifier = Modifier.height(10.dp))
                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text("بصمة التحقق SHA-256 الفعلية:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = sha256,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        OutlinedButton(
                                            onClick = {
                                                clipboard.setText(AnnotatedString(sha256))
                                                viewModel.notify("تم نسخ بصمة SHA-256")
                                            },
                                            modifier = Modifier.heightIn(min = 48.dp)
                                        ) {
                                            Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("نسخ البصمة")
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(12.dp))
                                PixoGradientButton(
                                    text = "حفظ ومشاركة Pixo_GI.apk",
                                    icon = Icons.Rounded.Share,
                                    testTag = "settings_share_apk_button",
                                    onClick = viewModel::sharePixoGiApk
                                )
                            }
                        }

                        item {
                            PixoGlassCard {
                                Text("رابط التحميل المباشر (GitHub Releases HTTPS)", style = MaterialTheme.typography.titleSmall)
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(
                                        value = githubOwner,
                                        onValueChange = { githubOwner = it.trim() },
                                        label = { Text("مستخدم GitHub") },
                                        singleLine = true,
                                        modifier = Modifier.weight(1f)
                                    )
                                    OutlinedTextField(
                                        value = githubRepo,
                                        onValueChange = { githubRepo = it.trim() },
                                        label = { Text("المستودع") },
                                        singleLine = true,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                OutlinedButton(
                                    onClick = {
                                        if (githubOwner.isBlank() || githubRepo.isBlank()) {
                                            viewModel.notify("أدخل اسم مستخدم GitHub واسم المستودع أولاً")
                                        } else {
                                            val built = "https://github.com/$githubOwner/$githubRepo/releases/latest/download/Pixo_GI.apk"
                                            editableUrl = built
                                            viewModel.setDownloadUrl(built)
                                        }
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("build_direct_url_button")
                                ) { Text("توليد رابط التحميل المباشر تلقائياً") }
                                Spacer(modifier = Modifier.height(8.dp))
                                OutlinedTextField(
                                    value = editableUrl,
                                    onValueChange = { editableUrl = it },
                                    label = { Text("الرابط النهائي") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(
                                        onClick = { viewModel.setDownloadUrl(editableUrl) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                    ) { Text("حفظ الرابط") }
                                    OutlinedButton(
                                        onClick = {
                                            clipboard.setText(AnnotatedString(editableUrl))
                                            viewModel.notify("تم نسخ رابط التحميل المباشر")
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                    ) { Text("نسخ الرابط") }
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                PixoGradientButton(
                                    text = "فتح رابط التحميل المباشر (HTTPS)",
                                    icon = Icons.Rounded.Download,
                                    testTag = "open_direct_download_button",
                                    onClick = {
                                        val clean = editableUrl.trim()
                                        if (!clean.startsWith("https://") || clean.contains("/OWNER/")) {
                                            viewModel.notify("أدخل رابط GitHub Releases حقيقي يبدأ بـ https:// أولاً")
                                        } else {
                                            runCatching {
                                                context.startActivity(
                                                    Intent(Intent.ACTION_VIEW, Uri.parse(clean)).apply {
                                                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                                    }
                                                )
                                            }.onFailure {
                                                viewModel.notify("تعذر فتح المتصفح للرابط")
                                            }
                                        }
                                    }
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    "ملف البناء التلقائي متاح في .github/workflows/build-apk.yml لإصدار Pixo_GI.apk وحساب SHA-256 تلقائياً عند كل وسم v*.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        item {
                            PixoGlassCard {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(Icons.Rounded.Bluetooth, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                    Text("النقل المحلي والبلوتوث", style = MaterialTheme.typography.titleSmall)
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    "اضغط «حفظ ومشاركة Pixo_GI.apk» ثم اختر Quick Share أو البلوتوث لإرسال التطبيق مباشرة لأجهزة أندرويد القريبة بدون إنترنت.",
                                    style = MaterialTheme.typography.bodySmall
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(Icons.Rounded.LaptopChromebook, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                    Text("إرشادات التشغيل على ChromeOS", style = MaterialTheme.typography.titleSmall)
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    "يدعم Pixo GI الشاشات العريضة بشريط تنقل جانبي (Navigation Rail). لتثبيت Pixo_GI.apk على Chromebook، فعّل بيئة Linux (Crostini) أو وضع المطور ثم شغّل التطبيق بحجم نافذة قابل للتغيير.",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

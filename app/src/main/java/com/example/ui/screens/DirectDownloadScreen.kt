package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.QrCode
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.example.data.DEFAULT_GITHUB_OWNER
import com.example.data.DEFAULT_GITHUB_REPO
import com.example.viewmodel.PixoViewModel

@Composable
fun DirectDownloadScreen(
    viewModel: PixoViewModel,
    contentPadding: PaddingValues
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val sha256 by viewModel.apkSha256.collectAsStateWithLifecycle()
    val apkSizeMb by viewModel.apkSizeMb.collectAsStateWithLifecycle()
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current

    var editableUrl by remember(settings.directDownloadUrl) { mutableStateOf(settings.directDownloadUrl) }
    var githubOwner by remember { mutableStateOf(DEFAULT_GITHUB_OWNER) }
    var githubRepo by remember { mutableStateOf(DEFAULT_GITHUB_REPO) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                SectionHeader(
                    title = "مركز التحميل المباشر والتوزيع",
                    subtitle = "رابط HTTPS مباشر لـ Pixo_GI.apk • بصمة SHA-256 • تفاصيل الإصدار والتوقيع"
                )
            }

            // Main Download Card
            item {
                PixoGlassCard(highlighted = true) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.Download, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text("حزمة التثبيت المباشر Pixo_GI.apk", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(10.dp))

                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("معرّف الحزمة: ${BuildConfig.APPLICATION_ID}", style = MaterialTheme.typography.bodySmall)
                            Text("الإصدار: ${BuildConfig.VERSION_NAME} (versionCode: ${BuildConfig.VERSION_CODE})", style = MaterialTheme.typography.bodySmall)
                            Text("الحجم التقريبي: ${"%.1f".format(apkSizeMb.coerceAtLeast(32.0))} ميجابايت", style = MaterialTheme.typography.bodySmall)
                            Text("التوقيع الأمني: APK Signature Scheme v2", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text("رابط التحميل المباشر (GitHub Releases HTTPS)", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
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
                                viewModel.notify("تم توليد الرابط المباشر بنجاح")
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Rounded.QrCode, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("توليد رابط التحميل المباشر تلقائياً")
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = editableUrl,
                        onValueChange = { editableUrl = it },
                        label = { Text("رابط التحميل النهائي") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                clipboard.setText(AnnotatedString(editableUrl))
                                viewModel.notify("تم نسخ رابط التحميل المباشر")
                            },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("نسخ الرابط")
                        }
                        OutlinedButton(
                            onClick = { viewModel.setDownloadUrl(editableUrl) },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                        ) {
                            Text("حفظ")
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    PixoGradientButton(
                        text = "فتح رابط التحميل المباشر في المتصفح",
                        icon = Icons.Rounded.Download,
                        testTag = "open_direct_download_screen_btn",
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
                                    viewModel.notify("تعذر فتح المتصفح")
                                }
                            }
                        }
                    )
                }
            }

            // SHA-256 Checksum Verification Card
            item {
                PixoGlassCard {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.Security, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text("بصمة التحقق الأمنية SHA-256", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = sha256,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = {
                            clipboard.setText(AnnotatedString(sha256))
                            viewModel.notify("تم نسخ بصمة التحقق SHA-256")
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("نسخ بصمة التحقق SHA-256")
                    }
                }
            }

            // Share APK local action
            item {
                OutlinedButton(
                    onClick = viewModel::sharePixoGiApk,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 50.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("مشاركة حزمة التثبيت محلياً (APK / Bluetooth)")
                }
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

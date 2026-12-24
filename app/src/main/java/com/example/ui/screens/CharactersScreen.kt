package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.CharacterPreset
import com.example.data.PixoCatalog
import com.example.ui.components.PixoGlassCard
import com.example.ui.components.PixoGradientButton
import com.example.ui.components.SectionHeader
import com.example.viewmodel.PixoViewModel

@Composable
fun CharactersScreen(
    viewModel: PixoViewModel,
    contentPadding: PaddingValues
) {
    val characters by viewModel.allCharacters.collectAsStateWithLifecycle()
    val genLoading by viewModel.characterGenLoading.collectAsStateWithLifecycle()
    var showDesigner by remember { mutableStateOf(false) }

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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                SectionHeader(
                    title = "مصمم الشخصيات (${characters.size})",
                    subtitle = "15 شخصية جاهزة + التوليد الحر والموجّه عبر GI"
                )
            }

            item {
                PixoGradientButton(
                    text = if (genLoading) "جاري توليد الشخصية عبر GI..." else "إضافة أو توليد شخصية جديدة",
                    icon = Icons.Rounded.PersonAdd,
                    enabled = !genLoading,
                    testTag = "add_character_button",
                    onClick = { showDesigner = true }
                )
            }

            items(characters, key = { it.id }) { character ->
                PixoGlassCard(highlighted = character.isCustom) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                                .background(character.accentColor.copy(alpha = 0.22f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = character.name.take(1),
                                style = MaterialTheme.typography.titleLarge,
                                color = character.accentColor,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(character.name, style = MaterialTheme.typography.titleMedium)
                                Surface(
                                    color = if (character.isCustom) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = if (character.isCustom) "مخصّصة" else character.categoryAge,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (character.isCustom) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                            Text(
                                character.roleSummary,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text("المظهر: ${character.appearance}", style = MaterialTheme.typography.bodySmall)
                            Text("الزي: ${character.outfitGear}", style = MaterialTheme.typography.bodySmall)
                            Text(
                                "لغة الجسد: ${character.bodyLanguage}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        Icons.Rounded.RecordVoiceOver,
                                        contentDescription = null,
                                        tint = character.accentColor,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        character.voiceToneDialect,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                TextButton(
                                    onClick = {
                                        val profile = PixoCatalog.dialectProfiles.firstOrNull {
                                            character.voiceToneDialect.contains(it.regionAr.take(3))
                                        } ?: PixoCatalog.dialectProfiles.first()
                                        viewModel.speakTts(
                                            "أنا ${character.name}، ${character.roleSummary}.",
                                            profile,
                                            profile.pitch,
                                            profile.rate
                                        )
                                    },
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) {
                                    Text("اختبار الصوت")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDesigner) {
        var guided by remember { mutableStateOf(true) }
        var name by remember { mutableStateOf("") }
        var description by remember { mutableStateOf("") }
        var categoryAge by remember { mutableStateOf("شاب • 27 سنة") }
        var appearance by remember { mutableStateOf("") }
        var outfit by remember { mutableStateOf("") }
        var dialect by remember { mutableStateOf("واثق • فصحى سينمائية") }
        var bodyLanguage by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showDesigner = false },
            title = { Text("مصمم الشخصيات الذكي") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = guided,
                            onClick = { guided = true },
                            label = { Text("توليد موجّه") },
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                        FilterChip(
                            selected = !guided,
                            onClick = { guided = false },
                            label = { Text("توليد حر") },
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("اسم الشخصية (للحفظ اليدوي)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("فكرة أو وصف الشخصية") },
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (guided) {
                        OutlinedTextField(
                            value = categoryAge,
                            onValueChange = { categoryAge = it },
                            label = { Text("الفئة والعمر") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = appearance,
                            onValueChange = { appearance = it },
                            label = { Text("المظهر والملامح") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = outfit,
                            onValueChange = { outfit = it },
                            label = { Text("الزي والمعدات") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = dialect,
                            onValueChange = { dialect = it },
                            label = { Text("نبرة الصوت واللهجة") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = bodyLanguage,
                            onValueChange = { bodyLanguage = it },
                            label = { Text("لغة الجسد") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            },
            confirmButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(
                        onClick = {
                            if (name.isNotBlank()) {
                                viewModel.addCustomCharacter(
                                    CharacterPreset(
                                        id = "",
                                        name = name.trim(),
                                        categoryAge = categoryAge,
                                        appearance = appearance.ifBlank { "ملامح سينمائية مميزة" },
                                        outfitGear = outfit.ifBlank { "زي متناسق مع المشهد" },
                                        voiceToneDialect = dialect,
                                        bodyLanguage = bodyLanguage.ifBlank { "حضور ثابت ومعبّر" },
                                        accentColor = Color(0xFF3B82F6),
                                        roleSummary = description.ifBlank { "شخصية مخصصة" },
                                        isCustom = true
                                    )
                                )
                                showDesigner = false
                            }
                        }
                    ) {
                        Text("حفظ يدوي")
                    }
                    Button(
                        onClick = {
                            viewModel.generateAndSaveCharacter(
                                description = description.ifBlank { name },
                                guided = guided,
                                categoryAge = categoryAge,
                                appearance = appearance,
                                outfit = outfit,
                                dialect = dialect,
                                bodyLanguage = bodyLanguage
                            )
                            showDesigner = false
                        }
                    ) {
                        if (genLoading) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("توليد بـ GI")
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { showDesigner = false }) { Text("إلغاء") }
            }
        )
    }
}

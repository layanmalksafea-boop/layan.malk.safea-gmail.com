package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.data.PixoCatalog
import com.example.ui.components.PixoGlassCard
import com.example.ui.components.SectionHeader

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AssetBankScreen(contentPadding: PaddingValues) {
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
                    title = "بنك الأصول الرقمية المحلي",
                    subtitle = "15 شخصية • 11 قالباً • 31 مؤثراً • 16 لهجة • 32 حركة كاميرا • 14 نمطاً • 10 عناصر • 14 خطاً • 12 نمط نص"
                )
            }

            item {
                AssetTagCard("حركات الكاميرا (${PixoCatalog.cameraMovements.size})", PixoCatalog.cameraMovements)
            }
            item {
                AssetTagCard("الأنماط السينمائية (${PixoCatalog.cinematicStyles.size})", PixoCatalog.cinematicStyles)
            }
            item {
                AssetTagCard("العناصر البصرية (${PixoCatalog.visualElements.size})", PixoCatalog.visualElements)
            }
            item {
                AssetTagCard("الخطوط المدعومة (${PixoCatalog.fontNames.size})", PixoCatalog.fontNames)
            }
            item {
                AssetTagCard("أنماط عرض النص (${PixoCatalog.textDisplayStyles.size})", PixoCatalog.textDisplayStyles)
            }
            item {
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AssetTagCard(title: String, items: List<String>) {
    PixoGlassCard {
        Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
        Spacer(modifier = Modifier.height(8.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items.forEach { item ->
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Text(
                        text = item,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}

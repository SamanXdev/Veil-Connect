package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.SelectAll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.AppLanguage
import com.example.data.model.TestStatus
import com.example.data.model.V2RayConfigItem
import com.example.ui.components.V2RayCard
import com.example.ui.theme.AppStrings
import com.example.ui.theme.CyberBlue
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.StatusGreen

@Composable
fun DailyConfigsScreen(
    todayConfigs: List<V2RayConfigItem>,
    allConfigs: List<V2RayConfigItem> = emptyList(),
    batchLimit: Int,
    onBatchLimitChange: (Int) -> Unit,
    language: AppLanguage,
    isTesting: Boolean,
    onTestTodayConfigs: () -> Unit,
    onRefresh: () -> Unit,
    onTestSingle: (V2RayConfigItem) -> Unit,
    onCopyTodayBatch: (List<V2RayConfigItem>) -> Unit,
    onResetCopiedStats: () -> Unit,
    onToggleFavorite: (V2RayConfigItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val listState = rememberLazyListState()
    var isSelectionMode by remember { mutableStateOf(false) }
    val selectedItemIds = remember { mutableStateListOf<String>() }

    val effectiveConfigs = if (todayConfigs.isNotEmpty()) todayConfigs else allConfigs
    val copiedCount = effectiveConfigs.count { it.isCopiedToday }
    val remainingCount = (effectiveConfigs.size - copiedCount).coerceAtLeast(0)

    // Strict filter for working configs with valid latency (Requirement 3)
    val eligibleWorkingConfigs = remember(effectiveConfigs) {
        effectiveConfigs.filter { config ->
            config.status in listOf(TestStatus.EXCELLENT, TestStatus.GOOD, TestStatus.SLOW) &&
            config.latencyMs != null && config.latencyMs > 0L
        }.sortedWith(
            compareBy<V2RayConfigItem> { it.isCopiedToday }
                .thenBy { it.latencyMs ?: Long.MAX_VALUE }
                .thenBy { it.id }
        )
    }

    // Auto-scroll list to top once testing finishes
    var wasTesting by remember { mutableStateOf(false) }
    LaunchedEffect(isTesting) {
        if (wasTesting && !isTesting) {
            kotlinx.coroutines.delay(120)
            if (effectiveConfigs.isNotEmpty() && !listState.isScrollInProgress) {
                listState.animateScrollToItem(0)
            }
        }
        wasTesting = isTesting
    }

    val protocols = effectiveConfigs.map { it.protocol.uppercase() }.distinct()

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        // Daily Summary Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp)
                .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(18.dp))
                .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f), RoundedCornerShape(18.dp))
                .padding(16.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(StatusGreen.copy(alpha = 0.15f), RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.DateRange, contentDescription = null, tint = StatusGreen, modifier = Modifier.size(22.dp))
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = AppStrings.dailyBatchTitle(language),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${todayConfigs.size} ${if (language == AppLanguage.PERSIAN) "کانفیگ جدید شناسایی شده" else "new configs detected today"}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 11.sp
                            )
                        }
                    }

                    IconButton(
                        onClick = onResetCopiedStats,
                        modifier = Modifier.size(36.dp).testTag("reset_daily_stats_btn")
                    ) {
                        Icon(Icons.Default.RestartAlt, contentDescription = "Reset", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Stats: Copied vs Verified Working vs Remaining
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                            .padding(8.dp)
                    ) {
                        Column {
                            Text(AppStrings.copiedToday(language), fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("$copiedCount", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = NeonPurple)
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1.1f)
                            .background(StatusGreen.copy(alpha = 0.12f), RoundedCornerShape(12.dp))
                            .border(1.dp, StatusGreen.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                            .padding(8.dp)
                    ) {
                        Column {
                            Text(if (language == AppLanguage.PERSIAN) "سالم و تست‌شده" else "Verified Working", fontSize = 10.sp, color = StatusGreen, fontWeight = FontWeight.SemiBold)
                            Text("${eligibleWorkingConfigs.size}", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = StatusGreen)
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                            .padding(8.dp)
                    ) {
                        Column {
                            Text(AppStrings.remainingToday(language), fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("$remainingCount", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }

                // If no verified working configs exist, show helper tip
                if (eligibleWorkingConfigs.isEmpty()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFF59E0B).copy(alpha = 0.12f), RoundedCornerShape(8.dp))
                            .border(0.8.dp, Color(0xFFF59E0B).copy(alpha = 0.35f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Warning, contentDescription = null, tint = Color(0xFFF59E0B), modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = AppStrings.noTestedConfigsTip(language),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontSize = 11.sp,
                                lineHeight = 16.sp
                            )
                        }
                    }
                }

                if (protocols.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        protocols.take(4).forEach { proto ->
                            Box(
                                modifier = Modifier
                                    .background(CyberBlue.copy(alpha = 0.12f), RoundedCornerShape(6.dp))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(proto, fontSize = 10.sp, color = CyberBlue, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Batch Limit Selector (5, 10, 20, 30, 50)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = AppStrings.selectBatchSize(language),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Medium
            )

            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                listOf(10, 20, 30, 50, 100).forEach { amount ->
                    FilterChip(
                        selected = batchLimit == amount,
                        onClick = { onBatchLimitChange(amount) },
                        label = { Text("$amount", fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = StatusGreen.copy(alpha = 0.25f),
                            selectedLabelColor = StatusGreen
                        )
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Primary Action: Copy Today's Configurations
        Button(
            onClick = {
                // Select strictly verified working configs with valid latency (Requirement 3)
                val candidates = eligibleWorkingConfigs.take(batchLimit)

                if (candidates.isEmpty()) {
                    val msg = if (language == AppLanguage.PERSIAN)
                        "هیچ کانفیگ تست‌شده و سالمی یافت نشد. لطفاً ابتدا دکمه «تست کانفیگ‌های امروز» را بزنید."
                    else
                        "No verified working configs available. Please tap 'Test Today's' first."
                    Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                } else {
                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    val joined = candidates.joinToString("\n") { it.rawUrl }
                    clipboard.setPrimaryClip(ClipData.newPlainText("Daily V2Ray Batch", joined))
                    onCopyTodayBatch(candidates)

                    if (candidates.size < batchLimit) {
                        val msg = if (language == AppLanguage.PERSIAN)
                            "تنها ${candidates.size} کانفیگ فعال و دارای پینگ معتبر کپی شد (کمتر از مقدار درخواستی $batchLimit). کانفیگ‌های بیشتری را تست کنید تا بسته کامل دریافت شود."
                        else
                            "Copied all ${candidates.size} available working configs (less than requested $batchLimit). Test more configs to get a full batch."
                        Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                    } else {
                        Toast.makeText(context, AppStrings.configsCopiedCount(language, candidates.size), Toast.LENGTH_SHORT).show()
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 44.dp)
                .testTag("copy_todays_batch_btn"),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp, vertical = 8.dp),
            colors = ButtonDefaults.buttonColors(containerColor = StatusGreen, contentColor = Color(0xFF003822)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "${AppStrings.copyTodays(language)} ($batchLimit)",
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                maxLines = 1
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Secondary Buttons: Test Today's + Select + Refresh
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = onTestTodayConfigs,
                modifier = Modifier.weight(1f).heightIn(min = 40.dp).testTag("test_todays_btn"),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(15.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(AppStrings.testTodays(language), fontSize = 11.sp, maxLines = 1)
            }

            OutlinedButton(
                onClick = onRefresh,
                modifier = Modifier.heightIn(min = 40.dp).testTag("refresh_daily_btn"),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(15.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(AppStrings.fetchAll(language), fontSize = 11.sp, maxLines = 1)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Configurations List
        if (effectiveConfigs.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.DateRange, contentDescription = null, tint = StatusGreen.copy(alpha = 0.5f), modifier = Modifier.size(48.dp))
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = if (language == AppLanguage.PERSIAN) "هیچ کانفیگی یافت نشد. روی دریافت منابع کلیک کنید." else "No configurations found. Tap Fetch to retrieve.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 12.sp
                    )
                }
            }
        } else {
            val sortedList = remember(effectiveConfigs) {
                effectiveConfigs.sortedWith(
                    compareBy<V2RayConfigItem> {
                        when (it.status) {
                            TestStatus.EXCELLENT -> 1
                            TestStatus.GOOD -> 2
                            TestStatus.SLOW -> 3
                            TestStatus.NOT_TESTED -> 4
                            TestStatus.TESTING -> 5
                            else -> 6
                        }
                    }.thenBy { it.latencyMs ?: Long.MAX_VALUE }
                )
            }

            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(sortedList, key = { it.id }) { item ->
                    V2RayCard(
                        config = item,
                        language = language,
                        isSelectionMode = isSelectionMode,
                        isSelected = selectedItemIds.contains(item.id),
                        onSelectionToggle = {
                            if (selectedItemIds.contains(item.id)) selectedItemIds.remove(item.id)
                            else selectedItemIds.add(item.id)
                        },
                        onTestClick = onTestSingle,
                        onCopyClick = { config ->
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            clipboard.setPrimaryClip(ClipData.newPlainText("V2Ray Config", config.rawUrl))
                            val msg = if (language == AppLanguage.PERSIAN) "کانفیگ کپی شد" else "Configuration copied to clipboard"
                            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                        },
                        onFavoriteClick = onToggleFavorite,
                        onRenameClick = { _, _ -> },
                        onDeleteClick = { }
                    )
                }
                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        }
    }
}

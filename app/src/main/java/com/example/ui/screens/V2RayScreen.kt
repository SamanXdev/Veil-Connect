package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SelectAll
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import com.example.ui.components.tutorialHighlight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import com.example.ui.components.CustomPingTestDialog
import androidx.compose.runtime.derivedStateOf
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
import com.example.data.local.DataFreshness
import com.example.data.local.calculateDataFreshness
import com.example.data.model.TestStatus
import com.example.data.model.V2RayConfigItem
import com.example.ui.components.V2RayCard
import com.example.ui.theme.AppStrings
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.StatusRed

enum class V2RayStatusFilter {
    ALL,
    WORKING,
    FAVORITES
}

private fun getV2RayRank(status: TestStatus): Int = when (status) {
    TestStatus.EXCELLENT, TestStatus.GOOD, TestStatus.SLOW -> 1
    TestStatus.NOT_TESTED, TestStatus.TESTING -> 2
    TestStatus.TIMEOUT, TestStatus.FAILED, TestStatus.INVALID -> 3
}

@Composable
fun V2RayScreen(
    configs: List<V2RayConfigItem>,
    language: AppLanguage,
    isTestingAll: Boolean,
    isFetching: Boolean = false,
    highlightWorking: Boolean = false,
    lastRefreshTime: Long = 0L,
    testingProgress: Pair<Int, Int>?,
    onTestSingle: (V2RayConfigItem) -> Unit,
    onTestAll: () -> Unit,
    onTestCustom: (Int) -> Unit = {},
    onCancelTests: () -> Unit,
    onRefresh: () -> Unit,
    onToggleFavorite: (V2RayConfigItem) -> Unit,
    onRenameConfig: (V2RayConfigItem, String) -> Unit,
    onDeleteSingle: (V2RayConfigItem) -> Unit,
    onDeleteUnavailable: () -> Unit,
    onClearHighlight: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val listState = rememberLazyListState()
    var showCustomTestDialog by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedProtocol by remember { mutableStateOf("ALL") }
    var statusFilter by remember { mutableStateOf(V2RayStatusFilter.ALL) }
    var isSelectionMode by remember { mutableStateOf(false) }
    val selectedItemIds = remember { mutableStateListOf<String>() }
    var showCleanupDialog by remember { mutableStateOf(false) }

    // Count failed items for confirmation dialog
    val failedCount = remember(configs) {
        configs.count { it.status in listOf(TestStatus.TIMEOUT, TestStatus.FAILED, TestStatus.INVALID) }
    }

    // 4-Tier Sorting Priority
    val filteredConfigs by remember(configs, searchQuery, selectedProtocol, statusFilter) {
        derivedStateOf {
            var list = configs.filter { item ->
                val matchesSearch = searchQuery.isBlank() ||
                        item.name.contains(searchQuery, ignoreCase = true) ||
                        item.server.contains(searchQuery, ignoreCase = true) ||
                        item.port.toString().contains(searchQuery)

                val matchesProtocol = selectedProtocol == "ALL" ||
                        item.protocol.equals(selectedProtocol, ignoreCase = true)

                val matchesStatus = when (statusFilter) {
                    V2RayStatusFilter.ALL -> true
                    V2RayStatusFilter.WORKING -> item.status in listOf(TestStatus.EXCELLENT, TestStatus.GOOD, TestStatus.SLOW)
                    V2RayStatusFilter.FAVORITES -> item.isFavorite
                }

                matchesSearch && matchesProtocol && matchesStatus
            }

            // Tier 1 & 2: Working with lowest to higher latency (ascending ms)
            // Tier 3: Untested (NOT_TESTED, TESTING)
            // Tier 4: Failed / unreachable (TIMEOUT, FAILED, INVALID) at bottom
            // Stable tie-breaker by ID
            list = list.sortedWith(
                compareByDescending<V2RayConfigItem> { it.isFavorite }
                    .thenBy { getV2RayRank(it.status) }
                    .thenBy { it.latencyMs ?: Long.MAX_VALUE }
                    .thenBy { it.id }
            )
            list
        }
    }

    // Pulse animation for Working Only chip
    val pulseAnim = remember { Animatable(0f) }
    LaunchedEffect(highlightWorking) {
        if (highlightWorking) {
            repeat(3) {
                pulseAnim.animateTo(1f, tween(400))
                pulseAnim.animateTo(0.2f, tween(400))
            }
        }
    }

    // Auto-scroll list to top once testing batch finishes
    var wasTesting by remember { mutableStateOf(false) }
    LaunchedEffect(isTestingAll) {
        if (wasTesting && !isTestingAll) {
            kotlinx.coroutines.delay(120)
            if (filteredConfigs.isNotEmpty() && !listState.isScrollInProgress) {
                listState.animateScrollToItem(0)
            }
        }
        wasTesting = isTestingAll
    }

    // Freshness status calculation
    val freshness = remember(lastRefreshTime) { calculateDataFreshness(lastRefreshTime) }
    val (freshnessLabel, freshnessColor, freshnessIcon) = when (freshness) {
        DataFreshness.FRESH -> Triple(AppStrings.statusFresh(language), Color(0xFF10B981), Icons.Default.CheckCircle)
        DataFreshness.UPDATE_RECOMMENDED -> Triple(AppStrings.statusUpdateRecommended(language), Color(0xFFF59E0B), Icons.Default.Warning)
        DataFreshness.UPDATE_NEEDED -> Triple(AppStrings.statusUpdateNeeded(language), Color(0xFFF59E0B), Icons.Default.Warning)
    }

    // Cleanup Confirmation Dialog
    if (showCleanupDialog) {
        AlertDialog(
            onDismissRequest = { showCleanupDialog = false },
            title = {
                Text(
                    text = AppStrings.confirmCleanupTitle(language),
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium
                )
            },
            text = {
                Text(
                    text = if (failedCount > 0)
                        AppStrings.confirmCleanupMessage(language, failedCount)
                    else
                        AppStrings.noFailedItemsMessage(language),
                    style = MaterialTheme.typography.bodyMedium,
                    lineHeight = 20.sp
                )
            },
            confirmButton = {
                if (failedCount > 0) {
                    Button(
                        onClick = {
                            showCleanupDialog = false
                            onDeleteUnavailable()
                            Toast.makeText(context, "$failedCount items removed", Toast.LENGTH_SHORT).show()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = StatusRed)
                    ) {
                        Text(AppStrings.confirmAction(language), fontWeight = FontWeight.Bold)
                    }
                } else {
                    TextButton(onClick = { showCleanupDialog = false }) {
                        Text("OK")
                    }
                }
            },
            dismissButton = {
                if (failedCount > 0) {
                    OutlinedButton(onClick = { showCleanupDialog = false }) {
                        Text(AppStrings.cancelAction(language))
                    }
                }
            }
        )
    }

    Column(modifier = modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        // Search bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text(AppStrings.searchPlaceholder(language), fontSize = 12.sp) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = NeonPurple) },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { searchQuery = "" }) {
                        Icon(Icons.Default.Clear, contentDescription = "Clear")
                    }
                }
            },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp)
                .testTag("v2ray_search_field"),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = NeonPurple,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
            )
        )

        Spacer(modifier = Modifier.height(6.dp))

        // Protocol Scrollable Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            val protocols = listOf("ALL", "VLESS", "VMESS", "TROJAN", "SHADOWSOCKS")
            protocols.forEach { proto ->
                FilterChip(
                    selected = selectedProtocol == proto,
                    onClick = { selectedProtocol = proto },
                    label = { Text(proto, fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = NeonPurple.copy(alpha = 0.25f),
                        selectedLabelColor = NeonPurple
                    )
                )
            }
        }

        // Status Filter and Selection toggle
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                FilterChip(
                    selected = statusFilter == V2RayStatusFilter.ALL,
                    onClick = { statusFilter = V2RayStatusFilter.ALL },
                    label = { Text("${AppStrings.filterAll(language)} (${filteredConfigs.size})", fontSize = 11.sp) }
                )

                val workingBorder = if (highlightWorking) {
                    BorderStroke(
                        width = (1.5 + pulseAnim.value * 1.5).dp,
                        color = NeonPurple.copy(alpha = 0.4f + pulseAnim.value * 0.6f)
                    )
                } else null

                FilterChip(
                    selected = statusFilter == V2RayStatusFilter.WORKING,
                    onClick = {
                        statusFilter = V2RayStatusFilter.WORKING
                        onClearHighlight()
                    },
                    modifier = Modifier.testTag("filter_working_only").tutorialHighlight("filter_working_only"),
                    border = workingBorder,
                    label = { Text(AppStrings.filterWorkingOnly(language), fontSize = 11.sp, fontWeight = if (highlightWorking) FontWeight.Bold else FontWeight.Normal) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = NeonPurple.copy(alpha = 0.25f),
                        containerColor = if (highlightWorking) NeonPurple.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surface
                    )
                )
                FilterChip(
                    selected = statusFilter == V2RayStatusFilter.FAVORITES,
                    onClick = { statusFilter = V2RayStatusFilter.FAVORITES },
                    label = { Text(AppStrings.filterFavorites(language), fontSize = 11.sp) }
                )
            }

            Row {
                IconButton(
                    onClick = {
                        isSelectionMode = !isSelectionMode
                        if (!isSelectionMode) selectedItemIds.clear()
                    },
                    modifier = Modifier
                        .size(36.dp)
                        .testTag("toggle_selection_mode")
                        .tutorialHighlight("toggle_selection_mode")
                ) {
                    Icon(
                        imageVector = Icons.Default.SelectAll,
                        contentDescription = "Select",
                        tint = if (isSelectionMode) NeonPurple else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Red Trash Cleanup Button
                IconButton(
                    onClick = { showCleanupDialog = true },
                    modifier = Modifier
                        .size(36.dp)
                        .testTag("delete_unavailable_v2ray")
                        .tutorialHighlight("delete_unavailable_v2ray")
                ) {
                    Icon(
                        imageVector = Icons.Default.DeleteSweep,
                        contentDescription = AppStrings.removeUnavailable(language),
                        tint = StatusRed,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        // Multi-selection bar if enabled
        if (isSelectionMode) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(NeonPurple.copy(alpha = 0.15f), RoundedCornerShape(10.dp))
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${selectedItemIds.size} selected",
                    color = NeonPurple,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedButton(
                        onClick = {
                            selectedItemIds.clear()
                            selectedItemIds.addAll(filteredConfigs.map { it.id })
                        },
                        modifier = Modifier.height(32.dp),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("All", fontSize = 11.sp)
                    }

                    Button(
                        onClick = {
                            val selectedConfigs = filteredConfigs.filter { selectedItemIds.contains(it.id) }
                            if (selectedConfigs.isNotEmpty()) {
                                val text = selectedConfigs.joinToString("\n") { it.rawUrl }
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                clipboard.setPrimaryClip(ClipData.newPlainText("V2Ray Configs", text))
                                Toast.makeText(context, AppStrings.configsCopiedCount(language, selectedConfigs.size), Toast.LENGTH_SHORT).show()
                                isSelectionMode = false
                                selectedItemIds.clear()
                            }
                        },
                        modifier = Modifier
                            .height(32.dp)
                            .testTag("copy_selected_btn")
                            .tutorialHighlight("copy_selected_btn"),
                        colors = ButtonDefaults.buttonColors(containerColor = NeonPurple),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(AppStrings.copy(language), fontSize = 11.sp)
                    }

                    IconButton(
                        onClick = {
                            val selectedConfigs = filteredConfigs.filter { selectedItemIds.contains(it.id) }
                            if (selectedConfigs.isNotEmpty()) {
                                val text = selectedConfigs.joinToString("\n") { it.rawUrl }
                                val intent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, text)
                                }
                                context.startActivity(Intent.createChooser(intent, "Share Configurations"))
                            }
                        },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(Icons.Default.Share, contentDescription = "Share", tint = NeonPurple)
                    }
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
        }

        // Test All & Dedicated "Fetch Configs" row
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (isTestingAll) {
                Button(
                    onClick = onCancelTests,
                    modifier = Modifier.weight(1f).heightIn(min = 40.dp).testTag("cancel_v2ray_tests"),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = StatusRed),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Default.Stop, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(AppStrings.cancelTests(language), fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                }
            } else {
                // Full Test Button
                Button(
                    onClick = onTestAll,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 40.dp)
                        .testTag("test_all_v2ray_btn")
                        .tutorialHighlight("test_all_v2ray_btn"),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 4.dp, vertical = 6.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = NeonPurple, contentColor = Color.White),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(AppStrings.fullTest(language), fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                }

                // Custom Test Button
                OutlinedButton(
                    onClick = { showCustomTestDialog = true },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 40.dp)
                        .testTag("custom_test_v2ray_btn"),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 4.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Default.Speed, contentDescription = null, tint = NeonPurple, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(AppStrings.customTest(language), fontSize = 11.sp, maxLines = 1)
                }
            }

            // Dedicated "Fetch Configs" button
            OutlinedButton(
                onClick = onRefresh,
                enabled = !isFetching,
                modifier = Modifier
                    .heightIn(min = 40.dp)
                    .testTag("refresh_v2ray_btn")
                    .tutorialHighlight("refresh_v2ray_btn"),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                shape = RoundedCornerShape(10.dp)
            ) {
                if (isFetching) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                        color = NeonPurple
                    )
                } else {
                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                }
                Spacer(modifier = Modifier.width(4.dp))
                Text(AppStrings.fetchConfigs(language), fontSize = 11.sp, maxLines = 1)
            }
        }

        // Freshness Badge Row
        Spacer(modifier = Modifier.height(4.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = freshnessIcon,
                    contentDescription = null,
                    tint = freshnessColor,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = freshnessLabel,
                    fontSize = 11.sp,
                    color = freshnessColor,
                    fontWeight = FontWeight.Medium
                )
            }

            if (failedCount > 0) {
                Text(
                    text = "$failedCount failed",
                    fontSize = 11.sp,
                    color = StatusRed.copy(alpha = 0.8f)
                )
            }
        }

        // Progress bar if testing all
        if (isTestingAll && testingProgress != null) {
            val (tested, total) = testingProgress
            val progress = if (total > 0) tested.toFloat() / total.toFloat() else 0f
            Spacer(modifier = Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth().height(4.dp),
                color = NeonPurple
            )
            Text(
                text = "$tested / $total tested",
                style = MaterialTheme.typography.bodySmall,
                color = NeonPurple,
                fontSize = 11.sp
            )
        }

        // Method banner
        Spacer(modifier = Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                .border(0.6.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                .padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Info, contentDescription = null, tint = NeonPurple, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = AppStrings.testingMethodLabel(language),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 10.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Configs List
        if (filteredConfigs.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize().padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = if (language == AppLanguage.PERSIAN) "هیچ کانفیگی مطابق با فیلتر یافت نشد" else "No configs match current filter",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(onClick = onRefresh) {
                        Text(AppStrings.fetchConfigs(language))
                    }
                }
            }
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize().testTag("v2ray_list"),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(
                    items = filteredConfigs,
                    key = { it.id }
                ) { config ->
                    val isSelected = selectedItemIds.contains(config.id)
                    V2RayCard(
                        config = config,
                        language = language,
                        isSelectionMode = isSelectionMode,
                        isSelected = isSelected,
                        onSelectionToggle = {
                            if (isSelected) selectedItemIds.remove(config.id)
                            else selectedItemIds.add(config.id)
                        },
                        onTestClick = { onTestSingle(config) },
                        onCopyClick = {
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            clipboard.setPrimaryClip(ClipData.newPlainText("V2Ray Config", config.rawUrl))
                            Toast.makeText(context, AppStrings.copyConfig(language), Toast.LENGTH_SHORT).show()
                        },
                        onFavoriteClick = { onToggleFavorite(config) },
                        onRenameClick = { item, newName -> onRenameConfig(item, newName) },
                        onDeleteClick = { onDeleteSingle(config) }
                    )
                }
                item {
                    Spacer(modifier = Modifier.height(20.dp))
                }
            }
        }
    }

    if (showCustomTestDialog) {
        CustomPingTestDialog(
            totalAvailable = configs.size,
            language = language,
            accentColor = NeonPurple,
            onDismiss = { showCustomTestDialog = false },
            onConfirm = { count ->
                onTestCustom(count)
            }
        )
    }
}

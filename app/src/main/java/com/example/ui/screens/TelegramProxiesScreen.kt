package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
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
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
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
import com.example.ui.components.CustomPingTestDialog
import com.example.data.local.AppLanguage
import com.example.data.local.DataFreshness
import com.example.data.local.calculateDataFreshness
import com.example.data.model.ProxyItem
import com.example.data.model.TestStatus
import com.example.ui.components.ProxyCard
import com.example.ui.theme.AppStrings
import com.example.ui.theme.CyberBlue
import com.example.ui.theme.StatusRed

enum class ProxyFilterType {
    ALL,
    WORKING,
    FAVORITES
}

private fun getProxyRank(status: TestStatus): Int = when (status) {
    TestStatus.EXCELLENT, TestStatus.GOOD, TestStatus.SLOW -> 1
    TestStatus.NOT_TESTED, TestStatus.TESTING -> 2
    TestStatus.TIMEOUT, TestStatus.FAILED, TestStatus.INVALID -> 3
}

@Composable
fun TelegramProxiesScreen(
    proxies: List<ProxyItem>,
    language: AppLanguage,
    isTestingAll: Boolean,
    isFetching: Boolean = false,
    highlightWorking: Boolean = false,
    lastRefreshTime: Long = 0L,
    testingProgress: Pair<Int, Int>?, // tested to total
    onTestSingle: (ProxyItem) -> Unit,
    onTestAll: () -> Unit,
    onTestCustom: (Int) -> Unit = {},
    onCancelTests: () -> Unit,
    onRefresh: () -> Unit,
    onToggleFavorite: (ProxyItem) -> Unit,
    onDeleteUnavailable: () -> Unit,
    onDeleteSingle: (ProxyItem) -> Unit,
    onClearHighlight: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val listState = rememberLazyListState()
    var showCustomTestDialog by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var activeFilter by remember { mutableStateOf(ProxyFilterType.ALL) }
    var sortByLatency by remember { mutableStateOf(true) }
    var showCleanupDialog by remember { mutableStateOf(false) }

    // Count failed items for confirmation dialog
    val failedCount = remember(proxies) {
        proxies.count { it.status in listOf(TestStatus.TIMEOUT, TestStatus.FAILED, TestStatus.INVALID) }
    }

    // 4-tier Sorting Priority
    val filteredProxies by remember(proxies, searchQuery, activeFilter, sortByLatency) {
        derivedStateOf {
            var list = proxies.filter { proxy ->
                val matchesSearch = searchQuery.isBlank() ||
                        proxy.server.contains(searchQuery, ignoreCase = true) ||
                        proxy.port.toString().contains(searchQuery) ||
                        proxy.sourceName.contains(searchQuery, ignoreCase = true)

                val matchesFilter = when (activeFilter) {
                    ProxyFilterType.ALL -> true
                    ProxyFilterType.WORKING -> proxy.status in listOf(TestStatus.EXCELLENT, TestStatus.GOOD, TestStatus.SLOW)
                    ProxyFilterType.FAVORITES -> proxy.isFavorite
                }
                matchesSearch && matchesFilter
            }

            if (sortByLatency) {
                // Tier 1 & 2: Working with lowest to higher latency (ascending ms)
                // Tier 3: Untested (NOT_TESTED, TESTING)
                // Tier 4: Failed / unreachable (TIMEOUT, FAILED, INVALID) at bottom
                // Stable tie-breaker by ID
                list = list.sortedWith(
                    compareByDescending<ProxyItem> { it.isFavorite }
                        .thenBy { getProxyRank(it.status) }
                        .thenBy { it.latencyMs ?: Long.MAX_VALUE }
                        .thenBy { it.id }
                )
            }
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
            if (filteredProxies.isNotEmpty() && !listState.isScrollInProgress) {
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
        // Search & Freshness Bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text(AppStrings.searchPlaceholder(language), fontSize = 12.sp) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = CyberBlue) },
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
                .testTag("proxy_search_field"),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = CyberBlue,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
            )
        )

        Spacer(modifier = Modifier.height(6.dp))

        // Freshness status pill & Filter chips row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                FilterChip(
                    selected = activeFilter == ProxyFilterType.ALL,
                    onClick = { activeFilter = ProxyFilterType.ALL },
                    label = { Text("${AppStrings.filterAll(language)} (${proxies.size})", fontSize = 11.sp) },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = CyberBlue.copy(alpha = 0.2f))
                )

                val workingBorder = if (highlightWorking) {
                    BorderStroke(
                        width = (1.5 + pulseAnim.value * 1.5).dp,
                        color = CyberBlue.copy(alpha = 0.4f + pulseAnim.value * 0.6f)
                    )
                } else null

                FilterChip(
                    selected = activeFilter == ProxyFilterType.WORKING,
                    onClick = {
                        activeFilter = ProxyFilterType.WORKING
                        onClearHighlight()
                    },
                    border = workingBorder,
                    label = { Text(AppStrings.filterWorkingOnly(language), fontSize = 11.sp, fontWeight = if (highlightWorking) FontWeight.Bold else FontWeight.Normal) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = CyberBlue.copy(alpha = 0.2f),
                        containerColor = if (highlightWorking) CyberBlue.copy(alpha = 0.1f) else MaterialTheme.colorScheme.surface
                    )
                )
                FilterChip(
                    selected = activeFilter == ProxyFilterType.FAVORITES,
                    onClick = { activeFilter = ProxyFilterType.FAVORITES },
                    label = { Text(AppStrings.filterFavorites(language), fontSize = 11.sp) },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = CyberBlue.copy(alpha = 0.2f))
                )
            }

            // Red Trash Cleanup Button
            IconButton(
                onClick = { showCleanupDialog = true },
                modifier = Modifier.size(36.dp).testTag("delete_unavailable_proxies")
            ) {
                Icon(
                    imageVector = Icons.Default.DeleteSweep,
                    contentDescription = AppStrings.removeUnavailable(language),
                    tint = StatusRed,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        // Action & Progress bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (isTestingAll) {
                Button(
                    onClick = onCancelTests,
                    modifier = Modifier.weight(1f).heightIn(min = 40.dp).testTag("cancel_proxy_tests"),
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
                    modifier = Modifier.weight(1f).heightIn(min = 40.dp).testTag("test_all_proxies_btn"),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 4.dp, vertical = 6.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CyberBlue, contentColor = Color(0xFF040A18)),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(AppStrings.fullTest(language), fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                }

                // Custom Test Button
                OutlinedButton(
                    onClick = { showCustomTestDialog = true },
                    modifier = Modifier.weight(1f).heightIn(min = 40.dp).testTag("custom_test_proxies_btn"),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 4.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Default.Speed, contentDescription = null, tint = CyberBlue, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(AppStrings.customTest(language), fontSize = 11.sp, maxLines = 1)
                }
            }

            // Dedicated "Fetch Proxies" Button
            OutlinedButton(
                onClick = onRefresh,
                enabled = !isFetching,
                modifier = Modifier
                    .heightIn(min = 40.dp)
                    .testTag("refresh_proxies_btn")
                    .tutorialHighlight("refresh_proxies_btn"),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                shape = RoundedCornerShape(10.dp)
            ) {
                if (isFetching) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(15.dp),
                        strokeWidth = 2.dp,
                        color = CyberBlue
                    )
                } else {
                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(15.dp))
                }
                Spacer(modifier = Modifier.width(4.dp))
                Text(AppStrings.fetchProxies(language), fontSize = 11.sp, maxLines = 1)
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

        // Testing progress bar if testing
        if (isTestingAll && testingProgress != null) {
            val (tested, total) = testingProgress
            val progress = if (total > 0) tested.toFloat() / total.toFloat() else 0f
            Spacer(modifier = Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth().height(4.dp),
                color = CyberBlue
            )
            Text(
                text = "$tested / $total tested",
                style = MaterialTheme.typography.bodySmall,
                color = CyberBlue,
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
                Icon(Icons.Default.Info, contentDescription = null, tint = CyberBlue, modifier = Modifier.size(14.dp))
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

        // Proxies List
        if (filteredProxies.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize().padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = if (language == AppLanguage.PERSIAN) "هیچ پروکسی فعالی با این مشخصات یافت نشد" else "No proxies match the current filter",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(onClick = onRefresh) {
                        Text(AppStrings.fetchProxies(language))
                    }
                }
            }
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize().testTag("proxies_list"),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(
                    items = filteredProxies,
                    key = { it.id }
                ) { proxy ->
                    ProxyCard(
                        proxy = proxy,
                        language = language,
                        onTestClick = { onTestSingle(proxy) },
                        onCopyClick = {
                            val clipboard = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                            clipboard.setPrimaryClip(android.content.ClipData.newPlainText("Telegram Proxy", proxy.rawLink))
                            android.widget.Toast.makeText(context, AppStrings.copy(language), android.widget.Toast.LENGTH_SHORT).show()
                        },
                        onFavoriteClick = { onToggleFavorite(proxy) },
                        onDeleteClick = { onDeleteSingle(proxy) }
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
            totalAvailable = proxies.size,
            language = language,
            accentColor = CyberBlue,
            onDismiss = { showCustomTestDialog = false },
            onConfirm = { count ->
                onTestCustom(count)
            }
        )
    }
}

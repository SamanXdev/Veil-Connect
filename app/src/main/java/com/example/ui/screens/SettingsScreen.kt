package com.example.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Brightness4
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.AppSettings
import com.example.data.local.AppLanguage
import com.example.data.local.AppThemeMode
import com.example.data.model.ConfigSource
import com.example.data.model.SourceType
import com.example.ui.theme.AppStrings
import com.example.ui.theme.CyberBlue
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.StatusRed

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    settings: AppSettings,
    sources: List<ConfigSource>,
    onThemeChange: (AppThemeMode) -> Unit,
    onLanguageChange: (AppLanguage) -> Unit,
    onDailyLimitChange: (Int) -> Unit,
    onProxyTimeoutChange: (Int) -> Unit,
    onV2RayTimeoutChange: (Int) -> Unit,
    onConcurrencyChange: (Int) -> Unit,
    onToggleSource: (String, Boolean) -> Unit,
    onAddCustomSource: (name: String, url: String, type: SourceType) -> Unit,
    onDeleteCustomSource: (String) -> Unit,
    onClearCache: () -> Unit,
    onOpenTutorial: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showAddSourceDialog by remember { mutableStateOf(false) }
    var newSourceName by remember { mutableStateOf("") }
    var newSourceUrl by remember { mutableStateOf("") }
    var newSourceType by remember { mutableStateOf(SourceType.V2RAY) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Section: General Settings
        item {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = if (settings.language == AppLanguage.PERSIAN) "تنظیمات عمومی" else "General Settings",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = CyberBlue
            )
        }

        // Language & Theme
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    // Language
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Language, contentDescription = null, tint = CyberBlue, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = AppStrings.settingsLanguage(settings.language),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            FilterChip(
                                selected = settings.language == AppLanguage.PERSIAN,
                                onClick = { onLanguageChange(AppLanguage.PERSIAN) },
                                label = { Text("فارسی", fontSize = 11.sp) },
                                modifier = Modifier.testTag("lang_persian_btn")
                            )
                            FilterChip(
                                selected = settings.language == AppLanguage.ENGLISH,
                                onClick = { onLanguageChange(AppLanguage.ENGLISH) },
                                label = { Text("English", fontSize = 11.sp) },
                                modifier = Modifier.testTag("lang_english_btn")
                            )
                        }
                    }

                    // Theme
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Brightness4, contentDescription = null, tint = NeonPurple, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = AppStrings.settingsTheme(settings.language),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            FilterChip(
                                selected = settings.themeMode == AppThemeMode.DARK,
                                onClick = { onThemeChange(AppThemeMode.DARK) },
                                label = { Text("Dark", fontSize = 11.sp) },
                                modifier = Modifier.testTag("theme_dark_btn")
                            )
                            FilterChip(
                                selected = settings.themeMode == AppThemeMode.LIGHT,
                                onClick = { onThemeChange(AppThemeMode.LIGHT) },
                                label = { Text("Light", fontSize = 11.sp) }
                            )
                            FilterChip(
                                selected = settings.themeMode == AppThemeMode.SYSTEM,
                                onClick = { onThemeChange(AppThemeMode.SYSTEM) },
                                label = { Text("System", fontSize = 11.sp) }
                            )
                        }
                    }
                }
            }
        }

        // Section: Network & Latency Settings
        item {
            Text(
                text = if (settings.language == AppLanguage.PERSIAN) "تنظیمات تست تاخیر و پینگ" else "Latency & Connectivity Testing",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = CyberBlue
            )
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    // Telegram Timeout
                    Column {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Telegram Timeout", fontSize = 12.sp, fontWeight = FontWeight.Medium)
                            Text("${settings.proxyTimeoutMs} ms", fontSize = 12.sp, color = CyberBlue, fontWeight = FontWeight.Bold)
                        }
                        Slider(
                            value = settings.proxyTimeoutMs.toFloat(),
                            onValueChange = { onProxyTimeoutChange(it.toInt()) },
                            valueRange = 1000f..8000f,
                            steps = 6,
                            modifier = Modifier.fillMaxWidth().testTag("proxy_timeout_slider")
                        )
                    }

                    // V2Ray Timeout
                    Column {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("V2Ray Timeout", fontSize = 12.sp, fontWeight = FontWeight.Medium)
                            Text("${settings.v2rayTimeoutMs} ms", fontSize = 12.sp, color = NeonPurple, fontWeight = FontWeight.Bold)
                        }
                        Slider(
                            value = settings.v2rayTimeoutMs.toFloat(),
                            onValueChange = { onV2RayTimeoutChange(it.toInt()) },
                            valueRange = 1000f..8000f,
                            steps = 6,
                            modifier = Modifier.fillMaxWidth().testTag("v2ray_timeout_slider")
                        )
                    }

                    // Concurrency Limit
                    Column {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Concurrent Test Limit", fontSize = 12.sp, fontWeight = FontWeight.Medium)
                            Text("${settings.concurrentTestsLimit} parallel", fontSize = 12.sp, color = CyberBlue, fontWeight = FontWeight.Bold)
                        }
                        Slider(
                            value = settings.concurrentTestsLimit.toFloat(),
                            onValueChange = { onConcurrencyChange(it.toInt()) },
                            valueRange = 1f..10f,
                            steps = 8,
                            modifier = Modifier.fillMaxWidth().testTag("concurrency_slider")
                        )
                    }
                }
            }
        }

        // Section: Source Manager
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = AppStrings.sourceManagerTitle(settings.language),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = CyberBlue
                )
                OutlinedButton(
                    onClick = { showAddSourceDialog = true },
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.testTag("add_source_dialog_btn")
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(AppStrings.addCustomSource(settings.language), fontSize = 11.sp)
                }
            }
        }

        items(sources, key = { it.id }) { source ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = androidx.compose.foundation.BorderStroke(0.8.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .background(
                                        if (source.type == SourceType.TELEGRAM) CyberBlue.copy(alpha = 0.15f) else NeonPurple.copy(alpha = 0.15f),
                                        RoundedCornerShape(4.dp)
                                    )
                                    .padding(horizontal = 4.dp, vertical = 2.dp)
                            ) {
                                Text(source.type.name, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = if (source.type == SourceType.TELEGRAM) CyberBlue else NeonPurple)
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                // Only user-added sources expose a name; built-in sources stay anonymous.
                                text = if (source.isCustom) source.name else AppStrings.defaultSourceName(),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Switch(
                            checked = source.isEnabled,
                            onCheckedChange = { onToggleSource(source.id, it) },
                            colors = SwitchDefaults.colors(checkedThumbColor = CyberBlue),
                            modifier = Modifier.testTag("source_toggle_${source.id}")
                        )

                        if (source.isCustom) {
                            IconButton(
                                onClick = { onDeleteCustomSource(source.id) },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = StatusRed, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }

        // Section: App Guide & Tutorial
        item {
            Card(
                onClick = onOpenTutorial,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("settings_tutorial_card"),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, CyberBlue.copy(alpha = 0.4f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(CyberBlue.copy(alpha = 0.15f), RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.HelpOutline, contentDescription = null, tint = CyberBlue)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = AppStrings.navTutorial(settings.language),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = AppStrings.startTour(settings.language),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = CyberBlue,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        // Section: Clear Cache Action
        item {
            Spacer(modifier = Modifier.height(4.dp))
            OutlinedButton(
                onClick = {
                    onClearCache()
                    Toast.makeText(context, AppStrings.cacheCleared(settings.language), Toast.LENGTH_SHORT).show()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .testTag("clear_cache_btn"),
                shape = RoundedCornerShape(12.dp),
                colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(contentColor = StatusRed)
            ) {
                Icon(Icons.Default.DeleteSweep, contentDescription = null, tint = StatusRed)
                Spacer(modifier = Modifier.width(8.dp))
                Text(AppStrings.clearCache(settings.language), fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    if (showAddSourceDialog) {
        AlertDialog(
            onDismissRequest = { showAddSourceDialog = false },
            title = { Text(AppStrings.addCustomSource(settings.language)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = newSourceName,
                        onValueChange = { newSourceName = it },
                        label = { Text(AppStrings.sourceName(settings.language)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("custom_source_name")
                    )

                    OutlinedTextField(
                        value = newSourceUrl,
                        onValueChange = { newSourceUrl = it },
                        label = { Text(AppStrings.sourceUrl(settings.language)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("custom_source_url")
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = newSourceType == SourceType.V2RAY,
                            onClick = { newSourceType = SourceType.V2RAY },
                            label = { Text("V2Ray") }
                        )
                        FilterChip(
                            selected = newSourceType == SourceType.TELEGRAM,
                            onClick = { newSourceType = SourceType.TELEGRAM },
                            label = { Text("Telegram") }
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newSourceName.isNotBlank() && newSourceUrl.isNotBlank()) {
                            onAddCustomSource(newSourceName, newSourceUrl, newSourceType)
                            newSourceName = ""
                            newSourceUrl = ""
                            showAddSourceDialog = false
                        }
                    },
                    modifier = Modifier.testTag("save_custom_source_btn")
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddSourceDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

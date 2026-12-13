package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.VpnKey
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.AppLanguage
import com.example.data.model.DashboardMetrics
import com.example.data.model.NetworkActivityState
import com.example.ui.components.MetricCard
import com.example.ui.components.NetworkStatusIllustration
import com.example.ui.components.tutorialHighlight
import com.example.ui.theme.AppStrings
import com.example.ui.theme.CyberBlue
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.StatusGreen
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HomeScreen(
    metrics: DashboardMetrics,
    activityState: NetworkActivityState,
    language: AppLanguage,
    onNavigateToProxies: () -> Unit,
    onNavigateToV2Ray: () -> Unit,
    onFetchAllClick: () -> Unit,
    onTestAllClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val timeFormat = SimpleDateFormat("HH:mm:ss", Locale.getDefault())

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(4.dp))
            // Animated Status Illustration
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.surface,
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                            )
                        ),
                        shape = RoundedCornerShape(20.dp)
                    )
                    .border(
                        1.dp,
                        MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                        RoundedCornerShape(20.dp)
                    )
                    .padding(vertical = 16.dp, horizontal = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                NetworkStatusIllustration(
                    state = activityState,
                    language = language,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // Quick Action Buttons
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onFetchAllClick,
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp)
                        .testTag("fetch_all_btn")
                        .tutorialHighlight("fetch_all"),
                    colors = ButtonDefaults.buttonColors(containerColor = CyberBlue, contentColor = Color(0xFF040A18)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(imageVector = Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = AppStrings.fetchAll(language),
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }

                OutlinedButton(
                    onClick = onTestAllClick,
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp)
                        .testTag("test_all_home_btn"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(imageVector = Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = AppStrings.testAll(language),
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp
                    )
                }
            }
        }

        // Dashboard Metrics Grid (2x2 + 1)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricCard(
                        title = AppStrings.totalProxies(language),
                        value = "${metrics.totalTelegramProxies}",
                        subtitle = "${metrics.availableTelegramProxies} ${AppStrings.statusExcellent(language)}",
                        icon = Icons.AutoMirrored.Filled.Send,
                        accentColor = CyberBlue,
                        modifier = Modifier.weight(1f).testTag("metric_proxies")
                    )

                    MetricCard(
                        title = AppStrings.totalV2Ray(language),
                        value = "${metrics.totalV2RayConfigs}",
                        subtitle = "${metrics.workingV2RayConfigs} ${AppStrings.statusGood(language)}",
                        icon = Icons.Default.VpnKey,
                        accentColor = NeonPurple,
                        modifier = Modifier.weight(1f).testTag("metric_v2ray")
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricCard(
                        title = AppStrings.newToday(language),
                        value = "${metrics.newConfigsToday}",
                        subtitle = "Fresh",
                        icon = Icons.Default.DateRange,
                        accentColor = Color(0xFF10B981),
                        modifier = Modifier.weight(1f).testTag("metric_today")
                    )

                    com.example.ui.components.FreshnessMetricCard(
                        freshness = metrics.freshness,
                        language = language,
                        modifier = Modifier.weight(1f).testTag("metric_freshness"),
                        onManualRefresh = onFetchAllClick
                    )
                }
            }
        }

        // Large Shortcut Cards
        item {
            Text(
                text = if (language == AppLanguage.PERSIAN) "بخش‌های تخصصی" else "Dedicated Sections",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(8.dp))

            // Dedicated Sections (Both Telegram Proxies and V2Ray Configurations highlighted together in Step 2)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("dedicated_sections")
                    .tutorialHighlight("dedicated_sections")
            ) {
                // Telegram Shortcut Card
                Card(
                    onClick = onNavigateToProxies,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("shortcut_telegram"),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    border = androidx.compose.foundation.BorderStroke(1.dp, CyberBlue.copy(alpha = 0.4f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .background(CyberBlue.copy(alpha = 0.15f), CircleShape)
                                .border(1.dp, CyberBlue.copy(alpha = 0.4f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(imageVector = Icons.AutoMirrored.Filled.Send, contentDescription = null, tint = CyberBlue, modifier = Modifier.size(24.dp))
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = AppStrings.navTelegramProxies(language),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "${metrics.totalTelegramProxies} proxies • MTProto & SOCKS5",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = "Navigate",
                            tint = CyberBlue
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // V2Ray Shortcut Card
                Card(
                    onClick = onNavigateToV2Ray,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("shortcut_v2ray"),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    border = androidx.compose.foundation.BorderStroke(1.dp, NeonPurple.copy(alpha = 0.4f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .background(NeonPurple.copy(alpha = 0.15f), CircleShape)
                                .border(1.dp, NeonPurple.copy(alpha = 0.4f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(imageVector = Icons.Default.VpnKey, contentDescription = null, tint = NeonPurple, modifier = Modifier.size(24.dp))
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = AppStrings.navV2RayConfigs(language),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "${metrics.totalV2RayConfigs} configs • VLESS, VMess, Trojan, SS",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = "Navigate",
                            tint = NeonPurple
                        )
                    }
                }
            }
        }

        // Official Veil Connect Logo at bottom of Home Screen (prompt requirement)
        item {
            Spacer(modifier = Modifier.height(8.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_veil_logo),
                    contentDescription = "Veil Connect Logo",
                    modifier = Modifier
                        .size(80.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .border(1.dp, CyberBlue.copy(alpha = 0.5f), RoundedCornerShape(16.dp)),
                    contentScale = ContentScale.Crop
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = AppStrings.appTitle(language),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = AppStrings.tagline(language),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 11.sp
                )
                Text(
                    text = AppStrings.developer(language),
                    style = MaterialTheme.typography.labelSmall,
                    color = CyberBlue,
                    fontSize = 10.sp
                )
            }
        }
    }
}

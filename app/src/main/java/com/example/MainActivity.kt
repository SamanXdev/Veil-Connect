package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.VpnKey
import com.example.ui.components.InteractiveTourOverlay
import com.example.ui.components.LanguageSelectionDialog
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.AppLanguage
import com.example.ui.screens.AboutScreen
import com.example.ui.screens.DailyConfigsScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.TelegramProxiesScreen
import com.example.ui.screens.V2RayScreen
import com.example.ui.theme.AppStrings
import com.example.ui.theme.CyberBlue
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.VeilConnectTheme
import com.example.ui.viewmodel.AppViewModel
import kotlinx.coroutines.launch

enum class Screen {
    HOME,
    TELEGRAM_PROXIES,
    V2RAY_CONFIGS,
    DAILY_CONFIGS,
    SETTINGS,
    ABOUT
}

class MainActivity : ComponentActivity() {

    private val viewModel: AppViewModel by viewModels()

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val settings by viewModel.settings.collectAsStateWithLifecycle()
            val metrics by viewModel.metrics.collectAsStateWithLifecycle()
            val activityState by viewModel.networkActivityState.collectAsStateWithLifecycle()
            val proxies by viewModel.proxies.collectAsStateWithLifecycle()
            val v2rayConfigs by viewModel.v2rayConfigs.collectAsStateWithLifecycle()
            val todayConfigs by viewModel.todayConfigs.collectAsStateWithLifecycle()
            val sources by viewModel.sources.collectAsStateWithLifecycle()

            val isTestingProxies by viewModel.isTestingProxies.collectAsStateWithLifecycle()
            val proxyProgress by viewModel.proxyTestProgress.collectAsStateWithLifecycle()
            val isFetchingProxies by viewModel.isFetchingProxies.collectAsStateWithLifecycle()
            val highlightWorkingProxies by viewModel.highlightWorkingProxies.collectAsStateWithLifecycle()

            val isTestingV2Ray by viewModel.isTestingV2Ray.collectAsStateWithLifecycle()
            val v2rayProgress by viewModel.v2rayTestProgress.collectAsStateWithLifecycle()
            val isFetchingV2Ray by viewModel.isFetchingV2Ray.collectAsStateWithLifecycle()
            val highlightWorkingV2Ray by viewModel.highlightWorkingV2Ray.collectAsStateWithLifecycle()

            val showLanguageSelection = !settings.hasChosenLanguage
            var showTour by remember { mutableStateOf(!settings.isOnboardingCompleted && settings.hasChosenLanguage) }

            var currentScreen by remember { mutableStateOf(Screen.HOME) }
            val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
            val scope = rememberCoroutineScope()

            val layoutDirection = if (settings.language == AppLanguage.PERSIAN) {
                LayoutDirection.Rtl
            } else {
                LayoutDirection.Ltr
            }

            // Handle back button on sub-screens to return to Home
            if (currentScreen != Screen.HOME) {
                BackHandler {
                    currentScreen = Screen.HOME
                }
            }

            VeilConnectTheme(themeMode = settings.themeMode) {
                CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
                    ModalNavigationDrawer(
                        drawerState = drawerState,
                        drawerContent = {
                            ModalDrawerSheet(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .width(300.dp)
                                    .background(MaterialTheme.colorScheme.surface),
                                drawerContainerColor = MaterialTheme.colorScheme.surface
                            ) {
                                // Drawer Header
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(20.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Image(
                                            painter = painterResource(id = R.drawable.ic_veil_logo),
                                            contentDescription = "Veil Connect Logo",
                                            modifier = Modifier
                                                .size(48.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .border(1.dp, CyberBlue.copy(alpha = 0.5f), RoundedCornerShape(12.dp)),
                                            contentScale = ContentScale.Crop
                                        )
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column {
                                            Text(
                                                text = AppStrings.appTitle(settings.language),
                                                style = MaterialTheme.typography.titleLarge,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = AppStrings.tagline(settings.language),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = CyberBlue,
                                                fontSize = 11.sp
                                            )
                                        }
                                    }
                                }

                                HorizontalDivider(
                                    modifier = Modifier.padding(horizontal = 16.dp),
                                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                                )
                                Spacer(modifier = Modifier.height(12.dp))

                                // Nav Items
                                DrawerNavItem(
                                    label = AppStrings.navHome(settings.language),
                                    icon = Icons.Default.Home,
                                    selected = currentScreen == Screen.HOME,
                                    onClick = {
                                        currentScreen = Screen.HOME
                                        scope.launch { drawerState.close() }
                                    },
                                    testTag = "nav_home"
                                )
                                DrawerNavItem(
                                    label = AppStrings.navTelegramProxies(settings.language),
                                    icon = Icons.AutoMirrored.Filled.Send,
                                    selected = currentScreen == Screen.TELEGRAM_PROXIES,
                                    badgeCount = proxies.size,
                                    onClick = {
                                        currentScreen = Screen.TELEGRAM_PROXIES
                                        scope.launch { drawerState.close() }
                                    },
                                    testTag = "nav_proxies"
                                )
                                DrawerNavItem(
                                    label = AppStrings.navV2RayConfigs(settings.language),
                                    icon = Icons.Default.VpnKey,
                                    selected = currentScreen == Screen.V2RAY_CONFIGS,
                                    badgeCount = v2rayConfigs.size,
                                    onClick = {
                                        currentScreen = Screen.V2RAY_CONFIGS
                                        scope.launch { drawerState.close() }
                                    },
                                    testTag = "nav_v2ray"
                                )
                                DrawerNavItem(
                                    label = AppStrings.navDailyConfigs(settings.language),
                                    icon = Icons.Default.DateRange,
                                    selected = currentScreen == Screen.DAILY_CONFIGS,
                                    badgeCount = todayConfigs.size,
                                    onClick = {
                                        currentScreen = Screen.DAILY_CONFIGS
                                        scope.launch { drawerState.close() }
                                    },
                                    testTag = "nav_daily"
                                )
                                DrawerNavItem(
                                    label = AppStrings.navSettings(settings.language),
                                    icon = Icons.Default.Settings,
                                    selected = currentScreen == Screen.SETTINGS,
                                    onClick = {
                                        currentScreen = Screen.SETTINGS
                                        scope.launch { drawerState.close() }
                                    },
                                    testTag = "nav_settings"
                                )
                                DrawerNavItem(
                                    label = AppStrings.navTutorial(settings.language),
                                    icon = Icons.Default.HelpOutline,
                                    selected = false,
                                    onClick = {
                                        showTour = true
                                        scope.launch { drawerState.close() }
                                    },
                                    testTag = "nav_tutorial"
                                )
                                DrawerNavItem(
                                    label = AppStrings.navAbout(settings.language),
                                    icon = Icons.Default.Info,
                                    selected = currentScreen == Screen.ABOUT,
                                    onClick = {
                                        currentScreen = Screen.ABOUT
                                        scope.launch { drawerState.close() }
                                    },
                                    testTag = "nav_about"
                                )

                                Spacer(modifier = Modifier.weight(1f))

                                // Drawer Footer (prompt requirement)
                                HorizontalDivider(
                                    modifier = Modifier.padding(horizontal = 16.dp),
                                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                                )
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp)
                                ) {
                                    Text(
                                        text = AppStrings.appTitle(settings.language),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = AppStrings.version(settings.language),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = CyberBlue,
                                        fontSize = 11.sp
                                    )
                                    Text(
                                        text = AppStrings.developer(settings.language),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontSize = 10.sp
                                    )
                                }
                            }
                        }
                    ) {
                        Scaffold(
                            modifier = Modifier.fillMaxSize(),
                            topBar = {
                                TopAppBar(
                                    title = {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Image(
                                                painter = painterResource(id = R.drawable.ic_veil_logo),
                                                contentDescription = null,
                                                modifier = Modifier
                                                    .size(28.dp)
                                                    .clip(RoundedCornerShape(6.dp)),
                                                contentScale = ContentScale.Crop
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = when (currentScreen) {
                                                    Screen.HOME -> AppStrings.appTitle(settings.language)
                                                    Screen.TELEGRAM_PROXIES -> AppStrings.navTelegramProxies(settings.language)
                                                    Screen.V2RAY_CONFIGS -> AppStrings.navV2RayConfigs(settings.language)
                                                    Screen.DAILY_CONFIGS -> AppStrings.navDailyConfigs(settings.language)
                                                    Screen.SETTINGS -> AppStrings.navSettings(settings.language)
                                                    Screen.ABOUT -> AppStrings.navAbout(settings.language)
                                                },
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    },
                                    navigationIcon = {
                                        IconButton(
                                            onClick = {
                                                scope.launch {
                                                    if (drawerState.isClosed) drawerState.open() else drawerState.close()
                                                }
                                            },
                                            modifier = Modifier.testTag("menu_hamburger_btn")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Menu,
                                                contentDescription = "Menu"
                                            )
                                        }
                                    },
                                    actions = {
                                        IconButton(
                                            onClick = { viewModel.fetchAllSources() },
                                            modifier = Modifier.testTag("top_app_bar_refresh")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Refresh,
                                                contentDescription = "Refresh",
                                                tint = CyberBlue
                                            )
                                        }
                                    },
                                    colors = TopAppBarDefaults.topAppBarColors(
                                        containerColor = MaterialTheme.colorScheme.surface,
                                        titleContentColor = MaterialTheme.colorScheme.onSurface,
                                        actionIconContentColor = MaterialTheme.colorScheme.onSurface
                                    )
                                )
                            }
                        ) { innerPadding ->
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(innerPadding)
                                    .background(MaterialTheme.colorScheme.background)
                            ) {
                                when (currentScreen) {
                                    Screen.HOME -> HomeScreen(
                                        metrics = metrics,
                                        activityState = activityState,
                                        language = settings.language,
                                        onNavigateToProxies = { currentScreen = Screen.TELEGRAM_PROXIES },
                                        onNavigateToV2Ray = { currentScreen = Screen.V2RAY_CONFIGS },
                                        onFetchAllClick = { viewModel.fetchAllSources() },
                                        onTestAllClick = {
                                            viewModel.testAllProxies()
                                            viewModel.testAllV2Ray()
                                        }
                                    )

                                    Screen.TELEGRAM_PROXIES -> TelegramProxiesScreen(
                                        proxies = proxies,
                                        language = settings.language,
                                        isTestingAll = isTestingProxies,
                                        isFetching = isFetchingProxies,
                                        highlightWorking = highlightWorkingProxies,
                                        lastRefreshTime = settings.lastProxyRefreshTime,
                                        testingProgress = proxyProgress,
                                        onTestSingle = { viewModel.testProxy(it) },
                                        onTestAll = { viewModel.testAllProxies() },
                                        onTestCustom = { viewModel.testCustomProxies(it) },
                                        onCancelTests = { viewModel.cancelProxyTests() },
                                        onRefresh = { viewModel.fetchTelegramProxiesOnly() },
                                        onToggleFavorite = { viewModel.toggleProxyFavorite(it) },
                                        onDeleteUnavailable = { viewModel.deleteUnavailableProxies() },
                                        onDeleteSingle = { viewModel.deleteProxy(it) },
                                        onClearHighlight = { viewModel.clearHighlightWorkingProxies() }
                                    )

                                    Screen.V2RAY_CONFIGS -> V2RayScreen(
                                        configs = v2rayConfigs,
                                        language = settings.language,
                                        isTestingAll = isTestingV2Ray,
                                        isFetching = isFetchingV2Ray,
                                        highlightWorking = highlightWorkingV2Ray,
                                        lastRefreshTime = settings.lastV2RayRefreshTime,
                                        testingProgress = v2rayProgress,
                                        onTestSingle = { viewModel.testV2RayConfig(it) },
                                        onTestAll = { viewModel.testAllV2Ray() },
                                        onTestCustom = { viewModel.testCustomV2Ray(it) },
                                        onCancelTests = { viewModel.cancelV2RayTests() },
                                        onRefresh = { viewModel.fetchV2RayConfigsOnly() },
                                        onToggleFavorite = { viewModel.toggleV2RayFavorite(it) },
                                        onRenameConfig = { item, newName -> viewModel.renameV2RayConfig(item, newName) },
                                        onDeleteSingle = { viewModel.deleteV2RayConfig(it) },
                                        onDeleteUnavailable = { viewModel.deleteUnavailableV2Ray() },
                                        onClearHighlight = { viewModel.clearHighlightWorkingV2Ray() }
                                    )

                                    Screen.DAILY_CONFIGS -> DailyConfigsScreen(
                                        todayConfigs = todayConfigs,
                                        allConfigs = v2rayConfigs,
                                        batchLimit = settings.dailyConfigLimit,
                                        onBatchLimitChange = { viewModel.setDailyLimit(it) },
                                        language = settings.language,
                                        isTesting = isTestingV2Ray,
                                        onTestTodayConfigs = { viewModel.testTodayConfigs() },
                                        onRefresh = { viewModel.fetchAllSources() },
                                        onTestSingle = { viewModel.testV2RayConfig(it) },
                                        onCopyTodayBatch = { viewModel.markTodayBatchCopied(it) },
                                        onResetCopiedStats = { viewModel.resetDailyCopiedStats() },
                                        onToggleFavorite = { viewModel.toggleV2RayFavorite(it) }
                                    )

                                    Screen.SETTINGS -> SettingsScreen(
                                        settings = settings,
                                        sources = sources,
                                        onThemeChange = { viewModel.setThemeMode(it) },
                                        onLanguageChange = { viewModel.setLanguage(it) },
                                        onDailyLimitChange = { viewModel.setDailyLimit(it) },
                                        onProxyTimeoutChange = { viewModel.setProxyTimeout(it) },
                                        onV2RayTimeoutChange = { viewModel.setV2RayTimeout(it) },
                                        onConcurrencyChange = { viewModel.setConcurrency(it) },
                                        onToggleSource = { id, enabled -> viewModel.toggleSource(id, enabled) },
                                        onAddCustomSource = { name, url, type -> viewModel.addCustomSource(name, url, type) },
                                        onDeleteCustomSource = { id -> viewModel.deleteCustomSource(id) },
                                        onClearCache = { viewModel.clearAllCache() },
                                        onOpenTutorial = { showTour = true }
                                    )

                                    Screen.ABOUT -> AboutScreen(language = settings.language)
                                }
                            }
                        }
                    }

                    if (showLanguageSelection) {
                        LanguageSelectionDialog(
                            initialLanguage = settings.language,
                            onLanguageConfirmed = { chosenLang ->
                                viewModel.setLanguage(chosenLang)
                                viewModel.setHasChosenLanguage(true)
                                showTour = true
                            }
                        )
                    }

                    if (showTour && !showLanguageSelection) {
                        InteractiveTourOverlay(
                            language = settings.language,
                            currentScreen = currentScreen,
                            activityState = activityState,
                            isSelectionMode = false,
                            selectedItemsCount = 0,
                            onNavigateToScreen = { currentScreen = it },
                            onFinishTour = {
                                showTour = false
                                if (!settings.isOnboardingCompleted) {
                                    viewModel.setOnboardingCompleted(true)
                                }
                            },
                            onSkipTour = {
                                showTour = false
                                if (!settings.isOnboardingCompleted) {
                                    viewModel.setOnboardingCompleted(true)
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DrawerNavItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    badgeCount: Int? = null,
    onClick: () -> Unit,
    testTag: String
) {
    NavigationDrawerItem(
        label = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                )
                if (badgeCount != null && badgeCount > 0) {
                    Box(
                        modifier = Modifier
                            .background(
                                color = if (selected) CyberBlue else MaterialTheme.colorScheme.surfaceVariant,
                                shape = RoundedCornerShape(10.dp)
                            )
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "$badgeCount",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (selected) Color(0xFF040A18) else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        },
        icon = {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (selected) CyberBlue else MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        selected = selected,
        onClick = onClick,
        modifier = Modifier
            .padding(horizontal = 12.dp, vertical = 2.dp)
            .testTag(testTag),
        colors = NavigationDrawerItemDefaults.colors(
            selectedContainerColor = CyberBlue.copy(alpha = 0.15f),
            selectedTextColor = CyberBlue,
            selectedIconColor = CyberBlue
        ),
        shape = RoundedCornerShape(12.dp)
    )
}

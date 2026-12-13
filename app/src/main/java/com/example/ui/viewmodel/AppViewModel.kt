package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.AppLanguage
import com.example.data.local.AppSettings
import com.example.data.local.AppThemeMode
import com.example.data.local.DataFreshness
import com.example.data.local.UserSettingsManager
import com.example.data.local.calculateDataFreshness
import com.example.data.model.ConfigSource
import com.example.data.model.DashboardMetrics
import com.example.data.model.NetworkActivityState
import com.example.data.model.ProxyItem
import com.example.data.model.SourceType
import com.example.data.model.TestStatus
import com.example.data.model.V2RayConfigItem
import com.example.data.repository.ProxyRepository
import com.example.data.repository.SourceRepository
import com.example.data.repository.V2RayRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AppViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val sourceRepo = SourceRepository(db.sourceDao())
    private val proxyRepo = ProxyRepository(db.proxyDao(), sourceRepo)
    private val v2rayRepo = V2RayRepository(db.v2RayDao(), sourceRepo)
    private val userSettings = UserSettingsManager(application)

    val settings: StateFlow<AppSettings> = userSettings.settingsFlow

    val proxies: StateFlow<List<ProxyItem>> = proxyRepo.allProxies
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val v2rayConfigs: StateFlow<List<V2RayConfigItem>> = v2rayRepo.allConfigs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val todayConfigs: StateFlow<List<V2RayConfigItem>> = v2rayRepo.getTodayConfigs()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val sources: StateFlow<List<ConfigSource>> = sourceRepo.allSources
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _networkActivityState = MutableStateFlow(NetworkActivityState.IDLE)
    val networkActivityState: StateFlow<NetworkActivityState> = _networkActivityState.asStateFlow()

    private val _isFetchingProxies = MutableStateFlow(false)
    val isFetchingProxies: StateFlow<Boolean> = _isFetchingProxies.asStateFlow()

    private val _isFetchingV2Ray = MutableStateFlow(false)
    val isFetchingV2Ray: StateFlow<Boolean> = _isFetchingV2Ray.asStateFlow()

    private val _highlightWorkingProxies = MutableStateFlow(false)
    val highlightWorkingProxies: StateFlow<Boolean> = _highlightWorkingProxies.asStateFlow()

    private val _highlightWorkingV2Ray = MutableStateFlow(false)
    val highlightWorkingV2Ray: StateFlow<Boolean> = _highlightWorkingV2Ray.asStateFlow()

    private val _isTestingProxies = MutableStateFlow(false)
    val isTestingProxies: StateFlow<Boolean> = _isTestingProxies.asStateFlow()
    private val _proxyTestProgress = MutableStateFlow<Pair<Int, Int>?>(null)
    val proxyTestProgress: StateFlow<Pair<Int, Int>?> = _proxyTestProgress.asStateFlow()
    private var proxyTestJob: Job? = null

    private val _isTestingV2Ray = MutableStateFlow(false)
    val isTestingV2Ray: StateFlow<Boolean> = _isTestingV2Ray.asStateFlow()
    private val _v2rayTestProgress = MutableStateFlow<Pair<Int, Int>?>(null)
    val v2rayTestProgress: StateFlow<Pair<Int, Int>?> = _v2rayTestProgress.asStateFlow()
    private var v2rayTestJob: Job? = null

    val metrics: StateFlow<DashboardMetrics> = combine(
        proxies,
        v2rayConfigs,
        todayConfigs,
        settings
    ) { pList, vList, tList, userSet ->
        val workingProxies = pList.count { it.status in listOf(TestStatus.EXCELLENT, TestStatus.GOOD, TestStatus.SLOW) }
        val workingV2Ray = vList.count { it.status in listOf(TestStatus.EXCELLENT, TestStatus.GOOD, TestStatus.SLOW) }
        val proxyFreshness = calculateDataFreshness(userSet.lastProxyRefreshTime)
        val v2rayFreshness = calculateDataFreshness(userSet.lastV2RayRefreshTime)
        val overallFreshness = when {
            proxyFreshness == DataFreshness.UPDATE_NEEDED || v2rayFreshness == DataFreshness.UPDATE_NEEDED -> DataFreshness.UPDATE_NEEDED
            proxyFreshness == DataFreshness.UPDATE_RECOMMENDED || v2rayFreshness == DataFreshness.UPDATE_RECOMMENDED -> DataFreshness.UPDATE_RECOMMENDED
            else -> DataFreshness.FRESH
        }
        val latestUpdate = maxOf(userSet.lastProxyRefreshTime, userSet.lastV2RayRefreshTime)
        DashboardMetrics(
            totalTelegramProxies = pList.size,
            availableTelegramProxies = workingProxies,
            totalV2RayConfigs = vList.size,
            workingV2RayConfigs = workingV2Ray,
            newConfigsToday = tList.size,
            lastUpdateTime = latestUpdate,
            freshness = overallFreshness
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DashboardMetrics())

    init {
        viewModelScope.launch {
            sourceRepo.initDefaultSources()
            // If database is completely empty on first launch, auto-fetch
            delay(400)
            if (proxies.value.isEmpty() && v2rayConfigs.value.isEmpty()) {
                fetchAllSources()
            }
        }
    }

    fun clearHighlightWorkingProxies() {
        _highlightWorkingProxies.value = false
    }

    fun clearHighlightWorkingV2Ray() {
        _highlightWorkingV2Ray.value = false
    }

    fun fetchAllSources() {
        viewModelScope.launch {
            _networkActivityState.value = NetworkActivityState.FETCHING
            _isFetchingProxies.value = true
            _isFetchingV2Ray.value = true
            try {
                val proxyDeferred = async { proxyRepo.refreshProxiesFromSources() }
                val v2rayDeferred = async { v2rayRepo.refreshConfigsFromSources() }

                val proxyResult = proxyDeferred.await()
                val v2rayResult = v2rayDeferred.await()

                val now = System.currentTimeMillis()
                if (proxyResult.isSuccess) {
                    userSettings.setLastProxyRefreshTime(now)
                }
                if (v2rayResult.isSuccess) {
                    userSettings.setLastV2RayRefreshTime(now)
                }

                if (proxyResult.isSuccess || v2rayResult.isSuccess) {
                    _networkActivityState.value = NetworkActivityState.COMPLETED
                    delay(2000)
                    _networkActivityState.value = NetworkActivityState.IDLE
                } else {
                    _networkActivityState.value = NetworkActivityState.ERROR
                    delay(3000)
                    _networkActivityState.value = NetworkActivityState.IDLE
                }
            } catch (_: Exception) {
                _networkActivityState.value = NetworkActivityState.ERROR
                delay(3000)
                _networkActivityState.value = NetworkActivityState.IDLE
            } finally {
                _isFetchingProxies.value = false
                _isFetchingV2Ray.value = false
            }
        }
    }

    fun fetchTelegramProxiesOnly() {
        if (_isFetchingProxies.value) return
        viewModelScope.launch {
            _isFetchingProxies.value = true
            _networkActivityState.value = NetworkActivityState.FETCHING
            try {
                val result = proxyRepo.refreshProxiesFromSources()
                if (result.isSuccess) {
                    userSettings.setLastProxyRefreshTime(System.currentTimeMillis())
                    _networkActivityState.value = NetworkActivityState.COMPLETED
                    delay(2000)
                    _networkActivityState.value = NetworkActivityState.IDLE
                } else {
                    _networkActivityState.value = NetworkActivityState.ERROR
                    delay(3000)
                    _networkActivityState.value = NetworkActivityState.IDLE
                }
            } catch (_: Exception) {
                _networkActivityState.value = NetworkActivityState.ERROR
                delay(3000)
                _networkActivityState.value = NetworkActivityState.IDLE
            } finally {
                _isFetchingProxies.value = false
            }
        }
    }

    fun fetchV2RayConfigsOnly() {
        if (_isFetchingV2Ray.value) return
        viewModelScope.launch {
            _isFetchingV2Ray.value = true
            _networkActivityState.value = NetworkActivityState.FETCHING
            try {
                val result = v2rayRepo.refreshConfigsFromSources()
                if (result.isSuccess) {
                    userSettings.setLastV2RayRefreshTime(System.currentTimeMillis())
                    _networkActivityState.value = NetworkActivityState.COMPLETED
                    delay(2000)
                    _networkActivityState.value = NetworkActivityState.IDLE
                } else {
                    _networkActivityState.value = NetworkActivityState.ERROR
                    delay(3000)
                    _networkActivityState.value = NetworkActivityState.IDLE
                }
            } catch (_: Exception) {
                _networkActivityState.value = NetworkActivityState.ERROR
                delay(3000)
                _networkActivityState.value = NetworkActivityState.IDLE
            } finally {
                _isFetchingV2Ray.value = false
            }
        }
    }

    fun testProxy(proxy: ProxyItem) {
        viewModelScope.launch {
            val timeout = settings.value.proxyTimeoutMs
            proxyRepo.testProxy(proxy, timeout)
        }
    }

    fun testAllProxies() {
        if (_isTestingProxies.value) return
        proxyTestJob = viewModelScope.launch {
            _isTestingProxies.value = true
            _networkActivityState.value = NetworkActivityState.TESTING
            val currentList = proxies.value
            _proxyTestProgress.value = Pair(0, currentList.size)
            try {
                val concurrency = settings.value.concurrentTestsLimit
                val timeout = settings.value.proxyTimeoutMs
                proxyRepo.testAllProxies(currentList, concurrency, timeout) { tested, total ->
                    _proxyTestProgress.value = Pair(tested, total)
                }
            } finally {
                _isTestingProxies.value = false
                _proxyTestProgress.value = null
                val workingCount = proxies.value.count { it.status in listOf(TestStatus.EXCELLENT, TestStatus.GOOD, TestStatus.SLOW) }
                if (workingCount > 0) {
                    _highlightWorkingProxies.value = true
                }
                _networkActivityState.value = NetworkActivityState.COMPLETED
                delay(2000)
                _networkActivityState.value = NetworkActivityState.IDLE
            }
        }
    }

    fun testCustomProxies(count: Int) {
        if (_isTestingProxies.value) return
        proxyTestJob = viewModelScope.launch {
            val all = proxies.value
            if (all.isEmpty()) return@launch

            // Prioritize untested first, then oldest tested
            val selected = all.sortedWith(
                compareBy<ProxyItem> { it.status != TestStatus.NOT_TESTED }
                    .thenBy { it.lastTestedTime }
            ).take(count)

            if (selected.isEmpty()) return@launch

            _isTestingProxies.value = true
            _networkActivityState.value = NetworkActivityState.TESTING
            _proxyTestProgress.value = Pair(0, selected.size)
            try {
                val concurrency = settings.value.concurrentTestsLimit
                val timeout = settings.value.proxyTimeoutMs
                proxyRepo.testAllProxies(selected, concurrency, timeout) { tested, total ->
                    _proxyTestProgress.value = Pair(tested, total)
                }
            } finally {
                _isTestingProxies.value = false
                _proxyTestProgress.value = null
                val workingCount = proxies.value.count { it.status in listOf(TestStatus.EXCELLENT, TestStatus.GOOD, TestStatus.SLOW) }
                if (workingCount > 0) {
                    _highlightWorkingProxies.value = true
                }
                _networkActivityState.value = NetworkActivityState.COMPLETED
                delay(2000)
                _networkActivityState.value = NetworkActivityState.IDLE
            }
        }
    }

    fun cancelProxyTests() {
        proxyTestJob?.cancel()
        _isTestingProxies.value = false
        _proxyTestProgress.value = null
        _networkActivityState.value = NetworkActivityState.IDLE
    }

    fun testV2RayConfig(config: V2RayConfigItem) {
        viewModelScope.launch {
            val timeout = settings.value.v2rayTimeoutMs
            v2rayRepo.testConfig(config, timeout)
        }
    }

    fun testAllV2Ray() {
        if (_isTestingV2Ray.value) return
        v2rayTestJob = viewModelScope.launch {
            _isTestingV2Ray.value = true
            _networkActivityState.value = NetworkActivityState.TESTING
            val currentList = v2rayConfigs.value
            _v2rayTestProgress.value = Pair(0, currentList.size)
            try {
                val concurrency = settings.value.concurrentTestsLimit
                val timeout = settings.value.v2rayTimeoutMs
                v2rayRepo.testAllConfigs(currentList, concurrency, timeout) { tested, total ->
                    _v2rayTestProgress.value = Pair(tested, total)
                }
            } finally {
                _isTestingV2Ray.value = false
                _v2rayTestProgress.value = null
                val workingCount = v2rayConfigs.value.count { it.status in listOf(TestStatus.EXCELLENT, TestStatus.GOOD, TestStatus.SLOW) }
                if (workingCount > 0) {
                    _highlightWorkingV2Ray.value = true
                }
                _networkActivityState.value = NetworkActivityState.COMPLETED
                delay(2000)
                _networkActivityState.value = NetworkActivityState.IDLE
            }
        }
    }

    fun testCustomV2Ray(count: Int) {
        if (_isTestingV2Ray.value) return
        v2rayTestJob = viewModelScope.launch {
            val all = v2rayConfigs.value
            if (all.isEmpty()) return@launch

            // Prioritize untested first, then oldest tested
            val selected = all.sortedWith(
                compareBy<V2RayConfigItem> { it.status != TestStatus.NOT_TESTED }
                    .thenBy { it.lastTestedTime }
            ).take(count)

            if (selected.isEmpty()) return@launch

            _isTestingV2Ray.value = true
            _networkActivityState.value = NetworkActivityState.TESTING
            _v2rayTestProgress.value = Pair(0, selected.size)
            try {
                val concurrency = settings.value.concurrentTestsLimit
                val timeout = settings.value.v2rayTimeoutMs
                v2rayRepo.testAllConfigs(selected, concurrency, timeout) { tested, total ->
                    _v2rayTestProgress.value = Pair(tested, total)
                }
            } finally {
                _isTestingV2Ray.value = false
                _v2rayTestProgress.value = null
                val workingCount = v2rayConfigs.value.count { it.status in listOf(TestStatus.EXCELLENT, TestStatus.GOOD, TestStatus.SLOW) }
                if (workingCount > 0) {
                    _highlightWorkingV2Ray.value = true
                }
                _networkActivityState.value = NetworkActivityState.COMPLETED
                delay(2000)
                _networkActivityState.value = NetworkActivityState.IDLE
            }
        }
    }

    fun cancelV2RayTests() {
        v2rayTestJob?.cancel()
        _isTestingV2Ray.value = false
        _v2rayTestProgress.value = null
        _networkActivityState.value = NetworkActivityState.IDLE
    }

    fun testTodayConfigs() {
        if (_isTestingV2Ray.value) return
        v2rayTestJob = viewModelScope.launch {
            _isTestingV2Ray.value = true
            _networkActivityState.value = NetworkActivityState.TESTING
            val currentList = todayConfigs.value
            _v2rayTestProgress.value = Pair(0, currentList.size)
            try {
                val concurrency = settings.value.concurrentTestsLimit
                val timeout = settings.value.v2rayTimeoutMs
                v2rayRepo.testAllConfigs(currentList, concurrency, timeout) { tested, total ->
                    _v2rayTestProgress.value = Pair(tested, total)
                }
            } finally {
                _isTestingV2Ray.value = false
                _v2rayTestProgress.value = null
                val workingCount = todayConfigs.value.count { it.status in listOf(TestStatus.EXCELLENT, TestStatus.GOOD, TestStatus.SLOW) }
                if (workingCount > 0) {
                    _highlightWorkingV2Ray.value = true
                }
                _networkActivityState.value = NetworkActivityState.COMPLETED
                delay(2000)
                _networkActivityState.value = NetworkActivityState.IDLE
            }
        }
    }

    fun setHasChosenLanguage(chosen: Boolean) = userSettings.setHasChosenLanguage(chosen)
    fun setOnboardingCompleted(completed: Boolean) = userSettings.setOnboardingCompleted(completed)

    fun toggleProxyFavorite(proxy: ProxyItem) {
        viewModelScope.launch {
            proxyRepo.toggleFavorite(proxy.id, !proxy.isFavorite)
        }
    }

    fun toggleV2RayFavorite(config: V2RayConfigItem) {
        viewModelScope.launch {
            v2rayRepo.toggleFavorite(config.id, !config.isFavorite)
        }
    }

    fun renameV2RayConfig(config: V2RayConfigItem, newName: String) {
        viewModelScope.launch {
            v2rayRepo.renameConfig(config.id, newName)
        }
    }

    fun deleteProxy(proxy: ProxyItem) {
        viewModelScope.launch {
            proxyRepo.deleteById(proxy.id)
        }
    }

    fun deleteV2RayConfig(config: V2RayConfigItem) {
        viewModelScope.launch {
            v2rayRepo.deleteById(config.id)
        }
    }

    fun deleteUnavailableProxies() {
        viewModelScope.launch {
            proxyRepo.deleteUnavailable()
        }
    }

    fun deleteUnavailableV2Ray() {
        viewModelScope.launch {
            v2rayRepo.deleteUnavailable()
        }
    }

    fun markTodayBatchCopied(configs: List<V2RayConfigItem>) {
        viewModelScope.launch {
            v2rayRepo.markCopiedToday(configs.map { it.id })
        }
    }

    fun resetDailyCopiedStats() {
        viewModelScope.launch {
            v2rayRepo.resetCopiedToday()
        }
    }

    fun setThemeMode(mode: AppThemeMode) = userSettings.setThemeMode(mode)
    fun setLanguage(lang: AppLanguage) = userSettings.setLanguage(lang)
    fun setDailyLimit(limit: Int) = userSettings.setDailyConfigLimit(limit)
    fun setProxyTimeout(ms: Int) = userSettings.setProxyTimeout(ms)
    fun setV2RayTimeout(ms: Int) = userSettings.setV2RayTimeout(ms)
    fun setConcurrency(limit: Int) = userSettings.setConcurrentTestsLimit(limit)

    fun toggleSource(id: String, isEnabled: Boolean) {
        viewModelScope.launch {
            sourceRepo.setSourceEnabled(id, isEnabled)
        }
    }

    fun addCustomSource(name: String, url: String, type: SourceType) {
        viewModelScope.launch {
            sourceRepo.addCustomSource(name, url, type)
        }
    }

    fun deleteCustomSource(id: String) {
        viewModelScope.launch {
            sourceRepo.deleteCustomSource(id)
        }
    }

    fun clearAllCache() {
        viewModelScope.launch {
            proxyRepo.clearAll()
            v2rayRepo.clearAll()
            userSettings.setLastProxyRefreshTime(0L)
            userSettings.setLastV2RayRefreshTime(0L)
        }
    }
}

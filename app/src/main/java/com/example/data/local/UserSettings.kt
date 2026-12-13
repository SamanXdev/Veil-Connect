package com.example.data.local

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class AppThemeMode {
    SYSTEM,
    DARK,
    LIGHT
}

enum class AppLanguage {
    PERSIAN, // فارسی
    ENGLISH // English (Default)
}

enum class DataFreshness {
    FRESH,              // < 6 hours: Green checkmark "Up to date"
    UPDATE_RECOMMENDED, // 6 - 24 hours: Orange warning "Update recommended"
    UPDATE_NEEDED       // > 24 hours or never: Orange warning "Update needed"
}

fun calculateDataFreshness(timestamp: Long): DataFreshness {
    if (timestamp <= 0L) return DataFreshness.UPDATE_NEEDED
    val diff = System.currentTimeMillis() - timestamp
    val sixHoursMs = 6L * 3600L * 1000L
    val twentyFourHoursMs = 24L * 3600L * 1000L
    return when {
        diff < sixHoursMs -> DataFreshness.FRESH
        diff < twentyFourHoursMs -> DataFreshness.UPDATE_RECOMMENDED
        else -> DataFreshness.UPDATE_NEEDED
    }
}

data class AppSettings(
    val themeMode: AppThemeMode = AppThemeMode.DARK,
    val language: AppLanguage = AppLanguage.ENGLISH,
    val dailyConfigLimit: Int = 20,
    val proxyTimeoutMs: Int = 3000,
    val v2rayTimeoutMs: Int = 3500,
    val concurrentTestsLimit: Int = 5,
    val sortByLowestLatency: Boolean = true,
    val hideUnavailable: Boolean = false,
    val onlyIncludeTestedInDaily: Boolean = true,
    val preferLowestLatencyInDaily: Boolean = true,
    val hasChosenLanguage: Boolean = false,
    val isOnboardingCompleted: Boolean = false,
    val lastProxyRefreshTime: Long = 0L,
    val lastV2RayRefreshTime: Long = 0L
)

class UserSettingsManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("veil_connect_prefs", Context.MODE_PRIVATE)

    private val _settingsFlow = MutableStateFlow(loadSettings())
    val settingsFlow: StateFlow<AppSettings> = _settingsFlow.asStateFlow()

    private fun loadSettings(): AppSettings {
        val themeStr = prefs.getString("theme_mode", AppThemeMode.DARK.name) ?: AppThemeMode.DARK.name
        val langStr = prefs.getString("language", AppLanguage.ENGLISH.name) ?: AppLanguage.ENGLISH.name
        return AppSettings(
            themeMode = try { AppThemeMode.valueOf(themeStr) } catch (e: Exception) { AppThemeMode.DARK },
            language = try { AppLanguage.valueOf(langStr) } catch (e: Exception) { AppLanguage.ENGLISH },
            dailyConfigLimit = prefs.getInt("daily_config_limit", 20),
            proxyTimeoutMs = prefs.getInt("proxy_timeout_ms", 3000),
            v2rayTimeoutMs = prefs.getInt("v2ray_timeout_ms", 3500),
            concurrentTestsLimit = prefs.getInt("concurrent_tests_limit", 5),
            sortByLowestLatency = prefs.getBoolean("sort_lowest_latency", true),
            hideUnavailable = prefs.getBoolean("hide_unavailable", false),
            onlyIncludeTestedInDaily = prefs.getBoolean("daily_only_tested", true),
            preferLowestLatencyInDaily = prefs.getBoolean("daily_prefer_lowest", true),
            hasChosenLanguage = prefs.getBoolean("has_chosen_language", false),
            isOnboardingCompleted = prefs.getBoolean("onboarding_completed", false),
            lastProxyRefreshTime = prefs.getLong("last_proxy_refresh_time", 0L),
            lastV2RayRefreshTime = prefs.getLong("last_v2ray_refresh_time", 0L)
        )
    }

    fun setThemeMode(mode: AppThemeMode) {
        prefs.edit().putString("theme_mode", mode.name).apply()
        _settingsFlow.value = _settingsFlow.value.copy(themeMode = mode)
    }

    fun setLanguage(lang: AppLanguage) {
        prefs.edit().putString("language", lang.name).apply()
        _settingsFlow.value = _settingsFlow.value.copy(language = lang)
    }

    fun setDailyConfigLimit(limit: Int) {
        prefs.edit().putInt("daily_config_limit", limit).apply()
        _settingsFlow.value = _settingsFlow.value.copy(dailyConfigLimit = limit)
    }

    fun setProxyTimeout(ms: Int) {
        prefs.edit().putInt("proxy_timeout_ms", ms).apply()
        _settingsFlow.value = _settingsFlow.value.copy(proxyTimeoutMs = ms)
    }

    fun setV2RayTimeout(ms: Int) {
        prefs.edit().putInt("v2ray_timeout_ms", ms).apply()
        _settingsFlow.value = _settingsFlow.value.copy(v2rayTimeoutMs = ms)
    }

    fun setConcurrentTestsLimit(limit: Int) {
        prefs.edit().putInt("concurrent_tests_limit", limit).apply()
        _settingsFlow.value = _settingsFlow.value.copy(concurrentTestsLimit = limit)
    }

    fun setSortByLowestLatency(enabled: Boolean) {
        prefs.edit().putBoolean("sort_lowest_latency", enabled).apply()
        _settingsFlow.value = _settingsFlow.value.copy(sortByLowestLatency = enabled)
    }

    fun setHideUnavailable(enabled: Boolean) {
        prefs.edit().putBoolean("hide_unavailable", enabled).apply()
        _settingsFlow.value = _settingsFlow.value.copy(hideUnavailable = enabled)
    }

    fun setOnlyIncludeTestedInDaily(enabled: Boolean) {
        prefs.edit().putBoolean("daily_only_tested", enabled).apply()
        _settingsFlow.value = _settingsFlow.value.copy(onlyIncludeTestedInDaily = enabled)
    }

    fun setPreferLowestLatencyInDaily(enabled: Boolean) {
        prefs.edit().putBoolean("daily_prefer_lowest", enabled).apply()
        _settingsFlow.value = _settingsFlow.value.copy(preferLowestLatencyInDaily = enabled)
    }

    fun setHasChosenLanguage(chosen: Boolean) {
        prefs.edit().putBoolean("has_chosen_language", chosen).apply()
        _settingsFlow.value = _settingsFlow.value.copy(hasChosenLanguage = chosen)
    }

    fun setOnboardingCompleted(completed: Boolean) {
        prefs.edit().putBoolean("onboarding_completed", completed).apply()
        _settingsFlow.value = _settingsFlow.value.copy(isOnboardingCompleted = completed)
    }

    fun setLastProxyRefreshTime(time: Long) {
        prefs.edit().putLong("last_proxy_refresh_time", time).apply()
        _settingsFlow.value = _settingsFlow.value.copy(lastProxyRefreshTime = time)
    }

    fun setLastV2RayRefreshTime(time: Long) {
        prefs.edit().putLong("last_v2ray_refresh_time", time).apply()
        _settingsFlow.value = _settingsFlow.value.copy(lastV2RayRefreshTime = time)
    }
}

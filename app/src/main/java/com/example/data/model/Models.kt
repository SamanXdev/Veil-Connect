package com.example.data.model

enum class TestStatus {
    NOT_TESTED,
    TESTING,
    EXCELLENT,   // < 180 ms
    GOOD,        // 180 - 380 ms
    SLOW,        // > 380 ms
    TIMEOUT,
    FAILED,
    INVALID
}

enum class SourceType {
    TELEGRAM,
    V2RAY
}

enum class NetworkActivityState {
    IDLE,
    FETCHING,
    TESTING,
    COMPLETED,
    ERROR
}

data class ProxyItem(
    val id: String, // hash or unique server:port:secret
    val server: String,
    val port: Int,
    val secret: String,
    val type: String = "MTProto", // MTProto or SOCKS5
    val latencyMs: Long? = null,
    val status: TestStatus = TestStatus.NOT_TESTED,
    val sourceName: String = "",
    val lastTestedTime: Long = 0L,
    val isFavorite: Boolean = false,
    val rawLink: String = ""
)

data class V2RayConfigItem(
    val id: String, // stable fingerprint
    val rawUrl: String,
    val name: String,
    val protocol: String, // VLESS, VMess, Trojan, Shadowsocks, etc.
    val server: String,
    val port: Int,
    val latencyMs: Long? = null,
    val status: TestStatus = TestStatus.NOT_TESTED,
    val sourceName: String = "",
    val firstDiscoveredTime: Long = System.currentTimeMillis(),
    val firstDiscoveredDate: String = "", // YYYY-MM-DD
    val lastTestedTime: Long = 0L,
    val isFavorite: Boolean = false,
    val isCopiedToday: Boolean = false
)

data class ConfigSource(
    val id: String,
    val name: String,
    val url: String,
    val type: SourceType,
    val isEnabled: Boolean = true,
    val isCustom: Boolean = false,
    val lastFetchedTime: Long = 0L,
    val itemCount: Int = 0,
    val lastError: String? = null
)

data class DashboardMetrics(
    val totalTelegramProxies: Int = 0,
    val availableTelegramProxies: Int = 0,
    val totalV2RayConfigs: Int = 0,
    val workingV2RayConfigs: Int = 0,
    val newConfigsToday: Int = 0,
    val lastUpdateTime: Long = 0L,
    val freshness: com.example.data.local.DataFreshness = com.example.data.local.DataFreshness.UPDATE_NEEDED
)

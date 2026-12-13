package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.data.model.ProxyItem
import com.example.data.model.TestStatus
import com.example.data.model.V2RayConfigItem
import com.example.data.model.ConfigSource
import com.example.data.model.SourceType

@Entity(tableName = "telegram_proxies")
data class ProxyEntity(
    @PrimaryKey val id: String,
    val server: String,
    val port: Int,
    val secret: String,
    val type: String,
    val latencyMs: Long?,
    val status: String,
    val sourceName: String,
    val lastTestedTime: Long,
    val isFavorite: Boolean,
    val rawLink: String
) {
    fun toDomain(): ProxyItem = ProxyItem(
        id = id,
        server = server,
        port = port,
        secret = secret,
        type = type,
        latencyMs = latencyMs,
        status = try { TestStatus.valueOf(status) } catch (e: Exception) { TestStatus.NOT_TESTED },
        sourceName = sourceName,
        lastTestedTime = lastTestedTime,
        isFavorite = isFavorite,
        rawLink = rawLink
    )

    companion object {
        fun fromDomain(item: ProxyItem): ProxyEntity = ProxyEntity(
            id = item.id,
            server = item.server,
            port = item.port,
            secret = item.secret,
            type = item.type,
            latencyMs = item.latencyMs,
            status = item.status.name,
            sourceName = item.sourceName,
            lastTestedTime = item.lastTestedTime,
            isFavorite = item.isFavorite,
            rawLink = item.rawLink
        )
    }
}

@Entity(tableName = "v2ray_configs")
data class V2RayEntity(
    @PrimaryKey val id: String,
    val rawUrl: String,
    val name: String,
    val protocol: String,
    val server: String,
    val port: Int,
    val latencyMs: Long?,
    val status: String,
    val sourceName: String,
    val firstDiscoveredTime: Long,
    val firstDiscoveredDate: String,
    val lastTestedTime: Long,
    val isFavorite: Boolean,
    val isCopiedToday: Boolean
) {
    fun toDomain(): V2RayConfigItem = V2RayConfigItem(
        id = id,
        rawUrl = rawUrl,
        name = name,
        protocol = protocol,
        server = server,
        port = port,
        latencyMs = latencyMs,
        status = try { TestStatus.valueOf(status) } catch (e: Exception) { TestStatus.NOT_TESTED },
        sourceName = sourceName,
        firstDiscoveredTime = firstDiscoveredTime,
        firstDiscoveredDate = firstDiscoveredDate,
        lastTestedTime = lastTestedTime,
        isFavorite = isFavorite,
        isCopiedToday = isCopiedToday
    )

    companion object {
        fun fromDomain(item: V2RayConfigItem): V2RayEntity = V2RayEntity(
            id = item.id,
            rawUrl = item.rawUrl,
            name = item.name,
            protocol = item.protocol,
            server = item.server,
            port = item.port,
            latencyMs = item.latencyMs,
            status = item.status.name,
            sourceName = item.sourceName,
            firstDiscoveredTime = item.firstDiscoveredTime,
            firstDiscoveredDate = item.firstDiscoveredDate,
            lastTestedTime = item.lastTestedTime,
            isFavorite = item.isFavorite,
            isCopiedToday = item.isCopiedToday
        )
    }
}

@Entity(tableName = "config_sources")
data class SourceEntity(
    @PrimaryKey val id: String,
    val name: String,
    val url: String,
    val type: String,
    val isEnabled: Boolean,
    val isCustom: Boolean,
    val lastFetchedTime: Long,
    val itemCount: Int,
    val lastError: String?
) {
    fun toDomain(): ConfigSource = ConfigSource(
        id = id,
        name = name,
        url = url,
        type = try { SourceType.valueOf(type) } catch (e: Exception) { SourceType.V2RAY },
        isEnabled = isEnabled,
        isCustom = isCustom,
        lastFetchedTime = lastFetchedTime,
        itemCount = itemCount,
        lastError = lastError
    )

    companion object {
        fun fromDomain(source: ConfigSource): SourceEntity = SourceEntity(
            id = source.id,
            name = source.name,
            url = source.url,
            type = source.type.name,
            isEnabled = source.isEnabled,
            isCustom = source.isCustom,
            lastFetchedTime = source.lastFetchedTime,
            itemCount = source.itemCount,
            lastError = source.lastError
        )
    }
}

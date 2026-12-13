package com.example.data.repository

import com.example.data.local.SourceDao
import com.example.data.local.SourceEntity
import com.example.data.model.ConfigSource
import com.example.data.model.SourceType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class SourceRepository(private val sourceDao: SourceDao) {

    val allSources: Flow<List<ConfigSource>> = sourceDao.getAllSources().map { list ->
        list.map { it.toDomain() }
    }

    suspend fun initDefaultSources() {
        val defaultSources = listOf(
            // Telegram Proxy Sources (per user request)
            SourceEntity(
                id = "tg_vanced",
                name = "Vanced Telegram",
                url = "https://vanced.to/telegram",
                type = SourceType.TELEGRAM.name,
                isEnabled = true,
                isCustom = false,
                lastFetchedTime = 0L,
                itemCount = 0,
                lastError = null
            ),
            SourceEntity(
                id = "tg_lite",
                name = "Telegram Lite",
                url = "https://telegramlite.com/proxy-for-telegram",
                type = SourceType.TELEGRAM.name,
                isEnabled = true,
                isCustom = false,
                lastFetchedTime = 0L,
                itemCount = 0,
                lastError = null
            ),
            // V2Ray Sources (per user request)
            SourceEntity(
                id = "v2_barry_far",
                name = "Barry-Far V2Ray Collection",
                url = "https://raw.githubusercontent.com/barry-far/V2ray-config/main/All_Configs_base64_Sub.txt",
                type = SourceType.V2RAY.name,
                isEnabled = true,
                isCustom = false,
                lastFetchedTime = 0L,
                itemCount = 0,
                lastError = null
            ),
            SourceEntity(
                id = "v2_radikal",
                name = "0xRadikal Top 100",
                url = "https://raw.githubusercontent.com/0xRadikal/Free-v2ray-Configs/main/top100.txt",
                type = SourceType.V2RAY.name,
                isEnabled = true,
                isCustom = false,
                lastFetchedTime = 0L,
                itemCount = 0,
                lastError = null
            ),
            SourceEntity(
                id = "v2_roosterkid",
                name = "Roosterkid OpenProxyList",
                url = "https://raw.githubusercontent.com/roosterkid/openproxylist/main/V2RAY_RAW.txt",
                type = SourceType.V2RAY.name,
                isEnabled = true,
                isCustom = false,
                lastFetchedTime = 0L,
                itemCount = 0,
                lastError = null
            ),
            SourceEntity(
                id = "v2_morpheus_best",
                name = "MorpheusAdam Best",
                url = "https://raw.githubusercontent.com/morpheusadam/v2ray-config/main/subs/bundles/best.txt",
                type = SourceType.V2RAY.name,
                isEnabled = true,
                isCustom = false,
                lastFetchedTime = 0L,
                itemCount = 0,
                lastError = null
            ),
            SourceEntity(
                id = "v2_mahdibland",
                name = "MahdiBland Aggregator",
                url = "https://raw.githubusercontent.com/mahdibland/V2RayAggregator/master/sub/sub_merge.txt",
                type = SourceType.V2RAY.name,
                isEnabled = true,
                isCustom = false,
                lastFetchedTime = 0L,
                itemCount = 0,
                lastError = null
            )
        )
        // Reset default sources so the user's updated source list takes precedence
        sourceDao.clearDefaultSources()
        sourceDao.insertDefaultSources(defaultSources)
    }

    suspend fun getEnabledSources(type: SourceType): List<ConfigSource> {
        return sourceDao.getEnabledSources(type.name).map { it.toDomain() }
    }

    suspend fun setSourceEnabled(id: String, isEnabled: Boolean) {
        sourceDao.setSourceEnabled(id, isEnabled)
    }

    suspend fun updateFetchStatus(id: String, time: Long, count: Int, error: String?) {
        sourceDao.updateFetchStatus(id, time, count, error)
    }

    suspend fun addCustomSource(name: String, url: String, type: SourceType): Boolean {
        if (name.isBlank() || url.isBlank()) return false
        val normalizedUrl = normalizeSourceUrl(url.trim())
        val id = "custom_${System.currentTimeMillis()}"
        val entity = SourceEntity(
            id = id,
            name = name.trim(),
            url = normalizedUrl,
            type = type.name,
            isEnabled = true,
            isCustom = true,
            lastFetchedTime = 0L,
            itemCount = 0,
            lastError = null
        )
        sourceDao.insertOrUpdateSource(entity)
        return true
    }

    suspend fun deleteCustomSource(id: String) {
        sourceDao.deleteCustomSource(id)
    }

    companion object {
        fun normalizeSourceUrl(url: String): String {
            val trimmed = url.trim()
            if (trimmed == "https://github.com/roosterkid/openproxylist" || trimmed == "github.com/roosterkid/openproxylist") {
                return "https://raw.githubusercontent.com/roosterkid/openproxylist/main/V2RAY_RAW.txt"
            }
            return trimmed
        }
    }
}

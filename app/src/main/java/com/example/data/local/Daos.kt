package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ProxyDao {
    @Query("SELECT * FROM telegram_proxies ORDER BY isFavorite DESC, latencyMs ASC")
    fun getAllProxies(): Flow<List<ProxyEntity>>

    @Query("SELECT * FROM telegram_proxies WHERE id = :id LIMIT 1")
    suspend fun getProxyById(id: String): ProxyEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProxies(proxies: List<ProxyEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProxy(proxy: ProxyEntity)

    @Update
    suspend fun updateProxy(proxy: ProxyEntity)

    @Query("UPDATE telegram_proxies SET latencyMs = :latencyMs, status = :status, lastTestedTime = :testedTime WHERE id = :id")
    suspend fun updateLatency(id: String, latencyMs: Long?, status: String, testedTime: Long)

    @Query("UPDATE telegram_proxies SET isFavorite = :isFavorite WHERE id = :id")
    suspend fun updateFavorite(id: String, isFavorite: Boolean)

    @Query("DELETE FROM telegram_proxies WHERE status IN ('TIMEOUT', 'FAILED', 'INVALID')")
    suspend fun deleteUnavailable()

    @Query("DELETE FROM telegram_proxies WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM telegram_proxies")
    suspend fun clearAll()

    @Query("SELECT COUNT(*) FROM telegram_proxies")
    fun getCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM telegram_proxies WHERE status IN ('EXCELLENT', 'GOOD', 'SLOW')")
    fun getWorkingCount(): Flow<Int>
}

@Dao
interface V2RayDao {
    @Query("SELECT * FROM v2ray_configs ORDER BY isFavorite DESC, latencyMs ASC")
    fun getAllConfigs(): Flow<List<V2RayEntity>>

    @Query("SELECT * FROM v2ray_configs WHERE firstDiscoveredDate = :date ORDER BY latencyMs ASC")
    fun getConfigsDiscoveredOn(date: String): Flow<List<V2RayEntity>>

    @Query("SELECT * FROM v2ray_configs WHERE id = :id LIMIT 1")
    suspend fun getConfigById(id: String): V2RayEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertConfigs(configs: List<V2RayEntity>): List<Long>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateConfig(config: V2RayEntity)

    @Update
    suspend fun updateConfig(config: V2RayEntity)

    @Query("UPDATE v2ray_configs SET latencyMs = :latencyMs, status = :status, lastTestedTime = :testedTime WHERE id = :id")
    suspend fun updateLatency(id: String, latencyMs: Long?, status: String, testedTime: Long)

    @Query("UPDATE v2ray_configs SET name = :newName WHERE id = :id")
    suspend fun renameConfig(id: String, newName: String)

    @Query("UPDATE v2ray_configs SET isFavorite = :isFavorite WHERE id = :id")
    suspend fun updateFavorite(id: String, isFavorite: Boolean)

    @Query("UPDATE v2ray_configs SET isCopiedToday = :copied WHERE id = :id")
    suspend fun updateCopiedToday(id: String, copied: Boolean)

    @Query("UPDATE v2ray_configs SET isCopiedToday = 0")
    suspend fun resetCopiedToday()

    @Query("DELETE FROM v2ray_configs WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM v2ray_configs WHERE status IN ('TIMEOUT', 'FAILED', 'INVALID')")
    suspend fun deleteUnavailable()

    @Query("DELETE FROM v2ray_configs")
    suspend fun clearAll()

    @Query("SELECT COUNT(*) FROM v2ray_configs")
    fun getCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM v2ray_configs WHERE status IN ('EXCELLENT', 'GOOD', 'SLOW')")
    fun getWorkingCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM v2ray_configs WHERE firstDiscoveredDate = :date")
    fun getTodayNewCount(date: String): Flow<Int>
}

@Dao
interface SourceDao {
    @Query("SELECT * FROM config_sources ORDER BY isCustom ASC, name ASC")
    fun getAllSources(): Flow<List<SourceEntity>>

    @Query("SELECT * FROM config_sources WHERE type = :type AND isEnabled = 1")
    suspend fun getEnabledSources(type: String): List<SourceEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertDefaultSources(sources: List<SourceEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateSource(source: SourceEntity)

    @Query("UPDATE config_sources SET isEnabled = :isEnabled WHERE id = :id")
    suspend fun setSourceEnabled(id: String, isEnabled: Boolean)

    @Query("UPDATE config_sources SET lastFetchedTime = :time, itemCount = :count, lastError = :error WHERE id = :id")
    suspend fun updateFetchStatus(id: String, time: Long, count: Int, error: String?)

    @Query("DELETE FROM config_sources WHERE isCustom = 0")
    suspend fun clearDefaultSources()

    @Query("DELETE FROM config_sources WHERE id = :id AND isCustom = 1")
    suspend fun deleteCustomSource(id: String)
}

package com.example.data.repository

import com.example.data.local.V2RayDao
import com.example.data.local.V2RayEntity
import com.example.data.model.SourceType
import com.example.data.model.TestStatus
import com.example.data.model.V2RayConfigItem
import com.example.data.remote.LatencyTester
import com.example.data.remote.NetworkClient
import com.example.data.remote.V2RayParser
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class V2RayRepository(
    private val v2RayDao: V2RayDao,
    private val sourceRepository: SourceRepository
) {

    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    val allConfigs: Flow<List<V2RayConfigItem>> = v2RayDao.getAllConfigs().map { list ->
        list.map { it.toDomain() }
    }

    val totalCount: Flow<Int> = v2RayDao.getCount()
    val workingCount: Flow<Int> = v2RayDao.getWorkingCount()

    fun getTodayConfigs(): Flow<List<V2RayConfigItem>> {
        val todayStr = dateFormat.format(Date())
        return v2RayDao.getConfigsDiscoveredOn(todayStr).map { list ->
            list.map { it.toDomain() }
        }
    }

    fun getTodayNewCount(): Flow<Int> {
        val todayStr = dateFormat.format(Date())
        return v2RayDao.getTodayNewCount(todayStr)
    }

    suspend fun refreshConfigsFromSources(): Result<Int> {
        val sources = sourceRepository.getEnabledSources(SourceType.V2RAY)
        if (sources.isEmpty()) {
            return Result.success(0)
        }

        var totalInserted = 0
        var errorsCount = 0

        for (source in sources) {
            val result = NetworkClient.fetchUrlContent(source.url)
            if (result.isSuccess) {
                val content = result.getOrNull() ?: ""
                val parsed = V2RayParser.parseConfigs(content, source.name)
                if (parsed.isNotEmpty()) {
                    val entities = parsed.map { V2RayEntity.fromDomain(it) }
                    // Insert with IGNORE conflict strategy to avoid overwriting existing configs' discovery timestamp
                    val rowIds = v2RayDao.insertConfigs(entities)
                    val newCount = rowIds.count { it != -1L }
                    totalInserted += newCount
                }
                sourceRepository.updateFetchStatus(source.id, System.currentTimeMillis(), parsed.size, null)
            } else {
                errorsCount++
                val err = result.exceptionOrNull()?.message ?: "Fetch failed"
                sourceRepository.updateFetchStatus(source.id, System.currentTimeMillis(), 0, err)
            }
        }

        return if (errorsCount == sources.size && sources.isNotEmpty()) {
            Result.failure(Exception("All V2Ray sources were unreachable"))
        } else {
            Result.success(totalInserted)
        }
    }

    suspend fun testConfig(config: V2RayConfigItem, timeoutMs: Int = 3500): V2RayConfigItem {
        v2RayDao.updateLatency(config.id, null, TestStatus.TESTING.name, System.currentTimeMillis())
        val result = LatencyTester.testV2RayConfig(config.server, config.port, timeoutMs, config.protocol)
        v2RayDao.updateLatency(config.id, result.latencyMs, result.status.name, System.currentTimeMillis())
        return config.copy(
            latencyMs = result.latencyMs,
            status = result.status,
            lastTestedTime = System.currentTimeMillis()
        )
    }

    suspend fun testAllConfigs(
        configs: List<V2RayConfigItem>,
        concurrencyLimit: Int = 5,
        timeoutMs: Int = 3500,
        onProgress: (tested: Int, total: Int) -> Unit = { _, _ -> }
    ) = coroutineScope {
        val semaphore = Semaphore(concurrencyLimit.coerceIn(1, 10))
        var testedCount = 0
        val total = configs.size

        val jobs = configs.map { config ->
            async {
                try {
                    semaphore.withPermit {
                        testConfig(config, timeoutMs)
                        testedCount++
                        onProgress(testedCount, total)
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (_: Exception) {
                    testedCount++
                    onProgress(testedCount, total)
                }
            }
        }
        jobs.awaitAll()
    }

    suspend fun renameConfig(id: String, newName: String) {
        if (newName.isNotBlank()) {
            v2RayDao.renameConfig(id, newName.trim())
        }
    }

    suspend fun toggleFavorite(id: String, isFavorite: Boolean) {
        v2RayDao.updateFavorite(id, isFavorite)
    }

    suspend fun markCopiedToday(ids: List<String>) {
        for (id in ids) {
            v2RayDao.updateCopiedToday(id, true)
        }
    }

    suspend fun resetCopiedToday() {
        v2RayDao.resetCopiedToday()
    }

    suspend fun deleteById(id: String) {
        v2RayDao.deleteById(id)
    }

    suspend fun deleteUnavailable() {
        v2RayDao.deleteUnavailable()
    }

    suspend fun clearAll() {
        v2RayDao.clearAll()
    }
}

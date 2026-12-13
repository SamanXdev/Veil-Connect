package com.example.data.repository

import com.example.data.local.ProxyDao
import com.example.data.local.ProxyEntity
import com.example.data.model.ProxyItem
import com.example.data.model.SourceType
import com.example.data.model.TestStatus
import com.example.data.remote.LatencyTester
import com.example.data.remote.NetworkClient
import com.example.data.remote.ProxyParser
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit

class ProxyRepository(
    private val proxyDao: ProxyDao,
    private val sourceRepository: SourceRepository
) {

    val allProxies: Flow<List<ProxyItem>> = proxyDao.getAllProxies().map { list ->
        list.map { it.toDomain() }
    }

    val totalCount: Flow<Int> = proxyDao.getCount()
    val workingCount: Flow<Int> = proxyDao.getWorkingCount()

    suspend fun refreshProxiesFromSources(): Result<Int> {
        val sources = sourceRepository.getEnabledSources(SourceType.TELEGRAM)
        if (sources.isEmpty()) {
            return Result.success(0)
        }

        var totalFetched = 0
        var errorsCount = 0

        for (source in sources) {
            val result = NetworkClient.fetchUrlContent(source.url)
            if (result.isSuccess) {
                val content = result.getOrNull() ?: ""
                val parsed = ProxyParser.parseProxyList(content, source.name)
                if (parsed.isNotEmpty()) {
                    val entities = parsed.map { ProxyEntity.fromDomain(it) }
                    proxyDao.insertProxies(entities)
                    totalFetched += parsed.size
                }
                sourceRepository.updateFetchStatus(source.id, System.currentTimeMillis(), parsed.size, null)
            } else {
                errorsCount++
                val err = result.exceptionOrNull()?.message ?: "Fetch failed"
                sourceRepository.updateFetchStatus(source.id, System.currentTimeMillis(), 0, err)
            }
        }

        return if (errorsCount == sources.size && sources.isNotEmpty()) {
            Result.failure(Exception("All Telegram proxy sources were unreachable"))
        } else {
            Result.success(totalFetched)
        }
    }

    suspend fun testProxy(proxy: ProxyItem, timeoutMs: Int = 3000): ProxyItem {
        proxyDao.updateLatency(proxy.id, null, TestStatus.TESTING.name, System.currentTimeMillis())
        val result = LatencyTester.testTelegramProxy(proxy.server, proxy.port, timeoutMs)
        proxyDao.updateLatency(proxy.id, result.latencyMs, result.status.name, System.currentTimeMillis())
        return proxy.copy(
            latencyMs = result.latencyMs,
            status = result.status,
            lastTestedTime = System.currentTimeMillis()
        )
    }

    suspend fun testAllProxies(
        proxies: List<ProxyItem>,
        concurrencyLimit: Int = 5,
        timeoutMs: Int = 3000,
        onProgress: (tested: Int, total: Int) -> Unit = { _, _ -> }
    ) = coroutineScope {
        val semaphore = Semaphore(concurrencyLimit.coerceIn(1, 10))
        var testedCount = 0
        val total = proxies.size

        val jobs = proxies.map { proxy ->
            async {
                try {
                    semaphore.withPermit {
                        testProxy(proxy, timeoutMs)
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

    suspend fun toggleFavorite(id: String, isFavorite: Boolean) {
        proxyDao.updateFavorite(id, isFavorite)
    }

    suspend fun deleteUnavailable() {
        proxyDao.deleteUnavailable()
    }

    suspend fun deleteById(id: String) {
        proxyDao.deleteById(id)
    }

    suspend fun clearAll() {
        proxyDao.clearAll()
    }
}

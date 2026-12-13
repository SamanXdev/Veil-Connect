package com.example.data.remote

import com.example.data.model.TestStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.Socket
import java.net.SocketTimeoutException

data class LatencyTestResult(
    val latencyMs: Long?,
    val status: TestStatus,
    val detailMessage: String = ""
)

object LatencyTester {

    suspend fun testSocketLatency(
        host: String,
        port: Int,
        timeoutMs: Int = 3000
    ): LatencyTestResult = withContext(Dispatchers.IO) {
        val cleanHost = host.trim()
            .removePrefix("[")
            .removeSuffix("]")
            .trim()

        if (cleanHost.isBlank() || port !in 1..65535) {
            return@withContext LatencyTestResult(
                latencyMs = null,
                status = TestStatus.INVALID,
                detailMessage = "Invalid host or port"
            )
        }

        var socket: Socket? = null
        try {
            val startNano = System.nanoTime()

            // Resolve host and establish TCP 3-way handshake
            val address = InetAddress.getByName(cleanHost)
            val socketAddress = InetSocketAddress(address, port)

            socket = Socket()
            socket.tcpNoDelay = true
            socket.soTimeout = timeoutMs
            socket.connect(socketAddress, timeoutMs)

            val elapsedMs = ((System.nanoTime() - startNano) / 1_000_000).coerceAtLeast(1L)

            val status = when {
                elapsedMs < 180 -> TestStatus.EXCELLENT
                elapsedMs in 180..380 -> TestStatus.GOOD
                else -> TestStatus.SLOW
            }

            LatencyTestResult(
                latencyMs = elapsedMs,
                status = status,
                detailMessage = "$elapsedMs ms"
            )
        } catch (e: SocketTimeoutException) {
            LatencyTestResult(
                latencyMs = null,
                status = TestStatus.TIMEOUT,
                detailMessage = "Timeout (${timeoutMs}ms)"
            )
        } catch (e: IOException) {
            LatencyTestResult(
                latencyMs = null,
                status = TestStatus.FAILED,
                detailMessage = e.message ?: "Connection failed"
            )
        } catch (e: Exception) {
            LatencyTestResult(
                latencyMs = null,
                status = TestStatus.FAILED,
                detailMessage = e.message ?: "Failed"
            )
        } finally {
            try {
                socket?.close()
            } catch (_: Exception) { }
        }
    }

    suspend fun testTelegramProxy(
        server: String,
        port: Int,
        timeoutMs: Int = 3000
    ): LatencyTestResult {
        return testSocketLatency(server, port, timeoutMs)
    }

    suspend fun testV2RayConfig(
        server: String,
        port: Int,
        timeoutMs: Int = 3500,
        protocol: String = ""
    ): LatencyTestResult {
        return testSocketLatency(server, port, timeoutMs)
    }
}

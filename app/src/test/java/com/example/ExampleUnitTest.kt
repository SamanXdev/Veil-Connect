package com.example

import com.example.data.remote.ProxyParser
import com.example.data.remote.V2RayParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleUnitTest {

    @Test
    fun testProxyParser_mtprotoLinks() {
        val raw = """
            tg://proxy?server=195.201.12.34&port=443&secret=ee112233445566778899aabbccddeeff117777772e676f6f676c652e636f6d
            https://t.me/proxy?server=85.10.20.30&port=8443&secret=dd00112233445566778899aabbccddeeff
            # comment line
            tg://socks?server=127.0.0.1&port=1080&user=test&pass=pass123
        """.trimIndent()

        val list = ProxyParser.parseProxyList(raw, "Test Source")
        assertEquals(3, list.size)

        val first = list[0]
        assertEquals("195.201.12.34", first.server)
        assertEquals(443, first.port)
        assertEquals("MTProto", first.type)

        val second = list[1]
        assertEquals("85.10.20.30", second.server)
        assertEquals(8443, second.port)

        val third = list[2]
        assertEquals("127.0.0.1", third.server)
        assertEquals(1080, third.port)
        assertEquals("SOCKS5", third.type)
    }

    @Test
    fun testV2RayParser_deduplicationAndFingerprint() {
        val link1 = "vless://96b1b49c-48be-40cb-9861-5c317f2bc292@104.21.65.11:443?encryption=none&security=tls#Server1"
        val link2 = "vless://96b1b49c-48be-40cb-9861-5c317f2bc292@104.21.65.11:443?encryption=none&security=tls#DifferentRemarkName"
        val link3 = "trojan://password123@example.com:443#TrojanNode"

        val parsed1 = V2RayParser.parseConfigs(link1, "Source A")
        val parsed2 = V2RayParser.parseConfigs(link2, "Source B")
        val parsed3 = V2RayParser.parseConfigs(link3, "Source C")

        assertEquals(1, parsed1.size)
        assertEquals(1, parsed2.size)
        assertEquals(1, parsed3.size)

        // Same server, port, protocol, and key must have identical fingerprint ID
        assertEquals(parsed1[0].id, parsed2[0].id)
        // Different protocol must have different ID
        assertTrue(parsed1[0].id != parsed3[0].id)
    }

    @Test
    fun testV2RayParser_vmessJson() {
        val vmessJson = """
            {"v":"2","ps":"My VMess","add":"vpn.example.com","port":443,"id":"a3b8d147-1601-4435-bb6a-ef9c7161b9b9","aid":0,"scy":"auto","net":"ws","type":"none","host":"","path":"/","tls":"tls"}
        """.trimIndent()
        val b64 = java.util.Base64.getEncoder().encodeToString(vmessJson.toByteArray())
        val vmessLink = "vmess://$b64"

        val configs = V2RayParser.parseConfigs(vmessLink, "Source VMess")
        assertEquals(1, configs.size)
        val config = configs[0]
        assertEquals("VMess", config.protocol)
        assertEquals("vpn.example.com", config.server)
        assertEquals(443, config.port)
        assertEquals("My VMess", config.name)
    }

    @Test
    fun testSettings_onboardingAndLanguage() {
        val settings = com.example.data.local.AppSettings()
        // Fresh install should not have chosen language yet
        assertEquals(false, settings.hasChosenLanguage)
        assertEquals(false, settings.isOnboardingCompleted)
        assertEquals(com.example.data.local.AppLanguage.ENGLISH, settings.language)

        val updated = settings.copy(
            hasChosenLanguage = true,
            language = com.example.data.local.AppLanguage.PERSIAN,
            isOnboardingCompleted = true
        )
        assertTrue(updated.hasChosenLanguage)
        assertTrue(updated.isOnboardingCompleted)
        assertEquals(com.example.data.local.AppLanguage.PERSIAN, updated.language)
    }

    @Test
    fun testTourStepStrings_introducesBothSections() {
        val engTitle = com.example.ui.theme.AppStrings.tourStep2Title(com.example.data.local.AppLanguage.ENGLISH)
        val engDesc = com.example.ui.theme.AppStrings.tourStep2Desc(com.example.data.local.AppLanguage.ENGLISH)
        assertTrue(engTitle.contains("Telegram") && engTitle.contains("V2Ray"))
        assertTrue(engDesc.contains("Telegram Proxies") && engDesc.contains("V2Ray Configurations"))

        val faTitle = com.example.ui.theme.AppStrings.tourStep2Title(com.example.data.local.AppLanguage.PERSIAN)
        val faDesc = com.example.ui.theme.AppStrings.tourStep2Desc(com.example.data.local.AppLanguage.PERSIAN)
        assertTrue(faTitle.contains("تلگرام") && faTitle.contains("V2Ray"))
        assertTrue(faDesc.contains("پروکسی‌های تلگرام") && faDesc.contains("کانفیگ‌های V2Ray"))

        // Step 3 must refer only to Telegram proxy sources
        val step3EngDesc = com.example.ui.theme.AppStrings.tourStep3Desc(com.example.data.local.AppLanguage.ENGLISH)
        assertTrue(step3EngDesc.contains("Telegram proxy"))

        // Step 4 must refer only to V2Ray configuration sources
        val step4EngDesc = com.example.ui.theme.AppStrings.tourStep4Desc(com.example.data.local.AppLanguage.ENGLISH)
        assertTrue(step4EngDesc.contains("V2Ray configuration"))
    }

    @Test
    fun testDailyConfigSelection_onlyWorkingWithValidLatency() {
        val mockItems = listOf(
            com.example.data.model.V2RayConfigItem(
                id = "1", name = "Fast", rawUrl = "vless://1", protocol = "vless",
                server = "1.1.1.1", port = 443, status = com.example.data.model.TestStatus.EXCELLENT,
                latencyMs = 85L, sourceName = "Source 1"
            ),
            com.example.data.model.V2RayConfigItem(
                id = "2", name = "Good", rawUrl = "vless://2", protocol = "vless",
                server = "2.2.2.2", port = 443, status = com.example.data.model.TestStatus.GOOD,
                latencyMs = 210L, sourceName = "Source 1"
            ),
            com.example.data.model.V2RayConfigItem(
                id = "3", name = "Failed", rawUrl = "vless://3", protocol = "vless",
                server = "3.3.3.3", port = 443, status = com.example.data.model.TestStatus.FAILED,
                latencyMs = null, sourceName = "Source 1"
            ),
            com.example.data.model.V2RayConfigItem(
                id = "4", name = "Untested", rawUrl = "vless://4", protocol = "vless",
                server = "4.4.4.4", port = 443, status = com.example.data.model.TestStatus.NOT_TESTED,
                latencyMs = null, sourceName = "Source 1"
            ),
            com.example.data.model.V2RayConfigItem(
                id = "5", name = "Timeout", rawUrl = "vless://5", protocol = "vless",
                server = "5.5.5.5", port = 443, status = com.example.data.model.TestStatus.TIMEOUT,
                latencyMs = null, sourceName = "Source 1"
            ),
            com.example.data.model.V2RayConfigItem(
                id = "6", name = "Invalid Latency", rawUrl = "vless://6", protocol = "vless",
                server = "6.6.6.6", port = 443, status = com.example.data.model.TestStatus.EXCELLENT,
                latencyMs = -1L, sourceName = "Source 1"
            )
        )

        // Filter strict working with positive latency
        val eligible = mockItems.filter { config ->
            config.status in listOf(
                com.example.data.model.TestStatus.EXCELLENT,
                com.example.data.model.TestStatus.GOOD,
                com.example.data.model.TestStatus.SLOW
            ) && config.latencyMs != null && config.latencyMs > 0L
        }.sortedWith(
            compareBy<com.example.data.model.V2RayConfigItem> { it.isCopiedToday }
                .thenBy { it.latencyMs ?: Long.MAX_VALUE }
        )

        // Only items 1 and 2 should be eligible
        assertEquals(2, eligible.size)
        assertEquals("1", eligible[0].id)
        assertEquals("2", eligible[1].id)

        // Requesting 10 should return only the 2 eligible items (never fill with untested/failed)
        val batch = eligible.take(10)
        assertEquals(2, batch.size)
        assertTrue(batch.none { it.status == com.example.data.model.TestStatus.NOT_TESTED })
        assertTrue(batch.none { it.status == com.example.data.model.TestStatus.FAILED })
    }

    @Test
    fun testCustomTestSelection_prioritizesUntested() {
        val items = listOf(
            com.example.data.model.ProxyItem(
                id = "p1", server = "1.1.1.1", port = 443, secret = "", type = "MTProto",
                rawLink = "tg://1", status = com.example.data.model.TestStatus.EXCELLENT,
                lastTestedTime = 1000L, sourceName = "S1"
            ),
            com.example.data.model.ProxyItem(
                id = "p2", server = "2.2.2.2", port = 443, secret = "", type = "MTProto",
                rawLink = "tg://2", status = com.example.data.model.TestStatus.NOT_TESTED,
                lastTestedTime = 0L, sourceName = "S1"
            ),
            com.example.data.model.ProxyItem(
                id = "p3", server = "3.3.3.3", port = 443, secret = "", type = "MTProto",
                rawLink = "tg://3", status = com.example.data.model.TestStatus.NOT_TESTED,
                lastTestedTime = 0L, sourceName = "S1"
            )
        )

        // Sort: untested first (status == NOT_TESTED), then oldest tested
        val selected = items.sortedWith(
            compareBy<com.example.data.model.ProxyItem> { it.status != com.example.data.model.TestStatus.NOT_TESTED }
                .thenBy { it.lastTestedTime }
        ).take(2)

        assertEquals(2, selected.size)
        assertEquals("p2", selected[0].id)
        assertEquals("p3", selected[1].id)
    }
}

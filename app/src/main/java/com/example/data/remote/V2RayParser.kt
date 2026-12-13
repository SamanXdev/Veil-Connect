package com.example.data.remote

import com.example.data.model.TestStatus
import com.example.data.model.V2RayConfigItem
import org.json.JSONObject
import java.net.URLDecoder
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object V2RayParser {

    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    fun parseConfigs(rawContent: String, sourceName: String, maxItems: Int = 300): List<V2RayConfigItem> {
        val configs = mutableListOf<V2RayConfigItem>()
        val seenFingerprints = mutableSetOf<String>()
        val todayStr = dateFormat.format(Date())

        var text = rawContent.trim()
            .replace("&amp;", "&")
            .replace("&#38;", "&")

        // Check if entire content is Base64 subscription
        if (isBase64(text) && !text.contains("://")) {
            val decoded = decodeBase64Safe(text)
            if (decoded.contains("://")) {
                text = decoded.replace("&amp;", "&")
            }
        }

        val lines = text.lines()
        for (line in lines) {
            val trimmed = line.trim()
            if (trimmed.isEmpty() || trimmed.startsWith("#") || trimmed.startsWith("//")) continue

            val config = parseSingleLink(trimmed, sourceName, todayStr)
            if (config != null) {
                if (seenFingerprints.add(config.id)) {
                    configs.add(config)
                    if (configs.size >= maxItems) break
                }
            }
        }
        return configs
    }

    private fun parseSingleLink(raw: String, sourceName: String, todayStr: String): V2RayConfigItem? {
        try {
            when {
                raw.startsWith("vless://", ignoreCase = true) -> return parseVless(raw, sourceName, todayStr)
                raw.startsWith("vmess://", ignoreCase = true) -> return parseVmess(raw, sourceName, todayStr)
                raw.startsWith("trojan://", ignoreCase = true) -> return parseTrojan(raw, sourceName, todayStr)
                raw.startsWith("ss://", ignoreCase = true) -> return parseShadowsocks(raw, sourceName, todayStr)
            }
        } catch (_: Exception) {
            return null
        }
        return null
    }

    private fun parseVless(raw: String, sourceName: String, todayStr: String): V2RayConfigItem? {
        val withoutScheme = raw.substring(8)
        val hashIdx = withoutScheme.indexOf('#')
        val remark = if (hashIdx != -1) {
            decodeUrlComponent(withoutScheme.substring(hashIdx + 1))
        } else {
            "VLESS Node"
        }
        val mainPart = if (hashIdx != -1) withoutScheme.substring(0, hashIdx) else withoutScheme
        val atIdx = mainPart.indexOf('@')
        if (atIdx == -1) return null

        val uuid = mainPart.substring(0, atIdx)
        val hostAndRest = mainPart.substring(atIdx + 1)
        val qIdx = hostAndRest.indexOf('?')
        val hostPortPart = if (qIdx != -1) hostAndRest.substring(0, qIdx) else hostAndRest

        val host: String
        val port: Int
        if (hostPortPart.startsWith("[")) {
            val endBracket = hostPortPart.indexOf(']')
            host = hostPortPart.substring(1, endBracket)
            port = hostPortPart.substring(endBracket + 2).toIntOrNull() ?: 443
        } else {
            val colonIdx = hostPortPart.lastIndexOf(':')
            if (colonIdx == -1) return null
            host = hostPortPart.substring(0, colonIdx)
            port = hostPortPart.substring(colonIdx + 1).toIntOrNull() ?: 443
        }

        if (host.isBlank() || port !in 1..65535) return null
        val cleanHost = host.trim()
        val fingerprint = computeFingerprint("vless", cleanHost, port, uuid)

        return V2RayConfigItem(
            id = fingerprint,
            rawUrl = raw,
            name = remark.ifBlank { "VLESS-$cleanHost" },
            protocol = "VLESS",
            server = cleanHost,
            port = port,
            sourceName = sourceName,
            firstDiscoveredDate = todayStr,
            status = TestStatus.NOT_TESTED
        )
    }

    private fun parseVmess(raw: String, sourceName: String, todayStr: String): V2RayConfigItem? {
        val b64 = raw.substring(8).trim()
        val jsonStr = decodeBase64Safe(b64)
        if (!jsonStr.startsWith("{")) return null

        val json = JSONObject(jsonStr)
        val server = json.optString("add").ifBlank { json.optString("host") }
        val port = json.optInt("port", 443)
        val id = json.optString("id")
        val remark = json.optString("ps", "VMess Node")

        if (server.isBlank() || port !in 1..65535) return null
        val cleanServer = server.trim()
        val fingerprint = computeFingerprint("vmess", cleanServer, port, id)

        return V2RayConfigItem(
            id = fingerprint,
            rawUrl = raw,
            name = remark.ifBlank { "VMess-$cleanServer" },
            protocol = "VMess",
            server = cleanServer,
            port = port,
            sourceName = sourceName,
            firstDiscoveredDate = todayStr,
            status = TestStatus.NOT_TESTED
        )
    }

    private fun parseTrojan(raw: String, sourceName: String, todayStr: String): V2RayConfigItem? {
        val withoutScheme = raw.substring(9)
        val hashIdx = withoutScheme.indexOf('#')
        val remark = if (hashIdx != -1) {
            decodeUrlComponent(withoutScheme.substring(hashIdx + 1))
        } else {
            "Trojan Node"
        }
        val mainPart = if (hashIdx != -1) withoutScheme.substring(0, hashIdx) else withoutScheme
        val atIdx = mainPart.indexOf('@')
        if (atIdx == -1) return null

        val password = mainPart.substring(0, atIdx)
        val hostAndRest = mainPart.substring(atIdx + 1)
        val qIdx = hostAndRest.indexOf('?')
        val hostPortPart = if (qIdx != -1) hostAndRest.substring(0, qIdx) else hostAndRest

        val colonIdx = hostPortPart.lastIndexOf(':')
        if (colonIdx == -1) return null
        val host = hostPortPart.substring(0, colonIdx)
        val port = hostPortPart.substring(colonIdx + 1).toIntOrNull() ?: 443

        if (host.isBlank() || port !in 1..65535) return null
        val cleanHost = host.trim()
        val fingerprint = computeFingerprint("trojan", cleanHost, port, password)

        return V2RayConfigItem(
            id = fingerprint,
            rawUrl = raw,
            name = remark.ifBlank { "Trojan-$cleanHost" },
            protocol = "Trojan",
            server = cleanHost,
            port = port,
            sourceName = sourceName,
            firstDiscoveredDate = todayStr,
            status = TestStatus.NOT_TESTED
        )
    }

    private fun parseShadowsocks(raw: String, sourceName: String, todayStr: String): V2RayConfigItem? {
        val withoutScheme = raw.substring(5)
        val hashIdx = withoutScheme.indexOf('#')
        val remark = if (hashIdx != -1) {
            decodeUrlComponent(withoutScheme.substring(hashIdx + 1))
        } else {
            "Shadowsocks Node"
        }
        val mainPart = if (hashIdx != -1) withoutScheme.substring(0, hashIdx) else withoutScheme

        var server = ""
        var port = 8388
        var secret = ""

        if (mainPart.contains("@")) {
            val atIdx = mainPart.indexOf('@')
            secret = mainPart.substring(0, atIdx)
            val hostPort = mainPart.substring(atIdx + 1).substringBefore("?")
            val colon = hostPort.lastIndexOf(':')
            if (colon != -1) {
                server = hostPort.substring(0, colon)
                port = hostPort.substring(colon + 1).toIntOrNull() ?: 8388
            }
        } else {
            val decoded = decodeBase64Safe(mainPart)
            if (decoded.contains("@") && decoded.contains(":")) {
                val atIdx = decoded.indexOf('@')
                secret = decoded.substring(0, atIdx)
                val hostPort = decoded.substring(atIdx + 1)
                val colon = hostPort.lastIndexOf(':')
                if (colon != -1) {
                    server = hostPort.substring(0, colon)
                    port = hostPort.substring(colon + 1).toIntOrNull() ?: 8388
                }
            }
        }

        if (server.isBlank() || port !in 1..65535) return null
        val cleanServer = server.trim()
        val fingerprint = computeFingerprint("ss", cleanServer, port, secret)

        return V2RayConfigItem(
            id = fingerprint,
            rawUrl = raw,
            name = remark.ifBlank { "SS-$cleanServer" },
            protocol = "Shadowsocks",
            server = cleanServer,
            port = port,
            sourceName = sourceName,
            firstDiscoveredDate = todayStr,
            status = TestStatus.NOT_TESTED
        )
    }

    private fun computeFingerprint(protocol: String, server: String, port: Int, key: String): String {
        val normalized = "${protocol.lowercase()}:${server.lowercase().trim()}:$port:${key.trim()}"
        val bytes = MessageDigest.getInstance("SHA-256").digest(normalized.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }.take(20)
    }

    fun decodeBase64Safe(input: String): String {
        return try {
            val cleaned = input.replace("\n", "").replace("\r", "").replace(" ", "").trim()
            try {
                val decoder = java.util.Base64.getUrlDecoder()
                String(decoder.decode(cleaned), Charsets.UTF_8)
            } catch (_: Throwable) {
                try {
                    val decoder = java.util.Base64.getDecoder()
                    String(decoder.decode(cleaned), Charsets.UTF_8)
                } catch (_: Throwable) {
                    val decodedBytes = android.util.Base64.decode(cleaned, android.util.Base64.DEFAULT or android.util.Base64.NO_WRAP or android.util.Base64.URL_SAFE)
                    String(decodedBytes, Charsets.UTF_8)
                }
            }
        } catch (_: Exception) {
            ""
        }
    }

    private fun isBase64(input: String): Boolean {
        if (input.length < 8) return false
        val sample = input.take(120).trim()
        return sample.matches(Regex("^[A-Za-z0-9+/=_-]+$"))
    }

    private fun decodeUrlComponent(str: String): String {
        return try {
            URLDecoder.decode(str, "UTF-8")
        } catch (_: Exception) {
            str
        }
    }
}

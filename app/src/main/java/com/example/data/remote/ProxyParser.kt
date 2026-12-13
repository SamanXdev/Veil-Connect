package com.example.data.remote

import com.example.data.model.ProxyItem
import com.example.data.model.TestStatus
import java.net.URLDecoder
import java.security.MessageDigest
import java.util.regex.Pattern

object ProxyParser {

    private val proxyPattern = Pattern.compile(
        """(?:tg://proxy\?[^\s"'<>]+|https?://t\.me/proxy\?[^\s"'<>]+|tg://socks\?[^\s"'<>]+)""",
        Pattern.CASE_INSENSITIVE
    )

    fun parseProxyList(rawContent: String, sourceName: String): List<ProxyItem> {
        val proxies = mutableListOf<ProxyItem>()
        val seenKeys = mutableSetOf<String>()

        // 1. Unescape HTML entities
        val cleanContent = rawContent
            .replace("&amp;", "&")
            .replace("&#38;", "&")
            .replace("&quot;", "\"")

        // 2. Search for link patterns in entire content (supports HTML pages like vanced.to)
        val matcher = proxyPattern.matcher(cleanContent)
        while (matcher.find()) {
            val link = matcher.group()
            val proxy = parseSingleLine(link, sourceName)
            if (proxy != null) {
                val key = "${proxy.server.lowercase()}:${proxy.port}:${proxy.secret}"
                if (seenKeys.add(key)) {
                    proxies.add(proxy)
                }
            }
        }

        // 3. If line-by-line formatted (e.g. server:port:secret or direct links)
        if (proxies.isEmpty()) {
            val lines = cleanContent.lines()
            for (line in lines) {
                val trimmed = line.trim()
                if (trimmed.isEmpty() || trimmed.startsWith("#") || trimmed.startsWith("//")) continue

                val proxy = parseSingleLine(trimmed, sourceName)
                if (proxy != null) {
                    val key = "${proxy.server.lowercase()}:${proxy.port}:${proxy.secret}"
                    if (seenKeys.add(key)) {
                        proxies.add(proxy)
                    }
                }
            }
        }
        return proxies
    }

    private fun parseSingleLine(line: String, sourceName: String): ProxyItem? {
        try {
            // Case 1: tg://proxy?... or https://t.me/proxy?...
            if (line.contains("proxy?")) {
                val params = extractQueryParams(line)
                val server = params["server"] ?: params["host"]
                val portStr = params["port"]
                val secret = params["secret"]

                if (!server.isNullOrBlank() && !portStr.isNullOrBlank() && !secret.isNullOrBlank()) {
                    val port = portStr.toIntOrNull() ?: return null
                    if (port in 1..65535) {
                        val canonicalLink = "tg://proxy?server=$server&port=$port&secret=$secret"
                        val id = generateHash("mtproto:$server:$port:$secret")
                        return ProxyItem(
                            id = id,
                            server = server.trim(),
                            port = port,
                            secret = secret.trim(),
                            type = "MTProto",
                            sourceName = sourceName,
                            rawLink = canonicalLink,
                            status = TestStatus.NOT_TESTED
                        )
                    }
                }
            }

            // Case 2: tg://socks?... or https://t.me/socks?...
            if (line.contains("socks?")) {
                val params = extractQueryParams(line)
                val server = params["server"] ?: params["host"]
                val portStr = params["port"]
                val user = params["user"] ?: ""
                val pass = params["pass"] ?: ""

                if (!server.isNullOrBlank() && !portStr.isNullOrBlank()) {
                    val port = portStr.toIntOrNull() ?: return null
                    if (port in 1..65535) {
                        val canonicalLink = if (user.isNotEmpty()) {
                            "tg://socks?server=$server&port=$port&user=$user&pass=$pass"
                        } else {
                            "tg://socks?server=$server&port=$port"
                        }
                        val id = generateHash("socks5:$server:$port:$user:$pass")
                        return ProxyItem(
                            id = id,
                            server = server.trim(),
                            port = port,
                            secret = if (user.isNotEmpty()) "$user:$pass" else "none",
                            type = "SOCKS5",
                            sourceName = sourceName,
                            rawLink = canonicalLink,
                            status = TestStatus.NOT_TESTED
                        )
                    }
                }
            }

            // Case 3: server:port:secret
            if (line.contains(":") && !line.contains("/")) {
                val parts = line.split(":")
                if (parts.size >= 3) {
                    val server = parts[0].trim()
                    val port = parts[1].trim().toIntOrNull() ?: return null
                    val secret = parts[2].trim()
                    if (server.isNotEmpty() && port in 1..65535 && secret.isNotEmpty()) {
                        val canonicalLink = "tg://proxy?server=$server&port=$port&secret=$secret"
                        val id = generateHash("mtproto:$server:$port:$secret")
                        return ProxyItem(
                            id = id,
                            server = server,
                            port = port,
                            secret = secret,
                            type = "MTProto",
                            sourceName = sourceName,
                            rawLink = canonicalLink,
                            status = TestStatus.NOT_TESTED
                        )
                    }
                }
            }
        } catch (_: Exception) {
            return null
        }
        return null
    }

    private fun extractQueryParams(url: String): Map<String, String> {
        val map = mutableMapOf<String, String>()
        val qIdx = url.indexOf('?')
        if (qIdx == -1 || qIdx == url.length - 1) return map
        val queryString = url.substring(qIdx + 1).substringBefore('#')
        for (pair in queryString.split('&')) {
            val parts = pair.split('=', limit = 2)
            if (parts.size == 2) {
                val key = parts[0].trim()
                val value = try { URLDecoder.decode(parts[1].trim(), "UTF-8") } catch (_: Exception) { parts[1].trim() }
                map[key] = value
            }
        }
        return map
    }

    private fun generateHash(input: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(input.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }.take(16)
    }
}

package com.lamuier.agenT.util

import android.content.res.Resources
import com.lamuier.agenT.R
import java.util.Base64

object TokenUtils {
    private val expPattern = Regex("\"exp\"\\s*:\\s*(\\d+)")
    private val subPattern = Regex("\"sub\"\\s*:\\s*\"([^\"]+)\"")
    private val accessTokenPattern = Regex("[A-Za-z0-9._~=-]+")
    private const val SEALED_STORAGE_PREFIX = "cursor-safe-storage:"
    private val userIdPattern = Regex("[A-Za-z0-9._@-]{1,256}")

    fun requireValidAccessToken(token: String, resources: Resources? = null): String {
        val value = token.trim()
        if (value.startsWith(SEALED_STORAGE_PREFIX)) {
            throw IllegalArgumentException(
                resources?.getString(R.string.error_token_sealed)
                    ?: "这是 Grok Build 加密后的本地存储，不是 Access Token",
            )
        }
        require(value.length in 32..8192) {
            resources?.getString(R.string.error_token_length) ?: "Access Token 长度不正确"
        }
        require(accessTokenPattern.matches(value)) {
            resources?.getString(R.string.error_token_unsafe) ?: "Access Token 包含不安全字符"
        }
        return value
    }

    fun isExpired(
        token: String,
        nowEpochSeconds: Long = System.currentTimeMillis() / 1_000L,
        skewSeconds: Long = 60L,
    ): Boolean {
        val exp = expPattern.find(jwtPayload(token))?.groupValues?.getOrNull(1)?.toLongOrNull()
            ?: return false
        return nowEpochSeconds >= exp - skewSeconds
    }

    fun userId(token: String): String {
        val subject = subPattern.find(jwtPayload(token))?.groupValues?.getOrNull(1).orEmpty()
        return subject.substringAfter('|', subject).takeIf(userIdPattern::matches).orEmpty()
    }

    /**
     * JWT payload 按 RFC 7515 常省略 base64url 填充。
     * Android API 26 的 [java.util.Base64] 会拒绝未补齐的输入。
     */
    internal fun jwtPayload(token: String): String {
        val payload = token.split('.').getOrNull(1) ?: return ""
        return try {
            val padded = payload + "=".repeat((4 - payload.length % 4) % 4)
            Base64.getUrlDecoder().decode(padded).toString(Charsets.UTF_8)
        } catch (_: IllegalArgumentException) {
            ""
        }
    }
}

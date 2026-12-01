package com.lamuier.agenT.codex

import android.content.Context
import com.lamuier.agenT.BuildConfig
import com.lamuier.agenT.data.InFlightRequests
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope

/** Anonymous public feed requests, with a last-good snapshot and rate limit per source. */
internal class PublicResetRepository(context: Context) {
    private val appContext = context.applicationContext
    private val cache = appContext.getSharedPreferences("public_resets_v1", Context.MODE_PRIVATE)
    private val codex = CodexPublicResetRepository(appContext)

    fun cached(): PublicResetSnapshot? {
        val now = System.currentTimeMillis()
        val readings = PublicResetSource.entries.associateWith { source ->
            val snapshot = readCache(source)
            Reading(snapshot, snapshot?.let { !isFresh(it, now) } ?: false)
        }
        return readings.takeIf { it.values.any { reading -> reading.snapshot != null } }?.let(::assemble)
    }

    suspend fun fetch(force: Boolean): PublicResetRefresh = coroutineScope {
        val readings = PublicResetSource.entries.map { source ->
            async(Dispatchers.IO) {
                source to requests.run(appContext.noBackupFilesDir.absolutePath to source) { refresh(source, force) }
            }
        }.awaitAll().toMap()
        PublicResetRefresh(assemble(readings), readings.values.any { !it.failed && it.snapshot != null })
    }

    private fun assemble(readings: Map<PublicResetSource, Reading>): PublicResetSnapshot = PublicResetSnapshot(
        PublicResetProvider.entries.associateWith { provider ->
            val sources = readings.filterKeys { it.provider == provider }
            val primary = sources.entries.first { it.key.primary }.value
            val auxiliary = sources.entries.firstOrNull { !it.key.primary }?.value
            PublicResetSources.merge(primary.snapshot, auxiliary?.snapshot?.events.orEmpty(), sources.mapValues { (_, reading) ->
                PublicResetSourceState(reading.snapshot?.fetchedAt, reading.stale, reading.failed)
            })
        },
    )

    private fun refresh(source: PublicResetSource, force: Boolean): Reading {
        val previous = readCache(source)
        val now = System.currentTimeMillis()
        if (!force && previous != null && isFresh(previous, now)) return Reading(previous, stale = false)
        return try {
            val refreshed = if (source == PublicResetSource.CodexResets) {
                codex.fetch(force).forAuxiliary()
            } else {
                val retryAt = cache.getLong(source.key("retry_at"), 0)
                if (retryAt in (now + 1)..(now + MAX_RETRY_MS)) throw IOException("Public reset retry pending")
                download(source, previous, now)
            }
            Reading(refreshed, stale = false)
        } catch (_: Exception) {
            Reading(previous, stale = previous != null, failed = true)
        }
    }

    private fun readCache(source: PublicResetSource): CodexPublicResetSnapshot? = runCatching {
        if (source == PublicResetSource.CodexResets) return codex.cached()?.forAuxiliary()
        cache.getString(source.key("snapshot"), null)?.let { PublicResetSources.decode(source, it) }
    }.getOrNull()

    private fun CodexPublicResetSnapshot.forAuxiliary() = copy(events = events.map(PublicResetSources::codex))

    private fun download(source: PublicResetSource, previous: CodexPublicResetSnapshot?, now: Long): CodexPublicResetSnapshot {
        val connection = URL(source.requestUrl).openConnection() as HttpURLConnection
        try {
            connection.requestMethod = "GET"
            connection.connectTimeout = 10_000
            connection.readTimeout = 20_000
            connection.instanceFollowRedirects = false
            connection.useCaches = false
            connection.setRequestProperty("Accept", if (source.primary) "application/rss+xml" else "application/json")
            connection.setRequestProperty("User-Agent", "agenTAndroid/${BuildConfig.VERSION_NAME}")
            if (previous != null) cache.getString(source.key("etag"), null).validEtag()?.let {
                connection.setRequestProperty("If-None-Match", it)
            }
            val code = connection.responseCode
            if (code == 429) {
                val delay = publicResetRetryDelay(connection.getHeaderField("Retry-After"), now)
                cache.edit().putLong(source.key("retry_at"), now + delay).apply()
                throw IOException("Public reset rate limited")
            }
            val snapshot = when {
                code == 304 && previous != null -> previous.copy(fetchedAt = now, fromCache = false)
                code == 200 -> {
                    val raw = connection.readBounded()
                    val events = if (source.primary) PublicResetSources.rss(source, raw) else PublicResetSources.auxiliary(source, raw)
                    CodexPublicResetSnapshot(events, now)
                }
                else -> throw IOException("Public reset HTTP $code")
            }
            val etag = connection.getHeaderField("ETag").validEtag()
                ?: cache.getString(source.key("etag"), null).validEtag().takeIf { code == 304 }
            val edit = cache.edit().putString(source.key("snapshot"), PublicResetSources.encode(snapshot)).remove(source.key("retry_at"))
            if (etag == null) edit.remove(source.key("etag")) else edit.putString(source.key("etag"), etag)
            check(edit.commit())
            return snapshot
        } finally {
            connection.disconnect()
        }
    }

    private fun HttpURLConnection.readBounded(): String {
        require(contentLengthLong <= PublicResetSources.MAX_RESPONSE)
        return inputStream.use { input ->
            val output = ByteArrayOutputStream()
            val buffer = ByteArray(8192)
            while (true) {
                val length = input.read(buffer)
                if (length < 0) break
                require(output.size() + length <= PublicResetSources.MAX_RESPONSE)
                output.write(buffer, 0, length)
            }
            output.toString(Charsets.UTF_8.name())
        }
    }

    private data class Reading(val snapshot: CodexPublicResetSnapshot?, val stale: Boolean, val failed: Boolean = false)

    private companion object {
        val requests = InFlightRequests<Pair<String, PublicResetSource>, Reading>()
        fun PublicResetSource.key(suffix: String) = "${name}_$suffix"
        fun isFresh(snapshot: CodexPublicResetSnapshot, now: Long) = now - snapshot.fetchedAt in 0 until 15 * 60_000L
        fun String?.validEtag() = this?.trim()?.takeIf { it.length in 1..512 && it.none(Char::isISOControl) }
    }
}

private const val MAX_RETRY_MS = 86_400_000L

internal fun publicResetRetryDelay(header: String?, now: Long): Long {
    val raw = header?.trim() ?: return 60_000
    raw.toLongOrNull()?.let { return it.coerceIn(1, MAX_RETRY_MS / 1000) * 1000 }
    return runCatching {
        val retry = ZonedDateTime.parse(raw, DateTimeFormatter.RFC_1123_DATE_TIME).toInstant().toEpochMilli()
        (retry - now).coerceIn(1_000, MAX_RETRY_MS)
    }.getOrDefault(60_000)
}

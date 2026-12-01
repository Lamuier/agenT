package com.lamuier.agenT.codex

import androidx.compose.runtime.Immutable
import java.io.StringReader
import java.net.URI
import java.time.Instant
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import javax.xml.parsers.SAXParserFactory
import org.json.JSONArray
import org.json.JSONObject
import org.xml.sax.Attributes
import org.xml.sax.InputSource
import org.xml.sax.SAXException
import org.xml.sax.helpers.DefaultHandler

enum class PublicResetProvider { Codex, Claude, Antigravity, Grok }

enum class PublicResetSource(
    val provider: PublicResetProvider,
    val creditUrl: String,
    internal val rssProvider: String? = null,
    internal val endpoint: String? = null,
) {
    WhenResetCodex(PublicResetProvider.Codex, "https://whenreset.dev/codex", "codex"),
    WhenResetClaude(PublicResetProvider.Claude, "https://whenreset.dev/claude", "claude"),
    WhenResetAntigravity(PublicResetProvider.Antigravity, "https://whenreset.dev/gemini", "gemini"),
    WhenResetGrok(PublicResetProvider.Grok, "https://whenreset.dev/grok", "grok"),
    CodexResets(PublicResetProvider.Codex, "https://codex-resets.com"),
    ClaudeResets(PublicResetProvider.Claude, "https://claude-resets.com/", endpoint = "https://claude-resets.com/api/resets"),
    AntigravityResets(PublicResetProvider.Antigravity, "https://antigravity-resets.com/zh-CN",
        endpoint = "https://antigravity-resets.com/api/v1/resets?limit=200");

    val primary: Boolean get() = rssProvider != null
    internal val requestUrl: String get() = rssProvider?.let { "https://whenreset.dev/api/reset-feed?provider=$it" }
        ?: requireNotNull(endpoint)
}

@Immutable
data class PublicResetSourceState(val fetchedAt: Long?, val stale: Boolean, val failed: Boolean)

@Immutable
data class PublicResetProviderSnapshot(
    val primary: CodexPublicResetSnapshot?,
    val auxiliary: List<CodexPublicReset>,
    val sourceStates: Map<PublicResetSource, PublicResetSourceState>,
)

@Immutable
data class PublicResetSnapshot(val providers: Map<PublicResetProvider, PublicResetProviderSnapshot>)

internal data class PublicResetRefresh(val snapshot: PublicResetSnapshot, val anySuccess: Boolean)

internal object PublicResetLinks {
    private val status = Regex("/([A-Za-z0-9_]{1,15})/status/([0-9]{1,20})/?")
    data class Post(val id: String, val account: String, val url: String)

    fun post(value: String?): Post? = runCatching {
        val uri = URI(value ?: return null)
        if (uri.scheme != "https" || uri.host?.lowercase(Locale.ROOT) !in setOf("x.com", "twitter.com") ||
            uri.rawUserInfo != null || uri.port !in listOf(-1, 443) || uri.rawQuery != null || uri.rawFragment != null) return null
        val match = status.matchEntire(uri.rawPath) ?: return null
        val (account, id) = match.destructured
        Post(id, account, "https://x.com/$account/status/$id")
    }.getOrNull()

    fun isAllowed(value: String): Boolean = post(value) != null || PublicResetSource.entries.any { it.creditUrl == value } ||
        value == "https://codex-resets.com/zh-CN"
}

internal object PublicResetSources {
    const val MAX_TEXT = 8000
    const val MAX_EVENTS = 500
    const val MAX_RESPONSE = 1024 * 1024
    private val grokBot = Regex("\\bgrok\\s+@?bot\\s+(?:users|usage limits)\\b", RegexOption.IGNORE_CASE)

    fun rss(source: PublicResetSource, raw: String): List<CodexPublicReset> {
        require(source.primary && raw.length <= MAX_RESPONSE)
        // Parse characters rather than bytes so encoding declarations cannot disguise a DTD.
        require("<!DOCTYPE" !in raw && "<!ENTITY" !in raw)
        val parser = SAXParserFactory.newInstance().newSAXParser()
        val handler = ResetRssHandler(source)
        parser.parse(InputSource(StringReader(raw)), handler)
        return handler.events.distinctBy { it.id }.sortedByDescending { it.at }
    }

    private class ResetRssHandler(private val source: PublicResetSource) : DefaultHandler() {
        val events = mutableListOf<CodexPublicReset>()
        private var level = 0
        private var foundChannel = false
        private var channelTitle: String? = null
        private var inChannel = false
        private var itemCount = 0
        private var fields: MutableMap<String, String>? = null
        private var field: StringBuilder? = null

        override fun resolveEntity(publicId: String?, systemId: String?): InputSource = throw SAXException("External entity")

        override fun startElement(uri: String?, localName: String?, qName: String, attrs: Attributes?) {
            level++
            when (level) {
                1 -> require(qName == "rss")
                2 -> if (qName == "channel") {
                    require(!foundChannel)
                    foundChannel = true
                    inChannel = true
                }
                3 -> if (inChannel) {
                    if (qName == "title") field = StringBuilder()
                    if (qName == "item") {
                        require(++itemCount <= MAX_EVENTS)
                        fields = mutableMapOf()
                    }
                }
                4 -> if (fields != null && qName in RSS_FIELDS) field = StringBuilder()
            }
        }

        override fun characters(chars: CharArray, start: Int, length: Int) {
            field?.let { it.append(chars, start, minOf(length, MAX_TEXT + 1 - it.length)) }
        }

        override fun endElement(uri: String?, localName: String?, qName: String) {
            if (level == 4 && fields != null && qName in RSS_FIELDS) {
                field?.let { fields?.put(qName, it.toString()) }
                field = null
            }
            if (level == 3 && inChannel) {
                if (qName == "title") {
                    channelTitle = field?.toString()
                    field = null
                }
                if (qName == "item") {
                    fields?.let { parseItem(source, it) }?.let(events::add)
                    fields = null
                }
            }
            if (level == 2) inChannel = false
            level--
        }

        override fun endDocument() {
            require(foundChannel && channelTitle.equals("${source.rssProvider} reset announcements", ignoreCase = true))
            require(itemCount == 0 || events.isNotEmpty())
        }
    }

    private val RSS_FIELDS = setOf("title", "link", "guid", "pubDate", "description")

    private fun parseItem(source: PublicResetSource, fields: Map<String, String>): CodexPublicReset? = runCatching {
        val title = fields.getValue("title")
        val type = when (title.substringAfterLast(" · ")) {
            "Usage reset" -> "regular"
            "Bonus reset", "Banked reset" -> "banked"
            else -> return null
        }
        val link = PublicResetLinks.post(fields["link"]?.trim())
        val guid = PublicResetLinks.post(fields["guid"]?.trim())
        if (link != null && guid != null && link.id != guid.id) return null
        val post = link ?: guid ?: return null
        val text = clean(fields["description"].orEmpty())
        val scope = "Grok Bot".takeIf { source.provider == PublicResetProvider.Grok &&
            (post.account.equals("bot", ignoreCase = true) || grokBot.containsMatchIn(text)) }
        val at = ZonedDateTime.parse(fields.getValue("pubDate").trim(), DateTimeFormatter.RFC_1123_DATE_TIME).toEpochSecond()
        event(source, post.id, type, at, text, post, scope)
    }.getOrNull()

    fun auxiliary(source: PublicResetSource, raw: String): List<CodexPublicReset> {
        val root = JSONObject(raw)
        val (rows, limit) = when (source) {
            PublicResetSource.ClaudeResets -> root.getJSONObject("providers").getJSONObject("claude").getJSONArray("events") to MAX_EVENTS
            PublicResetSource.AntigravityResets -> root.getJSONArray("resets") to 200
            else -> error("Unsupported auxiliary reset source")
        }
        require(rows.length() <= limit)
        var recognized = 0
        val events = (0 until rows.length()).mapNotNull { index -> runCatching {
            val row = rows.getJSONObject(index)
            when (source) {
                PublicResetSource.ClaudeResets -> {
                    if (row.value("kind", 16) == "policy") {
                        recognized++
                        return@runCatching null
                    }
                    claude(source, row)
                }
                else -> antigravity(source, row)
            }.also { recognized++ }
        }.getOrNull() }
        require(rows.length() == 0 || recognized > 0)
        return events.distinctBy { it.id }.sortedByDescending { it.at }
    }

    private fun claude(source: PublicResetSource, row: JSONObject): CodexPublicReset {
        require(row.value("kind", 16) == "reset")
        val type = when (row.value("resetType", 16)) {
            "banked" -> "banked"
            null, "regular" -> "regular"
            else -> error("Unsupported reset type")
        }
        val id = requireNotNull(row.value("id", 64))
        val post = PublicResetLinks.post(row.value("url", 256))?.takeIf { !id.all(Char::isDigit) || it.id == id }
        return event(source, id, type, Instant.parse(row.getString("date")).epochSecond,
            clean(row.opt("note") as? String ?: ""), post, row.value("scope", 160))
    }

    private fun antigravity(source: PublicResetSource, row: JSONObject): CodexPublicReset {
        val id = requireNotNull(row.value("id", 64))
        val post = PublicResetLinks.post(row.value("url", 256))?.takeIf { it.id == row.value("tweetId", 20) }
        val type = requireNotNull(row.value("type", 16)).also { require(it in setOf("regular", "banked")) }
        return event(source, id, type, Instant.parse(row.getString("timestamp")).epochSecond,
            clean(row.opt("quoteText") as? String ?: row.optJSONObject("summary")?.value("en", MAX_TEXT).orEmpty()), post, null)
    }

    private fun event(source: PublicResetSource, id: String, type: String, at: Long, text: String,
        post: PublicResetLinks.Post?, scope: String?) = CodexPublicReset(id, type, at, text, "x_post",
        post?.account, post?.url, source.provider, setOf(source), scope, setOfNotNull(post?.id))

    fun codex(event: CodexPublicReset): CodexPublicReset {
        val post = PublicResetLinks.post(event.url)
        return event.copy(url = post?.url, sources = setOf(PublicResetSource.CodexResets), sourcePostIds = setOfNotNull(post?.id))
    }

    fun merge(primary: CodexPublicResetSnapshot?, auxiliary: List<CodexPublicReset>,
        states: Map<PublicResetSource, PublicResetSourceState>): PublicResetProviderSnapshot {
        val helperByPost = auxiliary.flatMap { event -> event.sourcePostIds.map { it to event } }.toMap()
        val primaryIds = primary?.events.orEmpty().flatMapTo(mutableSetOf()) { it.sourcePostIds }
        val events = primary?.events?.map { event ->
            val supporting = event.sourcePostIds.mapNotNull { helperByPost[it] }
            event.copy(sources = event.sources + supporting.flatMap { it.sources }, scope = event.scope ?: supporting.firstNotNullOfOrNull { it.scope })
        }
        return PublicResetProviderSnapshot(primary?.copy(events = events.orEmpty()),
            auxiliary.filter { it.sourcePostIds.none(primaryIds::contains) }, states)
    }

    fun encode(snapshot: CodexPublicResetSnapshot): String = JSONObject().put("version", 1).put("fetchedAt", snapshot.fetchedAt)
        .put("events", JSONArray().apply { snapshot.events.forEach { row ->
            put(JSONObject().put("id", row.id).put("type", row.type).put("at", row.at).put("text", row.text)
                .put("url", row.url).put("scope", row.scope))
        } }).toString()

    fun decode(source: PublicResetSource, raw: String): CodexPublicResetSnapshot {
        val root = JSONObject(raw)
        require(root.getInt("version") == 1)
        val snapshot = root.getJSONArray("events")
        require(snapshot.length() <= MAX_EVENTS)
        val events = (0 until snapshot.length()).map { index ->
            val row = snapshot.getJSONObject(index)
            val type = requireNotNull(row.value("type", 16)).also { require(it in setOf("regular", "banked")) }
            event(source, requireNotNull(row.value("id", 64)), type, row.getLong("at"), clean(row.getString("text")),
                PublicResetLinks.post(row.value("url", 256)), row.value("scope", 160))
        }
        return CodexPublicResetSnapshot(events, root.getLong("fetchedAt").also { require(it > 0) }, fromCache = true)
    }

    private fun JSONObject.value(name: String, limit: Int) = (opt(name) as? String)?.takeIf { it.isNotBlank() && it.length <= limit }
    private fun clean(value: String) = value.take(MAX_TEXT).filter { !it.isISOControl() || it == '\n' || it == '\t' }.trim()
}

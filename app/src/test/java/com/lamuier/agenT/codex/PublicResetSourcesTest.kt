package com.lamuier.agenT.codex

import java.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test

class PublicResetSourcesTest {
    @Test fun rssReadsAllFourProductsAndDistinguishesBankedCredits() {
        listOf("Codex", "Claude", "Gemini", "Grok").zip(PublicResetSource.entries.filter { it.primary }).forEach { (title, source) ->
            val raw = rss(title, item("bot", "1234", "Usage reset", "Usage refilled.") +
                item("agent", "4321", "Bonus reset", "Reset credit.") + item("bot", "1234", "Usage reset", "Duplicate."))
            val events = PublicResetSources.rss(source, raw)
            assertEquals(listOf("1234", "4321"), events.map { it.id })
            assertEquals(listOf("regular", "banked"), events.map { it.type })
            assertEquals(source.provider, events.first().provider)
            assertEquals(setOf(source), events.first().sources)
            assertEquals(Instant.parse("2026-11-09T19:17:20Z").epochSecond, events.first().at)
            assertEquals(if (source.provider == PublicResetProvider.Grok) "Grok Bot" else null, events.first().scope)
        }
        val events = PublicResetSources.rss(PublicResetSource.WhenResetGrok, rss("Grok",
            item("elonmusk", "1234", "Usage reset", "Grok @Bot usage limits reset") +
                item("SpaceXAI", "4321", "Usage reset", "Try Grok 4.5 in Grok Build and Cursor.")))
        assertEquals("Grok Bot", events.first().scope)
        assertNull(events.last().scope)
    }

    @Test fun malformedFeedsDoNotReplaceGoodData() {
        val source = PublicResetSource.WhenResetGrok
        val valid = rss("Grok", item("bot", "1234", "Usage reset", "Reset."))
        listOf(
            "<!DOCTYPE rss [<!ENTITY external SYSTEM 'file:///missing'>]>$valid",
            rss("Codex", ""),
            rss("Grok", item("bot", "invalid", "Usage reset", "Reset.")),
            rss("Grok", item("bot", "1234", "Usage reset", "Reset.").repeat(PublicResetSources.MAX_EVENTS + 1)),
            valid.replace("<guid>https://x.com/bot/status/1234", "<guid>https://x.com/bot/status/9876"),
        ).forEach { raw -> assertThrows(Exception::class.java) { PublicResetSources.rss(source, raw) } }
        assertEquals(emptyList<CodexPublicReset>(), PublicResetSources.rss(source, rss("Grok", "")))
    }

    @Test fun helpersRetainOnlyResetRowsAndMergeExactPostIds() {
        val primary = PublicResetSources.rss(PublicResetSource.WhenResetClaude,
            rss("Claude", item("ClaudeDevs", "1234", "Bonus reset", "A reset credit.")))
        val auxiliary = PublicResetSources.auxiliary(PublicResetSource.ClaudeResets, """
            {"providers":{"claude":{"events":[
                {"id":"1234","kind":"reset","resetType":"banked","date":"2026-11-09T19:17:20Z","scope":"paid users",
                 "url":"https://twitter.com/ClaudeDevs/status/1234"},
                {"id":"9876","kind":"reset","date":"2026-11-09T19:17:20Z","url":"https://x.com/ClaudeDevs/status/9876"},
                {"id":"5432","kind":"policy","date":"2026-11-08T19:17:20Z"}
            ]}}}
        """.trimIndent())
        assertEquals(listOf("banked", "regular"), auxiliary.map { it.type })
        val merged = PublicResetSources.merge(CodexPublicResetSnapshot(primary, 1000), auxiliary, emptyMap())
        val shared = merged.primary!!.events.single()
        assertEquals(setOf(PublicResetSource.WhenResetClaude, PublicResetSource.ClaudeResets), shared.sources)
        assertEquals("paid users", shared.scope)
        assertEquals("A reset credit.", shared.text)
        assertEquals("9876", merged.auxiliary.single().id)
        val withNoPrimary = PublicResetSources.merge(null, auxiliary, emptyMap())
        assertNull(withNoPrimary.primary)
        assertEquals(2, withNoPrimary.auxiliary.size)

        val antigravity = PublicResetSources.auxiliary(PublicResetSource.AntigravityResets, """
            {"resets":[{"id":"x-4444","tweetId":"4444","type":"regular","timestamp":"2026-12-01T06:19:52.000Z",
               "url":"https://x.com/_mohansolo/status/4444","quoteText":"Resetting Gemini quota on AGY."}]}
        """.trimIndent()).single()
        assertEquals(PublicResetProvider.Antigravity, antigravity.provider)
        assertEquals(setOf("4444"), antigravity.sourcePostIds)
    }

    @Test fun cachePreservesProviderProvenanceAndNormalizesPublicLinks() {
        val source = PublicResetSource.WhenResetGrok
        val events = PublicResetSources.rss(source, rss("Grok", item("bot", "1234", "Usage reset", "Reset.")))
        val snapshot = CodexPublicResetSnapshot(events, 12345)
        assertEquals(snapshot.copy(fromCache = true), PublicResetSources.decode(source, PublicResetSources.encode(snapshot)))
        val normalized = PublicResetLinks.post("https://twitter.com:443/bot/status/1234/")
        assertEquals("https://x.com/bot/status/1234", normalized?.url)
        listOf("http://x.com/bot/status/1234", "https://x.com.example.org/bot/status/1234", "https://user@x.com/bot/status/1234",
            "https://x.com:444/bot/status/1234", "https://x.com/bot/status/1%3234", "https://x.com/bot/status/1234?query=1",
            "https://x.com/bot/status/1234#anchor", "https://x.com/bot/status/1234/video/1").forEach { link ->
            assertFalse(link, PublicResetLinks.isAllowed(link))
        }
    }

    @Test fun retryAfterAcceptsDeltaSecondsAndRfc1123Dates() {
        val now = Instant.parse("2026-11-09T19:17:20Z").toEpochMilli()
        assertEquals(300_000L, publicResetRetryDelay("300", now))
        assertEquals(120_000L, publicResetRetryDelay("Mon, 09 Nov 2026 19:19:20 GMT", now))
        assertEquals(60_000L, publicResetRetryDelay("unexpected", now))
    }

    private fun rss(product: String, items: String) = "<rss version=\"2.0\"><channel><title>$product reset announcements</title>$items</channel></rss>"

    private fun item(author: String, id: String, type: String, desc: String): String {
        val url = "https://x.com/$author/status/$id"
        return "<item><title>$author · $type</title><link>$url</link><guid>$url</guid>" +
            "<pubDate>Mon, 09 Nov 2026 19:17:20 GMT</pubDate><description>$desc</description></item>"
    }
}

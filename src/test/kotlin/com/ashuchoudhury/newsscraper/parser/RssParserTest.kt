package com.ashuchoudhury.newsscraper.parser

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

class RssParserTest {

    @Test
    fun `parse extracts Google News items`() {
        val xml = """
            <rss version="2.0">
              <channel>
                <item>
                  <title>First headline</title>
                  <link>https://example.com/first</link>
                  <description>Summary of the first headline.</description>
                  <pubDate>Wed, 25 Mar 2026 12:00:00 GMT</pubDate>
                  <source url="https://example.com">Example News</source>
                </item>
                <item>
                  <title>Second headline</title>
                  <link>https://example.com/second</link>
                </item>
              </channel>
            </rss>
        """.trimIndent()

        val items = RssParser.parse(xml)

        assertEquals(2, items.size)
        assertEquals("First headline", items[0].title)
        assertEquals("https://example.com/first", items[0].link)
        assertEquals("Example News", items[0].source)
        assertEquals("Summary of the first headline.", items[0].description)
        assertNotNull(items[0].publishedAt)
        assertEquals("Second headline", items[1].title)
    }
}

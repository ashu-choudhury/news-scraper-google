package com.ashuchoudhury.newsscraper.api

import com.ashuchoudhury.newsscraper.core.HttpFetcher
import com.ashuchoudhury.newsscraper.model.GoogleNewsSection
import com.ashuchoudhury.newsscraper.model.NewsItem
import com.ashuchoudhury.newsscraper.model.NewsRequest
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals

class GoogleNewsServiceTest {

    @Test
    fun `buildUrl creates topic endpoint`() {
        val service = GoogleNewsService(
            object : HttpFetcher {
                override fun get(url: String): String = error("not used")
            }
        )

        val url = service.buildUrl(
            NewsRequest(
                language = "en",
                country = "in",
                section = GoogleNewsSection.TECHNOLOGY
            )
        )

        assertContains(url, "/headlines/section/topic/TECHNOLOGY")
        assertContains(url, "hl=en-IN")
        assertContains(url, "gl=IN")
        assertContains(url, "ceid=IN%3Aen")
    }

    @Test
    fun `buildUrl creates search endpoint`() {
        val service = GoogleNewsService(
            object : HttpFetcher {
                override fun get(url: String): String = error("not used")
            }
        )

        val url = service.buildUrl(
            NewsRequest(
                query = "kotlin library",
                language = "en",
                country = "us"
            )
        )

        assertContains(url, "/search")
        assertContains(url, "q=kotlin+library")
    }

    @Test
    fun `getNews respects max results`() {
        val xml = """
            <rss version="2.0">
              <channel>
                <item><title>A</title><link>https://example.com/a</link></item>
                <item><title>B</title><link>https://example.com/b</link></item>
                <item><title>C</title><link>https://example.com/c</link></item>
              </channel>
            </rss>
        """.trimIndent()
        val service = GoogleNewsService(
            object : HttpFetcher {
                override fun get(url: String): String = xml
            }
        )

        val items = service.getNews(NewsRequest(maxResults = 2))

        assertEquals(2, items.size)
        assertEquals("A", items[0].title)
        assertEquals("B", items[1].title)
    }

    @Test
    fun `getFullNewsItem fetches and parses article content`() {
        val articleHtml = """
            <html>
              <head>
                <link rel="canonical" href="https://publisher.example.com/story" />
                <meta name="author" content="Reporter Name" />
              </head>
              <body>
                <article>
                  <p>This is a long first paragraph that should be treated as story content.</p>
                  <p>This is a long second paragraph that should also be included in the article body.</p>
                </article>
              </body>
            </html>
        """.trimIndent()
        val service = GoogleNewsService(
            object : HttpFetcher {
                override fun get(url: String): String = articleHtml
            }
        )

        val item = service.getFullNewsItem(
            NewsItem(
                title = "Headline",
                link = "https://publisher.example.com/story"
            )
        )

        assertEquals("Headline", item.headline.title)
        assertEquals("https://publisher.example.com/story", item.resolvedUrl)
        assertEquals("Reporter Name", item.author)
        assertContains(item.content, "first paragraph")
        assertContains(item.content, "second paragraph")
    }
}

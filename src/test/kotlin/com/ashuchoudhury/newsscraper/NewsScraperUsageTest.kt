package com.ashuchoudhury.newsscraper

import com.ashuchoudhury.newsscraper.api.GoogleNewsService
import com.ashuchoudhury.newsscraper.core.HttpFetcher
import com.ashuchoudhury.newsscraper.model.GoogleNewsSection
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class NewsScraperUsageTest {

    @Test
    fun `library can be used from consumer code`() {
        val rssXml = """
            <rss version="2.0">
              <channel>
                <item>
                  <title>Composable scraping API</title>
                  <link>https://news.google.com/articles/test-article</link>
                  <source>Example Source</source>
                </item>
              </channel>
            </rss>
        """.trimIndent()
        val googleArticlePage = """
            <html>
              <body>
                <div data-n-a-id="test-article" data-n-a-ts="1742927776" data-n-a-sg="test-signature"></div>
              </body>
            </html>
        """.trimIndent()
        val batchResponse = """
            )]}'
            [["wrb.fr","Fbv4je","[\\"garturlres\\",\\"https://publisher.example.com/article\\",1]",null,null,null,"generic"]]
        """.trimIndent()
        val articleHtml = """
            <html>
              <head>
                <link rel="canonical" href="https://publisher.example.com/article" />
              </head>
              <body>
                <article>
                  <p>This is a full article body paragraph with enough content for extraction.</p>
                  <p>This is another body paragraph that proves the full-content API works.</p>
                </article>
              </body>
            </html>
        """.trimIndent()
        val scraper = NewsScraper(
            service = GoogleNewsService(
                httpFetcher = object : HttpFetcher {
                    override fun get(url: String): String {
                        return when {
                            url.contains("/_/DotsSplashUi/") -> error("unexpected GET to batch endpoint")
                            url.contains("/rss") -> rssXml
                            url.contains("news.google.com/articles/test-article") -> googleArticlePage
                            else -> articleHtml
                        }
                    }

                    override fun postForm(url: String, body: String, headers: Map<String, String>): String {
                        return batchResponse
                    }
                }
            )
        )

        val topHeadlines = scraper.getTopHeadlines(language = "en", country = "US")
        val sectionNews = scraper.getBySection(
            section = GoogleNewsSection.BUSINESS,
            language = "en",
            country = "US",
            maxResults = 1
        )
        val fullNews = scraper.getFullNewsItem(topHeadlines.first())

        assertEquals(1, topHeadlines.size)
        assertEquals("Composable scraping API", topHeadlines.first().title)
        assertEquals(1, sectionNews.size)
        assertEquals("https://publisher.example.com/article", fullNews.resolvedUrl)
        assertTrue(fullNews.content.contains("full article body"))
    }
}

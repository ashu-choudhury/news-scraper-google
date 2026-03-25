package com.ashuchoudhury.newsscraper.parser

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ArticleParserTest {

    @Test
    fun `parse extracts canonical url metadata and article body`() {
        val html = """
            <html>
              <head>
                <link rel="canonical" href="https://publisher.example.com/full-story" />
                <meta name="author" content="Reporter Name" />
                <meta property="og:image" content="https://publisher.example.com/image.jpg" />
              </head>
              <body>
                <article>
                  <p>This is the first paragraph of the story with enough content to be accepted.</p>
                  <p>This is the second paragraph of the story with additional reporting details.</p>
                </article>
              </body>
            </html>
        """.trimIndent()

        val parsed = ArticleParser.parse(html, "https://news.google.com/articles/abc")

        assertEquals("https://publisher.example.com/full-story", parsed.resolvedUrl)
        assertEquals("Reporter Name", parsed.author)
        assertEquals("https://publisher.example.com/image.jpg", parsed.imageUrl)
        assertTrue(parsed.content.contains("first paragraph"))
        assertTrue(parsed.content.contains("second paragraph"))
    }
}

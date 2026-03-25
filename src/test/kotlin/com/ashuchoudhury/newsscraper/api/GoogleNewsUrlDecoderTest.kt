package com.ashuchoudhury.newsscraper.api

import com.ashuchoudhury.newsscraper.core.HttpFetcher
import kotlin.test.Test
import kotlin.test.assertEquals

class GoogleNewsUrlDecoderTest {

    @Test
    fun `resolve decodes publisher url from google article wrapper`() {
        val articlePage = """
            <html>
              <body>
                <div data-n-a-id="test-article-id" data-n-a-ts="1742927776" data-n-a-sg="test-signature"></div>
              </body>
            </html>
        """.trimIndent()
        val batchResponse = """
            )]}'
            [["wrb.fr","Fbv4je","[\\"garturlres\\",\\"https://publisher.example.com/full-story?ref=abc\\",1]",null,null,null,"generic"]]
        """.trimIndent()
        val decoder = GoogleNewsUrlDecoder(
            object : HttpFetcher {
                override fun get(url: String): String = articlePage

                override fun postForm(url: String, body: String, headers: Map<String, String>): String {
                    return batchResponse
                }
            }
        )

        val resolved = decoder.resolve("https://news.google.com/rss/articles/test-article-id?oc=5")

        assertEquals("https://publisher.example.com/full-story?ref=abc", resolved)
    }
}

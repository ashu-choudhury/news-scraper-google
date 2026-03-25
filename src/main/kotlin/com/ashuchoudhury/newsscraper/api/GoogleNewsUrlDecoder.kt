package com.ashuchoudhury.newsscraper.api

import com.ashuchoudhury.newsscraper.core.HttpFetcher
import com.ashuchoudhury.newsscraper.exception.NewsScraperException
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

internal class GoogleNewsUrlDecoder(
    private val httpFetcher: HttpFetcher
) {

    fun resolve(url: String): String {
        if (!url.contains("news.google.com/")) {
            return url
        }

        val articleId = extractArticleId(url)
        val articlePage = httpFetcher.get(url)
        val signature = GOOGLE_SIGNATURE_REGEX.find(articlePage)?.groupValues?.get(1)
        val timestamp = GOOGLE_TIMESTAMP_REGEX.find(articlePage)?.groupValues?.get(1)

        if (signature == null || timestamp == null) {
            throw NewsScraperException("Unable to resolve publisher URL from Google News article page")
        }

        val requestPayload = buildBatchExecutePayload(articleId, timestamp, signature)
        val response = httpFetcher.postForm(
            url = BATCH_EXECUTE_URL,
            body = "f.req=${URLEncoder.encode(requestPayload, StandardCharsets.UTF_8)}",
            headers = mapOf("Referer" to "https://news.google.com/")
        )

        return extractResolvedUrl(response)
    }

    private fun extractArticleId(url: String): String {
        val match = ARTICLE_ID_REGEX.find(url)
            ?: throw NewsScraperException("Unable to extract Google News article id from $url")
        return match.groupValues[1]
    }

    private fun buildBatchExecutePayload(
        articleId: String,
        timestamp: String,
        signature: String
    ): String {
        val escapedSignature = signature.replace("\"", "\\\"")
        return """[[["Fbv4je","[\"garturlreq\",[[\"en-US\",\"US\",[\"FINANCE_TOP_INDICES\",\"WEB_TEST_1_0_0\"],null,null,1,1,\"US:en\",null,180,null,null,null,null,null,0,null,null,[1608992183,723341000]],\"en-US\",\"US\",1,[2,3,4,8],1,0,\"655000234\",0,0,null,0],\"$articleId\",$timestamp,\"$escapedSignature\"]",null,"generic"]]]"""
    }

    private fun extractResolvedUrl(response: String): String {
        val normalized = response
            .replace("\\\\\"", "\"")
            .replace("\\\"", "\"")

        val match = BATCH_RESPONSE_REGEX.find(normalized)
            ?: throw NewsScraperException("Unable to decode publisher URL from Google batch response")

        return unescapeGoogleEncodedString(match.groupValues[1])
    }

    private fun unescapeGoogleEncodedString(value: String): String {
        return value
            .replace("\\u003d", "=")
            .replace("\\u0026", "&")
            .replace("\\u0025", "%")
            .replace("\\=", "=")
            .replace("\\/", "/")
            .replace("\\\\", "\\")
    }

    private companion object {
        const val BATCH_EXECUTE_URL: String =
            "https://news.google.com/_/DotsSplashUi/data/batchexecute?rpcids=Fbv4je"

        val ARTICLE_ID_REGEX = Regex("/articles/([^/?]+)")
        val GOOGLE_SIGNATURE_REGEX = Regex("""data-n-a-sg="([^"]+)"""")
        val GOOGLE_TIMESTAMP_REGEX = Regex("""data-n-a-ts="([^"]+)"""")
        val BATCH_RESPONSE_REGEX = Regex("""garturlres","(.*?)",""")
    }
}

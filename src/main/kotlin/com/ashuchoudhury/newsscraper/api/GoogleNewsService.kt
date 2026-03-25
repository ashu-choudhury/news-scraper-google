package com.ashuchoudhury.newsscraper.api

import com.ashuchoudhury.newsscraper.core.HttpFetcher
import com.ashuchoudhury.newsscraper.model.FullNewsItem
import com.ashuchoudhury.newsscraper.model.NewsItem
import com.ashuchoudhury.newsscraper.model.NewsRequest
import com.ashuchoudhury.newsscraper.parser.ArticleParser
import com.ashuchoudhury.newsscraper.parser.RssParser
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

class GoogleNewsService(
    private val httpFetcher: HttpFetcher
) {
    private val urlDecoder = GoogleNewsUrlDecoder(httpFetcher)

    fun getNews(request: NewsRequest): List<NewsItem> {
        val url = buildUrl(request)
        val xml = httpFetcher.get(url)
        val items = RssParser.parse(xml)

        return request.maxResults?.let { items.take(it) } ?: items
    }

    fun getFullNewsItem(newsItem: NewsItem): FullNewsItem {
        val resolvedUrl = urlDecoder.resolve(newsItem.link)
        val html = httpFetcher.get(resolvedUrl)
        val parsedArticle = ArticleParser.parse(html, resolvedUrl)

        return FullNewsItem(
            headline = newsItem,
            resolvedUrl = parsedArticle.resolvedUrl,
            content = parsedArticle.content,
            author = parsedArticle.author,
            imageUrl = parsedArticle.imageUrl
        )
    }

    internal fun buildUrl(request: NewsRequest): String {
        val language = request.language.lowercase()
        val country = request.country.uppercase()
        val locale = "$language-$country"
        val path = when {
            request.query != null -> "/search"
            request.section != null -> "/headlines/section/topic/${request.section.topicCode}"
            else -> ""
        }

        val query = buildString {
            append("hl=")
            append(encode(locale))
            append("&gl=")
            append(encode(country))
            append("&ceid=")
            append(encode("$country:$language"))

            request.query?.let {
                append("&q=")
                append(encode(it))
            }
        }

        return "$BASE_URL$path?$query"
    }

    private fun encode(value: String): String = URLEncoder.encode(value, StandardCharsets.UTF_8)

    private companion object {
        const val BASE_URL: String = "https://news.google.com/rss"
    }
}

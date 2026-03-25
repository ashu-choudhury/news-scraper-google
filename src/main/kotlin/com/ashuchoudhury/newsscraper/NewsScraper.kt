package com.ashuchoudhury.newsscraper

import com.ashuchoudhury.newsscraper.api.GoogleNewsService
import com.ashuchoudhury.newsscraper.core.GoogleNewsHttpFetcher
import com.ashuchoudhury.newsscraper.model.FullNewsItem
import com.ashuchoudhury.newsscraper.model.GoogleNewsSection
import com.ashuchoudhury.newsscraper.model.NewsItem
import com.ashuchoudhury.newsscraper.model.NewsRequest

class NewsScraper(
    private val service: GoogleNewsService = GoogleNewsService(GoogleNewsHttpFetcher())
) {

    fun getTopHeadlines(
        language: String = DEFAULT_LANGUAGE,
        country: String = DEFAULT_COUNTRY,
        maxResults: Int? = null
    ): List<NewsItem> {
        return getNews(
            NewsRequest(
                language = language,
                country = country,
                maxResults = maxResults
            )
        )
    }

    fun getBySection(
        section: GoogleNewsSection,
        language: String = DEFAULT_LANGUAGE,
        country: String = DEFAULT_COUNTRY,
        maxResults: Int? = null
    ): List<NewsItem> {
        return getNews(
            NewsRequest(
                language = language,
                country = country,
                section = section,
                maxResults = maxResults
            )
        )
    }

    fun search(
        query: String,
        language: String = DEFAULT_LANGUAGE,
        country: String = DEFAULT_COUNTRY,
        maxResults: Int? = null
    ): List<NewsItem> {
        return getNews(
            NewsRequest(
                language = language,
                country = country,
                query = query,
                maxResults = maxResults
            )
        )
    }

    fun getNews(request: NewsRequest): List<NewsItem> = service.getNews(request)

    fun getFullNewsItem(newsItem: NewsItem): FullNewsItem = service.getFullNewsItem(newsItem)

    companion object {
        const val DEFAULT_LANGUAGE: String = "en"
        const val DEFAULT_COUNTRY: String = "US"
    }
}

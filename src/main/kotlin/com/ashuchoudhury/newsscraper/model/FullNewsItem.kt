package com.ashuchoudhury.newsscraper.model

data class FullNewsItem(
    val headline: NewsItem,
    val resolvedUrl: String,
    val content: String,
    val author: String? = null,
    val imageUrl: String? = null
)

package com.ashuchoudhury.newsscraper.model

import java.time.Instant

data class NewsItem(
    val title: String,
    val link: String,
    val source: String? = null,
    val description: String? = null,
    val publishedAt: Instant? = null
)

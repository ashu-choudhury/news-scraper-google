package com.ashuchoudhury.newsscraper.exception

class NewsScraperException(
    message: String,
    cause: Throwable? = null
) : RuntimeException(message, cause)

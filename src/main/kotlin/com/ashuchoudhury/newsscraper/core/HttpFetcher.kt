package com.ashuchoudhury.newsscraper.core

interface HttpFetcher {
    fun get(url: String): String

    fun postForm(
        url: String,
        body: String,
        headers: Map<String, String> = emptyMap()
    ): String {
        throw UnsupportedOperationException("POST is not supported by this HttpFetcher")
    }
}

package com.ashuchoudhury.newsscraper.model

data class NewsRequest(
    val language: String = "en",
    val country: String = "US",
    val section: GoogleNewsSection? = null,
    val query: String? = null,
    val maxResults: Int? = null
) {
    init {
        require(language.isNotBlank()) { "language must not be blank" }
        require(country.isNotBlank()) { "country must not be blank" }
        require(query == null || query.isNotBlank()) { "query must not be blank when provided" }
        require(maxResults == null || maxResults > 0) { "maxResults must be greater than 0 when provided" }
        require(!(section != null && query != null)) {
            "section and query cannot be used together in the same request"
        }
    }
}

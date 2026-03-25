package com.ashuchoudhury.newsscraper.core

import com.ashuchoudhury.newsscraper.exception.NewsScraperException
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.nio.charset.StandardCharsets
import java.time.Duration

class GoogleNewsHttpFetcher(
    private val client: HttpClient = HttpClient.newBuilder()
        .followRedirects(HttpClient.Redirect.NORMAL)
        .connectTimeout(Duration.ofSeconds(15))
        .build()
) : HttpFetcher {

    override fun get(url: String): String {
        val request = HttpRequest.newBuilder()
            .uri(URI.create(url))
            .timeout(Duration.ofSeconds(30))
            .header("User-Agent", DEFAULT_USER_AGENT)
            .header("Accept", "application/rss+xml, application/xml, text/xml, text/html")
            .GET()
            .build()

        return send(request, "GET $url")
    }

    override fun postForm(
        url: String,
        body: String,
        headers: Map<String, String>
    ): String {
        val requestBuilder = HttpRequest.newBuilder()
            .uri(URI.create(url))
            .timeout(Duration.ofSeconds(30))
            .header("User-Agent", DEFAULT_USER_AGENT)
            .header("Content-Type", "application/x-www-form-urlencoded;charset=UTF-8")
            .POST(HttpRequest.BodyPublishers.ofString(body, StandardCharsets.UTF_8))

        headers.forEach { (name, value) ->
            requestBuilder.header(name, value)
        }

        return send(requestBuilder.build(), "POST $url")
    }

    private fun send(request: HttpRequest, description: String): String {
        val response = try {
            client.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8))
        } catch (exception: Exception) {
            throw NewsScraperException("Failed to execute $description", exception)
        }

        if (response.statusCode() !in 200..299) {
            throw NewsScraperException("$description failed with HTTP ${response.statusCode()}")
        }

        return response.body()
    }

    private companion object {
        const val DEFAULT_USER_AGENT: String =
            "news-scraper-google/1.0 (+https://news.google.com)"
    }
}

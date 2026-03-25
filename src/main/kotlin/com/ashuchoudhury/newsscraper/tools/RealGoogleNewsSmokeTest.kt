package com.ashuchoudhury.newsscraper.tools

import com.ashuchoudhury.newsscraper.NewsScraper
import com.ashuchoudhury.newsscraper.exception.NewsScraperException
import com.ashuchoudhury.newsscraper.model.GoogleNewsSection

fun main() {
    val scraper = NewsScraper()

    println("Running live Google News smoke test...")
    println("This uses the real network and real publisher pages.")
    println()

    val headlines = scraper.getTopHeadlines(
        language = "en",
        country = "US",
        maxResults = 5
    )

    println("Top headlines fetched: ${headlines.size}")
    println()

    headlines.forEachIndexed { index, item ->
        println("${index + 1}. ${item.title}")
        println("   Source: ${item.source ?: "Unknown"}")
        println("   Link: ${item.link}")
        println("   Published: ${item.publishedAt ?: "Unknown"}")
        println()
    }

    val business = scraper.getBySection(
        section = GoogleNewsSection.BUSINESS,
        language = "en",
        country = "US",
        maxResults = 3
    )

    println("Business section fetched: ${business.size}")
    business.forEachIndexed { index, item ->
        println("   ${index + 1}. ${item.title}")
    }
    println()

    if (headlines.isEmpty()) {
        error("No headlines were returned from Google News.")
    }

    println("Trying full-content extraction against live publisher pages...")
    println()

    var success = false

    for (headline in headlines) {
        println("Attempting: ${headline.title}")

        try {
            val fullArticle = scraper.getFullNewsItem(headline)

            println("Resolved URL: ${fullArticle.resolvedUrl}")
            println("Author: ${fullArticle.author ?: "Unknown"}")
            println("Image URL: ${fullArticle.imageUrl ?: "None"}")
            println()
            println("Extracted content preview:")
            println(fullArticle.content.take(1500))
            println()
            println("Smoke test completed successfully.")
            success = true
            break
        } catch (exception: NewsScraperException) {
            println("Failed for this headline: ${exception.message}")
            println()
        }
    }

    if (!success) {
        error("Live smoke test could not extract a full article from the attempted headlines.")
    }
}

package com.ashuchoudhury.newsscraper.parser

import com.ashuchoudhury.newsscraper.exception.NewsScraperException
import org.jsoup.Jsoup
import org.jsoup.nodes.Document
import org.jsoup.nodes.Element

data class ParsedArticle(
    val resolvedUrl: String,
    val content: String,
    val author: String?,
    val imageUrl: String?
)

object ArticleParser {

    fun parse(html: String, sourceUrl: String): ParsedArticle {
        val document = try {
            Jsoup.parse(html, sourceUrl)
        } catch (exception: Exception) {
            throw NewsScraperException("Failed to parse article HTML", exception)
        }

        val content = extractContent(document)
        if (content.isBlank()) {
            throw NewsScraperException("Unable to extract article content from $sourceUrl")
        }

        return ParsedArticle(
            resolvedUrl = resolveUrl(document),
            content = content,
            author = extractAuthor(document),
            imageUrl = extractImageUrl(document)
        )
    }

    private fun resolveUrl(document: Document): String {
        return document.selectFirst("link[rel=canonical]")?.absUrl("href")
            ?.takeIf { it.isNotBlank() }
            ?: document.location()
    }

    private fun extractContent(document: Document): String {
        val container = articleContainer(document)
        val paragraphs = container.select("p")
            .map { it.text().trim() }
            .filter { it.length >= MIN_PARAGRAPH_LENGTH }

        if (paragraphs.isNotEmpty()) {
            return paragraphs.joinToString(separator = "\n\n")
        }

        val fallbackText = container.text()
            .replace(Regex("\\s+"), " ")
            .trim()

        return fallbackText
    }

    private fun articleContainer(document: Document): Element {
        val selectors = listOf(
            "article",
            "main article",
            "main",
            "[role=main]",
            ".article-content",
            ".post-content",
            ".entry-content",
            ".story-body",
            ".article-body",
            ".content"
        )

        return selectors.firstNotNullOfOrNull { selector ->
            document.selectFirst(selector)?.takeIf { it.text().isNotBlank() }
        } ?: document.body()
    }

    private fun extractAuthor(document: Document): String? {
        return metaContent(document, "meta[name=author]", "content")
            ?: metaContent(document, "meta[property=article:author]", "content")
            ?: document.selectFirst("[rel=author]")?.text()?.trim()?.takeIf { it.isNotBlank() }
    }

    private fun extractImageUrl(document: Document): String? {
        return metaContent(document, "meta[property=og:image]", "content")
            ?: metaContent(document, "meta[name=twitter:image]", "content")
    }

    private fun metaContent(document: Document, selector: String, attribute: String): String? {
        return document.selectFirst(selector)
            ?.attr(attribute)
            ?.trim()
            ?.takeIf { it.isNotBlank() }
    }

    private const val MIN_PARAGRAPH_LENGTH: Int = 30
}

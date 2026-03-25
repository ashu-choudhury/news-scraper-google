package com.ashuchoudhury.newsscraper.parser

import com.ashuchoudhury.newsscraper.exception.NewsScraperException
import com.ashuchoudhury.newsscraper.model.NewsItem
import org.w3c.dom.Element
import java.io.ByteArrayInputStream
import java.nio.charset.StandardCharsets
import java.time.Instant
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import javax.xml.XMLConstants
import javax.xml.parsers.DocumentBuilderFactory

object RssParser {

    fun parse(xml: String): List<NewsItem> {
        val document = try {
            val factory = DocumentBuilderFactory.newInstance().apply {
                isNamespaceAware = false
                setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true)
                setFeature("http://apache.org/xml/features/disallow-doctype-decl", true)
                setFeature("http://xml.org/sax/features/external-general-entities", false)
                setFeature("http://xml.org/sax/features/external-parameter-entities", false)
            }

            val builder = factory.newDocumentBuilder()
            builder.parse(ByteArrayInputStream(xml.toByteArray(StandardCharsets.UTF_8)))
        } catch (exception: Exception) {
            throw NewsScraperException("Failed to parse Google News RSS response", exception)
        }

        val items = document.getElementsByTagName("item")

        return buildList {
            for (index in 0 until items.length) {
                val element = items.item(index) as? Element ?: continue
                val title = element.childText("title")?.trim().orEmpty()
                val link = element.childText("link")?.trim().orEmpty()

                if (title.isBlank() || link.isBlank()) {
                    continue
                }

                add(
                    NewsItem(
                        title = title,
                        link = link,
                        source = element.childText("source")?.trim(),
                        description = element.childText("description")?.trim(),
                        publishedAt = parsePublishedAt(element.childText("pubDate"))
                    )
                )
            }
        }
    }

    private fun Element.childText(tagName: String): String? {
        val nodeList = getElementsByTagName(tagName)
        if (nodeList.length == 0) {
            return null
        }
        return nodeList.item(0)?.textContent
    }

    private fun parsePublishedAt(value: String?): Instant? {
        if (value.isNullOrBlank()) {
            return null
        }

        return runCatching {
            ZonedDateTime.parse(value.trim(), DateTimeFormatter.RFC_1123_DATE_TIME).toInstant()
        }.getOrNull()
    }
}

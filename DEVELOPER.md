# Developer Notes

## Overview

`news-scraper-google` is a Kotlin/JVM library that:

1. Fetches Google News RSS feeds
2. Parses headline metadata into `NewsItem`
3. Resolves Google News wrapper links into publisher URLs
4. Fetches publisher pages
5. Extracts full article content into `FullNewsItem`

## Key Components

### Core

- `GoogleNewsHttpFetcher`
  Handles `GET` and form `POST` requests.

- `HttpFetcher`
  Abstraction used for testing and mocking network behavior.

### API

- `GoogleNewsService`
  Main internal service for feed retrieval and full-article resolution.

- `GoogleNewsUrlDecoder`
  Resolves Google News wrapper URLs using Google's article resolution flow.

### Parsing

- `RssParser`
  Parses Google News RSS XML.

- `ArticleParser`
  Extracts article content from publisher HTML pages using Jsoup.

### Public API

- `NewsScraper`
  Main user-facing entry point.

## Real-World Constraints

- Google News wrapper URLs are not always the publisher URL
- Some publishers return `403` or paywalled HTML
- HTML structures vary widely by site
- Real smoke tests should expect mixed outcomes across publishers

## Local Commands

Build:

```powershell
.\gradlew build --console plain
```

Unit tests:

```powershell
.\gradlew test --console plain
```

Real smoke test:

```powershell
.\gradlew runRealSmokeTest --console plain
```

## When Updating the Article Flow

- Check whether Google wrapper decoding still works
- Confirm the decoded publisher URL is valid
- Test against at least one real publisher page
- Avoid assuming one HTML selector works across all sites

## Release Notes Guidance

If you change:

- public method signatures: update `README.md`
- behavior of live extraction: update `README.md` and `CHANGELOG.md`
- development flow: update `CONTRIBUTING.md` and this file

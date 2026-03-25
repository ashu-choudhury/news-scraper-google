# Contributing

Thanks for contributing to `news-scraper-google`.

## Development Setup

1. Install JDK 21
2. Clone the repository
3. Run:

```powershell
.\gradlew build
```

## Before Opening a Pull Request

- Run `.\gradlew test --console plain`
- If you changed live-network behavior, also run `.\gradlew runRealSmokeTest --console plain`
- Update `README.md` if the public API changed
- Add or update tests for the changed behavior

## Coding Guidelines

- Keep the public API small and predictable
- Prefer clear, dependency-light Kotlin code
- Preserve library behavior for both mocked tests and real Google News usage
- Handle network and parsing failures explicitly
- Avoid adding site-specific hacks unless they clearly improve reliability

## Documentation Guidelines

- Keep usage examples runnable
- Document limitations honestly, especially publisher blocking and paywalls
- Update both developer docs and README when workflows change

## Pull Request Checklist

- The feature or fix is described clearly
- Tests are included or updated
- Public API changes are documented
- The change has been verified locally

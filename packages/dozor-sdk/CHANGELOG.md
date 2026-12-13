# Changelog

All notable changes to this package will be documented in this file.

The format is based on Keep a Changelog and this project follows Semantic Versioning.

## [Unreleased]

### Changed

- Updated development tooling to TypeScript 7, Biome 2, `vitest@5` and `@vitest/coverage-v8@5`.
- Type declarations are now emitted by `tsc` as one `.d.ts` file per module (`dist/index.d.ts` and its imports) instead of a bundled file, because TypeScript 7.0 ships no compiler API for `tsup --dts`. The entry points and exported types are unchanged.

## [0.1.1] - 2026-03-07

### Changed

- Updated test tooling to `vitest@4` and `@vitest/coverage-v8@4`.
- Added workflow run summaries for CI, integration, and publish pipelines.
- Added package metadata required for npm provenance publishing.

## [0.1.0] - 2026-03-07

### Added

- Initial `@yome-network/dozor-sdk` release.
- Typed client for Dozor signal ingestion (`DozorClient`).
- Runtime request/response validation using Zod.
- Pluggable transport interface with first HTTP transport implementation.
- Typed error model (`DozorValidationError`, `DozorTransportError`, `DozorProtocolError`).
- Retry policy for transient transport failures.
- Client hooks (`onRequest`, `onResponse`, `onError`).
- Optional logger injection and request payload redaction for observability.
- Unit tests, coverage thresholds, integration-test entrypoint.

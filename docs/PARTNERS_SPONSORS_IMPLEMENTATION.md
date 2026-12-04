# Partners & Sponsors implementation

## Feature

Home's Partners & Sponsors section and quick-access row open the same nested directory without changing the five bottom-navigation destinations. Home previews up to three entries from the shared catalog and provides a view-all action. The directory supports case-insensitive text search and source-supported category filtering. Selecting a row opens organization details with its published description, source pages, and any source notes. Missing descriptions and official links are stated as unavailable. A neutral Phosphor storefront icon is used because no verified logo assets were supplied.

## Data and persistence

The nine source-verified organizations are bundled in `app/src/main/assets/cyberweek_2026_partners.json`. `PartnerCatalogSource` loads and parses this immutable content once; Home and the directory use the same `PartnerCatalog`. The only supported classification is Partner. There are zero explicitly listed sponsors. No Room entity or schema migration was needed because event listings are static and no user-entered partner data is stored.

## Verification

Focused JVM tests cover parser field mapping, omitted unverified links, combined search/category filtering, and empty/no-match results. The checked-in asset was independently checked for nine records. Build and test results are recorded in the Phase 7 development log.

## Limits

The app contains no backend, remote update path, verified logos, sponsor tiers, or official partner links. Source transcription anomalies are documented in `PARTNERS_SPONSORS_SOURCE_VALIDATION.md`.

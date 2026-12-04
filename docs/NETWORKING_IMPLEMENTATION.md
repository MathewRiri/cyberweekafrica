# Phase 5 — Networking and QR connections

## Screens and navigation

The existing Social bottom destination opens Networking. Its flow includes the networking home, profile editor, personal QR, QR scanner, connection confirmation, searchable connections, and connection details. Agenda sessions open in the existing Agenda destination using their existing session IDs. The bottom bar remains Home, Agenda, Assistant, Questions, and Social.

## Profile and consent

The local profile requires a name; title, organisation, interests, introduction, professional email, and website/LinkedIn URL are optional. Email and HTTP(S) URL values are validated before saving. Each profile field has an explicit “Include in QR” control, with name required. The app does not create or assume attendee details. Removing the profile also removes locally saved connections.

## QR payload v1

QR data is UTF-8 JSON with exactly this envelope:

```json
{
  "type": "cyberweek-networking",
  "version": 1,
  "profile": {
    "fullName": "Attendee-selected name",
    "organisation": "Only when selected as public"
  }
}
```

`profile` may contain only `fullName`, `professionalTitle`, `organisation`, `interests`, `introduction`, `email`, and `website`. Optional fields appear only when the attendee selected them as public and supplied a value. Unknown envelope/profile keys, wrong types, missing names, malformed JSON, unsupported versions, payloads over 2700 UTF-8 bytes, fields over 1000 characters, and invalid included URLs are rejected. The payload limit stays within reliable QR capacity. The parser does not accept arbitrary QR URL formats. URLs in a valid shared profile are displayed as text; the app does not open them.

The receiving device derives a stable SHA-256 ID from the normalized name, organisation, and email fields. Room inserts use `IGNORE`; a duplicate is shown as already connected. The receiving attendee sees the decoded fields and must confirm before the row is saved.

## Local storage and privacy

The feature adds `networking_profile` and `networking_connections` to the existing `my-agenda.db`. Database version 1→2 creates these tables without deleting or rewriting `saved_agenda_sessions`. Profile and connection deletion is local. The QR PNG uses a private cache directory exposed only through a temporary FileProvider sharing grant.

Camera permission is requested only after Start camera is tapped. CameraX provides the preview, and ZXing checks image frames. The manual payload paste field remains available if camera permission or hardware is unavailable. No password, authentication token, app/device identifier, device metadata, or other private identifier is included. Networking data is not synchronized, verified, or sent to a server.

## Programme integration

Networking previews filter the existing `AgendaProgramSource` list for entries whose published title contains “network”. They include existing arrival/registration networking, networking/exhibition breaks, lunch networking, and tea/networking rows where present. Each item routes to its original Agenda detail; the networking feature does not maintain a second schedule. Dates and times remain exactly as published, including any source timing gaps or overlaps.

## Future backend integration

A future service would need an explicit opt-in synchronization design, transport security, account/session policy if accounts are introduced, consent and revocation semantics, server-side access controls, retention/deletion rules, conflict handling, and migration/versioning for shared profile and connection data. Current IDs are local duplicate keys, not verified identities. A backend must not interpret a QR scan as proof of identity, and existing local records should be migrated explicitly rather than silently replaced.

## Verification notes

Payload encoding/decoding and malformed/unsupported payload checks have JVM unit tests. Room profile/connection persistence and duplicate handling have an instrumentation test, but it could not be executed in the available environment because Gradle reported no connected devices. Camera permission UI and camera operation, as well as rendered light/dark and screen-size checks, remain unverified on a device; see the Phase 5 development log.

## Phase 13 update

Fresh installs now require this existing local profile before the main app shell; only Name is required. The required editor cannot be skipped or backed out of. Install/update timestamp evaluation leaves the gate off for existing upgrades, and an existing Room profile satisfies it. Deleting the profile on a fresh-install lineage returns the user to required setup; elsewhere the Networking QR view provides a create-profile path. Social displays the latest consent-filtered personal QR and provides share image, copy profile, edit, QR details and scan actions. The Networking programme list was removed while central Agenda records remain unchanged. My Connections displays the local profile name/count, filters and orders newest first, shows saved payload fields, retains detail/removal actions, and derives initials from the saved name. Room remains version 3 with no migration.

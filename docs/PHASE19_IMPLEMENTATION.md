# Phase 19 implementation

## Splash logo

The existing `drawable-nodpi/cyberweek_africa_logo.png` was inspected and is a 1500×1500 RGBA image with transparent pixels. Its artwork was retained unchanged. The splash no longer places the image inside an opaque Material surface, so its transparent areas reveal the existing `splash_background.jpg` photo. The photo asset was not changed.

## QR sharing consent

Profile creation and editing now show one switch beneath the profile fields and social links. Full names remain required in the QR. When enabled, the saved QR includes only non-empty supported profile details; this includes email, bio, and social links, so enabling it is explicit. It never includes authentication data or credentials. QR rendering continues to use the latest Room profile.

Room schema v5 adds nullable `shareAllFieldsInQr`. The 4→5 migration leaves this column NULL for existing profiles. NULL retains the original `publicFields` behavior exactly until the user changes the switch. Saving an untouched legacy profile keeps NULL and its old approvals. Turning the switch off narrows sharing to the required name. Enabling full sharing from a legacy partial-consent state requires a confirmation that names the broader fields. New profiles default to name-only. Existing QR v1/v2 decoding and the v2 output format remain compatible.

## Chat foundation

The existing Firebase Auth/Firestore SDK setup and `FirebaseBackendRepository` remain the only remote-data foundation. The repository supplies authenticated-user-scoped collection references and error mapping, but there are no direct-message models or read/write operations, sign-in flow, accepted-connection verification, or Firestore rules in this workspace. Firebase Console provider/database/rules status could not be verified. Chat therefore remains a no-send unavailable state and explicitly says messages cannot be sent. No accounts, messages, connections, or local profile data are uploaded. No rules were created or deployed.

Before live direct messages can be implemented, configure and verify an approved Firebase Authentication provider, Firestore database, and restrictive rules that validate both-sided accepted connections, conversation membership, and sender identity. Add emulator tests for those rules before any production use. The client must never contain privileged credentials.

## KICC Amphitheatre map

The event brochure only identifies KICC-Nairobi and provides no venue directions or floor plan. KICC's official Amphitheater page names the Amphitheatre and describes its location on the 2nd and 3rd floors; KICC's official contact page gives Harambee Avenue, Nairobi. The drawer now includes a “KICC Amphitheatre map” screen that shows the verified venue name/address and opens a Maps web search. The app bar and system Back return to the previous app screen. It does not add coordinates, an embedded map, directions, or a paid Maps SDK/API key.

Sources: [KICC Amphitheater](https://kicc.co.ke/amphitheater/) and [KICC contact page](https://kicc.co.ke/contact-us/).

## App version

The Android `versionName` is `1.1.16` and `versionCode` advances from 1 to 2. User-facing About and Account & Profile labels format the version as `V1.1.16`.

## Validation

Focused source coverage checks QR payload consent and blank-field omission, legacy consent round-tripping, displayed version formatting, venue search content, logo transparency/background dimensions, switch interaction and expansion confirmation, and the unavailable Chat screen. See `PHASE19_VALIDATION.md` for build, test, emulator, and device results.

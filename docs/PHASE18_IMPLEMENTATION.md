# Phase 18 implementation

## Chat navigation and screen

Chat was added after Social in the floating bottom navigation and routes directly to the existing Chat Room screen. It is one destination and does not also appear in the side menu. Gallery remains available once from the side menu. The Chat Room shows an unavailable state that says sending messages is not connected. Repository and project configuration inspection found no messaging service, backend, or message repository. There are no send controls, sample users, messages, unread counts, or online indicators.

## Account & Profile and App Settings

Account & Profile now focuses on saved local profile details, profile creation/editing, QR access, Networking/connection access, Agenda, Questions/help, and local profile cleanup. The Profile Visibility information panel was removed. Appearance, Notifications access, notification history cleanup, preference reset, and replay-introduction controls are displayed in the existing App Settings page. App Settings remains available in the global side menu. Notification behavior continues to use the existing repository and screen.

## Profile fields and social links

The existing profile editor is used for both first-time creation and later edits. Labels now read Full names, Organization name, Email, Role, and Bio. Existing Professional interests are retained and editable. Role maps to `professionalTitle`; Organization name maps to `organisation`; Bio maps to `introduction`. Multiple social links have Add link and Remove controls.

Room version 4 adds serialized `socialLinks` values to profile and saved connection records. Migration 3→4 adds default empty values and leaves existing website, profile fields, connections, and consent strings unchanged. The editor presents an existing website value in the social-links list and maps its prior public consent to the new Social links choice, so attendees can edit that saved value without losing it.

Individual QR checkboxes were removed from beside the profile fields. A QR sharing section follows the profile fields and social links. Full names are always included. Organization, Email, Role, Professional interests, Bio, and Social links require explicit consent. Email, Bio, and Social links are not added to the QR unless selected. QR payload version 2 supports a list of approved social links; version 1 QR codes with the existing website field remain readable. Existing QR generation, copy, share, and latest-saved-profile behavior remain.

## Data sources and limitations

Profiles and saved connections still come from the local Room DAO. The existing model fields are reused; no sample attendee data was introduced. Chat remains unavailable until a shared messaging service is configured. Profiles and connections are still local, unverified, and unsynced.

## Verification

Focused coverage checks Chat selection and empty state, Gallery drawer access, profile/settings content, profile form fields and Add link, explicit QR consent, backward-compatible QR decoding, migration preservation, and QR payload privacy. Build and device results are recorded in [PHASE18_VALIDATION.md](PHASE18_VALIDATION.md).

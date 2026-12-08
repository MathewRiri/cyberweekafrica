# Phase 17 implementation

## Navigation

Gallery remains the single `AppDestination.GALLERY` route and opens from the global drawer. The floating bottom bar now renders Home, Agenda, Questions, and Social in their previous relative order and keeps their current labels, selection behavior, sizing, and insets. Chat Room appears once in the drawer and uses the shared app shell back button and hamburger.

## Profile

The Account & Profile hub continues to observe the saved local Room networking profile, connections, saved Agenda sessions, theme preference, and notification repository. Existing profile editing and back labels, consent-filtered QR display and actions, explicit public/private field summary, notification preferences, Agenda link, and local data controls remain. Questions & help links to the existing Questions destination. App version comes from the installed package metadata. No account, account switching, password, authentication, logout, invented profile fields, or invented personal details were added. A missing profile still has an explicit create-profile state; unavailable title and organization are not filled with example data.

## Networking and connections

Removed the Social/CyberWeek heading, icon, title, and description block from the Networking landing page. QR display, privacy guidance, share/copy/edit/details actions, scanning, profile editing, connection storage, detail, removal, newest-first ordering, and local empty states remain. “My connections” stays as the screen title. A labeled search icon on its row expands the existing local connection filter; the close icon clears and closes the query, and the field clear action clears the query while remaining open.

## Chat Room

Repository and source inspection found no messaging service, messaging backend, message repository, or approved integration. Chat Room therefore displays an honest “not connected yet” state. It includes no compose/send controls, fake contacts, conversations, message history, unread count, or online status. No dependency, credential, or backend was added.

## Data and verification

All profile and connection content comes from the app’s existing local Room networking DAO. Theme, notification, and Agenda values remain from their existing repositories. Chat has no data source because no chat service is configured. Focused tests cover bottom destination order, drawer Gallery/Chat entries, saved profile display and excluded options, QR privacy, connection search interaction, and the unavailable chat state. Results are recorded in [PHASE17_VALIDATION.md](PHASE17_VALIDATION.md).

## Remaining limitations

Messaging requires a verified service and explicit project configuration. Profiles and connections remain local to one device and are not verified or synced. Gallery collections continue to open through the existing external collection actions.

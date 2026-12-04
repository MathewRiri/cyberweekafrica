# Phase 11 — Onboarding, navigation and app guidance

## Startup flow

`OnboardingRepository` stores a compact `OnboardingState` JSON value in app-private SharedPreferences (`onboarding_state_v1`). On first startup it compares package `firstInstallTime` and `lastUpdateTime`. A difference greater than one minute marks the install as an existing-app upgrade and records onboarding as skipped, so prior users are not forced into a new introduction. A fresh install enters onboarding. Completion and Skip persist independently; unfinished onboarding resumes after restart.

The flow has a branded welcome screen followed by six short pages: Discover the Event, Explore the Agenda, Connect with Attendees, Explore the Exhibition, Your Event Assistant, and Find Everything Easily. It has forward/back controls, progress marks, a global Skip action, and system Back returns to the preceding page. The supplied logo is bundled at `app/src/main/res/drawable-nodpi/cyberweek_africa_logo.png` and appears in Welcome, About and the drawer.

After a completed (not skipped) introduction, users may optionally set up a local networking profile if one does not already exist. The existing Networking `ProfileEditor`, `NetworkingDao`, Room row, field visibility controls and QR workflow are reused. Skip is persisted. The profile remains optional and is not a verified identity. If a profile exists, the profile introduction is marked complete without showing a prompt.

The following optional screen explains local Agenda reminders and when notification permission may be requested. It does not request permission itself. Its action opens the existing Notifications screen; Android permission is still requested only when the user enables a notification feature there. Skip is persisted. Camera permission is not requested during onboarding; scanning guidance explains that camera is used only to scan attendee networking QR codes and permission is requested when scanning starts.

## Global navigation drawer

`GlobalNavigationDrawer` wraps the existing app shell in Material 3 `ModalNavigationDrawer`. The Home header now has one 48 dp hamburger menu control instead of separate notification and profile controls. The drawer uses the app theme, logo, section labels, scrollable menu items and the existing notification repository's live unread count. Material drawer state handles system Back first; item selection closes the drawer before changing the existing route.

Menu sections and destinations:

- **Account:** Account & Profile → existing Account hub; Notifications → existing notification screen.
- **Explore the Event:** Speakers → existing nested speaker directory in Agenda; Partners & Sponsors → existing Home flow; Exhibition Centre → existing Home flow; Networking Programme → existing Social experience.
- **App:** FAQ & Event Information → existing local FAQ/Event Assistant; App Settings → the settings section within Account; About CyberWeek Africa → About screen.

No primary bottom destination is added or removed. The bottom bar remains Home, Agenda, Assistant, Questions and Social. The hamburger is visible on Home. The drawer itself remains swipe-openable on other screens; feature-specific headers are not replaced with a second hamburger control. Existing destination switching is reused, so choosing a menu item does not create a second copy of a screen.

## First-use guidance and replay

Home shows a compact, dismissible tip explaining the five bottom destinations, hamburger menu, session saving and My Agenda. Its dismissal is persisted in `OnboardingState`. Account & Profile includes “Replay the introduction”; replay changes only onboarding progress flags. It does not reset profile, connections, Agenda, notification history/settings, theme, stamp data or catalogues. The optional profile and notification education retain their own completion state, so replay does not automatically recreate a profile or reset notification preferences.

## About information

About shows the app name, app version from `PackageInfo`, a short local-companion description, and verified brochure details: 27–30 October 2026, KICC Nairobi, and “Cyber Threat Intelligence in the Age of AI.” No copyright owner, event contact, policy URL or terms link was supplied for this app; none is invented or made clickable.

## Persistence and boundaries

Onboarding and guidance use SharedPreferences only. No Room entity, version, or migration changed. Profile setup continues to use existing Room networking persistence. Theme, notification state and saved Agenda remain in their existing stores. No authentication, remote calls, or extra Android permissions were added. Existing notification permission and QR camera permission flows remain in their respective features.

## Verification

Unit coverage includes fresh install, completion, skip, upgrade bypass, profile-exists behavior, optional profile and notification education, replay state, drawer categories/routes, badge count/hide behavior, and the unchanged five bottom destinations. Android Compose tests cover the single Home menu button, drawer selection/close, unread badge, and system Back behavior; compile/device results are in `ONBOARDING_VALIDATION.md`.

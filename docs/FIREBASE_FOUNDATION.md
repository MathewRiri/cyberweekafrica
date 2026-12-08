# Firebase backend foundation

## Android setup

The Google Services Gradle plugin is configured at version `4.6.0`. Firebase Auth `25.0.0` selected by BoM `35.2.0` requires Kotlin metadata `2.4.0`, which the app's pinned Kotlin `2.2.10` compiler cannot read. To keep the app's Kotlin version unchanged, the integration uses Firebase Android BoM `34.19.0`, which maps Auth to `24.2.0`, and the main `firebase-auth` and `firebase-firestore` modules. No `-ktx`, Analytics, Messaging, Functions, or other Firebase products were added.

`app/google-services.json` was present and parsed successfully. Its registered Android package matches the app's `applicationId`. The configuration file contents are not included in this document. The Google Services plugin processes the module file and Firebase initializes from that generated app configuration; no manual initialization code was added.

## Local integration layer

`FirebaseBackendRepository` is an SDK-only data layer outside Compose. It reads the current Firebase user ID and can resolve user-scoped Firestore collection references for `connectionRequests` and `conversations`. It requires an already signed-in user to build those paths. It does not sign in, create anonymous accounts, write documents, or observe/migrate/upload Room profiles and connections. Existing Room behavior remains local.

The shared Firebase call helper maps authentication, connectivity, permission, service, and unknown failures while retaining the original exception. Unit tests use paths and SDK exception values only; they do not contact a Firebase project or network.

## Firebase Console and security status

No `firebase.json`, `.firebaserc`, or local Firestore rules file was found in the repository. Firebase Console settings were not available for inspection. Therefore the enabled Authentication providers, Firestore database state, and deployed rules are unknown. No rules, cloud resources, billing, or Console settings were changed.

Before shared data is used, enable the chosen Authentication provider(s) and Firestore in the intended Firebase project, then review and deploy restrictive rules that require authentication, scope user documents to the authenticated UID, and restrict conversation reads/writes to participants. Do not enable access with open rules. Until that work is completed, this is an SDK foundation only and is not a production-ready chat backend. The collection references describe a possible future layout, not data that has been created.

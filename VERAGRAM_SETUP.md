# Veragram identity and credential migration

This fork is an unofficial derivative of Telegram for Android. Do not ship upstream application identifiers, API credentials, Firebase configuration, store IDs, or signing material in a Veragram release.

## Current upstream values found in the pinned baseline

### `TMessagesProj/src/main/java/org/telegram/messenger/BuildVars.java`

The inspected baseline contains:
- `APP_ID = 4` and the upstream Telegram `APP_HASH`.
- A Google SafetyNet API key.
- Google Play and Huawei store URLs.
- A Google OAuth client ID.
- A Huawei application ID.
- Telegram-specific SMS app hashes.
- Passkey/FPNV support flags marked as official-app-only.

These must be replaced with Veragram-owned values or disabled. Never copy Telegram's API hash or service credentials into Veragram.

## Planned safe configuration

- Read `VERAGRAM_API_ID` and `VERAGRAM_API_HASH` from the developer's untracked root `local.properties`.
- Inject them into the `TMessagesProj` library at build time through generated BuildConfig constants.
- Use safe empty/zero defaults for local development only, and add a build-time validation before any distributable release.
- Do not put API credentials in source files, README files, commits, issue reports, or chat messages.
- Remember: a Telegram API Hash embedded in a distributed APK can be extracted. Keeping it out of Git prevents accidental source leakage, but does not make it secret from APK recipients.

Example local-only entries (replace the placeholders locally; do not commit this file):

```properties
VERAGRAM_API_ID=YOUR_NUMERIC_API_ID
VERAGRAM_API_HASH=YOUR_API_HASH
```

The root `local.properties` is ignored by Git. If Android Studio already created this file, append the two entries rather than overwriting the SDK path.

## Current source changes

- `APP_PACKAGE` is set to `com.dikster.veragram`.
- Upstream Telegram API ID/Hash have been removed from `BuildVars.java`; the app reads local generated values instead.
- Upstream SafetyNet, Play Store, Huawei, Google OAuth and Telegram SMS app-hash identifiers have been cleared.
- The upstream Google Maps API key has been removed from both debug and release manifests. Maps need a Veragram-owned, package-restricted key before they can work.
- Upstream-only passkey/FPNV support and the built-in update check are disabled.
- Google Play Billing is marked unavailable until Veragram's own payment design is implemented.
- These changes have not yet been Gradle-compiled or device-tested.

## Other services

- Firebase: use a Firebase project owned by Veragram and register Android application IDs matching the final Veragram package IDs. Keep `google-services.json` untracked. Push notifications are not configured or verified yet.
- Google Maps: create a Veragram-owned key, restrict it to the Veragram package name and signing certificate fingerprints, and keep it out of source control. Maps are not configured until then.
- Google sign-in / SafetyNet / Play Integrity: disable until Veragram has its own supported configuration and the integration is reviewed. Do not retain upstream client IDs or keys.
- Huawei services: disable until a Veragram Huawei app and credentials exist.
- SMS app hashes: remove upstream hard-coded hashes; verify the correct signing/package configuration before enabling SMS retriever optimizations.
- Passkeys and FPNV: keep disabled unless the required official-app eligibility is confirmed for the fork.
- Signing: create a separate Veragram keystore. Never commit it. Do not reuse a signing key from any previous client.

## Confirmed Veragram identity

- Android application ID: `com.dikster.veragram` (release), `com.dikster.veragram.beta` (debug), and `com.dikster.veragram.web` (standalone).
- Display name: `Veragram`.
- Keep this application ID stable after the first public release; it affects Firebase registration, OAuth configuration, install identity, and update compatibility.

## Build status

No Gradle sync, build, device test, or APK generation has been performed. Automatic APK builds remain disabled.

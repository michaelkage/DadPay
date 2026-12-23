# DadPay Implementation Blueprint

## Product objective

DadPay is a native, offline-first Android USSD dialer for a parent who needs large, high-contrast controls and dependable SIM selection. It launches carrier USSD sessions; it does not implement banking authentication or hold money.

## Engineering constraints

- Kotlin 2.0+
- Jetpack Compose and Material 3
- Navigation Compose
- Preferences DataStore with kotlinx.serialization JSON
- Android Telecom and Telephony APIs
- Minimum API 26; target API 35
- No Hilt, Room, networking SDK, backend, SMS access, contacts access, or banking PIN handling

## Milestones

1. **Native project foundation** — establish Gradle, manifest, app namespace, SDK levels and minimal dependencies.
2. **Local data model** — define serializable beneficiaries, bank types, transaction modes and SIM metadata.
3. **Offline preferences** — persist beneficiary JSON and the preferred subscription ID with atomic DataStore edits.
4. **USSD command engine** — centralize shortcode construction and validate amounts and account numbers.
5. **Telephony permission handling** — request only CALL_PHONE and READ_PHONE_STATE at runtime.
6. **Dual-SIM discovery** — enumerate active subscriptions and display slot/carrier labels.
7. **SIM-aware call routing** — resolve subscription IDs to call-capable PhoneAccountHandles when the public Android API permits it.
8. **URI-safe USSD dialing** — encode hash characters and launch ACTION_CALL without reading or handling PIN input.
9. **Accessible design system** — implement the specified palette and large typography scale.
10. **Reusable controls** — provide oversized buttons, outlined choices and consistent screen headers.
11. **Home dashboard** — expose Send Money, Buy Data, Top Up Kuda and Check Balance.
12. **Recipient management** — support saved beneficiaries and unsaved one-time recipients.
13. **Amount entry** — format Naira amounts with grouping and provide four quick-amount actions.
14. **Setup and handover** — configure permissions and preferred SIM, and add/remove saved beneficiaries.
15. **Navigation integration** — wire the five screens with compact typed transaction routes.
16. **Build verification automation** — run Gradle unit tests and assemble a debug APK on GitHub Actions.

## Banking and platform limitations

- GTBank shortcodes are centralized in UssdEngine. Carrier menus, fees, limits and acceptance are controlled by GTBank and the mobile operator.
- The Kuda biller code 416 is retained because it is in the supplied requirements, but is explicitly unverified. Confirm it with GTBank before real use.
- The public PhoneAccountHandle-to-subscription mapping API is available from Android API 30. On API 26–29, DadPay only accepts an exact numeric account-ID match and otherwise falls back to Android's default outgoing SIM.
- An ACTION_CALL launch result confirms only that Android accepted the intent, not that a transaction succeeded.

## Security boundary

DadPay never asks for, stores, logs or reads a banking PIN, OTP or password. The carrier's native USSD dialog owns the interactive authentication flow. No internet permission is declared.

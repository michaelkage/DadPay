# DadPay architecture and code walkthrough

This document is intentionally written for a reviewer who wants to understand the implementation rather than trust a description of it. It describes what each source file owns, where data moves, which Android APIs are called and where the app stops.

## 1. System boundary

DadPay is a client-only Android app. It has no server, payment processor, banking API client, account-name lookup service or remote beneficiary database.

The application prepares a USSD string and launches Android's phone interface. The carrier and bank then own the USSD session. DadPay does not observe the PIN prompt or determine whether a transaction was accepted.

```text
DadPay UI
  | user-entered recipient and amount
  v
UssdEngine
  | validated USSD text
  v
SimRouter
  | Android ACTION_CALL + optional PhoneAccountHandle
  v
Android Telephony / carrier USSD UI
  | network session
  v
Mobile operator and GTBank
```

The arrow from Android to the carrier/bank is an operating-system hand-off. It is not an API connection controlled by DadPay.

## 2. Repository layout

```text
DadPay/
├── .github/workflows/
│   ├── android.yml
│   ├── pages.yml
│   └── release.yml
├── app/
│   ├── build.gradle.kts
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml
│       │   └── java/com/dadpay/
│       │       ├── MainActivity.kt
│       │       ├── data/
│       │       │   └── PreferencesRepository.kt
│       │       ├── diagnostics/
│       │       │   └── ConnectivityProbe.kt
│       │       ├── models/
│       │       │   └── Models.kt
│       │       ├── telecom/
│       │       │   ├── CarrierDataBalance.kt
│       │       │   ├── SimRouter.kt
│       │       │   ├── SimRoutingPolicy.kt
│       │       │   └── UssdEngine.kt
│       │       └── ui/
│       │           ├── components/
│       │           │   ├── BigButtons.kt
│       │           │   ├── DataBalanceShortcutsCard.kt
│       │           │   └── ServiceStatusCard.kt
│       │           ├── screens/
│       │           │   ├── AmountScreen.kt
│       │           │   ├── BeneficiaryScreen.kt
│       │           │   ├── HomeScreen.kt
│       │           │   ├── NewRecipientScreen.kt
│       │           │   └── SetupScreen.kt
│       │           └── theme/
│       │               ├── Color.kt
│       │               ├── Theme.kt
│       │               └── Type.kt
│       └── test/java/com/dadpay/telecom/
│           ├── CarrierDataBalanceTest.kt
│           ├── SimRoutingPolicyTest.kt
│           └── UssdEngineTest.kt
├── docs/
│   ├── ARCHITECTURE.md
│   └── index.html
├── BLUEPRINT.md
├── LICENSE
├── README.md
└── RELEASE.md
```

## 3. Kotlin source files

### Application and navigation

**`MainActivity.kt`**
- Android launches `MainActivity` as the application entry point.
- `onCreate` installs the Compose content and DadPay theme.
- `DadPayApp` creates the navigation controller and a `PreferencesRepository`.
- It observes beneficiary and preferred-SIM flows from DataStore.
- It checks runtime phone permissions and refreshes SIM information after the permission dialog returns.
- It defines the `dial` function used by screens. That function calls `SimRouter.dialUssd` and displays a user-facing message for permission failure, missing phone handler, general failure or a requested SIM that Android could not apply.
- The Navigation Compose graph connects Home, Beneficiaries, New Recipient, Amount and Setup.
- The amount route passes a transaction mode and recipient information to the Amount screen. The screen calls `UssdEngine` to build the command and passes the result to `dial`.

This file coordinates components. It does not contain bank shortcode templates, persistence serialization or low-level SIM mapping logic.

### Local persistence and data models

**`data/PreferencesRepository.kt`**
- Creates one Preferences DataStore named `dadpay_preferences`.
- Defines two keys: beneficiary JSON and preferred SIM subscription ID.
- Uses kotlinx.serialization JSON to encode and decode the beneficiary list.
- Exposes both values as Kotlin Flows so Compose can observe changes.
- Uses DataStore `edit` transactions for save, add, delete and preferred-SIM updates.
- A malformed or incompatible beneficiary JSON value is treated as an empty list rather than crashing the UI.

DataStore stores data inside the app's private storage. There is no network sync or cloud backup service implemented here.

**`models/Models.kt`**
- `BankType` distinguishes GTBANK and OTHER_BANK.
- `Beneficiary` stores an ID, display name, account number and bank type. It is serializable for local JSON storage.
- `TransactionMode` identifies the type of command to construct.
- `SimInfo` is display metadata returned by Android's subscription APIs. It is not a credential.

### USSD construction and SIM routing

**`telecom/UssdEngine.kt`**
- Is the single location for transaction shortcode construction.
- Validates amounts and account numbers before creating a command.
- Chooses the correct GTBank or other-bank transfer template from the transaction mode.
- Keeps the unverified Kuda biller code explicit in the relevant branch.
- Does not launch calls, persist data or communicate with a bank.

**`telecom/SimRouter.kt`**
- Checks `CALL_PHONE` before trying to launch a call.
- Checks that the input looks like a USSD string before using it.
- Encodes the trailing `#` for a `tel:` URI.
- Reads active subscriptions only after `READ_PHONE_STATE` is granted.
- On API 30+, obtains call-capable `PhoneAccountHandle` objects from `TelecomManager` and compares their subscription IDs using the public `TelephonyManager.getSubscriptionId(handle)` API.
- Adds the phone-account extra only if a real match is found.
- If a match is unavailable, it leaves the extra out so Android applies its normal default-SIM behaviour.
- Returns a result describing whether the intent started and whether the preferred SIM was actually applied. This is not a carrier acceptance or transaction result.

**`telecom/SimRoutingPolicy.kt`**
- Contains a pure, Android-framework-independent decision: explicit account mapping can be attempted only when the SDK is at least 30, phone-state permission is present and a non-negative subscription ID was requested.
- It does not claim a matching account exists. `SimRouter` still has to query Telecom and find the matching handle.
- Keeping this small policy pure makes the version/permission/fallback rules testable in local JVM unit tests.

**Dual-SIM decision table**

| Android version | Public mapping available to DadPay | Behaviour |
|---|---|---|
| API 26–29 (Android 8–10) | No supported public subscription-to-phone-account mapping used by this app. | Do not guess; allow Android's default outgoing SIM. |
| API 30+ (Android 11+) | Yes, through `TelephonyManager.getSubscriptionId(PhoneAccountHandle)`. | Search call-capable accounts; attach only an exact matching account. |
| Any version, permission denied | No subscription inspection. | Cannot promise preferred-SIM routing; request permission in Setup. |
| API 30+, no matching account | Mapping API exists but no matching handle was found. | Do not attach a guessed account; Android default SIM fallback. |

A real device test is still required because OEM diallers and modem configurations vary.

**`telecom/CarrierDataBalance.kt`**
- Maps carrier-name strings containing MTN or Glo/Globacom to the corresponding configured USSD string.
- Returns no code for unknown carriers. It does not guess an Airtel or other operator code.

### Diagnostics

**`diagnostics/ConnectivityProbe.kt`**
- Opens a small HTTPS GET request to Android's commonly used connectivity-check endpoint.
- Uses four-second connection and read timeouts.
- Measures elapsed time with Android's monotonic `SystemClock.elapsedRealtime()`.
- Reports success only when the endpoint returns HTTP 204.
- Disconnects in a `finally` block.
- Does not download a speed-test payload, ping a bank or send transaction information.

**`ui/components/ServiceStatusCard.kt`**
- Observes Android's default network using `ConnectivityManager.registerDefaultNetworkCallback`.
- Displays whether Android considers that network validated for internet access.
- Runs `ConnectivityProbe` on `Dispatchers.IO` only after the user taps the probe button.
- Chooses the selected GTBank subscription for signal monitoring; when none is configured, it uses Android's default data subscription.
- Uses `TelephonyCallback.SignalStrengthsListener` on Android 12/API 31 and later.
- Uses the legacy `PhoneStateListener` only on API 26–30, where the modern callback is unavailable.
- Registers listeners in Compose `DisposableEffect` and unregisters them when the component leaves composition or its SIM selection changes.
- Shows an unavailable state when permission or the framework prevents a signal reading.
- Opens the 737 menu through a callback and asks the user to report one of three outcomes: menu appeared, error, or no response.

The manual 737 report is deliberately user-entered. DadPay does not have a reliable supported API to inspect the native USSD conversation. A reported menu appearance means only that a response was observed, not that a transaction succeeded.

**`ui/components/DataBalanceShortcutsCard.kt`**
- Filters discovered SIMs through `CarrierDataBalance`.
- Shows one shortcut for each detected supported SIM.
- Passes both the shortcode and that SIM's subscription ID to the routing callback.
- Does not parse the carrier's response or save a balance.

### UI components and screens

**`ui/components/BigButtons.kt`**
- Reusable high-visibility action and outlined controls.
- Centralises button sizing, neutral secondary surfaces and selected-state styling.

**`ui/screens/HomeScreen.kt`**
- Places SEND MONEY first, followed by BUY DATA, TOP UP KUDA and CHECK BALANCE.
- Groups service diagnostics and carrier data-balance shortcuts in a separate Phone & Network section below the banking actions.
- Receives actions as callbacks; it does not directly access Android Telecom.

**`ui/screens/BeneficiaryScreen.kt`**
- Displays saved beneficiaries and returns the selected beneficiary to the navigation coordinator.
- Does not construct or dial USSD.

**`ui/screens/NewRecipientScreen.kt`**
- Collects recipient name, account number and bank type.
- Passes validated screen values to the coordinator.
- Saving is performed by the repository through `MainActivity`, not by direct file access in the screen.

**`ui/screens/AmountScreen.kt`**
- Collects the amount and formats it for display.
- Shows recipient, bank and amount for review.
- Requires explicit acknowledgement before the callback is invoked.
- Does not own SIM routing or the low-level call intent.

**`ui/screens/SetupScreen.kt`**
- Groups setup into numbered sections for permissions, GTBank SIM selection and saved people.
- Displays each permission state independently and only shows the request action while a permission is missing.
- Labels the selected SIM and explains the Android default-SIM fallback when exact mapping cannot be applied.
- Exposes saved-beneficiary management through callbacks and requires confirmation before deletion.

**Theme files**
- `ui/theme/Color.kt`: off-white, charcoal, GTBank orange, emerald, neutral border and status colours; no purple action colour.
- `ui/theme/Type.kt`: readable Material typography with large body text and a more restrained weight hierarchy.
- `ui/theme/Theme.kt`: assembles the palette and typography into the Compose Material theme.

The screen hierarchy and visual decisions are recorded in [docs/UX.md](UX.md).

## 4. Manifest permissions

The manifest declares:

- `CALL_PHONE`: lets the app start the USSD call after user action.
- `READ_PHONE_STATE`: active subscription discovery and signal observation.
- `ACCESS_NETWORK_STATE`: observe Android network state.
- `INTERNET`: explicit user-triggered HTTPS probe.

There is no SMS, contacts, location, microphone or broad storage permission. The internet permission is not used to send beneficiary or transaction data.

## 5. Diagnostics interpretation

The four diagnostic dimensions are independent:

1. **Internet state** — whether Android has validated internet on its default network.
2. **HTTPS probe** — whether a small request to a third-party connectivity-check endpoint returned HTTP 204 and how long it took.
3. **Cellular signal** — Android's signal-level estimate for the selected/default-data subscription.
4. **Bank USSD observation** — what the user says happened after opening 737.

No single one proves the others. For example, a phone can have no mobile data but still have cellular service capable of USSD. A strong signal does not guarantee a bank response. A successful HTTPS probe says nothing about GTBank's USSD backend.

## 6. Tests and what they prove

**`UssdEngineTest.kt`**
- Tests shortcode construction and validation using local JVM tests.
- It does not contact GTBank.

**`CarrierDataBalanceTest.kt`**
- Tests MTN and Glo carrier-name mapping and ensures unknown carriers return no guessed code.
- It does not verify a live carrier response.

**`SimRoutingPolicyTest.kt`**
- Tests that API 26–29 do not attempt unsupported explicit mapping.
- Tests that API 30+ may attempt mapping only when permission and a subscription ID exist.
- It does not emulate Android Telecom or prove a particular phone account is available.

**Not automated:** physical dual-SIM selection, actual USSD sessions, bank response, SIM signal quality, PIN handling, and transaction completion. Those require an appropriately provisioned physical handset and controlled test accounts.

## 7. Build and release workflow separation

### Android CI — `.github/workflows/android.yml`

- Runs on pushes and pull requests to main, and manual dispatch.
- Uses read-only repository contents permission.
- Installs JDK 17 and Gradle 8.9.
- Runs `testDebugUnitTest`.
- Runs `assembleDebug`.
- Uploads diagnostic logs and the debug APK as Actions artifacts.
- Does not read release secrets, sign a production APK or publish a GitHub Release.

### Signed Android Release — `.github/workflows/release.yml`

- Runs manually or on a pushed tag beginning with `v`.
- Requires four GitHub Actions secrets: Base64 keystore, keystore password, key alias and key password.
- Normalises and decodes the Base64 keystore in the runner's temporary directory.
- Uses `keytool` to verify that the decoded keystore can be opened with the supplied store password.
- Runs unit tests and builds the release variant with environment-provided signing configuration.
- Uses Android `apksigner` to verify the APK signature.
- Creates a SHA-256 checksum file.
- Uploads signed artifacts.
- Publishes a GitHub Release only for a tag event. A manual run is a signed build, not a public release.

The keystore is not stored in Git. The same signing identity must be retained for future updates. The one-time signing-key generator used during initial setup is intentionally not part of the ongoing repository workflows; it was removed after the signing material was provisioned. Do not recreate or rotate the key casually.

### GitHub Pages — `.github/workflows/pages.yml`

- Publishes the static `docs/` directory.
- Uses GitHub's official Pages artifact and deployment actions.
- Does not build or package the Android app.

## 8. Review checklist

A reviewer can verify the implementation in this order:

1. Read `AndroidManifest.xml` and confirm the permission boundary.
2. Read `UssdEngine.kt` to inspect every shortcode and validation rule.
3. Read `AmountScreen.kt` to inspect the review/acknowledgement step.
4. Read `SimRouter.kt` and `SimRoutingPolicy.kt` to inspect SIM mapping and fallback.
5. Read `PreferencesRepository.kt` to inspect exactly what is persisted.
6. Read `ConnectivityProbe.kt` and `ServiceStatusCard.kt` to inspect network and signal diagnostics.
7. Read the tests and note which platform behaviours they cannot establish.
8. Read both CI workflows and confirm debug CI has no signing secrets while release signing is tag-controlled.

If any implementation changes, update this document and the README's file map in the same change. This document describes the code, not a guarantee that carriers, banks or all Android OEMs behave identically.

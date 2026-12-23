# DadPay

**A transparent, offline-first Android USSD launcher built for clear, deliberate banking actions.**

DadPay is a native Android application for preparing common GTBank USSD actions, choosing a SIM where Android exposes a reliable mapping, and then handing the session to Android's normal phone/carrier interface. It is designed around large controls, local-only beneficiary storage and an explicit review before a transaction is launched.

> **Important boundary:** DadPay is not a bank, wallet, payment processor or USSD gateway. It does not contact GTBank's banking backend, move money, authenticate a customer, or confirm a transaction. It constructs a USSD string and asks Android to launch the carrier's native USSD session. The bank and mobile operator remain responsible for everything after that hand-off.

## Project status

- Native Android application: Kotlin + Jetpack Compose Material 3.
- Minimum Android version: 8.0 / API 26.
- Compile and target SDK: 35.
- Java toolchain: 17.
- Debug CI: unit tests and debug APK assembly run separately from signed releases.
- Release signing: private keystore supplied only through GitHub Actions secrets.
- **Hardware validation:** automated CI cannot validate a real SIM, modem, carrier USSD response or bank transaction. Those require a physical-device test.

## What DadPay does

- Stores beneficiary details and the preferred SIM subscription ID locally with Preferences DataStore.
- Builds the documented GTBank transfer, other-bank transfer, data-menu and balance-enquiry shortcodes.
- Shows a review step before launching a transfer or top-up shortcode.
- Discovers active SIM subscriptions when phone-state permission is granted.
- On Android 11 / API 30 and later, asks Android Telecom for call-capable phone accounts and uses Android's public subscription mapping to find a matching account.
- On Android 8–10 / API 26–29, does **not** guess which phone account represents a subscription. Android's default outgoing SIM is used instead.
- Offers MTN and Glo data-balance shortcuts. The carrier's own USSD response displays the balance; DadPay does not read or estimate it.
- Shows Android's validated internet state, a user-triggered HTTPS response-time check, cellular signal information and a manual 737 outcome report.

## What DadPay deliberately does not do

- It does not request, read, store, log, transmit or inspect a banking PIN, OTP or password.
- It does not scrape, parse or automate the bank's USSD conversation.
- It does not verify a recipient's bank account name. The user must compare the name shown by GTBank and cancel if it is wrong.
- It does not claim that launching a call means the bank accepted a request or completed a transaction.
- It does not claim that internet connectivity proves USSD availability. GTBank USSD is a cellular signalling service; the internet probe is a separate diagnostic.
- It does not access contacts, SMS, call history, location or banking APIs.
- It does not upload beneficiary data or SIM identifiers to a DadPay server. There is no DadPay backend.

## Screens and user flow

1. **Home** — SEND MONEY is the first and strongest action. BUY DATA, TOP UP KUDA and CHECK BALANCE follow; optional diagnostics and carrier-balance shortcuts sit in a separate phone/network section below.
2. **Beneficiaries** — list of locally saved recipients.
3. **New recipient** — enter a name, account number and bank type; a recipient can also be used once without saving.
4. **Amount** — enter the amount, review the destination and acknowledge the safety prompt before DadPay launches the USSD string.
5. **Setup** — a numbered setup flow groups phone permissions, GTBank SIM selection and saved people. Deleting a saved person requires confirmation.

The app does not complete the transaction after opening USSD. The user must read the bank's prompt, verify the recipient and amount, and complete or cancel the process in the native carrier interface.

## Architecture and source walkthrough

The complete source map and execution traces are in **[docs/ARCHITECTURE.md](docs/ARCHITECTURE.md)**. It explains each source file, the responsibility of each component, the transaction path, the SIM-routing rules, the diagnostic boundaries, permissions and the CI/release separation.

| Path | Responsibility |
|---|---|
| `MainActivity.kt` | Application entry point, permission result refresh, navigation graph and connects screens to repository/telephony actions. |
| `data/PreferencesRepository.kt` | DataStore keys, JSON encoding/decoding and atomic beneficiary/preferred-SIM updates. |
| `models/Models.kt` | Serializable beneficiary and bank types, transaction modes and SIM display data. |
| `telecom/UssdEngine.kt` | Validates transaction inputs and constructs the exact USSD command string. |
| `telecom/SimRouter.kt` | Checks permissions, discovers subscriptions, maps subscriptions to phone accounts when supported and launches the Android call intent. |
| `telecom/CarrierDataBalance.kt` | Maps supported carrier names to their data-balance USSD strings. |
| `diagnostics/ConnectivityProbe.kt` | Performs the explicit HTTPS 204 response check and measures elapsed time. |
| `ui/screens/*.kt` | The five user-facing screens and their screen-specific state/callbacks. |
| `ui/components/*.kt` | Reusable large controls, service diagnostics and carrier-balance card. |
| `ui/theme/*.kt` | Palette, typography and Material theme. |
| `app/build.gradle.kts` | Android SDK levels, dependencies, version and optional environment-based release signing. |
| `.github/workflows/android.yml` | Unprivileged debug tests/build and debug APK artifact. |
| `.github/workflows/release.yml` | Secret-backed release build, signature verification, checksum and tag-triggered GitHub Release. |
| `.github/workflows/pages.yml` | Publishes the static landing page from `docs/` using GitHub Pages Actions. |

### Transaction path, in plain terms

```text
User selects recipient and amount
          |
          v
Amount screen validates input
          |
          v
Review dialog shows recipient, bank and amount
          |
          v
User explicitly acknowledges and opens the bank USSD interface
          |
          v
UssdEngine builds the shortcode
          |
          v
SimRouter checks CALL_PHONE and validates the shortcode
          |
          v
SimRouter optionally attaches a mapped PhoneAccountHandle
          |
          v
Android ACTION_CALL opens the native carrier USSD interface
          |
          v
User checks the bank's displayed recipient and confirms/cancels there
```

DadPay has no callback that proves a bank transaction succeeded. The app's hand-off is the end of DadPay's transaction responsibility.

## Service diagnostics: what each result means

| Indicator | How it is obtained | What it does not prove |
|---|---|---|
| Internet status | Android `ConnectivityManager` and `NET_CAPABILITY_VALIDATED` for the default network. | It does not prove the 737 USSD service is available. |
| HTTPS response time | An explicit GET to Google's Android connectivity-check endpoint; success requires HTTP 204. | It is not a bandwidth test, a bank test or a USSD test. |
| Mobile signal | Android `TelephonyManager` for the selected GTBank subscription, or default data subscription if none is selected. API 31+ uses `TelephonyCallback`; API 26–30 uses `PhoneStateListener`. | Signal bars/levels vary by modem and do not prove a USSD request will complete. |
| 737 result | The user manually reports whether the menu appeared, an error appeared or no response arrived. | DadPay cannot inspect the USSD session, and a failure does not prove GTBank is down. |
| MTN/Glo data balance | Opens the carrier's own USSD code on the matching subscription when routing is supported. | DadPay does not read, cache or calculate the carrier's returned balance. |

The internet probe is optional and only runs after the user taps **Test internet response**. The app declares `INTERNET` for this probe only; it does not run a background network service or send beneficiary/transaction data.

## Dual-SIM behaviour and limitations

- Active subscriptions are obtained from Android's `SubscriptionManager` after `READ_PHONE_STATE` permission is granted.
- Android 11 / API 30 introduced the public `TelephonyManager.getSubscriptionId(PhoneAccountHandle)` mapping used to match a subscription with a call-capable account.
- The account is attached to the `ACTION_CALL` intent only after a matching handle is found.
- If no matching handle exists, DadPay intentionally leaves the account extra out. Android chooses its default outgoing SIM.
- On API 26–29 the mapping is not available through this public API, so DadPay uses the same safe fallback instead of guessing from slot number or account ID.
- A toast warns when a requested SIM could not be applied. Device firmware, carrier configuration and Android policy can still affect the final SIM prompt.

A CI emulator cannot validate all OEM dual-SIM behaviour. Test both SIM slots on the actual target handset before relying on routing.

## Permissions

| Permission | Reason | When used |
|---|---|---|
| `CALL_PHONE` | Launch a USSD call through Android's phone interface. | When the user starts a USSD action. |
| `READ_PHONE_STATE` | Discover active subscriptions and observe signal strength. | SIM setup and service diagnostics. |
| `ACCESS_NETWORK_STATE` | Read default network and Android's validated connectivity state. | Service diagnostics. |
| `INTERNET` | Run the optional HTTPS connectivity probe. | Only after the user taps the probe button. |

No SMS, contacts, location, microphone or storage permission is declared. Android's carrier USSD interface owns PIN entry.

## Build locally

Requirements: Android Studio, JDK 17 and Android SDK Platform 35.

```bash
gradle testDebugUnitTest
gradle assembleDebug
```

The debug APK is written to:

```text
app/build/outputs/apk/debug/app-debug.apk
```

Open the project in Android Studio, allow Gradle sync, connect a telephony-capable device and install the debug build for hardware testing. A device without telephony can still be used for UI development, but cannot validate USSD or SIM routing.

## Continuous integration and release separation

There are two deliberately separate workflows:

- **Android CI** runs on pushes and pull requests to `main`. It has `contents: read`, runs unit tests, assembles a debug APK and uploads it as a short-lived Actions artifact. It does not receive signing secrets and cannot publish a release.
- **Signed Android Release** runs manually or when a `v*` tag is pushed. It restores the private keystore from four repository secrets, checks it, runs tests, assembles a signed release APK, verifies the APK signature with `apksigner` and writes a SHA-256 checksum. Only a tag push publishes a GitHub Release.

See [RELEASE.md](RELEASE.md) for key custody and the exact secret names. Never commit a keystore, Base64 keystore payload or password. Keep the same signing key for all future updates.

## Banking codes currently configured

| Action | USSD |
|---|---|
| GTBank transfer | `*737*1*AMOUNT*ACCOUNT#` |
| Other-bank transfer | `*737*2*AMOUNT*ACCOUNT#` |
| GTBank data menu | `*737*4#` |
| GTBank balance enquiry | `*737*6*1#` |
| Kuda top-up | `*737*50*AMOUNT*416#` — **biller code 416 is unverified** |
| MTN data balance | `*323*4#` |
| Glo data balance | `*323#` |

Shortcodes and carrier behaviour can change. Confirm them with the bank/operator before use. DadPay does not guarantee fees, limits or shortcode availability. All hash characters are URI-encoded before creating the `tel:` URI.

## Known limitations and test plan

Before real use, verify on the target handset:

- Permission grant, denial and later re-grant.
- Two active SIMs with each slot selected in Setup.
- Correct SIM prompt/route for GTBank and for carrier balance checks.
- API 26–29 fallback to Android's default outgoing SIM.
- API 30+ mapping when a matching call-capable account exists and fallback when it does not.
- Weak/no signal, no mobile data, Wi-Fi-only and captive-portal network conditions.
- 737 menu success, explicit carrier error and no-response/timeout outcomes.
- Cancelled USSD session and mismatched beneficiary-name handling.
- Install and update over an existing APK signed with the same key.

The repository's automated tests cover pure shortcode/carrier mapping and routing-policy logic. They do not substitute for carrier, bank or hardware testing.

## Project documents

- [Architecture and file-by-file walkthrough](docs/ARCHITECTURE.md)
- [Implementation blueprint](BLUEPRINT.md)
- [Signing and release procedure](RELEASE.md)
- [DadPay landing page](https://michaelkage.github.io/DadPay/)

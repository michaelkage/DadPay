# DadPay

DadPay is a lightweight, offline-first native Android USSD dialer designed for accessible everyday banking actions on a dual-SIM phone.

## Stack

- Kotlin 2.0.21
- Android Gradle Plugin 8.7.3
- Jetpack Compose + Material 3
- Navigation Compose
- Preferences DataStore + kotlinx.serialization
- Android Telecom and Telephony APIs
- Minimum Android 8.0 (API 26), target API 35

## Implemented

- High-contrast, large-type dashboard and five-screen flow
- Scrollable recipient and setup flows for larger system font settings
- Accessible SIM selection semantics and descriptive numeric input fields
- Saved beneficiary storage in Preferences DataStore
- Optional one-time transfers without saving the recipient
- GTBank and other-bank transfer shortcode generation
- GTBank data menu and balance enquiry shortcuts
- Kuda top-up shortcode route, explicitly marked unverified
- Dual-SIM discovery and preferred subscription persistence
- Subscription-to-PhoneAccountHandle matching on Android 11+
- Permission-aware direct USSD call launch
- Internet reachability status from Android's validated-network state
- Explicit, low-volume HTTPS response-time probe (not a bandwidth test)
- Cellular signal monitoring for the selected GTBank SIM, or the default data SIM when no preferred SIM is selected
- MTN and Glo data-balance USSD shortcuts routed to the matching active SIM
- Manual 737 diagnostic result reporting after Dad tests the carrier menu
- Transaction review dialog requiring explicit acknowledgement before transfers and top-ups
- Recipient, bank, account number and amount shown for review before dialing
- Clear warning to compare the recipient name shown by GTBank before entering a PIN
- Setup screen for permissions, preferred SIM and beneficiary management

## Privacy and transaction safeguards

DadPay does not ask for, read, or store banking PINs, OTPs, passwords or other banking credentials. Authentication and final transaction confirmation remain in the native carrier USSD interface.

The core banking and USSD flows remain offline-first. DadPay requests INTERNET only for the optional, user-triggered HTTPS connectivity probe; it does not run a background network service or transmit beneficiary data. It also uses Android's network-state and phone-state APIs for diagnostics. No SMS or contacts permission is requested. Beneficiary account numbers and the preferred SIM subscription ID are stored locally using Preferences DataStore.

DadPay does not resolve bank account names itself. For transfers, compare the beneficiary name displayed by GTBank with the intended person and cancel the carrier prompt if it differs. Do not enter a PIN until the recipient, amount and bank details are correct.

The Kuda biller code 416 has not been independently verified against GTBank. The app explicitly warns and requires acknowledgement before launching that route.

## Build

Open the repository in Android Studio with JDK 17 and Android SDK 35 installed. Allow Gradle to sync, then run the app on a telephony-capable Android device.

For signed release setup, see [RELEASE.md](RELEASE.md). The release workflow requires a private keystore stored in GitHub Actions secrets; no signing credentials or keystore are included in this repository.

## Important limitations

- A saved SIM is selected only when DadPay can map the subscription ID to a call-capable PhoneAccountHandle. Android's public mapping API is available from API 30. On API 26–29, DadPay does not guess the mapping and Android's default outgoing SIM is used.
- A successful call-intent launch means Android accepted the call intent. It does not prove that the carrier or bank accepted the shortcode.
- USSD availability, carrier prompts, bank limits and transaction fees are controlled by the network and bank, not DadPay.
- The HTTPS response-time check measures one small request to Android's connectivity-check endpoint; it is not a full speed test and does not prove that USSD is available.
- The signal indicator reports the selected GTBank SIM when one is configured; otherwise it reports the default data SIM. Android/device reporting can vary by modem and carrier.
- DadPay cannot read carrier data balances. MTN and Glo shortcuts open the carrier's own USSD response; the user must read the returned balance.

## Shortcodes in this build

| Action | USSD |
|---|---|
| GTBank transfer | *737*1*AMOUNT*ACCOUNT# |
| Other-bank transfer | *737*2*AMOUNT*ACCOUNT# |
| Data menu | *737*4# |
| Balance enquiry | *737*6*1# |
| Kuda top-up (unverified) | *737*50*AMOUNT*416# |
| MTN data balance | *323*4# |
| Glo data balance | *323# |

All hash characters are URI-encoded before creating the tel: call URI.

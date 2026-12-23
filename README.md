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
- Saved beneficiary storage in Preferences DataStore
- Optional one-time transfers without saving the recipient
- GTBank and other-bank transfer shortcode generation
- GTBank data menu and balance enquiry shortcuts
- Kuda top-up shortcode route, explicitly marked unverified
- Dual-SIM discovery and preferred subscription persistence
- Subscription-to-PhoneAccountHandle matching on Android 11+
- Permission-aware direct USSD call launch
- Setup screen for permissions, preferred SIM and beneficiary management

## Privacy

DadPay does not ask for, read, or store banking PINs, OTPs, passwords or other banking credentials. Authentication and transaction confirmation remain in the native carrier USSD interface.

The app declares no INTERNET, SMS or contacts permission and has no network client or background banking service. Beneficiary account numbers and the preferred SIM subscription ID are stored locally using Preferences DataStore.

## Build

Open the repository in Android Studio with JDK 17 and Android SDK 35 installed. Allow Gradle to sync, then run the app on a telephony-capable Android device.

## Important limitations

- A saved SIM is selected only when DadPay can map the subscription ID to a call-capable PhoneAccountHandle. Android's public mapping API is available from API 30. On API 26–29, DadPay only accepts an exact numeric account-ID match; otherwise Android's default outgoing SIM is used.
- A successful call-intent launch means Android accepted the call intent. It does not prove that the carrier or bank accepted the shortcode.
- The supplied Kuda biller code 416 has not been independently verified against GTBank. The code remains isolated in UssdEngine; verify it with GTBank before relying on it for a real transaction.
- USSD availability, carrier prompts, bank limits and transaction fees are controlled by the network and bank, not DadPay.

## Shortcodes in this build

| Action | USSD |
|---|---|
| GTBank transfer | *737*1*AMOUNT*ACCOUNT# |
| Other-bank transfer | *737*2*AMOUNT*ACCOUNT# |
| Data menu | *737*4# |
| Balance enquiry | *737*6*1# |
| Kuda top-up (unverified) | *737*50*AMOUNT*416# |

All hash characters are URI-encoded before creating the tel: call URI.

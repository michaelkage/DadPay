# DadPay signing and release

DadPay signs release APKs with a private Android upload key. The keystore and its passwords must never be committed to this repository.

## 1. Create and back up the signing key

Run this on a trusted computer with JDK 17 or newer. Keep the keystore and passwords private, and store at least one encrypted offline backup. Losing this key can prevent future updates from installing over the existing app.

```bash
keytool -genkeypair -v \
  -keystore dadpay-release.jks \
  -alias dadpay \
  -keyalg RSA -keysize 4096 -validity 10000
```

Choose strong, unique keystore and key passwords. Do not reuse a banking password. Do not upload the keystore to GitHub as a normal repository file or artifact.

## 2. Add GitHub Actions secrets

Open **Settings → Secrets and variables → Actions → New repository secret** and create:

| Secret | Value |
|---|---|
| `ANDROID_KEYSTORE_BASE64` | Base64 encoding of the complete `dadpay-release.jks` file |
| `ANDROID_KEYSTORE_PASSWORD` | Keystore password |
| `ANDROID_KEY_ALIAS` | `dadpay` (or the alias you chose) |
| `ANDROID_KEY_PASSWORD` | Key password |

Create the Base64 value without line breaks:

- Linux: `base64 -w 0 dadpay-release.jks`
- macOS: `base64 < dadpay-release.jks | tr -d '\n'`
- PowerShell: `[Convert]::ToBase64String([IO.File]::ReadAllBytes("dadpay-release.jks"))`

Paste the output directly into the `ANDROID_KEYSTORE_BASE64` secret. Never paste it into an issue, chat, workflow file, or commit.

## 3. Build and publish

After the four secrets are saved, create and push a version tag:

```bash
git tag -a v1.1.0 -m "DadPay 1.1.0"
git push origin v1.1.0
```

The **Signed Android Release** workflow runs unit tests, assembles the release APK, verifies its APK signature with `apksigner`, calculates a SHA-256 checksum, and attaches both files to the GitHub Release.

A manual workflow run from a branch builds and verifies a signed APK artifact, but does not publish a GitHub Release. A pushed `v*` tag publishes the release.

## 4. Install and update safety

- Install the APK only from the DadPay GitHub Release and verify its SHA-256 checksum if transferring it manually.
- Keep the same signing key for every future update. Do not rotate or replace it casually.
- Test install, update-over-existing-install, permission prompts, SIM selection, and USSD cancellation on the target phone before relying on the app.
- The native bank/carrier USSD interface remains the only place to enter a banking PIN.
- DadPay cannot verify recipient names before the bank responds. Compare the name shown by GTBank with the intended recipient and cancel if it differs.
- The Kuda biller code 416 remains unverified and must not be relied on until GTBank confirms it.

## Current release configuration

- Application ID: `com.dadpay`
- Version: `1.1.0` (version code 2)
- Minimum Android: API 26
- Target Android: API 35
- Artifact: `DadPay-v1.1.0.apk`

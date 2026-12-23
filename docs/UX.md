# DadPay UX and visual system

This document records the intent behind the current Compose screen hierarchy and the public landing page. It describes implemented UI, not unverified device behaviour.

## Product design principles

1. **Primary task first.** Sending money is the first action on Home. Optional diagnostics and carrier balance tools are secondary.
2. **One visual language.** GTBank orange is reserved for the primary action and selected states. Emerald is used for confirmation and positive status. Neutral surfaces carry secondary actions. Purple is not part of the app palette.
3. **Readable, not shouty.** Large text and touch targets remain, while supporting text uses normal weight and sentence case. Section labels are compact uppercase labels rather than every line being uppercase.
4. **Explicit hand-off.** DadPay prepares and reviews a USSD request. Android, the carrier and the bank own the session after the hand-off.
5. **No false certainty.** A preferred SIM selection is a request to Android, not proof of the SIM ultimately used. A launched USSD intent is not a completed transaction.

## Screen hierarchy

### Home
- Greeting and a compact Setup entry.
- Banking section with SEND MONEY first.
- BUY DATA, TOP UP KUDA and CHECK BALANCE follow as secondary actions.
- Phone & Network section contains service diagnostics and carrier balance shortcuts.
- A short explanation makes clear that diagnostics do not predict bank transaction success.

### Send Money
- Recipient screen explains that the destination is reviewed before the bank menu opens.
- Saved recipients show name, bank and spaced account number. Each card announces that it can be tapped to continue.
- New recipient explains the distinction between a saved name and a one-time transfer.
- Account number input accepts digits only and caps at ten digits.

### Amount and review
- Amount input remains large and numeric; common amounts are available as quick choices.
- The review step repeats amount, bank and account number.
- DadPay explicitly states that it cannot verify account ownership and tells the user to compare the name shown by GTBank.
- The final button is labelled OPEN BANK USSD, not a misleading payment-completion label.
- Kuda top-up continues to identify biller code 416 as unverified and requires acknowledgement.

### Setup
- Three numbered sections: phone permissions, GTBank phone line and saved people.
- Permission state is shown separately for call access and SIM information.
- The selected SIM is labelled. If exact mapping is unavailable, the app warns that Android may use its default outgoing SIM.
- Saved-person deletion requires an explicit confirmation and explains that it only removes the local shortcut.

## Colour and typography
- Off-white background and white cards keep the interface calm.
- Deep charcoal is used for primary text.
- GTBank orange is the primary action colour.
- Emerald marks confirmation and positive status.
- Neutral borders separate secondary actions without making every control look equally important.
- Large body and action text are retained for readability, while reducing unnecessary bold uppercase styling.

## Public landing page
docs/index.html is a single-file HTML/CSS/JS page with:
- An artifact-first product explanation and current project/release state.
- A local USSD command builder that mirrors the current UssdEngine templates.
- A clear warning that the builder is a simulation and never dials or contacts a bank.
- A real module map and system-boundary explanation.
- Live GitHub repository and latest-release lookups using the repository inferred from the Pages URL.
- Lucide icons from the Lucide distribution rather than hand-drawn icon approximations.
- An embedded-page mode for GitHub Pages iframe embedding.

The simulator is a documentation aid, not production code and not a transaction service.

## Validation still required
- Confirm typography, line wrapping and touch target comfort on the actual handset.
- Test the full send-money flow with a controlled account and verify that the bank's displayed recipient name is obvious.
- Test the selected SIM and Android fallback behaviour with both SIMs installed.
- Check TalkBack reading order and font scaling.
- Confirm that the live GitHub API state loads in the target browser/network environment.